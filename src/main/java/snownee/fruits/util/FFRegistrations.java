package snownee.fruits.util;

import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

public final class FFRegistrations {
	private FFRegistrations() {
	}

	public static void registerCompostable(float chance, ItemLike item) {
		int layers = Math.round(chance * 100);
		DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
				item.asItem(),
				builder -> builder.set(DataComponents.COMPOSTABLE, new Compostable(new ResolvableInt.Constant(layers)))));
	}

	public static void registerVillagerFood(ItemLike item, int nutrition) {
		DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
				item.asItem(),
				builder -> builder.set(DataComponents.VILLAGER_FOOD, new VillagerFood(nutrition))));
	}

	public static void registerAxeConversion(Block log, Block stripped) {
		BlockTransformerHelper.registerStripping(log, stripped);
	}
}
