package com.yoyolee.waxyourconcretepowder.mixin;

import java.util.ArrayList;
import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.yoyolee.waxyourconcretepowder.WaxDispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DispenserBlock.class)
abstract class DispenserBlockMixin {
	/** 發射器發射蜂巢時，先試著幫混凝土粉末上蠟。投擲器有自己的方法，不受影響。 */
	@ModifyReturnValue(method = "getDispenseMethods", at = @At("RETURN"))
	private List<DispenseBehavior> waxyourconcretepowder$waxPowder(List<DispenseBehavior> behaviors, @Local(argsOnly = true) ItemStack itemStack) {
		if (!itemStack.is(Items.HONEYCOMB) || behaviors.contains(WaxDispenseBehavior.INSTANCE)) {
			return behaviors;
		}

		List<DispenseBehavior> withWax = new ArrayList<>(behaviors.size() + 1);
		withWax.add(WaxDispenseBehavior.INSTANCE);
		withWax.addAll(behaviors);
		return withWax;
	}
}
