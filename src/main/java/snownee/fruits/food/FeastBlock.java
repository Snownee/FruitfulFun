package snownee.fruits.food;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Prediction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import snownee.kiwi.loader.Platform;

public class FeastBlock extends FoodBlock {

	public static final VoxelShape LEFTOVER_SHAPE = Block.box(2, 0, 2, 14, 1, 14);
	public final Supplier<Item> servingItem;
	@Nullable
	private final VoxelShape leftoverShape;
	private final int maxServings;

	public FeastBlock(
			VoxelShape northShape,
			@Nullable VoxelShape leftoverShape,
			Supplier<Item> servingItem,
			BlockBehaviour.Properties properties) {
		super(leftoverShape == null ? northShape : Shapes.or(northShape, leftoverShape), properties);
		this.leftoverShape = leftoverShape;
		this.servingItem = servingItem;
		int size = getServingsProperty().getPossibleValues().size();
		this.maxServings = hasLeftover() ? size - 1 : size;
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(getServingsProperty(), getMaxServings()));
	}

	public boolean hasLeftover() {
		return leftoverShape != null;
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack itemStack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult) {
		int serves = getServings(state);
		ItemStack servingItem = new ItemStack(this.servingItem.get());
		ItemStackTemplate remainder = Platform.getCraftingRemainingItem(servingItem);
		ItemStack held = player.getItemInHand(hand);
		if (serves == 0) {
			consumeServing(level, pos, state, player);
		} else if (remainder == null) {
			// has no container. eat serving item directly
			FoodProperties food = servingItem.get(DataComponents.FOOD);
			Consumable consumable = servingItem.get(DataComponents.CONSUMABLE);
			if (food == null || consumable == null || !player.canEat(food.canAlwaysEat())) {
				return InteractionResult.PASS;
			}
			consumeServing(level, pos, state, player);
			consumable.onConsume(level, player, servingItem);
		} else if (ItemStack.isSameItem(held, remainder.create())) {
			// has container. give serving item
			if (!level.isClientSide()) {
				consumeServing(level, pos, state, player);
				if (!player.getAbilities().instabuild) {
					held.shrink(1);
				}
				if (!player.addItem(servingItem)) {
					player.drop(servingItem, false, Prediction.PREDICTED);
				}
			}
		} else if (serves == getMaxServings() && held.isEmpty()) {
			if (!level.isClientSide()) {
				level.removeBlock(pos, false);
				ItemStack blockItem = new ItemStack(this);
				if (!player.addItem(blockItem)) {
					player.drop(blockItem, false, Prediction.PREDICTED);
				}
			}
		} else {
			if (level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("tip.fruitfulfun.useContainer", remainder.create().getStyledHoverName()));
			}
			return InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	public void consumeServing(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
		if (!level.isClientSide()) {
			int serves = getServings(state);
			if (serves > 1 || hasLeftover()) {
				level.setBlockAndUpdate(pos, state.setValue(getServingsProperty(), serves - 1));
			} else {
				level.destroyBlock(pos, true, player);
			}
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, getServingsProperty());
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return getServings(state);
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	public IntegerProperty getServingsProperty() {
		return BlockStateProperties.AGE_4;
	}

	public int getMaxServings() {
		return maxServings;
	}

	public int getServings(BlockState state) {
		return state.getValue(getServingsProperty());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (getServings(state) == 0) {
			return LEFTOVER_SHAPE;
		}
		return super.getShape(state, level, pos, context);
	}

	@Override
	public BlockItem createItem(Item.Properties builder) {
		ItemStackTemplate remainder = servingItem.get().getCraftingRemainder();
		if (remainder != null) {
			builder.craftRemainder(remainder.item().value());
		}
		return super.createItem(builder);
	}

}
