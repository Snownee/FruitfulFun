package snownee.fruits.mixin.client;

import java.util.Objects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import snownee.fruits.bee.BeeModule;

@Mixin(Camera.class)
public class CameraMixin {
	@WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
	private float getViewXRot(Entity entity, float a, Operation<Float> original) {
		float value = original.call(entity, a);
		LocalPlayer localPlayer = Minecraft.getInstance().player;
		if (BeeModule.isHauntingNormalEntity(localPlayer, entity)) {
			value = Math.clamp(value + Objects.requireNonNull(localPlayer).getViewXRot(a), -90F, 90F);
		}
		return value;
	}

	@WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
	private float getViewYRot(Entity entity, float a, Operation<Float> original) {
		float value = original.call(entity, a);
		LocalPlayer localPlayer = Minecraft.getInstance().player;
		if (BeeModule.isHauntingNormalEntity(localPlayer, entity)) {
			value += Objects.requireNonNull(localPlayer).getViewYRot(a);
		}
		return value;
	}
}
