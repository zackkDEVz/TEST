package com.videogameds.client.apps;

import com.videogameds.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Menu principal (tela de icones). */
public class HomeApp extends DsApp {
    // Troque os nomes aqui se quiser outros.
    static final String[] NAMES = {"Câmera", "Chat de Desenho", "Flipbook", "Sobre"};
    static final int[] COLS = {0xFFE04848, 0xFF3FA55A, 0xFFF0A020, 0xFF4A7BD0};
    private int sel = 0, t;

    public HomeApp(DsScreen host) { super(host); }

    @Override public void tick() { t++; }

    @Override
    public void renderTop(GuiGraphics g) {
        g.fillGradient(0, 0, 256, 192, 0xFFBFE3FF, 0xFFF4FAFF);
        for (int i = 0; i < 12; i++) Gfx.rect(g, ((i * 40 + t / 2) % 300) - 30, 0, 14, 192, 0x18FFFFFF);
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        g.pose().pushPose();
        g.pose().translate(128, 40, 0);
        g.pose().scale(4f, 4f, 1f);
        Gfx.ctext(g, time, 0, 0, 0xFF2A4A7A);
        g.pose().popPose();
        long day = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getDayTime() / 24000L : 0;
        Gfx.ctext(g, "Dia " + (day + 1) + " de Minecraft", 128, 82, 0xFF4A6A9A);
        Gfx.round(g, 28, 110, 200, 40, 8, 0xCCFFFFFF);
        Gfx.ctext(g, NAMES[sel], 128, 126, 0xFF1A2A4A);
        Gfx.ctext(g, "videogame DS", 128, 176, 0xFF6A8ABA);
    }

    @Override
    public void renderBottom(GuiGraphics g, int mx, int my) {
        g.fillGradient(0, 0, 256, 192, 0xFFF6F8FC, 0xFFDDE5F2);
        Gfx.ctext(g, "Toque num ícone ou use A / D + espaço", 128, 14, 0xFF5A6A8A);
        for (int i = 0; i < 4; i++) {
            int x = 4 + i * 64, y = 56 + (i == sel ? (int) Math.round(Math.sin(t / 5.0) * 2) : 0);
            if (i == sel) Gfx.round(g, x - 3, y - 3, 62, 62, 9, 0xFF2F80ED);
            Gfx.round(g, x, y, 56, 56, 8, COLS[i]);
            icon(g, i, x, y);
            Gfx.ctext(g, i == 1 ? "Chat" : NAMES[i], x + 28, 124, 0xFF1A2A4A);
        }
    }

    private void icon(GuiGraphics g, int i, int x, int y) {
        int w = 0xFFFFFFFF;
        switch (i) {
            case 0 -> {
                Gfx.round(g, x + 9, y + 18, 38, 26, 5, w);
                Gfx.rect(g, x + 18, y + 14, 14, 6, w);
                Gfx.circle(g, x + 28, y + 31, 9, 0xFF303844);
                Gfx.circle(g, x + 28, y + 31, 5, 0xFF5AA0FF);
            }
            case 1 -> {
                Gfx.round(g, x + 8, y + 12, 40, 26, 7, w);
                Gfx.rect(g, x + 14, y + 36, 6, 8, w);
                Gfx.rect(g, x + 16, y + 20, 22, 3, 0xFF3FA55A);
                Gfx.rect(g, x + 16, y + 27, 14, 3, 0xFF3FA55A);
            }
            case 2 -> {
                Gfx.rect(g, x + 14, y + 12, 30, 30, 0xCCFFFFFF);
                Gfx.rect(g, x + 11, y + 15, 30, 30, 0xEEFFFFFF);
                Gfx.rect(g, x + 8, y + 18, 30, 30, w);
                Gfx.circle(g, x + 23, y + 33, 6, 0xFFF0A020);
            }
            default -> {
                Gfx.circle(g, x + 28, y + 28, 18, w);
                Gfx.rect(g, x + 26, y + 26, 5, 13, 0xFF4A7BD0);
                Gfx.rect(g, x + 26, y + 18, 5, 5, 0xFF4A7BD0);
            }
        }
    }

    private void launch(int i) {
        switch (i) {
            case 0 -> host.openApp(new CameraApp(host));
            case 1 -> host.openApp(new PictoApp(host));
            case 2 -> host.openApp(new FlipApp(host));
            default -> host.openApp(new AboutApp(host));
        }
    }

    @Override
    public boolean press(DsKey k) {
        switch (k) {
            case LEFT, L -> sel = (sel + 3) % 4;
            case RIGHT, R -> sel = (sel + 1) % 4;
            case A, START -> launch(sel);
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean touchDown(double x, double y) {
        for (int i = 0; i < 4; i++) {
            int tx = 4 + i * 64;
            if (x >= tx && x < tx + 56 && y >= 56 && y < 112) { sel = i; launch(i); return false; }
        }
        return false;
    }
}
