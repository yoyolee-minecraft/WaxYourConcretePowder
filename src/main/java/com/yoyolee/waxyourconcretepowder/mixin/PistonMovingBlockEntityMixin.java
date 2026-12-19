package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.yoyolee.waxyourconcretepowder.PistonWax;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonMovingBlockEntity.class)
abstract class PistonMovingBlockEntityMixin {
	private static final String UPDATE_FROM_NEIGHBOUR_SHAPES =
			"Lnet/minecraft/world/level/block/Block;updateFromNeighbourShapes(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;";

	/** 一般情況：推動動畫跑完，方塊在 tick 裡定位。 */
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = UPDATE_FROM_NEIGHBOUR_SHAPES))
	private static BlockState waxyourconcretepowder$finishTick(
			BlockState movedState, LevelAccessor level, BlockPos pos, Operation<BlockState> original,
			@Local(argsOnly = true) PistonMovingBlockEntity entity) {
		return PistonWax.finishMove(entity, movedState, level, pos, original);
	}

	/** 推動被提前結束（例如活塞再次被觸發）時，方塊在 finalTick 裡定位。 */
	@WrapOperation(method = "finalTick", at = @At(value = "INVOKE", target = UPDATE_FROM_NEIGHBOUR_SHAPES))
	private BlockState waxyourconcretepowder$finishEarly(BlockState movedState, LevelAccessor level, BlockPos pos, Operation<BlockState> original) {
		return PistonWax.finishMove((PistonMovingBlockEntity) (Object) this, movedState, level, pos, original);
	}
}
