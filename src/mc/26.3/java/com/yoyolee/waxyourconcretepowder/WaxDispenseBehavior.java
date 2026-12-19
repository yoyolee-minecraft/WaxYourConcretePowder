package com.yoyolee.waxyourconcretepowder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

/**
 * Minecraft 26.3：發射器行為是程式碼註冊的 DispenseItemBehavior。
 * 面對沒上蠟的混凝土粉末時上蠟，其他情況交給原版的蜂巢行為（例如幫銅上蠟）。
 */
public final class WaxDispenseBehavior implements DispenseItemBehavior {
	private final DispenseItemBehavior fallback;

	public WaxDispenseBehavior(DispenseItemBehavior fallback) {
		this.fallback = fallback;
	}

	@Override
	public ItemStack dispense(BlockSource source, ItemStack dispensed) {
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		if (!DispenserWax.tryWax(source.level(), pos)) {
			return this.fallback.dispense(source, dispensed);
		}

		dispensed.shrink(1);
		// 和原版發射成功時相同的音效與動畫。
		source.level().levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.pos(), 0);
		source.level().levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, source.pos(), source.state().getValue(DispenserBlock.FACING).get3DDataValue());
		return dispensed;
	}
}
