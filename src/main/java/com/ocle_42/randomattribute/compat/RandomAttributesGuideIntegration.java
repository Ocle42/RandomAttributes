package com.ocle_42.randomattribute.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.client.RandomAttributesKeyMappings;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import guideme.Guide;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.internal.GuideMEClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Opens the GuideME guide only from items that have rolled attributes. Loaded only when GuideME is
 * present (the caller guards on ModList.isLoaded("guideme")).
 */
@SuppressWarnings({"removal", "null"})
public final class RandomAttributesGuideIntegration {

    private static final ResourceLocation GUIDE_ID = new ResourceLocation(RandomAttributes.MODID, "guide");
    private static final ResourceLocation ATTRIBUTES_PAGE = new ResourceLocation(RandomAttributes.MODID, "attributes.md");

    private static int hoveredAttributedAtTick = -100;
    private static boolean wasKeyDown;

    private RandomAttributesGuideIntegration() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(RandomAttributesGuideIntegration::onTooltip);
        MinecraftForge.EVENT_BUS.addListener(RandomAttributesGuideIntegration::onClientTick);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getEntity() != mc.player || mc.player == null || !mc.isSameThread()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !OcleItemData.getBoolean(stack, RandomAttributeUtil.NBT_PROCESSED)) {
            return;
        }
        hoveredAttributedAtTick = mc.player.tickCount;

        KeyMapping key = RandomAttributesKeyMappings.OPEN_GUIDE;
        if (key != null && !key.isUnbound()) {
            event.getToolTip().add(Component.translatable("tooltip.randomattributes.open_guide_prompt",
                    key.getKey().getDisplayName().copy().withStyle(ChatFormatting.GRAY)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        KeyMapping key = RandomAttributesKeyMappings.OPEN_GUIDE;
        Minecraft mc = Minecraft.getInstance();
        if (key == null || key.isUnbound() || mc.player == null) {
            wasKeyDown = false;
            return;
        }
        boolean down = isKeyDown(key);
        boolean hovering = (mc.player.tickCount - hoveredAttributedAtTick) <= 1;
        if (down && !wasKeyDown && hovering) {
            openGuide();
        }
        wasKeyDown = down;
    }

    private static boolean isKeyDown(KeyMapping key) {
        InputConstants.Key bound = key.getKey();
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (bound.getType() == InputConstants.Type.KEYSYM) {
            return bound.getValue() != GLFW.GLFW_KEY_UNKNOWN && InputConstants.isKeyDown(window, bound.getValue());
        }
        if (bound.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, bound.getValue()) == GLFW.GLFW_PRESS;
        }
        return false;
    }

    private static void openGuide() {
        try {
            Guide guide = Guides.getById(GUIDE_ID);
            if (guide != null) {
                GuideMEClient.openGuideAtAnchor(guide, PageAnchor.page(ATTRIBUTES_PAGE));
            }
        } catch (Throwable ignored) {
            // GuideME internals differ in another version - fail silently.
        }
    }
}
