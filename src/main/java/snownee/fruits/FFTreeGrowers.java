package snownee.fruits;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public class FFTreeGrowers {
	public static final TreeGrower TANGERINE = core("tangerine");
	public static final TreeGrower LIME = core("lime");
	public static final TreeGrower CITRON = core("citron");
	public static final TreeGrower POMELO = core("pomelo");
	public static final TreeGrower ORANGE = core("orange");
	public static final TreeGrower LEMON = core("lemon");
	public static final TreeGrower GRAPEFRUIT = core("grapefruit");
	public static final TreeGrower APPLE = core("apple");
	public static final TreeGrower CHERRY = cherry("cherry");
	public static final TreeGrower REDLOVE = cherry("redlove");
	public static final TreeGrower POMEGRANATE = core("pomegranate");

	public static TreeGrower core(String id) {
		var feature = createKey(id);
		var fancyFeature = createKey(id + "_fancy");
		var beesFeature = createKey(id + "_bees");
		WeightedList<ResourceKey<Feature>> trees = WeightedList.<ResourceKey<Feature>>builder()
				.add(feature, 4)
				.add(fancyFeature, 1)
				.build();
		return new TreeGrower(
				FruitfulFun.id(id).toString(),
				trees,
				WeightedList.of(),
				WeightedList.of(beesFeature),
				feature);
	}

	public static TreeGrower cherry(String id) {
		var feature = createKey(id);
		var beesFeature = createKey(id + "_bees");
		return new TreeGrower(
				FruitfulFun.id(id).toString(),
				WeightedList.of(feature),
				WeightedList.of(),
				WeightedList.of(beesFeature),
				feature);
	}

	public static ResourceKey<Feature> createKey(String name) {
		return createKey(FruitfulFun.id(name));
	}

	public static ResourceKey<Feature> createKey(Identifier id) {
		return ResourceKey.create(Registries.FEATURE, id);
	}
}
