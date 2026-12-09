package snownee.fruits.gadget.datagen;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import snownee.fruits.gadget.BuzzyPowerStorage;
import snownee.fruits.gadget.GadgetModule;
import snownee.fruits.gadget.scent.ScentedCandleBlockEntity;

public class SetBuzzyPowerFunction extends LootItemConditionalFunction {
	public static final MapCodec<? extends SetBuzzyPowerFunction> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i).apply(
			i,
			SetBuzzyPowerFunction::new));

	public SetBuzzyPowerFunction(Optional<Holder<LootItemCondition>> predicates) {
		super(predicates);
	}

	@Override
	public MapCodec<? extends SetBuzzyPowerFunction> codec() {
		return CODEC;
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		if (!(context.getOptional(LootContextParams.BLOCK_ENTITY) instanceof ScentedCandleBlockEntity be)) {
			return stack;
		}
		BuzzyPowerStorage power = be.power();
		if (power.isEmpty()) {
			return stack;
		}
		int count = stack.getCount();
		if (count > 1) {
			float maxLife = power.maxLife() / count;
			float life = power.life() / count;
			float red = power.red() / count;
			float green = power.green() / count;
			float blue = power.blue() / count;
			power = new BuzzyPowerStorage(maxLife, (int) life, red, green, blue);
		}
		stack.set(GadgetModule.BUZZY_POWER_STORAGE.get(), power);
		return stack;
	}

	@Override
	protected void validateCustom(ValidationContext context) {
	}

	public static LootItemConditionalFunction.Builder<?> create() {
		return LimitCount.simpleBuilder(SetBuzzyPowerFunction::new);
	}
}
