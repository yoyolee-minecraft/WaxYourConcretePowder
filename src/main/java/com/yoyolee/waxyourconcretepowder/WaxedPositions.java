package com.yoyolee.waxyourconcretepowder;

import java.util.Arrays;
import java.util.stream.LongStream;

import com.mojang.serialization.Codec;

/**
 * 一個區塊內所有已上蠟混凝土粉末的座標（以 {@code BlockPos.asLong} 表示）。
 *
 * <p>這個類別不可變：每次修改都回傳新物件。附加資料 API 只有在呼叫
 * {@code setAttached} 時才會把區塊標記為需要存檔，所以不可變的設計可以避免
 * 「改了內容卻沒存到」的錯誤。內部用排序過的 long 陣列，查詢是二分搜尋，
 * 存檔時是一個緊湊的 long 陣列。
 */
public final class WaxedPositions {
	public static final WaxedPositions EMPTY = new WaxedPositions(new long[0]);

	public static final Codec<WaxedPositions> CODEC = Codec.LONG_STREAM.xmap(
			stream -> WaxedPositions.of(stream.toArray()),
			positions -> Arrays.stream(positions.sorted));

	private final long[] sorted;

	private WaxedPositions(long[] sorted) {
		this.sorted = sorted;
	}

	/** 由任意順序、可能重複的座標建立。 */
	public static WaxedPositions of(long... positions) {
		long[] copy = LongStream.of(positions).sorted().distinct().toArray();
		return copy.length == 0 ? EMPTY : new WaxedPositions(copy);
	}

	public boolean contains(long pos) {
		return Arrays.binarySearch(this.sorted, pos) >= 0;
	}

	public WaxedPositions with(long pos) {
		int index = Arrays.binarySearch(this.sorted, pos);
		if (index >= 0) {
			return this;
		}

		int insertAt = -index - 1;
		long[] next = new long[this.sorted.length + 1];
		System.arraycopy(this.sorted, 0, next, 0, insertAt);
		next[insertAt] = pos;
		System.arraycopy(this.sorted, insertAt, next, insertAt + 1, this.sorted.length - insertAt);
		return new WaxedPositions(next);
	}

	public WaxedPositions without(long pos) {
		int index = Arrays.binarySearch(this.sorted, pos);
		if (index < 0) {
			return this;
		}

		if (this.sorted.length == 1) {
			return EMPTY;
		}

		long[] next = new long[this.sorted.length - 1];
		System.arraycopy(this.sorted, 0, next, 0, index);
		System.arraycopy(this.sorted, index + 1, next, index, this.sorted.length - index - 1);
		return new WaxedPositions(next);
	}

	public boolean isEmpty() {
		return this.sorted.length == 0;
	}

	public int size() {
		return this.sorted.length;
	}

	public long[] toArray() {
		return this.sorted.clone();
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof WaxedPositions that && Arrays.equals(this.sorted, that.sorted);
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(this.sorted);
	}

	@Override
	public String toString() {
		return "WaxedPositions" + Arrays.toString(this.sorted);
	}
}
