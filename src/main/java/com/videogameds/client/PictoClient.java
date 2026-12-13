package com.videogameds.client;

import com.videogameds.net.PictoMessage;

import java.util.ArrayList;
import java.util.List;

/** Mensagens recebidas do chat de desenho (4 salas), guardadas so no cliente. */
public class PictoClient {
    public static class Msg {
        public final String sender, text;
        public final PixelCanvas bmp;
        Msg(String s, String t, PixelCanvas b) { sender = s; text = t; bmp = b; }
    }

    public static final List<List<Msg>> ROOMS = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

    public static void receive(PictoMessage m) {
        if (m.room < 0 || m.room > 3) return;
        PixelCanvas bmp = null;
        if (m.bitmap != null) {
            bmp = new PixelCanvas(PictoMessage.BW, PictoMessage.BH);
            bmp.fill(0xFFFFFFFF);
            for (int i = 0; i < PictoMessage.BW * PictoMessage.BH; i++) {
                if ((m.bitmap[i >> 3] & (1 << (i & 7))) != 0)
                    bmp.img.setPixelRGBA(i % PictoMessage.BW, i / PictoMessage.BW, 0xFF202020);
            }
            bmp.markDirty();
        }
        List<Msg> l = ROOMS.get(m.room);
        l.add(new Msg(m.sender, m.text, bmp));
        while (l.size() > 30) {
            Msg old = l.remove(0);
            if (old.bmp != null) old.bmp.close();
        }
    }
}
