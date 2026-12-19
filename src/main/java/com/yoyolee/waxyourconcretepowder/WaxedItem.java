package com.yoyolee.waxyourconcretepowder;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.ConcretePowderBlock;

/**
 * 帶著蠟的混凝土粉末物品。
 *
 * <p>只用原版就有的物品元件：{@code minecraft:custom_data} 存標記，{@code minecraft:lore}
 * 顯示說明，所以原版客戶端看得到說明。移除模組後，這些物品仍是一般的混凝土粉末，
 * 只是多了標記和說明；放下再挖起來就會變回一般物品。
 */
public final class WaxedItem {
	/** custom_data 裡的標記名稱。判斷是否上蠟只看這個，不看說明文字。 */
	public static final String TAG_KEY = WaxYourConcretePowder.MOD_ID + ":waxed";

	public static final String LORE_TEXT = "已上蠟 (Waxed)";

	private WaxedItem() {
	}

	public static boolean isWaxedTag(CompoundTag tag) {
		return tag.getBooleanOr(TAG_KEY, false);
	}

	public static CompoundTag withWaxedTag(CompoundTag tag) {
		tag.putBoolean(TAG_KEY, true);
		return tag;
	}

	public static boolean isPowderItem(ItemStack stack) {
		return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ConcretePowderBlock;
	}

	public static boolean isWaxed(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data != null && isWaxedTag(data.copyTag());
	}

	/** 把粉末物品標記成已上蠟，並加上說明文字。 */
	public static void apply(ItemStack stack) {
		if (!isPowderItem(stack) || isWaxed(stack)) {
			return;
		}

		CustomData.update(DataComponents.CUSTOM_DATA, stack, WaxedItem::withWaxedTag);

		ItemLore lore = stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
		List<Component> lines = new ArrayList<>(lore.lines());
		lines.add(Component.literal(LORE_TEXT).withStyle(Style.EMPTY.withColor(ChatFormatting.GOLD).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(lines));
	}
}
