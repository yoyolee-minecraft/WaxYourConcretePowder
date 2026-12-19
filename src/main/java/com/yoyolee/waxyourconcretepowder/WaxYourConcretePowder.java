package com.yoyolee.waxyourconcretepowder;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class WaxYourConcretePowder implements ModInitializer {
	public static final String MOD_ID = "waxyourconcretepowder";

	@Override
	public void onInitialize() {
		WaxedPowder.init();
		UseBlockCallback.EVENT.register(WaxInteraction::onUseBlock);
		// 等原版發射器行為都註冊完再包裝，避免被原版覆蓋。
		ServerLifecycleEvents.SERVER_STARTING.register(server -> WaxDispenseBehavior.install());
		ServerTickEvents.END_SERVER_TICK.register(server -> WaxedPowder.clearRemovedThisTick());
	}
}
