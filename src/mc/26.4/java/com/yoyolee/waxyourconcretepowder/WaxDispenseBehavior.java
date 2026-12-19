package com.yoyolee.waxyourconcretepowder;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Minecraft 26.4：發射器行為改成資料驅動的清單，依序嘗試。
 * 這個行為排在蜂巢原本的清單前面：面對沒上蠟的混凝土粉末時上蠟，
 * 其他情況回傳 failure，讓原版的行為（例如幫銅上蠟）接手。
 *
 * <p>這個行為只在執行時插入清單，不註冊到任何登錄表，也不會被存檔或傳給客戶端，
 * 所以 codec 只是為了滿足介面。
 */
public final class WaxDispenseBehavior implements DispenseBehavior {
	public static final WaxDispenseBehavior INSTANCE = new WaxDispenseBehavior();
	private static final MapCodec<WaxDispenseBehavior> CODEC = MapCodec.unit(INSTANCE);

	private WaxDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		if (!DispenserWax.tryWax(source.level(), pos)) {
			return DispenseResult.failure();
		}

		dispensed.shrink(1);
		return DispenseResult.success(dispensed);
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return CODEC;
	}
}
