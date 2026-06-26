package com.ocle_42.randomattribute.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

public final class RainbowGlintVertexConsumer implements VertexConsumer {

    private final VertexConsumer delegate;
    private float x;
    private float y;
    private float z;

    public RainbowGlintVertexConsumer(VertexConsumer delegate) {
        this.delegate = delegate;
    }

    private int rainbow() {
        float hue = (float) ((System.currentTimeMillis() % 3600L) / 3600.0);
        hue += (x + y + z) * 0.6f;
        hue -= Mth.floor(hue);
        return Mth.hsvToRgb(hue, 0.8f, 1.0f);
    }

    @Override
    public VertexConsumer vertex(double px, double py, double pz) {
        this.x = (float) px;
        this.y = (float) py;
        this.z = (float) pz;
        delegate.vertex(px, py, pz);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        int rgb = rainbow();
        delegate.color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, alpha);
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        delegate.uv(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        delegate.overlayCoords(u, v);
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        delegate.uv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float nx, float ny, float nz) {
        delegate.normal(nx, ny, nz);
        return this;
    }

    @Override
    public void endVertex() {
        delegate.endVertex();
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        delegate.defaultColor(red, green, blue, alpha);
    }

    @Override
    public void unsetDefaultColor() {
        delegate.unsetDefaultColor();
    }
}
