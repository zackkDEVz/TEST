package com.videogameds.client.apps;

import com.videogameds.client.*;
import com.videogameds.net.ModNetwork;
import com.videogameds.net.PictoMessage;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Chat de desenho: 4 salas, desenho livre + teclado na tela, mensagens vao para todos os jogadores do servidor. */
public class PictoApp extends DsApp {
    private static final int BW = PictoMessage.BW, BH = PictoMessage.BH;
    private static final String[] KEYS = {"1234567890<", "qwertyuiop", "asdfghjkl", "zxcvbnm,.!?"};
    private static final int[] KEY_X0 = {7, 18, 29, 7};
    private static final String[] ROOM_NAMES = {"Sala A", "Sala B", "Sala C", "Sala D"};
    private static final int[] ROOM_COLS = {0xFF3FA55A, 0xFFE04848, 0xFFF0A020, 0xFF4A7BD0};

    private int room = -1, selRoom, scroll, tick, lastX = -1, lastY = -1;
    private boolean eraser, drawing;
    private String text = "";
    private final PixelCanvas canvas = new PixelCanvas(BW, BH);
    private final boolean[] bits = new boolean[BW * BH];
    private final UiBtn bPen, bEra, bClr, bSpace, bSend, bRooms;

    public PictoApp(DsScreen host) {
        super(host);
        canvas.fill(0xFFFFFFFF);
        bPen = new UiBtn("Lápis", 16, 122, 40, 14, () -> eraser = false);
        bEra = new UiBtn("Borracha", 58, 122, 46, 14, () -> eraser = true);
        bClr = new UiBtn("Limpar", 106, 122, 40, 14, this::clearCanvas);
        bSpace = new UiBtn("Espaço", 148, 122, 40, 14, () -> addChar(' '));
        bSend = new UiBtn("Enviar", 190, 122, 50, 14, this::send);
        bRooms = new UiBtn("Salas", 198, 2, 52, 14, () -> room = -1);
    }

    @Override public void tick() { tick++; }

    private void clearCanvas() {
        canvas.fill(0xFFFFFFFF);
        java.util.Arrays.fill(bits, false);
    }

    private void addChar(char c) { if (text.length() < 60) text += c; }

    private void send() {
        boolean any = false;
        for (boolean b : bits) if (b) { any = true; break; }
        String t = text.trim();
        if (!any && t.isEmpty()) return;
        byte[] bm = null;
        if (any) {
            bm = new byte[PictoMessage.BYTES];
            for (int i = 0; i < bits.length; i++) if (bits[i]) bm[i >> 3] |= (byte) (1 << (i & 7));
        }
        ModNetwork.CH.sendToServer(new PictoMessage(room, "", t, bm));
        clearCanvas();
        text = "";
        scroll = 0;
    }

    // ------------------------------------------------------------ desenho

    private static int msgHeight(PictoClient.Msg m) {
        return 12 + (m.text.isEmpty() ? 0 : 11) + (m.bmp != null ? 62 : 0) + 3;
    }

    @Override
    public void renderTop(GuiGraphics g) {
        Gfx.rect(g, 0, 0, 256, 192, 0xFFF7F3E8);
        Gfx.rect(g, 0, 0, 256, 14, room < 0 ? 0xFF4A7BD0 : ROOM_COLS[room]);
        Gfx.text(g, room < 0 ? "Chat de Desenho" : "Chat de Desenho - " + ROOM_NAMES[room], 6, 3, 0xFFFFFFFF);
        if (room < 0) {
            Gfx.ctext(g, "Escolha uma sala na tela de baixo.", 128, 80, 0xFF4A4A5A);
            Gfx.ctext(g, "Todos os jogadores do servidor", 128, 100, 0xFF7A7A8A);
            Gfx.ctext(g, "que tiverem o aparelho recebem.", 128, 112, 0xFF7A7A8A);
            return;
        }
        List<PictoClient.Msg> l = PictoClient.ROOMS.get(room);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, l.size() - 1)));
        int y = 190;
        for (int i = l.size() - 1 - scroll; i >= 0; i--) {
            PictoClient.Msg m = l.get(i);
            int h = msgHeight(m);
            y -= h;
            if (y < 16) break;
            int c = 0xFF000000 | ((m.sender.hashCode() * 0x9E3779B1) & 0x6F6F6F);
            Gfx.text(g, m.sender, 6, y + 1, c);
            int yy = y + 12;
            if (!m.text.isEmpty()) { Gfx.text(g, m.text, 8, yy, 0xFF202020); yy += 11; }
            if (m.bmp != null) {
                Gfx.border(g, 5, yy - 1, 170, 62, 0xFFB0A890);
                m.bmp.draw(g, 6, yy, 168, 60);
            }
        }
        if (l.isEmpty()) Gfx.ctext(g, "Nenhuma mensagem ainda. Desenhe algo!", 128, 90, 0xFF9A9AAA);
    }

    @Override
    public void renderBottom(GuiGraphics g, int mx, int my) {
        Gfx.rect(g, 0, 0, 256, 192, 0xFFE4E8F0);
        if (room < 0) {
            Gfx.ctext(g, "Salas", 128, 12, 0xFF2A3A5A);
            for (int i = 0; i < 4; i++) {
                int x = 16 + (i % 2) * 120, y = 36 + (i / 2) * 64;
                Gfx.round(g, x - (i == selRoom ? 2 : 0), y - (i == selRoom ? 2 : 0), 104 + (i == selRoom ? 4 : 0), 52 + (i == selRoom ? 4 : 0), 8, 0xFF2F80ED);
                Gfx.round(g, x, y, 104, 52, 8, ROOM_COLS[i]);
                Gfx.ctext(g, ROOM_NAMES[i], x + 52, y + 14, 0xFFFFFFFF);
                Gfx.ctext(g, PictoClient.ROOMS.get(i).size() + " mensagens", x + 52, y + 30, 0xFFF0F0F0);
            }
            return;
        }
        Gfx.text(g, ROOM_NAMES[room], 6, 5, 0xFF2A3A5A);
        bRooms.render(g);
        Gfx.rect(g, 15, 19, BW + 2, BH + 2, 0xFF555566);
        canvas.draw(g, 16, 20, BW, BH);
        Gfx.rect(g, 16, 104, 224, 14, 0xFFFFFFFF);
        Gfx.border(g, 16, 104, 224, 14, 0xFF555566);
        String shown = text.length() > 34 ? text.substring(text.length() - 34) : text;
        Gfx.text(g, shown + ((tick / 10) % 2 == 0 ? "_" : ""), 19, 107, 0xFF202020);
        bPen.on = !eraser; bEra.on = eraser;
        bPen.render(g); bEra.render(g); bClr.render(g); bSpace.render(g); bSend.render(g);
        for (int r = 0; r < KEYS.length; r++)
            for (int c = 0; c < KEYS[r].length(); c++) {
                int x = KEY_X0[r] + c * 22, y = 140 + r * 12;
                boolean hover = mx >= x && mx < x + 21 && my >= y && my < y + 11;
                Gfx.round(g, x, y, 21, 11, 2, hover ? 0xFFBFD8FF : 0xFFFFFFFF);
                Gfx.ctext(g, String.valueOf(KEYS[r].charAt(c)), x + 10, y + 2, 0xFF1A2540);
            }
    }

    // ------------------------------------------------------------ entrada

    @Override
    public boolean press(DsKey k) {
        if (room < 0) {
            switch (k) {
                case UP -> selRoom = (selRoom + 2) % 4;
                case DOWN -> selRoom = (selRoom + 2) % 4;
                case LEFT, RIGHT -> selRoom ^= 1;
                case A, START -> room = selRoom;
                case B -> host.goHome();
                default -> { return false; }
            }
            return true;
        }
        switch (k) {
            case UP -> scroll++;
            case DOWN -> scroll--;
            case START -> send();
            case X -> eraser = !eraser;
            case Y -> clearCanvas();
            case B -> room = -1;
            default -> { return false; }
        }
        return true;
    }

    private void paint(int cx, int cy) {
        int r = eraser ? 3 : 1;
        for (int dy = -r; dy <= r; dy++)
            for (int dx = -r; dx <= r; dx++) {
                int x = cx + dx, y = cy + dy;
                if (x < 0 || y < 0 || x >= BW || y >= BH) continue;
                bits[y * BW + x] = !eraser;
                canvas.set(x, y, eraser ? 0xFFFFFFFF : 0xFF202020);
            }
    }

    private void line(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx - dy;
        while (true) {
            paint(x0, y0);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx) { err += dx; y0 += sy; }
        }
    }

    @Override
    public boolean touchDown(double x, double y) {
        if (room < 0) {
            for (int i = 0; i < 4; i++) {
                int bx = 16 + (i % 2) * 120, by = 36 + (i / 2) * 64;
                if (x >= bx && x < bx + 104 && y >= by && y < by + 52) { selRoom = i; room = i; return false; }
            }
            return false;
        }
        if (bRooms.click(x, y) || bPen.click(x, y) || bEra.click(x, y) || bClr.click(x, y)
                || bSpace.click(x, y) || bSend.click(x, y)) return false;
        for (int r = 0; r < KEYS.length; r++)
            for (int c = 0; c < KEYS[r].length(); c++) {
                int kx = KEY_X0[r] + c * 22, ky = 140 + r * 12;
                if (x >= kx && x < kx + 21 && y >= ky && y < ky + 11) {
                    char ch = KEYS[r].charAt(c);
                    if (ch == '<') { if (!text.isEmpty()) text = text.substring(0, text.length() - 1); }
                    else addChar(ch);
                    return false;
                }
            }
        if (x >= 16 && x < 16 + BW && y >= 20 && y < 20 + BH) {
            drawing = true;
            lastX = (int) x - 16; lastY = (int) y - 20;
            paint(lastX, lastY);
            return true;
        }
        return false;
    }

    @Override
    public void touchDrag(double x, double y) {
        if (!drawing) return;
        int cx = Math.max(0, Math.min(BW - 1, (int) x - 16)), cy = Math.max(0, Math.min(BH - 1, (int) y - 20));
        line(lastX, lastY, cx, cy);
        lastX = cx; lastY = cy;
    }

    @Override public void touchUp(double x, double y) { drawing = false; }

    @Override public void close() { canvas.close(); }
}
