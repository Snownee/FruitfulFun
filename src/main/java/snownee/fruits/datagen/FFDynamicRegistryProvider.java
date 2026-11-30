package snownee.fruits.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.common.collect.Lists;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.RandomSelectorFeature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import snownee.fruits.CoreFruitType;
import snownee.fruits.FFRegistries;
import snownee.fruits.FFTreeGrowers;
import snownee.fruits.FruitType;
import snownee.fruits.FruitfulFun;
import snownee.fruits.Hooks;

public class FFDynamicRegistryProvider extends FabricDynamicRegistryProvider {
	public FFDynamicRegistryProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void configure(HolderLookup.Provider registries, FabricDynamicRegistryProvider.Entries entries) {
		entries.addAll(registries.lookupOrThrow(Registries.FEATURE));
		entries.addAll(registries.lookupOrThrow(Registries.PLACED_FEATURE));
		entries.addAll(registries.lookupOrThrow(Registries.BLOCK_STATE_PROVIDER));
		entries.addAll(registries.lookupOrThrow(FFRegistries.BEE_VARIANT_KEY));
		entries.addAll(registries.lookupOrThrow(FFRegistries.MARKET_PRICE_KEY));
		addBannerPatterns(entries);
	}

	public static void addBannerPatterns(FabricDynamicRegistryProvider.Entries entries) {
		for (String path : List.of("heart", "snowflake")) {
			Identifier id = FruitfulFun.id(path);
			entries.add(
					ResourceKey.create(Registries.BANNER_PATTERN, id),
					new BannerPattern(id, "block.minecraft.banner." + id.toShortLanguageKey()));
		}
	}

	public static void configureConfiguredFeatures(BootstrapContext<Feature> context) {
		Holder<BlockStateProvider> belowTrunk = context.lookup(Registries.BLOCK_STATE_PROVIDER)
				.getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
		for (Holder.Reference<FruitType> holder : FFRegistries.FRUIT_TYPE.listElements().toList()) {
			FruitType type = holder.value();
			Identifier id = holder.key().identifier();
			type.makeFeatures(
					id,
					false,
					belowTrunk,
					(location, feature) -> context.register(FFTreeGrowers.createKey(location), feature));
			List<WeightedPlacedFeature> features = Lists.newArrayList();
			type.makeFeatures(
					id, true, belowTrunk, (location, feature) -> {
						ResourceKey<Feature> key = FFTreeGrowers.createKey(location.withSuffix("_wg"));
						Holder<Feature> featureHolder = context.register(key, feature);
						features.add(new WeightedPlacedFeature(PlacementUtils.inlinePlaced(featureHolder), 0.333f));
					});
			if (type.tier == 0) {
				ResourceKey<Feature> key = FFTreeGrowers.createKey(id.withSuffix("_random"));
				context.register(key, new RandomSelectorFeature(features, features.removeFirst().feature()));
			}
		}
	}

	public static void configurePlacedFeatures(BootstrapContext<PlacedFeature> context) {
		for (Holder.Reference<FruitType> holder : FFRegistries.FRUIT_TYPE.listElements().toList()) {
			if (!(holder.value() instanceof CoreFruitType type)) {
				continue;
			}
			if (type.tier != 0) {
				continue;
			}
			Identifier id = holder.key().identifier();
			PlacedFeature placedFeature = makePlacedFeature(
					context.lookup(Registries.FEATURE).getOrThrow(FFTreeGrowers.createKey(id.withSuffix("_random"))),
					type.sapling.get());
			context.register(ResourceKey.create(Registries.PLACED_FEATURE, id), placedFeature);
		}
	}

	public static PlacedFeature makePlacedFeature(Holder<Feature> feature, Block sapling) {
		return new PlacedFeature(feature, VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(64), sapling));
	}

	@Override
	public String getName() {
		return "FFDynamicRegistryProvider";
	}
}
