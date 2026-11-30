package snownee.fruits.bee.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.bee.BeeModule;

/**
 * Brews a random mutagen out of a water bottle and a pitcher plant.
 * <p>
 * It is a regular {@link BrewingRecipe} subclass so brewing stands, JEI and REI can handle it without any special casing,
 * while the output, including the chance of a failed brew, is rolled in {@link #assemble(BrewingInput)}.
 */
public class MutagenBrewingRecipe extends BrewingRecipe {
	public static final MapCodec<MutagenBrewingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			PotionIngredient.MAP_CODEC.fieldOf("input").forGetter(BrewingRecipe::getInput),
			PotionIngredient.MAP_CODEC.fieldOf("reagent").forGetter(BrewingRecipe::getReagent),
			Codec.floatRange(0, 1).fieldOf("imperfect_chance").forGetter(MutagenBrewingRecipe::imperfectChance)
	).apply(instance, MutagenBrewingRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, MutagenBrewingRecipe> STREAM_CODEC = StreamCodec.composite(
			PotionIngredient.STREAM_CODEC,
			BrewingRecipe::getInput,
			PotionIngredient.STREAM_CODEC,
			BrewingRecipe::getReagent,
			ByteBufCodecs.FLOAT,
			MutagenBrewingRecipe::imperfectChance,
			MutagenBrewingRecipe::new);

	private final float imperfectChance;

	public MutagenBrewingRecipe(PotionIngredient input, PotionIngredient reagent, float imperfectChance) {
		super(input, reagent, new ItemStackTemplate(BeeModule.MUTAGEN.get()));
		this.imperfectChance = imperfectChance;
	}

	public float imperfectChance() {
		return imperfectChance;
	}

	@Override
	public boolean matches(BrewingInput input, Level level) {
		return FFCommonConfig.isMutagenRecipeEnabled() && super.matches(input, level);
	}

	@Override
	public ItemStack assemble(BrewingInput input) {
		return BeeModule.MUTAGEN.get().randomMutagen(imperfectChance, null);
	}

	@Override
	public RecipeSerializer<BrewingRecipe> getSerializer() {
		return BeeModule.MUTAGEN_BREWING_SERIALIZER.get();
	}

	/**
	 * {@link BrewingRecipe#getSerializer()} is typed as {@code RecipeSerializer<BrewingRecipe>}, so the serializer of a
	 * subclass has to be widened.
	 */
	@SuppressWarnings("unchecked")
	public static RecipeSerializer<BrewingRecipe> serializer() {
		return (RecipeSerializer<BrewingRecipe>) (RecipeSerializer<?>) new RecipeSerializer<>(CODEC, STREAM_CODEC);
	}
}
