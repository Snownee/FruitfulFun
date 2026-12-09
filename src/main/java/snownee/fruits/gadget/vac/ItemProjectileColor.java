package snownee.fruits.gadget.vac;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.Maps;

import net.minecraft.core.BlockPos;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

public interface ItemProjectileColor {
	int getColor(ItemStack itemStack, LevelReader level, Vec3 pos);

	record Constant(int color) implements ItemProjectileColor {
		@Override
		public int getColor(ItemStack itemStack, LevelReader level, Vec3 pos) {
			return color;
		}
	}

	record FallingBlock(net.minecraft.world.level.block.FallingBlock block) implements ItemProjectileColor {
		@Override
		public int getColor(ItemStack itemStack, LevelReader level, Vec3 pos) {
			return block.getDustColor(block.defaultBlockState(), level, BlockPos.ZERO);
		}
	}

	Map<DyeColor, Constant> DYE_COLORS = Maps.newEnumMap(DyeColor.class);

	@Nullable
	static ItemProjectileColor ofDyeColor(@Nullable DyeColor color) {
		if (color == null) {
			return null;
		}
		return DYE_COLORS.computeIfAbsent(color, c -> new Constant(CommonColors.TEXTURE_TINT_COLORS.pick(c)));
	}
}
