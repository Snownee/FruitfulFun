package snownee.fruits.datagen;

import static snownee.fruits.CoreModule.APPLE_LEAVES;
import static snownee.fruits.CoreModule.CITRUS_LOG;
import static snownee.fruits.cherry.CherryModule.CHERRY_LEAVES;
import static snownee.fruits.cherry.CherryModule.REDLOVE_LEAVES;
import static snownee.fruits.pomegranate.PomegranateModule.POMEGRANATE_LEAVES;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import snownee.fruits.FFRegistries;
import snownee.kiwi.AbstractModule;

public class SeasonalBlockTags extends FabricTagsProvider.BlockTagsProvider {
	static final String SERENESEASONS = "sereneseasons";
	static final TagKey<Block> SPRING_CROPS = AbstractModule.blockTag(SERENESEASONS, "spring_crops");
	static final TagKey<Block> SUMMER_CROPS = AbstractModule.blockTag(SERENESEASONS, "summer_crops");
	static final TagKey<Block> AUTUMN_CROPS = AbstractModule.blockTag(SERENESEASONS, "autumn_crops");
	static final TagKey<Block> WINTER_CROPS = AbstractModule.blockTag(SERENESEASONS, "winter_crops");
	static final TagKey<Block> UNBREAKABLE_INFERTILE_CROPS = AbstractModule.blockTag(SERENESEASONS, "unbreakable_infertile_crops");

	public SeasonalBlockTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	// spring: cherry
	// summer: apple, redlove
	// autumn: apple, redlove, citrus, pomegranate
	private ValueTagAppender<Block> valueLookupBuilder(TagKey<Block> tag) {
		return ValueTagAppender.of(getOrCreateRawBuilder(tag), BuiltInRegistries.BLOCK);
	}

	@Override
	protected void addTags(HolderLookup.Provider arg) {
		Block[] saplings = FFRegistries.FRUIT_TYPE.stream().map(t -> t.sapling.get()).toArray(Block[]::new);
		Block[] citrusLeaves = FFRegistries.FRUIT_TYPE.stream()
				.filter($ -> CITRUS_LOG.is($.log.get()))
				.map(t -> t.leaves.get())
				.toArray(Block[]::new);
		valueLookupBuilder(SPRING_CROPS).add(saplings)
				.add(CHERRY_LEAVES.get());
		valueLookupBuilder(SUMMER_CROPS).add(saplings)
				.add(APPLE_LEAVES.get(), REDLOVE_LEAVES.get());
		valueLookupBuilder(AUTUMN_CROPS).add(saplings)
				.add(APPLE_LEAVES.get(), REDLOVE_LEAVES.get(), POMEGRANATE_LEAVES.get())
				.add(citrusLeaves);
		valueLookupBuilder(WINTER_CROPS).add(saplings);

		Block[] leaves = FFRegistries.FRUIT_TYPE.stream().map(t -> t.leaves.get()).toArray(Block[]::new);
		valueLookupBuilder(UNBREAKABLE_INFERTILE_CROPS).add(leaves);
	}

	@Override
	public String getName() {
		return "[Seasonal] " + super.getName();
	}
}
