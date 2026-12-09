package snownee.fruits.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.Hooks;
import snownee.fruits.food.FoodDispenseBehavior;
import snownee.fruits.food.FoodModule;
import snownee.fruits.ritual.CollectDragonBreathDispenseBehavior;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {

	@Inject(method = "getDispenseMethods", at = @At("RETURN"), cancellable = true)
	private void ff_dispenseMethods(ServerLevel level, ItemStack stack, CallbackInfoReturnable<List<DispenseBehavior>> cir) {
		DispenseBehavior behavior = null;
		if (Hooks.food && FoodModule.isDispensable(stack.getItem())) {
			behavior = FoodDispenseBehavior.INSTANCE;
		} else if (FFCommonConfig.dispenserCollectDragonBreath && stack.is(Items.GLASS_BOTTLE)) {
			behavior = CollectDragonBreathDispenseBehavior.INSTANCE;
		}
		if (behavior == null) {
			return;
		}
		List<DispenseBehavior> list = new ArrayList<>(cir.getReturnValue());
		list.addFirst(behavior);
		cir.setReturnValue(list);
	}
}
