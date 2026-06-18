package com.ocle_42.randomattribute.mixin;

import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
    private void randomattributes$exclusiveRainbowGlint(CallbackInfoReturnable<Boolean> cir) {
        if (RandomAttributeUtil.shouldShowExclusiveRainbowGlint((ItemStack) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
