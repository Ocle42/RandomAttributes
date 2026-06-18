package com.ocle_42.randomattribute.mixin;

import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import com.ocle_42.randomattribute.config.ModConfig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {
    public SmithingMenuMixin(MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(type, containerId, inventory, access);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void randomattributes$createResult(CallbackInfo ci) {
        ItemStack template = this.inputSlots.getItem(0);
        if (template.getItem() != RandomAttributeUtil.REFORGE_TEMPLATE.get()) {
            return;
        }

        ItemStack base = this.inputSlots.getItem(1);
        ItemStack catalyst = this.inputSlots.getItem(2);
        ItemStack output = RandomAttributeUtil.processSmithingReforge(base, catalyst, this.player);
        this.resultSlots.setItem(0, output);
        this.broadcastChanges();
        ci.cancel();
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void randomattributes$mayPickup(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
        ItemStack template = this.inputSlots.getItem(0);
        if (template.getItem() != RandomAttributeUtil.REFORGE_TEMPLATE.get()) {
            return;
        }

        ItemStack result = this.resultSlots.getItem(0);
        if (result.isEmpty()) {
            cir.setReturnValue(false);
            return;
        }

        int cost = randomattributes$getExperienceCost(result, this.inputSlots.getItem(2));
        cir.setReturnValue(cost <= 0 || player.isCreative() || player.experienceLevel >= cost);
    }

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void randomattributes$onTake(Player player, ItemStack result, CallbackInfo ci) {
        ItemStack template = this.inputSlots.getItem(0);
        ItemStack base = this.inputSlots.getItem(1);
        ItemStack catalyst = this.inputSlots.getItem(2);
        if (template.getItem() != RandomAttributeUtil.REFORGE_TEMPLATE.get() || base.isEmpty() || catalyst.isEmpty()) {
            return;
        }

        int cost = randomattributes$getExperienceCost(result, catalyst);
        if (!player.isCreative()) {
            if (player.experienceLevel < cost) {
                ci.cancel();
                return;
            }
            if (cost > 0) {
                player.giveExperienceLevels(-cost);
            }
        }

        result.onCraftedBy(player.level(), player, result.getCount());
        this.resultSlots.awardUsedRecipes(player, java.util.List.of(template, base, catalyst));
        RandomAttributeUtil.clearSmithingResultMetadata(result);
        RandomAttributeUtil.clearSmithingResultMetadata(player);
        randomattributes$shrinkInputSlot(0);
        randomattributes$shrinkInputSlot(1);
        randomattributes$shrinkInputSlot(2);
        this.access.execute((level, pos) -> level.levelEvent(1044, pos, 0));
        ci.cancel();
    }

    private int randomattributes$getExperienceCost(ItemStack result, ItemStack catalyst) {
        if (result.hasTag()) {
            net.minecraft.nbt.CompoundTag tag = result.getTag();
            if (tag != null && tag.contains("RandomAttributes_XP_Cost")) {
                return tag.getInt("RandomAttributes_XP_Cost");
            }
        }

        ModConfig.BalanceMode mode = ModConfig.BALANCE_MODE.get();
        if (catalyst.getItem() == Items.DRAGON_BREATH) return mode.awakenCost;
        if (catalyst.getItem() == Items.IRON_BLOCK) return mode.cleanseCost;
        if (catalyst.getItem() == Items.FERMENTED_SPIDER_EYE) return mode.cursedCost;
        return 0;
    }

    private void randomattributes$shrinkInputSlot(int index) {
        ItemStack stack = this.inputSlots.getItem(index);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            this.inputSlots.setItem(index, stack);
        }
    }
}
