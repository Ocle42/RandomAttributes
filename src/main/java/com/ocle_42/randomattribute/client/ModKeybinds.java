package com.ocle_42.randomattribute.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ModKeybinds {
    public static final String CATEGORY = "key.categories.randomattributes";

    public static final KeyMapping EXPAND =
            new KeyMapping("key.randomattributes.expand", GLFW.GLFW_KEY_LEFT_SHIFT, CATEGORY);
    public static final KeyMapping OPEN_DETAILS =
            new KeyMapping("key.randomattributes.open_details", GLFW.GLFW_KEY_V, CATEGORY);

    private ModKeybinds() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(EXPAND);
        event.register(OPEN_DETAILS);
    }

    public static boolean isExpandDown() {
        InputConstants.Key key = EXPAND.getKey();
        if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() != InputConstants.UNKNOWN.getValue()) {
            return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key.getValue());
        }
        return EXPAND.isDown();
    }
}
