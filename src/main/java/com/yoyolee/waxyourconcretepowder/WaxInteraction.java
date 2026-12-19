package com.yoyolee.waxyourconcretepowder;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 玩家用蜂巢上蠟、用斧頭除蠟。
 *
 * <p>客戶端沒有安裝模組也不知道標記，所以這裡的音效、粒子都送給包含操作者在內的所有玩家
 * （原版銅的做法會略過操作者，因為操作者的客戶端自己會先播放）。
 */
public final class WaxInteraction {
	/**
	 * 原版客戶端不知道粉末能上蠟，主手操作在客戶端會被當成「沒反應」，接著客戶端會再送一次副手操作。
	 * 記下每個玩家最後一次主手處理的時間，同一個 tick 內就忽略副手，
	 * 避免「主手蜂巢上蠟、副手斧頭又立刻除蠟」或「上蠟時順便放下副手的方塊」這種情況。
	 * 只在伺服器執行緒使用。
	 */
	private static final Map<Player, Long> LAST_MAIN_HAND_ACTION = new WeakHashMap<>();

	private WaxInteraction() {
	}

	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || player.isSpectator() || !(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}

		long now = level.getGameTime();
		if (hand == InteractionHand.OFF_HAND && Long.valueOf(now).equals(LAST_MAIN_HAND_ACTION.get(player))) {
			// FAIL 會中止副手操作，伺服器隨後送出方塊更新，客戶端預測放下的方塊也會被修正。
			return InteractionResult.FAIL;
		}

		ItemStack stack = player.getItemInHand(hand);
		boolean honeycomb = stack.is(Items.HONEYCOMB);
		boolean axe = !honeycomb && stack.is(ItemTags.AXES);
		if (!honeycomb && !axe) {
			return InteractionResult.PASS;
		}

		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (!WaxedPowder.isPowder(state)) {
			return InteractionResult.PASS;
		}

		// 和原版 ItemStack.useOn 相同的冒險模式限制。
		if (!player.getAbilities().mayBuild && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(level, pos, false))) {
			return InteractionResult.PASS;
		}

		boolean waxed = WaxedPowder.isMarked(level, pos);
		InteractionResult result = honeycomb
				? applyWax(serverLevel, serverPlayer, stack, pos, state, waxed)
				: removeWax(serverLevel, serverPlayer, hand, stack, pos, state, waxed);
		if (hand == InteractionHand.MAIN_HAND && result.consumesAction()) {
			LAST_MAIN_HAND_ACTION.put(player, now);
		}

		return result;
	}

	private static InteractionResult applyWax(ServerLevel level, ServerPlayer player, ItemStack stack, BlockPos pos, BlockState state, boolean waxed) {
		if (waxed) {
			WaxRules.MessageLanguage language = WaxRules.messageLanguage(player.clientInformation().language());
			player.sendOverlayMessage(Component.literal(WaxRules.alreadyWaxedMessage(language)));
			return InteractionResult.CONSUME;
		}

		CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, pos, stack);
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		WaxedPowder.mark(level, pos);
		stack.consume(1, player);
		playWaxOn(level, pos, state, player);
		return InteractionResult.SUCCESS_SERVER;
	}

	private static InteractionResult removeWax(ServerLevel level, ServerPlayer player, InteractionHand hand, ItemStack stack, BlockPos pos, BlockState state, boolean waxed) {
		if (!waxed) {
			return InteractionResult.PASS;
		}

		// 原版斧頭：主手斧頭、副手拿盾牌且沒蹲下時，視為要舉盾，不改變方塊。
		if (hand == InteractionHand.MAIN_HAND && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive()) {
			return InteractionResult.PASS;
		}

		CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, pos, stack);
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		WaxedPowder.unmark(level, pos);
		stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		level.playSound(null, pos, SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
		return InteractionResult.SUCCESS_SERVER;
	}

	static void playWaxOn(ServerLevel level, BlockPos pos, BlockState state, Player player) {
		level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.levelEvent(null, LevelEvent.PARTICLES_WAX_ON, pos, 0);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
	}
}
