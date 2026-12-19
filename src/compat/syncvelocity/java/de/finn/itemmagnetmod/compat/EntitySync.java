package de.finn.itemmagnetmod.compat;

import net.minecraft.world.entity.Entity;

/**
 * Sorgt dafuer, dass eine neue Geschwindigkeit sofort an die Clients geschickt wird.
 * Das Feld dafuer heisst je nach Minecraft-Version anders, deshalb gibt es diese Klasse
 * zweimal (src/compat/hurtmarked und src/compat/syncvelocity). Welche gebaut wird,
 * steht in versions/<mc>.properties unter "compat".
 */
public final class EntitySync {
    private EntitySync() {}

    public static void syncVelocity(Entity entity) {
        entity.syncVelocity = true;
    }
}
