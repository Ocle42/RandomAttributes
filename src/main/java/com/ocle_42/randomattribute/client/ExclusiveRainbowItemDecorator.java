package com.ocle_42.randomattribute.client;

import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;

public final class ExclusiveRainbowItemDecorator implements IItemDecorator {
    public static final ExclusiveRainbowItemDecorator INSTANCE = new ExclusiveRainbowItemDecorator();

    private static final int[] COLORS = {
            0xCCFF4D4D, 0xCCFFB84D, 0xCCFFFF66,
            0xCC5CFF7A, 0xCC55D7FF, 0xCCB76DFF
    };

    private ExclusiveRainbowItemDecorator() {
    }

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        if (!RandomAttributeUtil.shouldShowExclusiveRainbowGlint(stack)) {
            return false;
        }

        int phase = (int) ((System.currentTimeMillis() / 90L) % COLORS.length);
        guiGraphics.hLine(xOffset, xOffset + 15, yOffset, color(phase));
        guiGraphics.hLine(xOffset, xOffset + 15, yOffset + 15, color(phase + 2));
        guiGraphics.vLine(xOffset, yOffset, yOffset + 15, color(phase + 4));
        guiGraphics.vLine(xOffset + 15, yOffset, yOffset + 15, color(phase + 1));

        int sparkleX = xOffset + 2 + (phase * 2);
        if (sparkleX > xOffset + 13) {
            sparkleX -= 12;
        }
        guiGraphics.fill(sparkleX, yOffset + 1, sparkleX + 1, yOffset + 3, color(phase + 3));
        guiGraphics.fill(xOffset + 13 - (phase % 4), yOffset + 12, xOffset + 15 - (phase % 4), yOffset + 13, color(phase + 5));
        return false;
    }

    private static int color(int index) {
        return COLORS[Math.floorMod(index, COLORS.length)];
    }
}
