package com.videogameds.client.apps;

import com.videogameds.client.*;
import net.minecraft.client.gui.GuiGraphics;

public class AboutApp extends DsApp {
    public AboutApp(DsScreen host) { super(host); }

    @Override
    public void renderTop(GuiGraphics g) {
        g.fillGradient(0, 0, 256, 192, 0xFF2A4A8A, 0xFF101A38);
        Gfx.ctext(g, "videogame DS", 128, 70, 0xFFFFFFFF);
        Gfx.ctext(g, "versão 0.1.0 · Minecraft 1.20.1", 128, 90, 0xFFB0C4F0);
    }

    @Override
    public void renderBottom(GuiGraphics g, int mx, int my) {
        Gfx.rect(g, 0, 0, 256, 192, 0xFFF4F6FA);
        String[] l = {"Controles", "", "W A S D  = direcional", "Q / E  = botões L / R", "Mouse  = A B X Y e toque",
                "Espaço = A    Backspace = B", "Enter = Start    Tab = Select", "", "B (ou Backspace) volta ao menu"};
        for (int i = 0; i < l.length; i++) Gfx.text(g, l[i], 20, 20 + i * 14, i == 0 ? 0xFF2F5FBF : 0xFF1A2540);
    }

    @Override
    public boolean press(DsKey k) {
        if (k == DsKey.B) { host.goHome(); return true; }
        return false;
    }
}
