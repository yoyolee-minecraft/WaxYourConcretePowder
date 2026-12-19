package com.yoyolee.waxyourconcretepowder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 裝蜂巢的發射器面對沒上蠟的混凝土粉末時幫它上蠟，其他情況交給原本的行為（例如幫銅上蠟）。
 */
public final class WaxDispenseBehavior implements DispenseItemBehavior {
	private final DispenseItemBehavior fallback;

	private WaxDispenseBehavior(DispenseItemBehavior fallback) {
		this.fallback = fallback;
	}

	/** 包裝目前註冊給蜂巢的發射器行為。重複呼叫不會重複包裝。 */
	static void install() {
		DispenseItemBehavior current = DispenserBlock.DISPENSER_REGISTRY.get(Items.HONEYCOMB);
		if (current instanceof WaxDispenseBehavior || current == null) {
			return;
		}

		DispenserBlock.registerBehavior(Items.HONEYCOMB, new WaxDispenseBehavior(current));
	}

	@Override
	public ItemStack dispense(BlockSource source, ItemStack dispensed) {
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		var level = source.level();
		var state = level.getBlockState(pos);
		if (!WaxedPowder.isPowder(state) || WaxedPowder.isMarked(level, pos)) {
			return this.fallback.dispense(source, dispensed);
		}

		WaxedPowder.mark(level, pos);
		dispensed.shrink(1);
		level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.levelEvent(LevelEvent.PARTICLES_WAX_ON, pos, 0);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
		// 和 OptionalDispenseItemBehavior 成功時相同的發射器音效與動畫。
		level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, source.pos(), 0);
		level.levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, source.pos(), source.state().getValue(DispenserBlock.FACING).get3DDataValue());
		return dispensed;
	}
}
