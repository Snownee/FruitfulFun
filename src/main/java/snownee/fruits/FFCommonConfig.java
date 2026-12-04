package snownee.fruits;

import java.util.Map;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelAccessor;
import snownee.kiwi.config.ConfigUI;
import snownee.kiwi.config.KiwiConfig;

@KiwiConfig
public final class FFCommonConfig {

	public enum MarketPricingMode {
		Disabled, SoftResponse, Incremental
	}

	public enum DropMode {
		NoDrop, Independent, OneByOne
	}

	public enum GeneticsDifficulty {
		Easy, Normal
	}

	@KiwiConfig.Range(min = 0, max = 100)
	public static int treeGrowingSpeed = 5;
	public static boolean allogamousTrees = true;
	@KiwiConfig.Path("fruitDropMode.singleplayer")
	public static DropMode fruitDropModeSingleplayer = DropMode.Independent;
	@KiwiConfig.Path("fruitDropMode.multiplayer")
	public static DropMode fruitDropModeMultiplayer = DropMode.OneByOne;
	@KiwiConfig.Path("fruitTreeLifespan.min")
	public static int fruitTreeLifespanMin = 14;
	@KiwiConfig.Path("fruitTreeLifespan.max")
	public static int fruitTreeLifespanMax = 24;
	public static boolean appleSaplingFromHeroOfTheVillage = true;
	@KiwiConfig.GameRestart
	public static boolean villageAppleTreeWorldGen = false;
	@KiwiConfig.Range(min = 0, max = 99)
	public static int wanderingTraderSaplingPrice = 12;
	@KiwiConfig.Path("bee.hiveTrade")
	public static boolean beehiveTrade = true;
	@KiwiConfig.Path("bee.hiveWaxing")
	public static boolean beehiveWaxing = true;
	@KiwiConfig.Path("bee.naturalHealingInterval")
	@KiwiConfig.Range(min = 0)
	public static int beeNaturalHealingInterval = 900;
	@KiwiConfig.Path("bee.wanderTargetFixing") // fix: bees wandering to spots out of sight, e.g. above the ceiling
	public static boolean beeWanderTargetFixing = true;
	@KiwiConfig.Path("beeRiding.heightLimit")
	public static boolean beeRidingHeightLimit = true;
	@KiwiConfig.Path("beeRiding.beeRidingEnvironmentAttrRules")
	public static boolean beeRidingEnvironmentAttrRules = true;
	@KiwiConfig.Path("beeRiding.rainingLimit")
	public static boolean beeRidingRainingLimit = true;
	@KiwiConfig.Path("beeRiding.horizontalSpeedMultiplier")
	public static float beeRidingHorizontalSpeedMultiplier = 1.0f;
	@KiwiConfig.Path("beeRiding.verticalSpeedMultiplier")
	public static float beeRidingVerticalSpeedMultiplier = 1.0f;
	@KiwiConfig.Path("bee.mutagenRecipe")
	public static boolean mutagenRecipe = true;
	public static boolean redloveFruitUse = true;
	@KiwiConfig.Path("bee.inspectorShowOffspringPotential")
	public static boolean inspectorShowOffspringPotential = true;
	@KiwiConfig.Path("bee.randomNames")
	public static boolean randomBeeNames = true;
	@KiwiConfig.Range(min = 0, max = Short.MAX_VALUE)
	public static int brewerMaxSpeedRequirement = 30;
	@KiwiConfig.Path("dragonBreath.fixExploit") // fix MC-114618
	public static boolean fixDragonBreathExploit = true;
	@KiwiConfig.GameRestart
	@KiwiConfig.Path("dragonBreath.dispenserCollecting")
	public static boolean dispenserCollectDragonBreath = true;
	@ConfigUI.Hide
	public static boolean leavesUsInPeaceIncompatibilityNotified;
	@ConfigUI.Hide
	public static boolean brainierBeesIncompatibilityNotified;

	@KiwiConfig.GameRestart
	@KiwiConfig.Path("bee.geneticsDifficulty")
	public static GeneticsDifficulty geneticsDifficulty = GeneticsDifficulty.Normal;
	@KiwiConfig.GameRestart
	@KiwiConfig.Range(min = 0, max = 1)
	@KiwiConfig.Path("mutationRate.RC")
	public static float mutationRateRC = 0.1f;
	@KiwiConfig.GameRestart
	@KiwiConfig.Range(min = 0, max = 1)
	@KiwiConfig.Path("mutationRate.FC")
	public static float mutationRateFC = 0.14f;
	@KiwiConfig.GameRestart
	@KiwiConfig.Range(min = 0, max = 1)
	@KiwiConfig.Path("mutationRate.FT1")
	public static float mutationRateFT1 = 0.07f;
	@KiwiConfig.GameRestart
	@KiwiConfig.Range(min = 0, max = 1)
	@KiwiConfig.Path("mutationRate.FT2")
	public static float mutationRateFT2 = 0.06f;
	@KiwiConfig.Path("bee.mutagenMutationRate")
	@KiwiConfig.Range(min = 0, max = 1)
	public static float mutagenMutationRate = 0.8f;

	@KiwiConfig.Path("haunting.enabled")
	public static boolean hauntingEnabled = true;
	@KiwiConfig.Path("haunting.cooldownSeconds")
	public static int hauntingCooldownSeconds = 10;
	@KiwiConfig.Path("haunting.crossDimensional")
	public static boolean hauntingCrossDimensional = true;
	@KiwiConfig.Path("haunting.interaction")
	public static boolean hauntingInteraction = true;
	@KiwiConfig.Path("haunting.initiativeSkill")
	public static boolean hauntingInitiativeSkill = true;
	@KiwiConfig.Path("haunting.initiativeSkillCooldownTicks")
	public static int hauntingInitiativeSkillCooldownTicks = 90;
	@KiwiConfig.Path("haunting.ghostBeeTimeLimitTicks")
	public static int hauntingGhostBeeTimeLimitTicks = 120;
	@KiwiConfig.Path("haunting.interactionParticles")
	public static boolean hauntingInteractionParticles = true;

	// vanilla apple drop: 0.005
	// rotten apple drop:  0.0008
	// poisonous potato drop: 0.02
	@KiwiConfig.Path("integration.hauntedHarvestRottenAppleChance")
	public static float rottenAppleChance = 0.03f;

	@KiwiConfig.Path("minigame.soloPerDay")
	@KiwiConfig.Range(min = 0)
	public static int minigameSoloPerDay = 1;

	@KiwiConfig.Path("market.currencyValues")
	@ConfigUI.Typed(key = String.class, value = Integer.class)
	public static Map<String, Integer> currencyValues = Map.of(
			"minecraft:emerald", 100,
			"minecraft:emerald_block", 900);
	@KiwiConfig.Path("market.currencyName")
	public static String currencyName = "G";
	@KiwiConfig.Path("market.marketStats")
	public static boolean marketStats = true;
	@KiwiConfig.Path("market.marketStatsDays")
	@KiwiConfig.Range(min = 1, max = 365)
	public static int marketStatsDays = 30;
	@KiwiConfig.Path("market.dynamicPricing.mode")
	public static MarketPricingMode marketPricingMode = MarketPricingMode.SoftResponse;
	@KiwiConfig.Path("market.dynamicPricing.defaultVolatility")
	@KiwiConfig.Range(min = 0, max = 0.8)
	public static float defaultVolatility = 0.1f;
	@KiwiConfig.Path("market.dynamicPricing.demandHalfLifeDays")
	@KiwiConfig.Range(min = 0.1, max = 30)
	public static float demandHalfLifeDays = 3;
	@KiwiConfig.Path("market.dynamicPricing.softResponseStrength")
	@KiwiConfig.Range(min = 0, max = 5)
	public static float softResponseStrength = 0.4f;
	@KiwiConfig.Path("market.dynamicPricing.softDemandScale")
	@KiwiConfig.Range(min = 1, max = 100000)
	public static float softDemandScale = 64;
	@KiwiConfig.Path("market.dynamicPricing.incrementalShortHalfLifeDays")
	@KiwiConfig.Range(min = 0.1, max = 30)
	public static float incrementalShortHalfLifeDays = 1.5f;
	@KiwiConfig.Path("market.dynamicPricing.incrementalLongHalfLifeDays")
	@KiwiConfig.Range(min = 1, max = 365)
	public static float incrementalLongHalfLifeDays = 12;
	@KiwiConfig.Path("market.dynamicPricing.incrementalScaleK")
	@KiwiConfig.Range(min = 1, max = 100000)
	public static float incrementalScaleK = 64;
	@KiwiConfig.Path("market.dynamicPricing.maxDemandFactor")
	@KiwiConfig.Range(min = 1, max = 100)
	public static float maxDemandFactor = 10;
	@KiwiConfig.Path("market.dynamicPricing.minMultiplier")
	@KiwiConfig.Range(min = 0.01, max = 1)
	public static float minMarketMultiplier = 0.8f;
	@KiwiConfig.Path("market.dynamicPricing.maxMultiplier")
	@KiwiConfig.Range(min = 1, max = 100)
	public static float maxMarketMultiplier = 11;

	public static DropMode getDropMode(LevelAccessor level) {
		MinecraftServer server = level.getServer();
		return (server != null && server.isDedicatedServer()) ? fruitDropModeMultiplayer : fruitDropModeSingleplayer;
	}

	public static boolean isMutagenRecipeEnabled() {
		return Hooks.bee && mutagenRecipe;
	}

	public static boolean isBeehiveWaxingEnabled() {
		return Hooks.bee && beehiveWaxing;
	}
}
