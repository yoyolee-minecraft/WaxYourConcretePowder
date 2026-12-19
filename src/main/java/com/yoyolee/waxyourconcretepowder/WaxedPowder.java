package com.yoyolee.waxyourconcretepowder;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

/**
 * 讀寫「已上蠟」標記的共用方法。
 *
 * <p>標記只存在伺服端，不會同步給客戶端：
 * <ul>
 *   <li>方塊：存在區塊的附加資料 {@link #CHUNK}，內容是該區塊所有已上蠟的座標。</li>
 *   <li>掉落中的粉末：存在掉落方塊實體的附加資料 {@link #FALLING}。</li>
 *   <li>被活塞推動中的粉末：存在移動方塊實體的附加資料 {@link #MOVING}。</li>
 * </ul>
 * 三者都是 persistent，存檔後重新載入仍然有效；移除模組後這些資料會被略過。
 */
public final class WaxedPowder {
	public static final AttachmentType<WaxedPositions> CHUNK = AttachmentRegistry.create(
			id("waxed_positions"), builder -> builder.persistent(WaxedPositions.CODEC));

	public static final AttachmentType<Boolean> FALLING = AttachmentRegistry.create(
			id("waxed_falling_block"), builder -> builder.persistent(Codec.BOOL));

	public static final AttachmentType<Boolean> MOVING = AttachmentRegistry.create(
			id("waxed_moving_block"), builder -> builder.persistent(Codec.BOOL));

	private WaxedPowder() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(WaxYourConcretePowder.MOD_ID, path);
	}

	/** 確保類別已載入，附加資料類型已註冊。 */
	static void init() {
	}

	public static boolean isPowder(BlockState state) {
		return state.getBlock() instanceof ConcretePowderBlock;
	}

	/**
	 * 這一格是否帶有上蠟標記。只看標記本身，不檢查方塊種類。
	 * 非伺服端世界（客戶端、世界生成中）一律回傳 false。
	 */
	public static boolean isMarked(LevelReader level, BlockPos pos) {
		LevelChunk chunk = loadedChunk(level, pos);
		return chunk != null && isMarkedInChunk(chunk, pos);
	}

	public static boolean isMarkedInChunk(AttachmentTarget chunk, BlockPos pos) {
		WaxedPositions positions = chunk.getAttached(CHUNK);
		return positions != null && positions.contains(pos.asLong());
	}

	/** 這一格是已上蠟的混凝土粉末。 */
	public static boolean isWaxedPowder(LevelReader level, BlockPos pos) {
		return isPowder(level.getBlockState(pos)) && isMarked(level, pos);
	}

	public static void mark(LevelReader level, BlockPos pos) {
		LevelChunk chunk = loadedChunk(level, pos);
		if (chunk != null) {
			markInChunk(chunk, pos);
		}
	}

	public static void markInChunk(AttachmentTarget chunk, BlockPos pos) {
		WaxedPositions current = chunk.getAttachedOrElse(CHUNK, WaxedPositions.EMPTY);
		WaxedPositions next = current.with(pos.asLong());
		if (next != current) {
			chunk.setAttached(CHUNK, next);
		}
	}

	public static void unmark(LevelReader level, BlockPos pos) {
		LevelChunk chunk = loadedChunk(level, pos);
		if (chunk != null) {
			unmarkInChunk(chunk, pos);
		}
	}


	/** 移除標記；原本有標記才回傳 true。 */
	public static boolean unmarkInChunk(AttachmentTarget chunk, BlockPos pos) {
		WaxedPositions current = chunk.getAttached(CHUNK);
		if (current == null) {
			return false;
		}

		WaxedPositions next = current.without(pos.asLong());
		if (next == current) {
			return false;
		}

		if (next.isEmpty()) {
			chunk.removeAttached(CHUNK);
		} else {
			chunk.setAttached(CHUNK, next);
		}

		return true;
	}

	/**
	 * 玩家挖掉方塊時，原版會先把方塊移除，再計算掉落物，計算時標記已經清掉了。
	 * 所以清除已上蠟粉末的標記時，先記在這裡，同一個 tick 內計算掉落物還查得到。
	 * 每個 tick 結束時清空，只在伺服器執行緒使用。
	 */
	private static final Map<ServerLevel, Set<Long>> REMOVED_THIS_TICK = new WeakHashMap<>();

	public static void recordRemoved(Level level, BlockPos pos) {
		if (level instanceof ServerLevel serverLevel) {
			REMOVED_THIS_TICK.computeIfAbsent(serverLevel, ignored -> new HashSet<>()).add(pos.asLong());
		}
	}

	public static boolean wasRemovedThisTick(ServerLevel level, BlockPos pos) {
		Set<Long> removed = REMOVED_THIS_TICK.get(level);
		return removed != null && removed.contains(pos.asLong());
	}

	static void clearRemovedThisTick() {
		REMOVED_THIS_TICK.clear();
	}

	/** 只回傳伺服端已載入的區塊，不會觸發區塊載入。 */
	private static @Nullable LevelChunk loadedChunk(LevelReader level, BlockPos pos) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return null;
		}

		return serverLevel.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
	}
}
