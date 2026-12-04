package snownee.fruits.client.particle;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class PetalParticle extends SingleQuadParticle {

	// A wind field drifting in time: petals sample it by position, so neighbours share the same gust
	private static final SimplexNoise WIND = new SimplexNoise(RandomSource.create(0x5EEDL));

	private final float rollStepX;
	private final float rollStepZ;
	private final float dragXZ;
	private final float dragY;
	private float rollX;
	private float oRollX;
	private boolean inWater;
	private int sinceNotInWater;

	private PetalParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
		super(level, x, y, z, sprite);
		lifetime = 300;
		age = random.nextInt(20);
		quadSize = 0.075f + random.nextFloat() * 0.025f;
		alpha = 0.7f + random.nextFloat() * 0.3f;

		float baseMotionX = 0.5f + random.nextFloat() * 0.2f;
		float baseMotionY = -0.75f;
		float baseMotionZ = 0.5f + random.nextFloat() * 0.2f;

		if (random.nextFloat() < 0.2f) {
			float f = random.nextFloat() * Mth.TWO_PI;
			baseMotionX += Mth.sin(f) * 0.3f;
			baseMotionZ += Mth.cos(f) * 0.3f;
		}

		Vector3f motion = new Vector3f(baseMotionX, baseMotionY, baseMotionZ);
		motion.normalize().mul(0.03f + random.nextFloat() * 0.005f);

		xd = motion.x();
		yd = motion.y();
		zd = motion.z();

		if (random.nextFloat() < 0.2f) {
			yd -= random.nextFloat() * 0.02f;
		}

		rollStepX = 0.1f + random.nextFloat() * 0.1f * (random.nextBoolean() ? 1 : -1);
		rollStepZ = 0.1f + random.nextFloat() * 0.1f * (random.nextBoolean() ? 1 : -1);

		// Air resistance differs per petal, so they neither fall at the same speed nor react to a gust alike
		dragXZ = 0.955f + random.nextFloat() * 0.02f;
		dragY = 0.92f + random.nextFloat() * 0.02f;

		rCol = gCol = bCol = random.nextFloat() * 0.3f + 0.7f;
	}

	@Override
	public float getQuadSize(float pTicks) {
		if (lifetime - age < 10) {
			float f = Mth.sin((float) ((lifetime - age - pTicks) / 20 * Math.PI));
			return quadSize * Mth.clamp(f, 0, 1);
		}
		return quadSize;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		xo = x;
		yo = y;
		zo = z;
		oRoll = roll;
		oRollX = rollX;

		if (age++ >= lifetime) {
			remove();
			return;
		}

		boolean lastOnGround = onGround;
		if (!onGround && !inWater) {
			double time = level.getGameTime() * 0.03;
			double windX = WIND.getValue(x * 0.35, z * 0.35, time);
			double windZ = WIND.getValue(x * 0.35 + 64.7, z * 0.35 + 64.7, time);
			double windY = WIND.getValue(x * 0.35, z * 0.35 + 128.1, time * 1.5);

			xd += windX * 0.002;
			zd += windZ * 0.002;
			// Gravity, balanced by the drag below into a ~0.02 blocks/tick terminal velocity
			yd += windY * 0.00008 - 0.0022;

			// Tumbling is driven by the wind, but a weak torque pulls the face back towards horizontal
			roll += rollStepZ * (0.6f + 0.9f * (float) windZ);
			rollX += rollStepX * (0.6f + 0.9f * (float) windX) - Mth.sin(rollX * 2) * 0.02f;

			// A tilted petal slides sideways towards its low edge instead of dropping straight down
			float yawCos = Mth.cos(rollX * 0.2f);
			xd -= Mth.sin(rollX * 0.2f) * 0.0006f;
			zd -= Mth.cos(rollX) * yawCos * 0.0006f;
		}

		if (sinceNotInWater > 0) {
			sinceNotInWater++;
		}
		move(xd, yd, zd);

		if (onGround) {
			if (!lastOnGround) {
				age = lifetime - 20;
			}
			xd *= 0.5;
			zd *= 0.5;
		} else if (inWater) {
			xd *= 0.66;
			zd *= 0.66;
		} else {
			if (lastOnGround) {
				age = lifetime - 60;
			}
			// Face horizontal means a parachute, edge-on means slipping through the air
			float faceUp = Math.abs(Mth.sin(rollX) * Mth.cos(rollX * 0.2f));
			yd *= dragY - 0.06f * faceUp;
			xd *= dragXZ;
			zd *= dragXZ;
		}
	}

	@Override
	public void move(double pX, double pY, double pZ) {
		BlockPos pos = BlockPos.containing(x + pX, y + pY, z + pZ);
		FluidState fluidState = level.getFluidState(pos);
		float waterHeight = fluidState.getHeight(level, pos) + pos.getY();
		boolean oInWater = inWater;
		inWater = (oInWater || y <= waterHeight) && fluidState.is(FluidTags.WATER);
		if (inWater) {
			sinceNotInWater = 0;
			Vec3 flow = fluidState.getFlow(level, pos);
			pX = flow.x * 0.05;
			pY = flow.y * 0.05 - 0.05;
			pZ = flow.z * 0.05;
		} else if (oInWater) {
			sinceNotInWater = 1;
		}

		double lastX = pX; // [d0]
		double lastY = pY; // [d1]
		double lastZ = pZ; // < Create variable 'lastZ' and assign it to 'z'.

		if (pX != 0.0D || pY != 0.0D || pZ != 0.0D) {
			Vec3 moveVec = collideBoundingBox(new Vec3(pX, pY, pZ), getBoundingBox(), level);
			pX = moveVec.x;
			pY = moveVec.y;
			pZ = moveVec.z;
		}

		if (pX != 0.0D || pY != 0.0D || pZ != 0.0D) {
			if (inWater) {
				pY = accurateWaterHeight(pos, waterHeight) - y;
			}

			setBoundingBox(getBoundingBox().move(pX, pY, pZ));
			setLocationFromBoundingbox();
		}

		if (Math.abs(lastY) >= 1.0E-5F && Math.abs(pY) < 1.0E-5F) {
			stoppedByCollision = true;
		}

		if (!inWater) {
			onGround = lastY != pY && lastY < 0.0D;
			if (lastX != pX) {
				xd *= -0.5D;
			}
			if (lastZ != pZ) {
				zd *= -0.5D;
			}
		}
	}

	private float accurateWaterHeight(BlockPos pos, float waterHeight) {
		if (level.getFluidState(pos).getValue(FlowingFluid.FALLING)) {
			waterHeight = pos.getY();
		}
		float highest = waterHeight;
		Direction highestSide = null;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockPos sidePos = pos.relative(side);
			float sideHeight = getWaterHeight(sidePos, waterHeight);
			if (sideHeight > highest) {
				highest = sideHeight;
				highestSide = side;
			}
		}
		if (highestSide != null) {
			float ratio = highestSide.getAxis() == Direction.Axis.X ? (float) (x - pos.getX()) : (float) (z - pos.getZ());
			if (highestSide.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
				ratio = 1 - ratio;
			}
			return Mth.lerp(ratio, waterHeight, highest);
		}
		return waterHeight;
	}

	private float getWaterHeight(BlockPos pos, float waterHeight) {
		FluidState fluidState = level.getFluidState(pos);
		if (fluidState.is(FluidTags.WATER)) {
			return fluidState.getHeight(level, pos) + pos.getY();
		}
		return waterHeight;
	}

	// Modified from Entity#collideBoundingBox. Optimize and ignore the collision of leaves
	public static Vec3 collideBoundingBox(Vec3 movement, AABB boundingBox, Level level) {
		var colliders = new BlockCollisions<>(
				level, CollisionContext.empty(), boundingBox.expandTowards(movement), true, (_, voxelShape) -> voxelShape);
		return Entity.collideWithShapes(movement, boundingBox, ImmutableList.copyOf(colliders));
	}

	// Not a billboard: the petal tumbles freely in the air and lies flat on the ground and on water
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
		Quaternionf rotation = new Quaternionf();
		float rollZ = Mth.lerp(partialTicks, oRoll, roll);
		float offsetY = 0;
		if (isLyingFlat()) {
			rotation.rotationX(Mth.HALF_PI);
			offsetY = 0.005f + rollZ % 0.01f;
		} else {
			float rollX = Mth.lerp(partialTicks, oRollX, this.rollX);
			rotation.rotateX(rollX);
			rotation.rotateY(rollX * 0.2F);
		}
		rotation.rotateZ(rollZ);

		Vec3 cameraPos = camera.position();
		float relativeX = (float) (Mth.lerp(partialTicks, xo, x) - cameraPos.x);
		float relativeY = (float) (Mth.lerp(partialTicks, yo, y) - cameraPos.y) + offsetY;
		float relativeZ = (float) (Mth.lerp(partialTicks, zo, z) - cameraPos.z);
		extractRotatedQuad(state, rotation, relativeX, relativeY, relativeZ, partialTicks);
		// quads are culled, so add the back face as a second rotated quad
		extractRotatedQuad(state, rotation.rotateY(Mth.PI), relativeX, relativeY, relativeZ, partialTicks);
	}

	private boolean isLyingFlat() {
		return onGround || inWater || sinceNotInWater > 0 && sinceNotInWater < 5;
	}

	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet sprite) {
			spriteSet = sprite;
		}

		@Override
		public @Nullable Particle createParticle(
				SimpleParticleType options,
				ClientLevel level,
				double x,
				double y,
				double z,
				double xAux,
				double yAux,
				double zAux,
				RandomSource random) {
			PetalParticle particle = new PetalParticle(level, x, y, z, spriteSet.get(random));
			particle.xd += xAux;
			particle.yd += yAux;
			particle.zd += zAux;
			if (Math.abs(xAux) > 0.5 || Math.abs(yAux) > 0.5 || Math.abs(zAux) > 0.5) {
				particle.lifetime = 60;
			}
			return particle;
		}
	}
}
