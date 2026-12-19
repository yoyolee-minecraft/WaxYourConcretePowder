package com.yoyolee.waxyourconcretepowder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 活塞推動已上蠟粉末時，讓蠟跟著方塊移動。 */
public final class PistonWax {
	private PistonWax() {
	}

	/**
	 * 移動結束、方塊要落地前會呼叫 {@code Block.updateFromNeighbourShapes} 決定最終狀態，
	 * 粉末會在這裡判斷要不要變成混凝土。先在目的地放上標記，粉末就不會硬化；
	 * 如果最終結果不是粉末，就把標記收回，避免殘留。
	 */
	public static BlockState finishMove(BlockEntity movingBlock, BlockState movedState, LevelAccessor level, BlockPos pos, Operation<BlockState> original) {
		boolean waxed = movingBlock.hasAttached(WaxedPowder.MOVING) && WaxedPowder.isPowder(movedState);
		if (waxed) {
			WaxedPowder.mark(level, pos);
		}

		BlockState result = original.call(movedState, level, pos);
		if (waxed && !WaxedPowder.isPowder(result)) {
			WaxedPowder.unmark(level, pos);
		}

		return result;
	}
}
