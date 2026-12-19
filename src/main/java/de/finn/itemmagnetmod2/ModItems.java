package de.finn.itemmagnetmod2;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final ResourceKey<Item> ITEM_MAGNET_KEY =
            ResourceKey.create(Registries.ITEM, ItemMagnetMod2.id("item_magnet"));

    public static final Item ITEM_MAGNET = Registry.register(
            BuiltInRegistries.ITEM,
            ITEM_MAGNET_KEY,
            new MagnetItem(new Item.Properties().setId(ITEM_MAGNET_KEY).stacksTo(1)));

    private ModItems() {}

    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.accept(ITEM_MAGNET));
    }
}
