package com.videogameds;

/** Cores do aparelho (ARGB). */
public enum DsColor {
    BLACK(0xFF1E1E24, 0xFF0E0E12, 0xFF4E4E5C, 0xFF08080A, 0xFFE8E8F0),
    BLUE(0xFF2860C4, 0xFF143678, 0xFF78A8F0, 0xFF0C1F4A, 0xFFE8F0FF),
    WHITE(0xFFECECF0, 0xFFB6BAC8, 0xFFFFFFFF, 0xFF8A8FA0, 0xFF303040);

    public final int body, shade, light, pad, text;

    DsColor(int body, int shade, int light, int pad, int text) {
        this.body = body; this.shade = shade; this.light = light; this.pad = pad; this.text = text;
    }
}
