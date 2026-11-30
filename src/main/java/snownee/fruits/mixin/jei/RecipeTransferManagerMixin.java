package snownee.fruits.mixin.jei;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import mezz.jei.library.recipes.RecipeTransferManager;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import snownee.fruits.gadget.GadgetModule;

@Mixin(RecipeTransferManager.class)
public class RecipeTransferManagerMixin {
	@WrapMethod(method = "getMenuType", require = 0)
	private static MenuType<?> fruits$useVanillaBrewingStandMenuType(
			AbstractContainerMenu menu,
			Operation<MenuType<?>> original) {
		if ((Object) menu.getType() == GadgetModule.BREWER_MENU.getOrCreate()) {
			return MenuType.BREWING_STAND;
		}
		return original.call(menu);
	}
}
