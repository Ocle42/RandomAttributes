package com.ocle_42.randomattribute.mixin;

import guideme.color.SymbolicColor;
import guideme.style.ResolvedTextStyle;
import guideme.style.TextAlignment;
import guideme.style.TextStyle;
import guideme.style.WhiteSpaceMode;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * GuideME renders its body text with the thin unicode font and no shadow. This swaps the base and
 * body styles to the standard Minecraft font with a drop shadow so the guide matches the rest of the
 * game UI. Only applied when GuideME is installed (see {@link RandomAttributesMixinPlugin}).
 */
@Mixin(targets = "guideme.document.DefaultStyles", remap = false)
public class DefaultStylesMixin {

    @Shadow
    @Final
    @Mutable
    private static ResolvedTextStyle BASE_STYLE;

    @Shadow
    @Final
    @Mutable
    private static TextStyle BODY_TEXT;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void randomattributes$standardFont(CallbackInfo ci) {
        BASE_STYLE = new ResolvedTextStyle(1, false, false, false, false, false,
                Minecraft.DEFAULT_FONT, SymbolicColor.BODY_TEXT, WhiteSpaceMode.NORMAL, TextAlignment.LEFT, true);
        BODY_TEXT = TextStyle.builder()
                .font(Minecraft.DEFAULT_FONT)
                .color(SymbolicColor.BODY_TEXT)
                .dropShadow(true)
                .build();
    }
}
