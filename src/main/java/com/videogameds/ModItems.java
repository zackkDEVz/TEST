package com.videogameds;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VideogameDs.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VideogameDs.MODID);
    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final RegistryObject<Item> DS_BLACK = reg("ds_black", DsColor.BLACK);
    public static final RegistryObject<Item> DS_BLUE = reg("ds_blue", DsColor.BLUE);
    public static final RegistryObject<Item> DS_WHITE = reg("ds_white", DsColor.WHITE);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.videogameds"))
                    .icon(() -> new ItemStack(DS_BLUE.get()))
                    .displayItems((params, out) -> {
                        out.accept(DS_BLACK.get());
                        out.accept(DS_BLUE.get());
                        out.accept(DS_WHITE.get());
                    }).build());

    private static RegistryObject<Item> reg(String name, DsColor color) {
        RegistryObject<Item> o = ITEMS.register(name, () -> new DsItem(new Item.Properties().stacksTo(1), color));
        ALL.add(o);
        return o;
    }
}
