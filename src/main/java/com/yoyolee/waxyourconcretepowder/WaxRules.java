package com.yoyolee.waxyourconcretepowder;

import java.util.Locale;

/**
 * 不依賴遊戲執行環境的判斷規則，方便單元測試。
 */
public final class WaxRules {
	private WaxRules() {
	}

	/**
	 * 某一格的方塊被換掉時，是否要清除這格的上蠟標記。
	 *
	 * <ul>
	 *   <li>方塊種類沒變：保留。</li>
	 *   <li>舊方塊和新方塊都跟混凝土粉末無關：沒有需要處理的標記。</li>
	 *   <li>活塞推動結束，移動中的方塊變回粉末：保留（標記是推動時預先放上的）。</li>
	 *   <li>其他情況（粉末被換掉，或新粉末放到可能殘留標記的位置）：清除。</li>
	 * </ul>
	 */
	public static boolean shouldClearMark(boolean blockChanged, boolean oldIsPowder, boolean oldIsMovingPiston, boolean newIsPowder) {
		if (!blockChanged) {
			return false;
		}

		if (!oldIsPowder && !newIsPowder) {
			return false;
		}

		return !(oldIsMovingPiston && newIsPowder);
	}

	/** 提示訊息使用的語言。 */
	public enum MessageLanguage {
		TRADITIONAL_CHINESE,
		SIMPLIFIED_CHINESE,
		ENGLISH
	}

	/** 依客戶端回報的語言代碼（例如 {@code zh_tw}）選擇提示訊息語言。 */
	public static MessageLanguage messageLanguage(String clientLanguage) {
		if (clientLanguage == null) {
			return MessageLanguage.ENGLISH;
		}

		return switch (clientLanguage.toLowerCase(Locale.ROOT)) {
			case "zh_tw", "zh_hk" -> MessageLanguage.TRADITIONAL_CHINESE;
			case "zh_cn" -> MessageLanguage.SIMPLIFIED_CHINESE;
			default -> MessageLanguage.ENGLISH;
		};
	}

	public static String alreadyWaxedMessage(MessageLanguage language) {
		return switch (language) {
			case TRADITIONAL_CHINESE -> "這個混凝土粉末已經上蠟了";
			case SIMPLIFIED_CHINESE -> "这个混凝土粉末已经上蜡了";
			case ENGLISH -> "This concrete powder is already waxed";
		};
	}
}
