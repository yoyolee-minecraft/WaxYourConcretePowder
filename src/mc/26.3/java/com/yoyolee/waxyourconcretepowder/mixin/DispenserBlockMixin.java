package com.yoyolee.waxyourconcretepowder.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.yoyolee.waxyourconcretepowder.WaxDispenseBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DispenserBlock.class)
abstract class DispenserBlockMixin {
	/** 發射器發射蜂巢時，先試著幫混凝土粉末上蠟。投擲器有自己的方法，不受影響。 */
	@ModifyReturnValue(method = "getDispenseMethod", at = @At("RETURN"))
	private DispenseItemBehavior waxyourconcretepowder$waxPowder(DispenseItemBehavior behavior, @Local(argsOnly = true) ItemStack itemStack) {
		if (itemStack.is(Items.HONEYCOMB) && !(behavior instanceof WaxDispenseBehavior)) {
			return new WaxDispenseBehavior(behavior);
		}

		return behavior;
	}
}
