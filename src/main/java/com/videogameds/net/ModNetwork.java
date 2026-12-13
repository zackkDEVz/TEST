package com.videogameds.net;

import com.videogameds.VideogameDs;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(VideogameDs.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CH.registerMessage(0, PictoMessage.class, PictoMessage::encode, PictoMessage::decode, PictoMessage::handle);
    }
}
