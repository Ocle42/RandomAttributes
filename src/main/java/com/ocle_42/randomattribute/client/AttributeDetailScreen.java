package com.ocle_42.randomattribute.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.net.ReforgePayload;
import com.ocle_42.randomattribute.reload.DeedCategory;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AttributeDetailScreen extends Screen {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RandomAttributes.MOD_NS, "textures/gui/attribute_detail.png");

    private static final int PANEL_W = 220;
    private static final int PANEL_H = 232;
    private static final int MODEL_CENTER_DY = 80;
    private static final int LIST_TOP_DY = 128;
    private static final int ROW_HEIGHT = 13;

    private static final int COLOR_DIM = 0xCC07070D;
    private static final int COLOR_TEXT = 0xFFE9ECF3;
    private static final int COLOR_SUBTLE = 0xFF9197A6;
    private static final int COLOR_DESC = 0xFFB7BDCC;

    private final int inventoryIndex;
    private final long openTime = Util.getMillis();
    private final List<Row> rows = new ArrayList<>();

    private ItemStack stack;
    private int panelX;
    private int panelY;
    private int listTop;
    private int hovered = -1;

    private record Row(Component name, Component value, int color, Component description) {
    }

    public AttributeDetailScreen(ItemStack stack, int inventoryIndex) {
        super(stack.getHoverName());
        this.stack = stack;
        this.inventoryIndex = inventoryIndex;
    }

    @Override
    protected void init() {
        buildRows();
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
        listTop = panelY + LIST_TOP_DY;
    }

    private void buildRows() {
        rows.clear();
        for (RandomAttributeUtil.ResolvedModifier modifier : RandomAttributeUtil.resolveStoredModifiers(RandomAttributeUtil.getStoredModifiers(stack))) {
            ResourceLocation id = modifier.attributeId();
            Attribute attribute = modifier.attribute();
            double amount = modifier.amount();
            boolean percentage = RandomAttributeUtil.isPercentageDisplay(id, modifier.operation());
            double display = RandomAttributeUtil.getVanillaTooltipValue(id, amount, modifier.operation());
            String value = RandomAttributeUtil.formatSignedValue(RandomAttributes.FORMAT, percentage ? amount : display, percentage);
            int color = amount >= 0 ? 0xFF6EA8FF : 0xFFFF6E6E;
            Component description = Component.translatable("desc.randomattributes." + RandomAttributeUtil.basePath(id));
            rows.add(new Row(Component.translatable(attribute.getDescriptionId()), Component.literal(value), color, description));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        if (inventoryIndex >= 0 && minecraft != null && minecraft.player != null) {
            ItemStack current = minecraft.player.getInventory().getItem(inventoryIndex);
            if (current.isEmpty() || !OcleItemData.getBoolean(current, RandomAttributes.NBT_PROCESSED)) {
                onClose();
                return;
            }
            if (!ItemStack.matches(stack, current)) {
                stack = current.copy();
                buildRows();
            }
        }

        DeedCategory deed = RandomAttributes.dominantDeed(stack);
        Integer deedColor = deed == null ? null : deed.color().getColor();
        int accentRGB = (deedColor != null ? deedColor : 0xFFC94D) & 0xFFFFFF;
        int accent = 0xFF000000 | accentRGB;

        graphics.fill(0, 0, width, height, COLOR_DIM);

        int centerX = panelX + PANEL_W / 2;

        graphics.blit(TEXTURE, panelX, panelY, 0, 0, PANEL_W, PANEL_H);
        graphics.fill(panelX + 8, panelY + 2, panelX + PANEL_W - 8, panelY + 4, accent);

        graphics.drawCenteredString(font, stack.getHoverName(), centerX, panelY + 11, COLOR_TEXT);
        graphics.drawCenteredString(font, subtitle(deed), centerX, panelY + 24, COLOR_SUBTLE);

        float elapsed = (Util.getMillis() - openTime) / 1000.0f;
        renderSpinningItem(graphics, centerX, panelY + MODEL_CENTER_DY, elapsed);

        hovered = -1;
        for (int i = 0; i < rows.size(); i++) {
            int rowY = listTop + i * ROW_HEIGHT;
            boolean over = mouseX >= panelX + 6 && mouseX <= panelX + PANEL_W - 6 && mouseY >= rowY - 2 && mouseY < rowY + ROW_HEIGHT - 2;
            if (over) {
                hovered = i;
                graphics.fill(panelX + 8, rowY - 2, panelX + PANEL_W - 8, rowY + ROW_HEIGHT - 3, 0x22000000 | accentRGB);
                graphics.fill(panelX + 8, rowY - 2, panelX + 9, rowY + ROW_HEIGHT - 3, accent);
            }
            Row row = rows.get(i);
            int valueX = panelX + PANEL_W - 14 - font.width(row.value());
            drawScrollingLeft(graphics, row.name(), panelX + 14, valueX - 6, rowY, row.color());
            graphics.drawString(font, row.value(), valueX, rowY, row.color(), false);
        }

        int footerY = panelY + PANEL_H - 28;
        if (hovered >= 0) {
            int y = footerY - 2;
            for (FormattedCharSequence line : font.split(rows.get(hovered).description(), PANEL_W - 28)) {
                graphics.drawCenteredString(font, line, centerX, y, COLOR_DESC);
                y += 10;
            }
            if (inventoryIndex >= 0) {
                graphics.drawCenteredString(font,
                        Component.translatable("screen.randomattributes.detail.reforge", RandomAttributes.getReforgeCost(stack)).withStyle(ChatFormatting.GOLD),
                        centerX, y, 0xFFFFC94D);
            }
        } else {
            graphics.drawCenteredString(font, Component.translatable("screen.randomattributes.detail.hint"), centerX, footerY, 0xFF6E727E);
        }
    }

    private void drawScrollingLeft(GuiGraphics graphics, Component text, int x0, int x1, int y, int color) {
        int textWidth = font.width(text);
        int boxWidth = x1 - x0;
        if (textWidth <= boxWidth) {
            graphics.drawString(font, text, x0, y, color, false);
            return;
        }
        int overflow = textWidth - boxWidth;
        double seconds = (Util.getMillis() - openTime) / 1000.0;
        double period = Math.max(overflow * 0.5, 3.0);
        double phase = Math.sin((Math.PI / 2.0) * Math.cos(Math.PI * 2.0 * seconds / period)) / 2.0 + 0.5;
        int offset = (int) Math.round(phase * overflow);
        graphics.enableScissor(x0, y - 1, x1, y + 10);
        graphics.drawString(font, text, x0 - offset, y, color, false);
        graphics.disableScissor();
    }

    private Component subtitle(@Nullable DeedCategory deed) {
        boolean attuned = OcleItemData.getBoolean(stack, RandomAttributes.NBT_ATTUNED);
        int level = OcleItemData.getInt(stack, RandomAttributes.NBT_ITEM_LEVEL);
        Component progress = attuned
                ? Component.translatable("tooltip.randomattributes.attuned").withStyle(ChatFormatting.GOLD)
                : Component.translatable("tooltip.randomattributes.detail_level", level);
        Component deedPart = deed == null ? Component.empty()
                : Component.literal("  " + deed.symbol() + " ").withStyle(deed.color())
                        .append(Component.translatable("tooltip.randomattributes.deed." + deed.key()));
        return Component.empty().append(progress).append(deedPart);
    }

    private void renderSpinningItem(GuiGraphics graphics, int cx, int cy, float elapsed) {
        float intro = Math.min(1.0f, elapsed / 0.4f);
        float ease = 1.0f - (1.0f - intro) * (1.0f - intro) * (1.0f - intro);
        float scale = 8.0f + (52.0f - 8.0f) * ease;
        float spin = elapsed * 22.0f;

        graphics.flush();
        Lighting.setupFor3DItems();

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 240.0);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(18.0f));
        pose.mulPose(Axis.YP.rotationDegrees(spin));

        MultiBufferSource.BufferSource buffer = graphics.bufferSource();
        minecraft.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, 0x00F000F0, OverlayTexture.NO_OVERLAY, pose, buffer, minecraft.level, 0);
        buffer.endBatch();

        pose.popPose();
        Lighting.setupForFlatItems();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0 && inventoryIndex >= 0) {
            PacketDistributor.sendToServer(new ReforgePayload(inventoryIndex, hovered));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeybinds.OPEN_DETAILS.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
