package snownee.fruits.food;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;

public class FoodDispenseBehavior implements DispenseBehavior {
	public static final FoodDispenseBehavior INSTANCE = new FoodDispenseBehavior();
	private static final MapCodec<FoodDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	@Override
	public DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
		ServerLevel level = blockSource.level();
		Direction facing = blockSource.state().getValue(DispenserBlock.FACING);
		BlockPos blockPos = blockSource.pos().relative(facing);
		DirectionalPlaceContext context = new DirectionalPlaceContext(level, blockPos, facing, itemStack, Direction.DOWN);
		BlockItem blockItem = (BlockItem) itemStack.getItem();
		if (blockItem.place(context) == InteractionResult.FAIL) {
			return DispenseResult.failure();
		}
		return DispenseResult.success(itemStack);
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
