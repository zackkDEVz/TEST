package com.videogameds.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class Gfx {
    private Gfx() {}

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int c) { g.fill(x, y, x + w, y + h, c); }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, c);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, c);
            g.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, c);
        }
    }

    public static void circle(GuiGraphics g, int cx, int cy, int r, int c) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
            g.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, c);
        }
    }

    public static void text(GuiGraphics g, String s, int x, int y, int c) {
        g.drawString(Minecraft.getInstance().font, s, x, y, c, false);
    }

    public static void ctext(GuiGraphics g, String s, int cx, int y, int c) {
        text(g, s, cx - Minecraft.getInstance().font.width(s) / 2, y, c);
    }

    public static void border(GuiGraphics g, int x, int y, int w, int h, int c) {
        rect(g, x, y, w, 1, c); rect(g, x, y + h - 1, w, 1, c);
        rect(g, x, y, 1, h, c); rect(g, x + w - 1, y, 1, h, c);
    }
}
