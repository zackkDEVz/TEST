package com.videogameds.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.videogameds.DsColor;
import com.videogameds.client.apps.HomeApp;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;

/** Carcaca do aparelho + roteamento de entrada. WASD = direcional, Q/E = L/R, mouse = ABXY e toque. */
public class DsScreen extends Screen {
    public static final int W = 352, H = 456, SW = 256, SH = 192;
    public static final int TX = 48, TY = 16, BX = 48, BY = 248;

    public final DsColor color;
    private DsApp app;
    private float s = 1, ox, oy;
    private boolean dragging;
    private final Map<DsKey, Integer> flash = new EnumMap<>(DsKey.class);

    public DsScreen(DsColor color) {
        super(Component.literal("Videogame DS"));
        this.color = color;
    }

    @Override
    protected void init() { if (app == null) app = new HomeApp(this); }

    public void openApp(DsApp a) { if (app != null) app.close(); app = a; dragging = false; }
    public void goHome() { openApp(new HomeApp(this)); }

    @Override public boolean isPauseScreen() { return false; }

    private void layout() {
        s = Math.min(height / (H + 12f), width / (W + 8f));
        ox = (width - W * s) / 2f;
        oy = (height - H * s) / 2f;
    }

    @Override
    public void tick() {
        app.tick();
        flash.replaceAll((k, v) -> v - 1);
        flash.values().removeIf(v -> v <= 0);
    }

    @Override
    public void removed() { if (app != null) app.close(); }

    // ------------------------------------------------------------------ entrada

    private void fire(DsKey k) { flash.put(k, 4); app.press(k); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        DsKey k = switch (key) {
            case GLFW.GLFW_KEY_W -> DsKey.UP;
            case GLFW.GLFW_KEY_S -> DsKey.DOWN;
            case GLFW.GLFW_KEY_A -> DsKey.LEFT;
            case GLFW.GLFW_KEY_D -> DsKey.RIGHT;
            case GLFW.GLFW_KEY_Q -> DsKey.L;
            case GLFW.GLFW_KEY_E -> DsKey.R;
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> DsKey.START;
            case GLFW.GLFW_KEY_TAB -> DsKey.SELECT;
            case GLFW.GLFW_KEY_SPACE -> DsKey.A;
            case GLFW.GLFW_KEY_BACKSPACE -> DsKey.B;
            default -> null;
        };
        if (k != null) { fire(k); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private static boolean in(double x, double y, int rx, int ry, int rw, int rh) {
        return x >= rx && x < rx + rw && y >= ry && y < ry + rh;
    }

    private static boolean near(double x, double y, int cx, int cy, int r) {
        return (x - cx) * (x - cx) + (y - cy) * (y - cy) <= r * r;
    }

    private DsKey hitKey(double x, double y) {
        double dx = x - 24, dy = y - 350;
        if (Math.abs(dx) <= 20 && Math.abs(dy) <= 20) {
            if (Math.abs(dx) <= 7 && dy < -6) return DsKey.UP;
            if (Math.abs(dx) <= 7 && dy > 6) return DsKey.DOWN;
            if (Math.abs(dy) <= 7 && dx < -6) return DsKey.LEFT;
            if (Math.abs(dy) <= 7 && dx > 6) return DsKey.RIGHT;
        }
        if (near(x, y, 342, 350, 8)) return DsKey.A;
        if (near(x, y, 328, 364, 8)) return DsKey.B;
        if (near(x, y, 328, 336, 8)) return DsKey.X;
        if (near(x, y, 314, 350, 8)) return DsKey.Y;
        if (in(x, y, 6, 234, 40, 10)) return DsKey.L;
        if (in(x, y, 306, 234, 40, 10)) return DsKey.R;
        if (in(x, y, 200, 442, 30, 10)) return DsKey.SELECT;
        if (in(x, y, 238, 442, 30, 10)) return DsKey.START;
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        layout();
        double x = (mx - ox) / s, y = (my - oy) / s;
        DsKey k = hitKey(x, y);
        if (k != null) { fire(k); return true; }
        if (in(x, y, BX, BY, SW, SH)) { dragging = app.touchDown(x - BX, y - BY); return true; }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double ddx, double ddy) {
        if (!dragging) return super.mouseDragged(mx, my, btn, ddx, ddy);
        double x = Math.max(0, Math.min(SW - 1, (mx - ox) / s - BX));
        double y = Math.max(0, Math.min(SH - 1, (my - oy) / s - BY));
        app.touchDrag(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (dragging) {
            dragging = false;
            app.touchUp((mx - ox) / s - BX, (my - oy) / s - BY);
            return true;
        }
        return super.mouseReleased(mx, my, btn);
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        layout();
        app.preRender();
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(ox, oy, 0);
        ps.scale(s, s, 1f);
        drawShell(g);

        Gfx.rect(g, TX, TY, SW, SH, 0xFF000000);
        ps.pushPose(); ps.translate(TX, TY, 0);
        app.renderTop(g);
        ps.popPose();

        Gfx.rect(g, BX, BY, SW, SH, 0xFF000000);
        ps.pushPose(); ps.translate(BX, BY, 0);
        app.renderBottom(g, (int) ((mx - ox) / s) - BX, (int) ((my - oy) / s) - BY);
        ps.popPose();

        drawControls(g);
        ps.popPose();
    }

    private void drawShell(GuiGraphics g) {
        int body = color.body, shade = color.shade, light = color.light;
        // dobradica
        Gfx.rect(g, 24, 222, W - 48, 12, shade);
        Gfx.rect(g, 24, 226, W - 48, 3, light);
        // tampa
        Gfx.round(g, 0, 0, W, 226, 18, shade);
        Gfx.round(g, 2, 2, W - 4, 222, 16, body);
        Gfx.rect(g, 14, 3, W - 28, 2, light);
        Gfx.round(g, TX - 8, TY - 8, SW + 16, SH + 16, 6, 0xFF08080A);
        Gfx.circle(g, W / 2, 8, 3, 0xFF050507);
        Gfx.circle(g, W / 2, 8, 1, 0xFF2A3A66);
        // corpo
        Gfx.round(g, 0, 230, W, 226, 18, shade);
        Gfx.round(g, 2, 232, W - 4, 222, 16, body);
        Gfx.round(g, BX - 8, BY - 8, SW + 16, SH + 16, 6, 0xFF08080A);
        Gfx.rect(g, 14, 452, W - 28, 1, shade);
        Gfx.circle(g, 14, 425, 2, 0xFF3CDC5A);
        Gfx.text(g, "videogame DS", 52, 443, color.text);
    }

    private boolean lit(DsKey k) { return flash.containsKey(k); }

    private void drawControls(GuiGraphics g) {
        int pad = color.pad, hi = 0xFF6AA0FF;
        // direcional
        Gfx.rect(g, 17, 330, 14, 40, lit(DsKey.UP) || lit(DsKey.DOWN) ? hi : pad);
        Gfx.rect(g, 4, 343, 40, 14, lit(DsKey.LEFT) || lit(DsKey.RIGHT) ? hi : pad);
        Gfx.rect(g, 17, 343, 14, 14, pad);
        if (lit(DsKey.UP)) Gfx.rect(g, 17, 330, 14, 13, hi);
        // botoes de face
        face(g, 342, 350, "A", DsKey.A);
        face(g, 328, 364, "B", DsKey.B);
        face(g, 328, 336, "X", DsKey.X);
        face(g, 314, 350, "Y", DsKey.Y);
        // ombros
        shoulder(g, 6, 234, "L (Q)", DsKey.L);
        shoulder(g, 306, 234, "R (E)", DsKey.R);
        // start / select
        pill(g, 200, 442, "SEL", DsKey.SELECT);
        pill(g, 238, 442, "START", DsKey.START);
    }

    private void face(GuiGraphics g, int cx, int cy, String label, DsKey k) {
        Gfx.circle(g, cx, cy, 8, color.shade);
        Gfx.circle(g, cx, cy, 7, lit(k) ? 0xFF6AA0FF : color.pad);
        Gfx.ctext(g, label, cx, cy - 4, lit(k) ? 0xFFFFFFFF : color == DsColor.WHITE ? 0xFFFFFFFF : 0xFFB0B4C8);
    }

    private void shoulder(GuiGraphics g, int x, int y, String label, DsKey k) {
        Gfx.round(g, x, y, 40, 10, 4, lit(k) ? 0xFF6AA0FF : color.pad);
        Gfx.ctext(g, label, x + 20, y + 1, color == DsColor.WHITE ? 0xFFFFFFFF : 0xFFB0B4C8);
    }

    private void pill(GuiGraphics g, int x, int y, String label, DsKey k) {
        Gfx.round(g, x, y, 30, 10, 4, lit(k) ? 0xFF6AA0FF : color.pad);
        g.pose().pushPose();
        g.pose().translate(x + 15, y + 2, 0);
        g.pose().scale(0.75f, 0.75f, 1f);
        Gfx.ctext(g, label, 0, 0, color == DsColor.WHITE ? 0xFFFFFFFF : 0xFFB0B4C8);
        g.pose().popPose();
    }
}
