package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.yoyolee.waxyourconcretepowder.WaxRules;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {
	@Shadow
	@Final
	private Level level;

	/**
	 * 所有改變方塊的途徑（挖掘、爆炸、指令、活塞、掉落）最後都會經過這裡。
	 * 方塊不再是同一種粉末時清除標記，之後放在同一格的新粉末就不會繼承舊的蠟。
	 */
	@WrapOperation(
			method = "setBlockState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState waxyourconcretepowder$clearStaleWax(LevelChunkSection section, int x, int y, int z, BlockState state, Operation<BlockState> original, @Local(argsOnly = true) BlockPos pos) {
		BlockState oldState = original.call(section, x, y, z, state);
		if (oldState != state && !this.level.isClientSide()) {
			boolean blockChanged = !oldState.is(state.getBlock());
			boolean oldIsPowder = WaxedPowder.isPowder(oldState);
			if (WaxRules.shouldClearMark(blockChanged, oldIsPowder, oldState.is(Blocks.MOVING_PISTON), WaxedPowder.isPowder(state))
					&& WaxedPowder.unmarkInChunk((LevelChunk) (Object) this, pos)
					&& oldIsPowder) {
				// 玩家挖掘時，掉落物在方塊移除之後才計算，先記下來讓掉落物帶著蠟。
				WaxedPowder.recordRemoved(this.level, pos);
			}
		}

		return oldState;
	}
}
