package com.ocle_42.randomattribute.client;

import com.ocle_42.oclelib.attribute.OcleStoredAttribute;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientModEvents {
    private ClientModEvents() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModKeybinds::register);
        NeoForge.EVENT_BUS.addListener(ClientModEvents::hideRandomAttributeTooltips);
        NeoForge.EVENT_BUS.addListener(ClientModEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientModEvents::onScreenKey);
    }

    private static void hideRandomAttributeTooltips(GatherSkippedAttributeTooltipsEvent event) {
        if (!OcleItemData.getBoolean(event.getStack(), RandomAttributes.NBT_PROCESSED)) {
            return;
        }
        for (OcleStoredAttribute modifier : RandomAttributeUtil.getStoredModifiers(event.getStack())) {
            event.skipId(modifier.modifierId());
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        while (ModKeybinds.OPEN_DETAILS.consumeClick()) {
            openDetails(mc.player.getMainHandItem(), mc.player.getInventory().selected);
        }
    }

    private static void onScreenKey(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> container)) {
            return;
        }
        if (!ModKeybinds.OPEN_DETAILS.matches(event.getKeyCode(), event.getScanCode())) {
            return;
        }
        Slot slot = container.getSlotUnderMouse();
        if (slot == null || !slot.hasItem()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        int index = mc.player != null && slot.container == mc.player.getInventory() ? slot.getContainerSlot() : -1;
        if (openDetails(slot.getItem(), index)) {
            event.setCanceled(true);
        }
    }

    private static boolean openDetails(ItemStack stack, int inventoryIndex) {
        if (stack == null || stack.isEmpty() || !OcleItemData.getBoolean(stack, RandomAttributes.NBT_PROCESSED)) {
            return false;
        }
        if (RandomAttributeUtil.getStoredModifiers(stack).isEmpty()) {
            return false;
        }
        Minecraft.getInstance().setScreen(new AttributeDetailScreen(stack.copy(), inventoryIndex));
        return true;
    }
}
