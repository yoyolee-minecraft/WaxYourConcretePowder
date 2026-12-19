package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.yoyolee.waxyourconcretepowder.WaxedItem;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
	/** 放下帶著蠟的粉末物品後，在放下的位置加上標記。這時物品還沒被扣掉。 */
	@WrapOperation(
			method = "place",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/Block;setPlacedBy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"))
	private void waxyourconcretepowder$markPlacedWaxedPowder(
			Block block, Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack, Operation<Void> original) {
		original.call(block, level, pos, state, placer, stack);
		if (!level.isClientSide() && WaxedPowder.isPowder(state) && WaxedItem.isWaxed(stack)) {
			WaxedPowder.mark(level, pos);
		}
	}
}
