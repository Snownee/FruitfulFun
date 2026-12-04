package snownee.fruits.mixin.haunt;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.Hooks;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.duck.FFLivingEntity;
import snownee.fruits.duck.FFPlayer;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(
			method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/world/entity/Entity;",
			at = @At("RETURN"))
	private void onTeleport(TeleportTransition transition, CallbackInfoReturnable<Entity> cir) {
		BeeModule.onTeleported((Entity) (Object) this, cir.getReturnValue());
	}

	@WrapOperation(
			method = "teleportSpectators",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerPlayer;teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;"))
	private @Nullable ServerPlayer skipCrossDimensionalHaunting(
			ServerPlayer player,
			TeleportTransition transition,
			Operation<ServerPlayer> original) {
		// The haunting does not cross dimensions in this mode, so the owner has to stay behind.
		if (Hooks.bee && !FFCommonConfig.hauntingCrossDimensional &&
				FFPlayer.of(player).fruits$hauntingTarget() == (Entity) (Object) this) {
			return null;
		}
		return original.call(player, transition);
	}

	@WrapOperation(
			method = "move", at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/entity/Entity;noPhysics:Z",
			opcode = Opcodes.GETFIELD))
	private boolean move(Entity instance, Operation<Boolean> original) {
		if (Hooks.bee && instance instanceof FFPlayer player && player.fruits$isHaunting()) {
			return true;
		}
		return original.call(instance);
	}

	@Inject(method = "isInvisible", at = @At("HEAD"), cancellable = true)
	private void isInvisible(CallbackInfoReturnable<Boolean> cir) {
		if (Hooks.bee && this instanceof FFPlayer player && player.fruits$isHaunting()) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
	private void getTeamColor(CallbackInfoReturnable<Integer> cir) {
		if (Hooks.bee && this instanceof FFLivingEntity entity && entity.fruits$isPinkGlowing()) {
			cir.setReturnValue(0xEC95A9);
		}
	}
}
