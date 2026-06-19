package com.ocle_42.randomattribute.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ocle_42.randomattribute.RandomAttributes;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = RandomAttributes.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RandomAttributesKeyMappings {

    public static final String CATEGORY = "key.categories.randomattributes";

    public static KeyMapping REVEAL_ATTRIBUTES;
    public static KeyMapping OPEN_GUIDE;

    private RandomAttributesKeyMappings() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        REVEAL_ATTRIBUTES = new KeyMapping(
                "key.randomattributes.reveal_attributes",
                KeyConflictContext.GUI,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_SHIFT,
                CATEGORY
        );
        event.register(REVEAL_ATTRIBUTES);

        // The guide key only makes sense when GuideME is installed.
        if (ModList.get().isLoaded("guideme")) {
            OPEN_GUIDE = new KeyMapping(
                    "key.randomattributes.open_guide",
                    KeyConflictContext.GUI,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_G,
                    CATEGORY
            );
            event.register(OPEN_GUIDE);
        }
    }

    public static boolean isRevealKeyDown() {
        KeyMapping mapping = REVEAL_ATTRIBUTES;
        if (mapping == null || mapping.isUnbound()) {
            return Screen.hasShiftDown();
        }
        InputConstants.Key key = mapping.getKey();
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (key.getType() == InputConstants.Type.KEYSYM) {
            return key.getValue() != GLFW.GLFW_KEY_UNKNOWN && InputConstants.isKeyDown(window, key.getValue());
        }
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
        }
        return false;
    }

    public static Component revealKeyName() {
        KeyMapping mapping = REVEAL_ATTRIBUTES;
        if (mapping == null || mapping.isUnbound()) {
            return Component.translatable("key.keyboard.left.shift");
        }
        return mapping.getKey().getDisplayName();
    }
}
