package com.yoyolee.waxyourconcretepowder.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.yoyolee.waxyourconcretepowder.WaxedItem;
import com.yoyolee.waxyourconcretepowder.WaxedPowder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
abstract class BlockBehaviourMixin {
	/**
	 * 所有方塊掉落物（玩家挖掘、爆炸、/loot mine 等）都從這裡算出來。
	 * 已上蠟的粉末掉出的粉末物品帶著蠟。
	 */
	@ModifyReturnValue(method = "getDrops", at = @At("RETURN"))
	private List<ItemStack> waxyourconcretepowder$waxedDrops(
			List<ItemStack> drops,
			@Local(argsOnly = true) BlockState state,
			@Local(argsOnly = true) LootParams.Builder params) {
		if (!WaxedPowder.isPowder(state)) {
			return drops;
		}

		Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
		if (origin == null) {
			return drops;
		}

		ServerLevel level = params.getLevel();
		BlockPos pos = BlockPos.containing(origin);
		// 爆炸：計算掉落物時方塊還在，直接看標記。玩家挖掘：方塊已移除，看這個 tick 清掉的紀錄。
		if (WaxedPowder.isMarked(level, pos) || WaxedPowder.wasRemovedThisTick(level, pos)) {
			for (ItemStack stack : drops) {
				WaxedItem.apply(stack);
			}
		}

		return drops;
	}
}
