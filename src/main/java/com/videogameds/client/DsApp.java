package com.videogameds.client;

import net.minecraft.client.gui.GuiGraphics;

/** Um aplicativo do aparelho. Coordenadas de cada tela: 0..255 x 0..191. */
public abstract class DsApp {
    protected final DsScreen host;

    protected DsApp(DsScreen host) { this.host = host; }

    /** Chamado antes de qualquer desenho do aparelho (o mundo ja esta no framebuffer). */
    public void preRender() {}
    public void tick() {}
    public abstract void renderTop(GuiGraphics g);
    public abstract void renderBottom(GuiGraphics g, int mx, int my);
    public boolean press(DsKey k) { return false; }
    /** Retorne true para receber os eventos de arrastar/soltar. */
    public boolean touchDown(double x, double y) { return false; }
    public void touchDrag(double x, double y) {}
    public void touchUp(double x, double y) {}
    public void close() {}
}
