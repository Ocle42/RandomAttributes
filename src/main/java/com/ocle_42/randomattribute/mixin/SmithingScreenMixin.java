package com.ocle_42.randomattribute.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings({"all", "null", "unchecked"})
@Mixin(SmithingScreen.class)
public abstract class SmithingScreenMixin extends ItemCombinerScreen<SmithingMenu> {

    public SmithingScreenMixin(SmithingMenu pMenu, Inventory pPlayerInventory, Component pTitle, ResourceLocation pMenuResource) {
        super(pMenu, pPlayerInventory, pTitle, pMenuResource);
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    protected void randomattributes$renderCost(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY, CallbackInfo ci) {
        ItemStack result = this.menu.getSlot(3).getItem();
        if (result.hasTag()) {
            net.minecraft.nbt.CompoundTag tag = result.getTag();
            if (tag != null && tag.contains("RandomAttributes_XP_Cost")) {
                int cost = tag.getInt("RandomAttributes_XP_Cost");
                if (cost > 0) {
                    Player player = this.minecraft.player;
                    int color = 8453920;
                    if (player != null && !player.getAbilities().instabuild && player.experienceLevel < cost) {
                        color = 16736352;
                    }
                    Component text = Component.translatable("container.repair.cost", cost);
                    int textWidth = this.font.width(text);
                    int drawX = this.leftPos + (this.imageWidth - textWidth) / 2 + 24;
                    int drawY = this.topPos + 69;

                    pGuiGraphics.fill(drawX - 2, drawY - 2, drawX + textWidth + 2, drawY + 10, 1325400064);
                    pGuiGraphics.drawString(this.font, text, drawX, drawY, color);
                }
            }
        }
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
            method = "renderBg",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventory(Lnet/minecraft/client/gui/GuiGraphics;IIILorg/joml/Quaternionf;Lorg/joml/Quaternionf;Lnet/minecraft/world/entity/LivingEntity;)V")
    )
    private void randomattributes$hideArmorStand(GuiGraphics pGuiGraphics, int pX, int pY, int pScale, org.joml.Quaternionf pPose, org.joml.Quaternionf pCameraOrientation, net.minecraft.world.entity.LivingEntity pEntity) {
        ItemStack template = this.menu.getSlot(0).getItem();
        if (template.getItem() == com.ocle_42.randomattribute.util.RandomAttributeUtil.REFORGE_TEMPLATE.get()) {
            return;
        }
        net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventory(pGuiGraphics, pX, pY, pScale, pPose, pCameraOrientation, pEntity);
    }
}