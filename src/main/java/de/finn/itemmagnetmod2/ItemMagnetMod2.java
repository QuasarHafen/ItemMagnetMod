package de.finn.itemmagnetmod2;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemMagnetMod2 implements ModInitializer {
    public static final String MOD_ID = "itemmagnetmod2";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MagnetConfig.load();
        ModComponents.init();
        ModItems.init();
        LOGGER.info("Item Magnet Mod 2 geladen (Reichweite {} Bloecke)", MagnetConfig.get().range);
    }
}
