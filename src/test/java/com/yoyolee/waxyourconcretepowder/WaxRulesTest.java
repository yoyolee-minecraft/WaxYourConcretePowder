package com.yoyolee.waxyourconcretepowder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.yoyolee.waxyourconcretepowder.WaxRules.MessageLanguage;
import org.junit.jupiter.api.Test;

class WaxRulesTest {
	// 參數順序：blockChanged, oldIsPowder, oldIsMovingPiston, newIsPowder

	@Test
	void sameBlockKeepsMark() {
		assertFalse(WaxRules.shouldClearMark(false, true, false, true));
	}

	@Test
	void powderBrokenOrReplacedClearsMark() {
		// 挖掉變空氣、被 setblock 換成石頭、掉落時變成水
		assertTrue(WaxRules.shouldClearMark(true, true, false, false));
	}

	@Test
	void powderTurnedIntoMovingPistonClearsMark() {
		// 被活塞推走時，原位變成移動中方塊；蠟由移動方塊實體帶走
		assertTrue(WaxRules.shouldClearMark(true, true, false, false));
	}

	@Test
	void powderReplacedByOtherColourClearsMark() {
		assertTrue(WaxRules.shouldClearMark(true, true, false, true));
	}

	@Test
	void newPowderOnStalePositionClearsMark() {
		// 一般放置：舊方塊是空氣或其他方塊，新粉末不能繼承殘留的蠟
		assertTrue(WaxRules.shouldClearMark(true, false, false, true));
	}

	@Test
	void pistonFinishingIntoPowderKeepsMark() {
		// 活塞推動結束，移動中方塊變回粉末：蠟是推動時預先放上的，要保留
		assertFalse(WaxRules.shouldClearMark(true, false, true, true));
	}

	@Test
	void unrelatedBlocksAreIgnored() {
		assertFalse(WaxRules.shouldClearMark(true, false, false, false));
		assertFalse(WaxRules.shouldClearMark(true, false, true, false));
	}

	@Test
	void languageSelection() {
		assertEquals(MessageLanguage.TRADITIONAL_CHINESE, WaxRules.messageLanguage("zh_tw"));
		assertEquals(MessageLanguage.TRADITIONAL_CHINESE, WaxRules.messageLanguage("zh_hk"));
		assertEquals(MessageLanguage.TRADITIONAL_CHINESE, WaxRules.messageLanguage("ZH_TW"));
		assertEquals(MessageLanguage.SIMPLIFIED_CHINESE, WaxRules.messageLanguage("zh_cn"));
		assertEquals(MessageLanguage.ENGLISH, WaxRules.messageLanguage("en_us"));
		assertEquals(MessageLanguage.ENGLISH, WaxRules.messageLanguage("ja_jp"));
		assertEquals(MessageLanguage.ENGLISH, WaxRules.messageLanguage(null));
	}

	@Test
	void everyLanguageHasMessage() {
		for (MessageLanguage language : MessageLanguage.values()) {
			assertFalse(WaxRules.alreadyWaxedMessage(language).isBlank());
		}
	}
}
