package snownee.fruits.mixin.bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathType;
import snownee.fruits.CoreModule;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.Hooks;
import snownee.fruits.bee.BeeAttributes;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.bee.genetics.Trait;
import snownee.fruits.bee.network.SSyncBeePacket;
import snownee.fruits.block.FruitLeavesBlock;
import snownee.fruits.cherry.block.CherryLeavesBlock;
import snownee.fruits.duck.FFBee;

@Mixin(Bee.class)
public abstract class BeeMixin extends Animal implements FFBee {

	@Shadow
	private int underWaterTicks;
	@Unique
	private int rollTicks;
	@Unique
	private int hornReturnTicks;

	public BeeMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	@Shadow
	protected abstract void setHasStung(boolean hasStung);

	@Shadow
	private int timeSinceSting;

	@Override
	public void fruits$roll() {
		rollTicks = 6;
	}

	@Override
	public void fruits$hornReturn(int ticks) {
		hornReturnTicks = ticks;
	}

	@Override
	public boolean fruits$isHornReturnActive() {
		return hornReturnTicks > 0;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void init(EntityType<? extends Bee> type, Level level, CallbackInfo ci) {
		setPathfindingMalus(PathType.FRUITFULFUN_LEAVES, 1);
	}

	@Inject(at = @At("HEAD"), method = "attractsBees", cancellable = true)
	private static void isFlowerValid(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (!Hooks.bee) {
			return;
		}
		if (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
			cir.setReturnValue(true);
			return;
		}
		if (state.getBlock() instanceof FruitLeavesBlock block) {
			if (block instanceof CherryLeavesBlock) {
				cir.setReturnValue(block.notPlacedByPlayer(state));
				return;
			}
			if (!block.canGrow(state)) {
				cir.setReturnValue(false);
				return;
			}
			cir.setReturnValue(state.getValue(FruitLeavesBlock.AGE) == FruitLeavesBlock.BLOOMING);
		} else if (state.getBlock() instanceof LeavesBlock && state.hasProperty(LeavesBlock.PERSISTENT) &&
				state.getValue(LeavesBlock.PERSISTENT)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void preventGhostPollination(CallbackInfo ci) {
		if (level().isClientSide() || !BeeAttributes.of(this).hasTrait(Trait.GHOST)) {
			return;
		}
		Bee bee = (Bee) (Object) this;
		if (bee.hasNectar()) {
			bee.dropOffNectar();
		}
		if (bee.hasSavedFlowerPos()) {
			// A ghost bee cannot pollinate, so it must not remember flowers either:
			// BeeGoToKnownFlowerGoal would keep flying it to the last flower forever.
			bee.setSavedFlowerPos(null);
		}
	}

	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/bee/Bee;updateRollAmount()V"))
	private void tick(CallbackInfo ci) {
		if (!Hooks.bee || level().isClientSide()) {
			return;
		}
		Bee bee = (Bee) (Object) this;
		MobEffectInstance effect = bee.getEffect(BeeModule.MUTAGEN_EFFECT.holderOrThrow());
		BeeAttributes attributes = BeeAttributes.of(bee);
		long gameTime = level().getGameTime();
		attributes.setMutagenEndsIn(effect == null ? 0 : gameTime + effect.getDuration(), gameTime);
		if (attributes.dirty) {
			attributes.dirty = false;
			SSyncBeePacket.send(bee);
		}
		if (rollTicks > 0) {
			setRolling(--rollTicks != 0);
		}
		if (hornReturnTicks > 0) {
			hornReturnTicks--;
		}
	}

/*	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;tick()V"))
	private void ghostTick(Bee bee, Operation<Void> original) {
		if (!bee.noPhysics && BeeAttributes.of(bee).hasTrait(Trait.GHOST)) {
			bee.noPhysics = true;
			original.call(bee);
			bee.noPhysics = false;
		} else {
			original.call(bee);
		}
	}*/

	@Inject(method = "customServerAiStep", at = @At("HEAD"))
	private void customServerAiStep(ServerLevel level, CallbackInfo ci) {
		if (!Hooks.bee) {
			return;
		}
		if (underWaterTicks >= 20) {
			ejectPassengers();
		}
		if (hasStung() && BeeAttributes.of(this).hasTrait(Trait.WARRIOR)) {
			if (timeSinceSting == 0) {
				hurtServer(level, damageSources().generic(), 4);
			} else if (!isDeadOrDying() && tickCount % 10 == 0 && random.nextInt(20) == 0) {
				setHasStung(false);
				timeSinceSting = 0;
			} else {
				timeSinceSting = 3; // do not execute the death logic that runs every 5 ticks
			}
		}
		if (!isDeadOrDying() && getHealth() < getMaxHealth()) {
			int healingInterval = FFCommonConfig.beeNaturalHealingInterval;
			if (healingInterval > 0 && random.nextInt(healingInterval) == 0) {
				heal(1.0F);
			}
		}
	}

	@Shadow
	protected abstract void setRolling(boolean rolling);

	@Shadow
	public abstract boolean hasStung();

	@Shadow
	private int ticksWithoutNectarSinceExitingHive;

	@ModifyExpressionValue(
			method = "wantsToEnterHive", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/bee/Bee;hasNectar()Z"))
	private boolean wantsToEnterHive(boolean original) {
		if (BeeAttributes.of(this).hasTrait(Trait.RAIN_CAPABLE)) {
			return false;
		}
		return original;
	}

	@Inject(method = "isTiredOfLookingForNectar", at = @At("HEAD"), cancellable = true)
	private void isTiredOfLookingForNectar(CallbackInfoReturnable<Boolean> cir) {
		if (ticksWithoutNectarSinceExitingHive > 1800 && BeeAttributes.of(this).hasTrait(Trait.LAZY)) {
			cir.setReturnValue(true);
		}
	}

	@WrapOperation(method = "doHurtTarget", at = @At(value = "NEW", args = "class=net/minecraft/world/effect/MobEffectInstance"))
	private MobEffectInstance doHurtTarget(Holder<MobEffect> effect, int duration, int amplifier, Operation<MobEffectInstance> original) {
		if (BeeAttributes.of(this).hasTrait(Trait.GHOST)) {
			effect = CoreModule.FRAGILITY.holderOrThrow();
			duration *= 2;
			amplifier = 2;
		}
		return original.call(effect, duration, amplifier);
	}

	@Inject(method = "wantsToEnterHive", at = @At("HEAD"), cancellable = true)
	private void wantsToEnterHive(CallbackInfoReturnable<Boolean> cir) {
		Bee bee = (Bee) (Object) this;
		if (!Hooks.bee) {
			return;
		}
		if (bee.getControllingPassenger() != null) {
			cir.setReturnValue(false);
		} else if (hornReturnTicks > 0) {
			cir.setReturnValue(true);
		}
	}
}
