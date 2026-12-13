package com.videogameds.client.apps;

import com.mojang.blaze3d.platform.NativeImage;
import com.videogameds.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/** Camera: o visor mostra o mundo do Minecraft; fotos 640x480 salvas em videogameds_photos/. */
public class CameraApp extends DsApp {
    private final PixelCanvas live = new PixelCanvas(256, 192);
    private PixelCanvas photo;
    private int frame, flash, msgT, gi;
    private boolean gallery, shootRequested;
    private String msg = "";
    private List<File> files = new ArrayList<>();
    private final UiBtn bAlbum, bExit, bPrev, bNext;

    public CameraApp(DsScreen host) {
        super(host);
        live.fill(0xFF000000);
        bAlbum = new UiBtn("Álbum", 8, 162, 70, 22, this::toggleGallery);
        bExit = new UiBtn("Sair", 178, 162, 70, 22, this::exit);
        bPrev = new UiBtn("<", 8, 100, 40, 22, () -> step(-1));
        bNext = new UiBtn(">", 208, 100, 40, 22, () -> step(1));
    }

    private File dir() { return new File(Minecraft.getInstance().gameDirectory, "videogameds_photos"); }

    private static void sample(NativeImage src, NativeImage dst) {
        int fw = src.getWidth(), fh = src.getHeight(), cw, ch;
        if (fw * 3 > fh * 4) { cw = fh * 4 / 3; ch = fh; } else { cw = fw; ch = fw * 3 / 4; }
        int cx = (fw - cw) / 2, cy = (fh - ch) / 2, dw = dst.getWidth(), dh = dst.getHeight();
        for (int y = 0; y < dh; y++)
            for (int x = 0; x < dw; x++)
                dst.setPixelRGBA(x, y, src.getPixelRGBA(cx + x * cw / dw, cy + y * ch / dh) | 0xFF000000);
    }

    @Override
    public void preRender() {
        if (gallery) return;
        boolean shoot = shootRequested;
        if (!shoot && frame++ % 2 != 0) return;
        try {
            NativeImage full = Screenshot.takeScreenshot(Minecraft.getInstance().getMainTarget());
            if (shoot) {
                shootRequested = false;
                NativeImage out = new NativeImage(640, 480, false);
                sample(full, out);
                File d = dir();
                d.mkdirs();
                File f = new File(d, "photo_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".png");
                out.writeToFile(f);
                out.close();
                flash = 8;
                msg = "Foto salva!"; msgT = 50;
            }
            sample(full, live.img);
            live.markDirty();
            full.close();
        } catch (IOException | RuntimeException e) {
            msg = "Erro na câmera"; msgT = 50;
        }
    }

    @Override
    public void tick() {
        if (flash > 0) flash--;
        if (msgT > 0) msgT--;
    }

    @Override
    public void renderTop(GuiGraphics g) {
        if (gallery && photo != null) photo.draw(g, 0, 0, 256, 192); else live.draw(g, 0, 0, 256, 192);
        int c = 0xCCFFFFFF;
        for (int[] p : new int[][]{{6, 6}, {244, 6}, {6, 180}, {244, 180}}) {
            Gfx.rect(g, p[0], p[1], 6, 1, c); Gfx.rect(g, p[0], p[1], 1, 6, c);
        }
        if (gallery && !files.isEmpty()) Gfx.text(g, (gi + 1) + " / " + files.size(), 8, 8, 0xFFFFFFFF);
        if (msgT > 0) Gfx.ctext(g, msg, 128, 176, 0xFFFFFF55);
        if (flash > 0) Gfx.rect(g, 0, 0, 256, 192, (Math.min(255, flash * 32) << 24) | 0xFFFFFF);
    }

    @Override
    public void renderBottom(GuiGraphics g, int mx, int my) {
        g.fillGradient(0, 0, 256, 192, 0xFFF4F6FA, 0xFFD5DDEB);
        if (!gallery) {
            Gfx.circle(g, 128, 86, 38, 0xFF8E9AB4);
            Gfx.circle(g, 128, 86, 34, 0xFFE23B3B);
            Gfx.ctext(g, "FOTO", 128, 82, 0xFFFFFFFF);
            Gfx.ctext(g, "A / L / R ou clique", 128, 138, 0xFF4A5A7A);
            bAlbum.label = "Álbum";
        } else {
            Gfx.ctext(g, files.isEmpty() ? "Sem fotos ainda" : files.get(gi).getName(), 128, 60, 0xFF2A3A5A);
            bPrev.render(g); bNext.render(g);
            bAlbum.label = "Câmera";
        }
        bAlbum.render(g); bExit.render(g);
    }

    private void toggleGallery() {
        if (gallery) { gallery = false; return; }
        File[] fs = dir().listFiles((d, n) -> n.endsWith(".png"));
        files = new ArrayList<>();
        if (fs != null) { Arrays.sort(fs); files.addAll(Arrays.asList(fs)); }
        gallery = true;
        gi = Math.max(0, files.size() - 1);
        loadPhoto();
    }

    private void step(int d) {
        if (files.isEmpty()) return;
        gi = (gi + d + files.size()) % files.size();
        loadPhoto();
    }

    private void loadPhoto() {
        if (files.isEmpty()) return;
        try (InputStream in = new FileInputStream(files.get(gi))) {
            NativeImage ni = NativeImage.read(in);
            if (photo == null) photo = new PixelCanvas(256, 192);
            sample(ni, photo.img);
            photo.markDirty();
            ni.close();
        } catch (IOException | RuntimeException e) { msg = "Erro ao abrir"; msgT = 50; }
    }

    private void exit() { host.goHome(); }

    private void shoot() {
        shootRequested = true;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }

    @Override
    public boolean press(DsKey k) {
        switch (k) {
            case A, L, R -> { if (!gallery) shoot(); else if (k == DsKey.L) step(-1); else if (k == DsKey.R) step(1); }
            case LEFT -> { if (gallery) step(-1); }
            case RIGHT -> { if (gallery) step(1); }
            case X -> toggleGallery();
            case B -> { if (gallery) gallery = false; else exit(); }
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean touchDown(double x, double y) {
        if (!gallery && Math.hypot(x - 128, y - 86) <= 38) { shoot(); return false; }
        if (gallery) { if (bPrev.click(x, y) || bNext.click(x, y)) return false; }
        if (bAlbum.click(x, y)) return false;
        bExit.click(x, y);
        return false;
    }

    @Override
    public void close() {
        live.close();
        if (photo != null) photo.close();
    }
}
