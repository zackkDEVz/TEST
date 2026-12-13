package com.videogameds.client;

import net.minecraft.client.gui.GuiGraphics;

public class UiBtn {
    public int x, y, w, h;
    public String label;
    public Runnable action;
    public boolean on;

    public UiBtn(String label, int x, int y, int w, int h, Runnable action) {
        this.label = label; this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
    }

    public boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    public boolean click(double mx, double my) {
        if (hit(mx, my)) { action.run(); return true; }
        return false;
    }

    public void render(GuiGraphics g) {
        Gfx.round(g, x, y, w, h, 3, on ? 0xFF1F5FBF : 0xFF6A7A99);
        Gfx.round(g, x + 1, y + 1, w - 2, h - 2, 3, on ? 0xFF3C8DFF : 0xFFEAF0FA);
        Gfx.ctext(g, label, x + w / 2, y + (h - 8) / 2, on ? 0xFFFFFFFF : 0xFF1A2540);
    }
}
