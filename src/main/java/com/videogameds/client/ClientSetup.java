package com.videogameds.client;

import com.videogameds.DsItem;
import com.videogameds.ModItems;
import com.videogameds.VideogameDs;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = VideogameDs.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            for (RegistryObject<Item> it : ModItems.ALL) {
                ItemProperties.register(it.get(), new ResourceLocation(VideogameDs.MODID, "anim"),
                        (stack, level, entity, seed) -> {
                            CompoundTag t = stack.getTag();
                            return t == null ? 0f : (float) (t.getInt(DsItem.ANIM) / 2);
                        });
            }
        });
    }
}
