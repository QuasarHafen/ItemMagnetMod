package de.finn.itemmagnetmod2;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

/** Eigene Data Component fuer den An/Aus-Zustand (statt CUSTOM_DATA/NBT). */
public final class ModComponents {
    public static final DataComponentType<Boolean> MAGNET_ACTIVE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ItemMagnetMod2.id("magnet_active"),
            DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    private ModComponents() {}

    public static void init() {
        // Laedt die Klasse, damit die Komponente registriert wird
    }
}
