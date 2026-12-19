package com.yoyolee.waxyourconcretepowder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class WaxedItemTest {
	@Test
	void emptyTagIsNotWaxed() {
		assertFalse(WaxedItem.isWaxedTag(new CompoundTag()));
	}

	@Test
	void markedTagIsWaxed() {
		assertTrue(WaxedItem.isWaxedTag(WaxedItem.withWaxedTag(new CompoundTag())));
	}

	@Test
	void markingKeepsOtherCustomData() {
		CompoundTag tag = new CompoundTag();
		tag.putString("other_mod", "value");
		CompoundTag result = WaxedItem.withWaxedTag(tag);
		assertSame(tag, result);
		assertEquals("value", result.getStringOr("other_mod", ""));
		assertTrue(WaxedItem.isWaxedTag(result));
	}

	@Test
	void falseValueIsNotWaxed() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean(WaxedItem.TAG_KEY, false);
		assertFalse(WaxedItem.isWaxedTag(tag));
	}

	@Test
	void keyIsNamespacedToTheMod() {
		assertEquals("waxyourconcretepowder:waxed", WaxedItem.TAG_KEY);
	}

	@Test
	void lookalikeKeyFromAnotherNamespaceIsIgnored() {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("waxed", true);
		assertFalse(WaxedItem.isWaxedTag(tag));
	}
}
