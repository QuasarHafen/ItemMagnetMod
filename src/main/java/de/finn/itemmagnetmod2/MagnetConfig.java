package de.finn.itemmagnetmod2;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Einstellungen in config/itemmagnetmod2.json. Fehlt die Datei, wird sie mit
 * Standardwerten angelegt. Auf dem Server gilt die Server-Config.
 */
public final class MagnetConfig {
    /** Reichweite in Bloecken. */
    public double range = 6.0;
    /** Geschwindigkeit, mit der Items zum Spieler fliegen (Bloecke pro Tick). */
    public double strength = 0.35;
    /** true = wirkt nur in Haupt- oder Nebenhand, false = ueberall im Inventar. */
    public boolean onlyInHand = true;
    /** Beim Schleichen pausiert der Magnet (praktisch zum Wegwerfen von Items). */
    public boolean pauseWhileSneaking = true;
    /** Partikel an angezogenen Items anzeigen. */
    public boolean particles = true;
    /** Hoechstens so viele Items pro Tick anziehen. */
    public int maxItemsPerTick = 32;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static MagnetConfig instance = new MagnetConfig();

    public static MagnetConfig get() {
        return instance;
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(ItemMagnetMod2.MOD_ID + ".json");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    MagnetConfig loaded = GSON.fromJson(reader, MagnetConfig.class);
                    if (loaded != null) instance = loaded;
                }
            }
            instance.sanitize();
            // Immer zurueckschreiben, damit neue Optionen in der Datei auftauchen
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException | RuntimeException e) {
            ItemMagnetMod2.LOGGER.error("Konnte {} nicht laden, nutze Standardwerte", file, e);
            instance = new MagnetConfig();
        }
    }

    private void sanitize() {
        range = Math.clamp(range, 1.0, 32.0);
        strength = Math.clamp(strength, 0.05, 2.0);
        maxItemsPerTick = Math.clamp(maxItemsPerTick, 1, 512);
    }
}
