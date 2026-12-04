package snownee.fruits.mixin.bee;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.Hooks;

/**
 * Bee$BeeWanderGoal picks its target with HoverRandomPos, and HoverRandomPos only accepts candidates through
 * LandRandomPos.generateRandomPosTowardDirection, which demands a stable destination, i.e. a full collision block.
 * Every accepted candidate is then lifted by moveUpToAboveSolid to 1..3 blocks above that block. For a flying mob
 * that means every target sits on top of some solid column, so in an enclosed space the candidates are either just
 * above the floor (fine) or above the ceiling (on the far side of the room). The pathfinder can never reach the
 * latter, but it hands back a partial path and vanilla happily follows it "as close as possible", which drags the
 * bee into the ceiling. Once there, the same sampling keeps returning spots above the ceiling, so the bee has no
 * reason to ever come back down.
 * <p>
 * The target itself is what is wrong, not the path, so the target is fixed here:
 * <ul>
 * <li>A HoverRandomPos target that the bee has no line of sight to (hence, in a closed room, a spot above the
 * ceiling) and that lies above the bee is dropped, so findPos() falls through to AirAndWaterRandomPos.</li>
 * <li>AirAndWaterRandomPos is the only one that samples real air positions, but it also lifts candidates out of
 * solids and, worse, it only looks inside a +-90 degrees cone of the bee's view vector. A bee that is stuck
 * against a wall or the ceiling keeps facing it, so every candidate goes straight back into that wall and gets
 * lifted on top of the structure again. Its result is therefore validated as well, and rejected ones are replaced
 * by a fresh sample: same distance and height ranges, first half inside the same cone and then all around, no
 * lifting (a candidate inside terrain is simply skipped), and the same line of sight requirement. The height range
 * stays the vanilla one, which is biased downwards, so a bee that is already high comes down instead of drifting
 * further up.</li>
 * </ul>
 * Only targets the bee cannot see are touched, plus the cone of the fallback: in the open, where HoverRandomPos
 * returns something the bee can fly to, vanilla behaviour is unchanged.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.bee.Bee$BeeWanderGoal")
public class BeeWanderGoalMixin {
	@WrapOperation(
			method = "findPos",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/util/HoverRandomPos;getPos(Lnet/minecraft/world/entity/PathfinderMob;IIDDFII)Lnet/minecraft/world/phys/Vec3;"))
	private @Nullable Vec3 fruits$dropOutOfSightHoverTarget(
			PathfinderMob mob,
			int horizontalDist,
			int verticalDist,
			double xDir,
			double zDir,
			float maxXzRadiansDifference,
			int hoverMaxHeight,
			int hoverMinHeight,
			Operation<@Nullable Vec3> original) {
		Vec3 target = original.call(
				mob, horizontalDist, verticalDist, xDir, zDir, maxXzRadiansDifference, hoverMaxHeight, hoverMinHeight);
		if (target == null || !fruits$wanderTargetFixing()) {
			return target;
		}
		// Returning null makes findPos() use the AirAndWaterRandomPos branch instead.
		return target.y > mob.getY() && !fruits$hasLineOfSight(mob, BlockPos.containing(target)) ? null : target;
	}

	@WrapOperation(
			method = "findPos",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/ai/util/AirAndWaterRandomPos;getPos(Lnet/minecraft/world/entity/PathfinderMob;IIIDDD)Lnet/minecraft/world/phys/Vec3;"))
	private @Nullable Vec3 fruits$replaceOutOfSightFallbackTarget(
			PathfinderMob mob,
			int horizontalDist,
			int verticalDist,
			int flyingHeight,
			double xDir,
			double zDir,
			double maxXzRadiansDifference,
			Operation<@Nullable Vec3> original) {
		Vec3 target = original.call(
				mob, horizontalDist, verticalDist, flyingHeight, xDir, zDir, maxXzRadiansDifference);
		if (!fruits$wanderTargetFixing()) {
			return target;
		}
		if (target != null && fruits$hasLineOfSight(mob, BlockPos.containing(target))) {
			return target;
		}
		return fruits$findVisibleTarget(
				mob, horizontalDist, verticalDist, flyingHeight, xDir, zDir, maxXzRadiansDifference);
	}

	/**
	 * AirAndWaterRandomPos.generateRandomPos without the lifting: a candidate that ends up inside terrain is a
	 * sample that pointed at a wall, not a position to hover above, so it is skipped instead.
	 */
	@Unique
	private static @Nullable Vec3 fruits$findVisibleTarget(
			PathfinderMob mob,
			int horizontalDist,
			int verticalDist,
			int flyingHeight,
			double xDir,
			double zDir,
			double maxXzRadiansDifference) {
		boolean restricted = GoalUtils.mobRestricted(mob, horizontalDist);
		BlockPos best = null;
		double bestWeight = Double.NEGATIVE_INFINITY;
		for (int i = 0; i < 10; ++i) {
			// The first half keeps the caller's +-90 degrees cone, so a bee in the open still wanders forward. A
			// bee that was just stopped by a wall keeps facing that wall, and then every cone sample points back
			// into it, so the second half search the whole circle instead.
			double maxXzRadians = i < 5 ? maxXzRadiansDifference : Math.PI;
			BlockPos direction = RandomPos.generateRandomDirectionWithinRadians(
					mob.getRandom(),
					0.0,
					horizontalDist,
					verticalDist,
					flyingHeight,
					xDir,
					zDir,
					maxXzRadians);
			if (direction == null) {
				continue;
			}
			BlockPos pos = RandomPos.generateRandomPosTowardDirection(mob, horizontalDist, mob.getRandom(), direction);
			if (GoalUtils.isOutsideLimits(pos, mob)
					|| GoalUtils.isRestricted(restricted, mob, pos)
					|| GoalUtils.isSolid(mob, pos)
					|| GoalUtils.hasMalus(mob, pos)
					|| !fruits$hasLineOfSight(mob, pos)) {
				continue;
			}
			double weight = mob.getWalkTargetValue(pos);
			if (weight > bestWeight) {
				bestWeight = weight;
				best = pos;
			}
		}
		return best == null ? null : Vec3.atBottomCenterOf(best);
	}

	@Unique
	private static boolean fruits$hasLineOfSight(PathfinderMob mob, BlockPos pos) {
		// A spot the bee cannot see lies in another pocket of air, and the pathfinder answers that with a partial
		// path instead of "not reachable".
		Vec3 to = Vec3.atCenterOf(pos);
		return mob.level()
				.clip(new ClipContext(mob.position(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, mob))
				.getType() == HitResult.Type.MISS;
	}

	@Unique
	private static boolean fruits$wanderTargetFixing() {
		return Hooks.bee && FFCommonConfig.beeWanderTargetFixing;
	}
}
