package snownee.fruits.mixin.bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import snownee.fruits.block.FruitLeavesBlock;

@Mixin(WalkNodeEvaluator.class)
public class WalkNodeEvaluatorMixin {
	/**
	 * Bees may path through fruit leaves. This used to need a dedicated PathType constant, but since 26.3
	 * PathType syncs by a network id that has to be unique and dense (0..N-1, {@code ByIdMap.continuous}),
	 * so any hardcoded id collides with other mods extending the enum. Rewriting the result per mob keeps
	 * the behavior without touching the enum.
	 */
	@Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
	private void fruits$beesCanPassFruitLeaves(
			PathfindingContext context,
			int x,
			int y,
			int z,
			Mob mob,
			CallbackInfoReturnable<PathType> cir) {
		if (cir.getReturnValue() == PathType.LEAVES && mob instanceof Bee &&
				context.getBlockState(new BlockPos(x, y, z)).getBlock() instanceof FruitLeavesBlock) {
			cir.setReturnValue(PathType.OPEN);
		}
	}
}
