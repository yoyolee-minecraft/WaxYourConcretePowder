package com.yoyolee.waxyourconcretepowder.mixin;

import java.util.HashSet;
import java.util.Set;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
abstract class PistonBaseBlockMixin {
	/**
	 * 在活塞開始改動任何方塊之前，先記下要被推動的方塊裡哪些是已上蠟的粉末。
	 * 之後推動過程會覆寫這些位置，到時候標記已經被清掉了。
	 */
	@Inject(
			method = "moveBlocks",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;getToDestroy()Ljava/util/List;"))
	private void waxyourconcretepowder$collectWaxed(
			Level level, BlockPos pistonPos, Direction direction, boolean extending, CallbackInfoReturnable<Boolean> cir,
			@Local PistonStructureResolver resolver,
			@Share("waxedSources") LocalRef<Set<BlockPos>> waxedSources) {
		Set<BlockPos> waxed = new HashSet<>();
		for (BlockPos pos : resolver.getToPush()) {
			if (WaxedPowder.isWaxedPowder(level, pos)) {
				waxed.add(pos.immutable());
			}
		}

		waxedSources.set(waxed);
	}

	/** 建立移動中的方塊實體時，如果來源是已上蠟的粉末，就在實體上記下來。 */
	@WrapOperation(
			method = "moveBlocks",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/piston/MovingPistonBlock;newMovingBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;ZZ)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
	private BlockEntity waxyourconcretepowder$markMovingBlock(
			BlockPos destination, BlockState movingState, BlockState movedState, Direction direction, boolean extending, boolean isSourcePiston,
			Operation<BlockEntity> original,
			@Share("waxedSources") LocalRef<Set<BlockPos>> waxedSources) {
		BlockEntity movingBlock = original.call(destination, movingState, movedState, direction, extending, isSourcePiston);
		Set<BlockPos> waxed = waxedSources.get();
		if (!isSourcePiston && waxed != null && !waxed.isEmpty() && WaxedPowder.isPowder(movedState)) {
			Direction pushDirection = extending ? direction : direction.getOpposite();
			if (waxed.contains(destination.relative(pushDirection.getOpposite()))) {
				movingBlock.setAttached(WaxedPowder.MOVING, true);
			}
		}

		return movingBlock;
	}
}
