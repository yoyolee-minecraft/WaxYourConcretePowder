package com.yoyolee.waxyourconcretepowder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;

class WaxedPositionsTest {
	@Test
	void emptyContainsNothing() {
		assertTrue(WaxedPositions.EMPTY.isEmpty());
		assertFalse(WaxedPositions.EMPTY.contains(0L));
	}

	@Test
	void withAddsAndKeepsOriginalUnchanged() {
		WaxedPositions one = WaxedPositions.EMPTY.with(42L);
		assertTrue(one.contains(42L));
		assertFalse(WaxedPositions.EMPTY.contains(42L));
		assertEquals(1, one.size());
	}

	@Test
	void withExistingReturnsSameInstance() {
		WaxedPositions one = WaxedPositions.of(42L);
		assertSame(one, one.with(42L));
	}

	@Test
	void withoutRemoves() {
		WaxedPositions positions = WaxedPositions.of(1L, 2L, 3L);
		WaxedPositions removed = positions.without(2L);
		assertFalse(removed.contains(2L));
		assertTrue(removed.contains(1L));
		assertTrue(removed.contains(3L));
		assertTrue(positions.contains(2L), "原物件不可被修改");
	}

	@Test
	void withoutMissingReturnsSameInstance() {
		WaxedPositions positions = WaxedPositions.of(1L);
		assertSame(positions, positions.without(99L));
	}

	@Test
	void removingLastGivesEmpty() {
		assertSame(WaxedPositions.EMPTY, WaxedPositions.of(5L).without(5L));
	}

	@Test
	void ofSortsAndRemovesDuplicates() {
		assertArrayEquals(new long[] {-7L, 3L, 10L}, WaxedPositions.of(10L, 3L, -7L, 3L).toArray());
	}

	@Test
	void insertKeepsSortedOrder() {
		WaxedPositions positions = WaxedPositions.EMPTY.with(5L).with(-1L).with(3L).with(Long.MAX_VALUE).with(Long.MIN_VALUE);
		assertArrayEquals(new long[] {Long.MIN_VALUE, -1L, 3L, 5L, Long.MAX_VALUE}, positions.toArray());
	}

	@Test
	void toArrayIsDefensiveCopy() {
		WaxedPositions positions = WaxedPositions.of(1L);
		positions.toArray()[0] = 999L;
		assertTrue(positions.contains(1L));
	}

	@Test
	void manyPositionsInOneChunk() {
		WaxedPositions positions = WaxedPositions.EMPTY;
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				for (int y = -64; y < -60; y++) {
					positions = positions.with(BlockPos.asLong(x, y, z));
				}
			}
		}

		assertEquals(16 * 16 * 4, positions.size());
		assertTrue(positions.contains(BlockPos.asLong(15, -61, 15)));
		assertFalse(positions.contains(BlockPos.asLong(15, -60, 15)));
	}

	@Test
	void blockPositionsIncludingNegativeCoordinatesRoundTrip() {
		BlockPos[] samples = {
				new BlockPos(0, 0, 0),
				new BlockPos(-1, -64, -1),
				new BlockPos(29_999_999, 319, -29_999_999),
				new BlockPos(-30_000_000, -2048, 30_000_000 - 1)
		};

		WaxedPositions positions = WaxedPositions.EMPTY;
		for (BlockPos pos : samples) {
			positions = positions.with(pos.asLong());
		}

		for (BlockPos pos : samples) {
			assertTrue(positions.contains(pos.asLong()), pos.toString());
			assertTrue(positions.contains(BlockPos.of(pos.asLong()).asLong()));
		}

		assertFalse(positions.contains(new BlockPos(0, 1, 0).asLong()));
	}

	@Test
	void nbtRoundTripUsesCompactLongArray() {
		WaxedPositions positions = WaxedPositions.of(BlockPos.asLong(1, 2, 3), BlockPos.asLong(-4, -5, -6));
		Tag tag = WaxedPositions.CODEC.encodeStart(NbtOps.INSTANCE, positions).getOrThrow();
		assertInstanceOf(LongArrayTag.class, tag);
		assertEquals(positions, WaxedPositions.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow());
	}

	@Test
	void jsonRoundTrip() {
		WaxedPositions positions = WaxedPositions.of(7L, -8L);
		JsonElement json = WaxedPositions.CODEC.encodeStart(JsonOps.INSTANCE, positions).getOrThrow();
		assertEquals(positions, WaxedPositions.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
	}

	@Test
	void decodingUnsortedDataNormalizes() {
		LongArrayTag tag = new LongArrayTag(new long[] {9L, 1L, 9L, 4L});
		WaxedPositions decoded = WaxedPositions.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
		assertArrayEquals(new long[] {1L, 4L, 9L}, decoded.toArray());
	}
}
