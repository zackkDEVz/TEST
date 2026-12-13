package com.videogameds.client.apps;

import com.videogameds.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Flipbook: animacao quadro a quadro 240x144 com cama de cebola. Salva em videogameds/flipbook.fnb ao sair. */
public class FlipApp extends DsApp {
    private static final int FW = 240, FH = 144, MAXF = 99;
    private static final int[] PAL = {0xFFFFFFFF, 0xFF000000, 0xFF2020E0, 0xFFE04020}; // ABGR
    private static final int ONION = 0xFFD9D9D9;

    private final List<byte[]> frames = new ArrayList<>();
    private int cur, color = 1, size = 1, playTick, lastX = -1, lastY = -1, msgT;
    private boolean eraser, playing, drawing;
    private String msg = "";
    private final PixelCanvas edit = new PixelCanvas(FW, FH), view = new PixelCanvas(FW, FH);
    private final List<UiBtn> btns = new ArrayList<>();
    private UiBtn bPen, bEra, bBlack, bRed, bBlue, bSize, bPlay;

    public FlipApp(DsScreen host) {
        super(host);
        load();
        if (frames.isEmpty()) frames.add(new byte[FW * FH]);
        bPen = add("Lápis", 8, 154, 34, 14, () -> eraser = false);
        bEra = add("Borr.", 44, 154, 34, 14, () -> eraser = true);
        bBlack = add("Preto", 80, 154, 30, 14, () -> { color = 1; eraser = false; });
        bRed = add("Verm.", 112, 154, 30, 14, () -> { color = 2; eraser = false; });
        bBlue = add("Azul", 144, 154, 28, 14, () -> { color = 3; eraser = false; });
        bSize = add("Fino", 174, 154, 32, 14, () -> size = size == 1 ? 3 : 1);
        add("Salvar", 208, 154, 40, 14, this::save);
        add("<", 8, 172, 22, 14, () -> step(-1, false));
        add(">", 32, 172, 22, 14, () -> step(1, false));
        add("Novo", 120, 172, 34, 14, this::newFrame);
        add("Apagar", 156, 172, 40, 14, this::deleteFrame);
        bPlay = add("Play", 198, 172, 50, 14, () -> playing = !playing);
        repaint();
    }

    private UiBtn add(String l, int x, int y, int w, int h, Runnable r) {
        UiBtn b = new UiBtn(l, x, y, w, h, r);
        btns.add(b);
        return b;
    }

    // ------------------------------------------------------------ quadros

    private void repaint() {
        byte[] f = frames.get(cur), p = cur > 0 ? frames.get(cur - 1) : null;
        for (int i = 0; i < FW * FH; i++) {
            int v = f[i], x = i % FW, y = i / FW;
            edit.img.setPixelRGBA(x, y, v != 0 ? PAL[v] : (p != null && p[i] != 0 ? ONION : PAL[0]));
            view.img.setPixelRGBA(x, y, PAL[v]);
        }
        edit.markDirty();
        view.markDirty();
    }

    private void step(int d, boolean wrap) {
        int n = cur + d;
        if (wrap) n = (n + frames.size()) % frames.size();
        else n = Math.max(0, Math.min(frames.size() - 1, n));
        if (n != cur) { cur = n; repaint(); }
    }

    private void newFrame() {
        if (frames.size() >= MAXF) return;
        frames.add(cur + 1, new byte[FW * FH]);
        cur++;
        repaint();
    }

    private void deleteFrame() {
        if (frames.size() <= 1) { frames.set(0, new byte[FW * FH]); }
        else { frames.remove(cur); cur = Math.min(cur, frames.size() - 1); }
        repaint();
    }

    // ------------------------------------------------------------ desenho com o "lapis"

    private void put(int x, int y, int v) {
        if (x < 0 || y < 0 || x >= FW || y >= FH) return;
        byte[] f = frames.get(cur);
        int i = y * FW + x;
        f[i] = (byte) v;
        byte[] p = cur > 0 ? frames.get(cur - 1) : null;
        edit.set(x, y, v != 0 ? PAL[v] : (p != null && p[i] != 0 ? ONION : PAL[0]));
        view.set(x, y, PAL[v]);
    }

    private void dab(int cx, int cy) {
        int r = eraser ? 3 : (size == 1 ? 0 : 1);
        for (int dy = -r; dy <= r; dy++)
            for (int dx = -r; dx <= r; dx++) put(cx + dx, cy + dy, eraser ? 0 : color);
    }

    private void line(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx - dy;
        while (true) {
            dab(x0, y0);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx) { err += dx; y0 += sy; }
        }
    }

    // ------------------------------------------------------------ arquivo

    private File file() { return new File(Minecraft.getInstance().gameDirectory, "videogameds/flipbook.fnb"); }

    private void save() {
        try {
            File f = file();
            f.getParentFile().mkdirs();
            try (DataOutputStream o = new DataOutputStream(new GZIPOutputStream(new FileOutputStream(f)))) {
                o.writeInt(0xF11B0001);
                o.writeInt(frames.size());
                for (byte[] fr : frames) o.write(fr);
            }
            msg = "Salvo!"; msgT = 50;
        } catch (IOException e) { msg = "Erro ao salvar"; msgT = 50; }
    }

    private void load() {
        File f = file();
        if (!f.exists()) return;
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(new FileInputStream(f)))) {
            if (in.readInt() != 0xF11B0001) return;
            int n = Math.min(in.readInt(), MAXF);
            for (int i = 0; i < n; i++) {
                byte[] fr = new byte[FW * FH];
                in.readFully(fr);
                frames.add(fr);
            }
        } catch (IOException e) { frames.clear(); }
    }

    // ------------------------------------------------------------ app

    @Override
    public void tick() {
        if (msgT > 0) msgT--;
        if (playing && ++playTick % 3 == 0) step(1, true);
    }

    @Override
    public void renderTop(GuiGraphics g) {
        Gfx.rect(g, 0, 0, 256, 192, 0xFFEFE6D2);
        Gfx.text(g, "Flipbook  -  quadro " + (cur + 1) + "/" + frames.size() + (playing ? "  [play]" : ""), 8, 8, 0xFF5A4A2A);
        Gfx.border(g, 7, 23, FW + 2, FH + 2, 0xFF8A7A5A);
        view.draw(g, 8, 24, FW, FH);
        Gfx.ctext(g, "L/R: quadro   Start: play   A: novo quadro", 128, 176, 0xFF7A6A4A);
    }

    @Override
    public void renderBottom(GuiGraphics g, int mx, int my) {
        Gfx.rect(g, 0, 0, 256, 192, 0xFFD8DEE8);
        Gfx.border(g, 7, 5, FW + 2, FH + 2, 0xFF55607A);
        edit.draw(g, 8, 6, FW, FH);
        bPen.on = !eraser; bEra.on = eraser;
        bBlack.on = !eraser && color == 1; bRed.on = !eraser && color == 2; bBlue.on = !eraser && color == 3;
        bSize.label = size == 1 ? "Fino" : "Grosso";
        bPlay.label = playing ? "Parar" : "Play";
        for (UiBtn b : btns) b.render(g);
        Gfx.ctext(g, (cur + 1) + "/" + frames.size(), 87, 175, 0xFF1A2540);
        if (msgT > 0) Gfx.ctext(g, msg, 128, 143, 0xFF1F7A3A);
    }

    @Override
    public boolean press(DsKey k) {
        switch (k) {
            case LEFT, L -> step(-1, false);
            case RIGHT, R -> step(1, false);
            case START -> playing = !playing;
            case A -> newFrame();
            case X -> eraser = !eraser;
            case Y -> size = size == 1 ? 3 : 1;
            case SELECT -> save();
            case B -> host.goHome();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean touchDown(double x, double y) {
        for (UiBtn b : btns) if (b.click(x, y)) return false;
        if (x >= 8 && x < 8 + FW && y >= 6 && y < 6 + FH) {
            playing = false;
            drawing = true;
            lastX = (int) x - 8; lastY = (int) y - 6;
            dab(lastX, lastY);
            return true;
        }
        return false;
    }

    @Override
    public void touchDrag(double x, double y) {
        if (!drawing) return;
        int cx = Math.max(0, Math.min(FW - 1, (int) x - 8)), cy = Math.max(0, Math.min(FH - 1, (int) y - 6));
        line(lastX, lastY, cx, cy);
        lastX = cx; lastY = cy;
    }

    @Override public void touchUp(double x, double y) { drawing = false; }

    @Override
    public void close() {
        save();
        edit.close();
        view.close();
    }
}
