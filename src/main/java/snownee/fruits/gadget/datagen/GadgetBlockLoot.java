package snownee.fruits.gadget.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import snownee.fruits.FruitfulFun;
import snownee.fruits.datagen.CoreBlockLoot;
import snownee.fruits.gadget.scent.ScentedCandleBlock;

public class GadgetBlockLoot extends CoreBlockLoot {
	public GadgetBlockLoot(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(FruitfulFun.id("gadget"), dataOutput, registryLookup);
	}

	@Override
	protected void addTables() {
		super.addTables();
		handle(ScentedCandleBlock.class, this::createCandleDrops);
		handle(BrewingStandBlock.class, this::createNameableBlockEntityTable);
	}

	@Override
	public LootTable.Builder createCandleDrops(Block candleBlock) {
		return LootTable.lootTable().withPool(LootPool.lootPool()
				.setRolls(Holder.direct(new ConstantValue(1)))
				.add(applyExplosionDecay(
						candleBlock,
						LootItem.lootTableItem(candleBlock)
								.apply(
										List.of(2, 3, 4),
										i -> SetItemCountFunction.setCount(Holder.direct(new ConstantValue(i)))
												.when(MatchBlock.blockMatches(blocks, candleBlock, StatePropertiesPredicate.Builder.properties()
														.hasProperty(CandleBlock.CANDLES, i))))
								.apply(SetBuzzyPowerFunction.create()))));
	}
}
