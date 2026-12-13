package com.videogameds.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/** Imagem editavel na GPU. Cores em ABGR (formato do NativeImage). */
public class PixelCanvas {
    public final int w, h;
    public final NativeImage img;
    private final DynamicTexture tex;
    private final ResourceLocation id;
    private boolean dirty = true;

    public PixelCanvas(int w, int h) {
        this.w = w; this.h = h;
        img = new NativeImage(w, h, true);
        tex = new DynamicTexture(img);
        id = Minecraft.getInstance().getTextureManager().register("videogameds_canvas", tex);
    }

    public void fill(int abgr) { img.fillRect(0, 0, w, h, abgr); dirty = true; }

    public void set(int x, int y, int abgr) {
        if (x < 0 || y < 0 || x >= w || y >= h) return;
        img.setPixelRGBA(x, y, abgr);
        dirty = true;
    }

    public void markDirty() { dirty = true; }

    public void draw(GuiGraphics g, int x, int y, int dw, int dh) {
        if (dirty) { tex.upload(); dirty = false; }
        g.flush();
        g.blit(id, x, y, dw, dh, 0f, 0f, w, h, w, h);
    }

    public void close() { Minecraft.getInstance().getTextureManager().release(id); }
}
