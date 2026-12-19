package com.yoyolee.waxyourconcretepowder;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 發射器用蜂巢上蠟的共用邏輯。各 Minecraft 版本的發射器系統不同，
 * 接上發射器的部分放在 src/mc/&lt;版本&gt;/java。
 */
public final class DispenserWax {
	private DispenserWax() {
	}

	/** 目標是沒上蠟的混凝土粉末就上蠟並回傳 true；其他情況不做事，交給原版處理。 */
	public static boolean tryWax(Level level, BlockPos pos) {
		if (!WaxedPowder.isPowder(level.getBlockState(pos)) || WaxedPowder.isMarked(level, pos)) {
			return false;
		}

		WaxedPowder.mark(level, pos);
		level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.levelEvent(LevelEvent.PARTICLES_WAX_ON, pos, 0);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
		return true;
	}
}
