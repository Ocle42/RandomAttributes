package com.ocle_42.randomattribute.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.ocle_42.randomattribute.client.RainbowGlintVertexConsumer;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Unique
    private static boolean randomattributes$rainbowGlint;

    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V", at = @At("HEAD"))
    private void randomattributes$captureRainbow(ItemStack stack, ItemDisplayContext ctx, boolean leftHand, PoseStack pose, MultiBufferSource buffer, int light, int overlay, BakedModel model, CallbackInfo ci) {
        randomattributes$rainbowGlint = RandomAttributeUtil.shouldShowExclusiveRainbowGlint(stack);
    }

    @Redirect(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBufferDirect(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer randomattributes$rainbowFoilDirect(MultiBufferSource source, RenderType renderType, boolean noEntity, boolean withGlint) {
        if (randomattributes$rainbowGlint && withGlint) {
            try {
                VertexConsumer glint = source.getBuffer(noEntity ? RenderType.glintDirect() : RenderType.entityGlintDirect());
                return VertexMultiConsumer.create(new RainbowGlintVertexConsumer(glint), source.getBuffer(renderType));
            } catch (Throwable ignored) {
            }
        }
        return ItemRenderer.getFoilBufferDirect(source, renderType, noEntity, withGlint);
    }

    @Redirect(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBuffer(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer randomattributes$rainbowFoil(MultiBufferSource source, RenderType renderType, boolean isItem, boolean withGlint) {
        if (randomattributes$rainbowGlint && withGlint) {
            try {
                VertexConsumer glint = source.getBuffer(isItem ? RenderType.glint() : RenderType.entityGlint());
                return VertexMultiConsumer.create(new RainbowGlintVertexConsumer(glint), source.getBuffer(renderType));
            } catch (Throwable ignored) {
            }
        }
        return ItemRenderer.getFoilBuffer(source, renderType, isItem, withGlint);
    }
}
