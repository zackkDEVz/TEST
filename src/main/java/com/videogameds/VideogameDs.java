package com.videogameds;

import com.videogameds.net.ModNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VideogameDs.MODID)
public class VideogameDs {
    public static final String MODID = "videogameds";

    public VideogameDs() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        ModNetwork.register();
    }
}
