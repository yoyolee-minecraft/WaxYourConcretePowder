package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.yoyolee.waxyourconcretepowder.WaxedItem;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FallingBlockEntity.class)
abstract class FallingBlockEntityMixin {
	/**
	 * 方塊開始掉落時會先被換成空氣（標記也會因此清除），所以在那之前記下是否上蠟，
	 * 再把結果存到掉落方塊實體上。
	 */
	@WrapMethod(method = "fall")
	private static FallingBlockEntity waxyourconcretepowder$carryWax(Level level, BlockPos pos, BlockState state, Operation<FallingBlockEntity> original) {
		boolean waxed = WaxedPowder.isPowder(state) && WaxedPowder.isMarked(level, pos);
		FallingBlockEntity entity = original.call(level, pos, state);
		if (waxed) {
			entity.setAttached(WaxedPowder.FALLING, true);
		}

		return entity;
	}

	/**
	 * 掉落的粉末無法落地（例如落在火把上）時會變成掉落物，讓掉落物帶著蠟。
	 */
	@WrapOperation(
			method = "tick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
	private @Nullable ItemEntity waxyourconcretepowder$dropWaxedItem(FallingBlockEntity self, ServerLevel level, ItemLike item, Operation<ItemEntity> original) {
		if (!self.hasAttached(WaxedPowder.FALLING)) {
			return original.call(self, level, item);
		}

		ItemStack stack = new ItemStack(item);
		WaxedItem.apply(stack);
		return self.spawnAtLocation(level, stack);
	}

	/**
	 * 原版的掉落粉末碰到水會立刻停下並落地。已上蠟的粉末視為一般掉落方塊，像沙子一樣沉到水底。
	 */
	@ModifyExpressionValue(
			method = "tick",
			at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/level/block/ConcretePowderBlock"))
	private boolean waxyourconcretepowder$waxedIsNotConcrete(boolean isConcrete) {
		return isConcrete && !((FallingBlockEntity) (Object) this).hasAttached(WaxedPowder.FALLING);
	}
}
