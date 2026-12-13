package com.videogameds.client;

import com.videogameds.DsColor;
import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openScreen(DsColor color) {
        Minecraft.getInstance().setScreen(new DsScreen(color));
    }
}
