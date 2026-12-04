package snownee.fruits.mixin.bee;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import snownee.fruits.FFCommonConfig;
import snownee.fruits.bee.BeeModule;
import snownee.fruits.duck.FFBeehiveBlockEntity;

@Mixin(Item.class)
public class ItemMixin {
	@WrapOperation(
			method = "useOn", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/component/BlockTransformer;transformBlock(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult useOn(
			BlockTransformer transformer,
			UseOnContext context,
			Operation<InteractionResult> original) {
		Holder<BlockTransformer> holder = context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER);
		if (!FFCommonConfig.isBeehiveWaxingEnabled() || holder == null || !holder.is(BlockTransformers.AXE)) {
			return original.call(transformer, context);
		}
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState oldState = level.getBlockState(pos);
		if (!oldState.is(BlockTags.BEEHIVES) || !(level.getBlockEntity(pos) instanceof FFBeehiveBlockEntity be) ||
				!be.fruits$isWaxed()) {
			return original.call(transformer, context);
		}
		// A dummy transform that provides the axe waxing-off effects while keeping the block state unchanged,
		// so that vanilla handles the sound, particles and item durability
		BlockTransformer dummy = new BlockTransformer(List.of(BeeModule.waxOffTransformData(oldState)));
		InteractionResult result = dummy.transformBlock(context);
		if (result == InteractionResult.SUCCESS && !level.isClientSide()) {
			be.fruits$setWaxed(false);
		}
		return result;
	}
}
