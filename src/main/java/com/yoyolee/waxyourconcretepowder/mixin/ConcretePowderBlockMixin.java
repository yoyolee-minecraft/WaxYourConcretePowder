package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConcretePowderBlock.class)
abstract class ConcretePowderBlockMixin {
	/**
	 * 旁邊的方塊變動時，原版會檢查是否碰到水並變成混凝土。已上蠟就當作沒碰到水。
	 */
	@WrapOperation(
			method = "updateShape",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/ConcretePowderBlock;touchesLiquid(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"))
	private boolean waxyourconcretepowder$keepWaxedPowder(BlockGetter level, BlockPos pos, Operation<Boolean> original) {
		boolean touchesLiquid = original.call(level, pos);
		if (touchesLiquid && level instanceof ServerLevel serverLevel && WaxedPowder.isMarked(serverLevel, pos)) {
			// 客戶端沒有標記，可能自行預測成混凝土；把這格重新送給客戶端，畫面才會一致。
			serverLevel.getChunkSource().blockChanged(pos);
			return false;
		}

		return touchesLiquid;
	}

	/**
	 * 已上蠟的粉末落地：把標記放到落地的位置，並跳過原版「落在水裡變混凝土」的處理。
	 */
	@Inject(method = "onLand", at = @At("HEAD"), cancellable = true)
	private void waxyourconcretepowder$landWaxed(Level level, BlockPos pos, BlockState state, BlockState replacedBlock, FallingBlockEntity entity, CallbackInfo ci) {
		if (entity.hasAttached(WaxedPowder.FALLING)) {
			if (WaxedPowder.isPowder(level.getBlockState(pos))) {
				WaxedPowder.mark(level, pos);
			}

			ci.cancel();
		}
	}
}
