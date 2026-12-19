package com.finn.itemmagnet;

import com.finn.itemmagnet.compat.EntitySync;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.function.Consumer;

public class MagnetItem extends Item {

    public static final double REICHWEITE = 6.0;      // Radius in Blöcken
    public static final double GESCHWINDIGKEIT = 0.25; // Blöcke pro Tick

    public MagnetItem(Properties properties) {
        super(properties);
    }

    // Wird 20-mal pro Sekunde aufgerufen, solange das Item im Inventar liegt.
    // Seit den neuen Versionen nur noch auf dem Server, daher direkt ServerLevel.
    // slot ist MAINHAND/OFFHAND, wenn der Magnet in der Hand ist, sonst null.
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        boolean inHand = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;

        if (inHand && entity instanceof Player player && !player.isSpectator()) {

            // Eine unsichtbare Box um den Spieler herum
            AABB suchBox = player.getBoundingBox().inflate(REICHWEITE);

            // Alle Items auf dem Boden innerhalb dieser Box finden
            List<ItemEntity> gefundeneItems = level.getEntitiesOfClass(ItemEntity.class, suchBox);

            // Zielposition (Hüfthöhe des Spielers)
            Vec3 spielerPos = player.position().add(0, 0.5, 0);

            for (ItemEntity itemEntity : gefundeneItems) {
                // Nur anziehen, wenn das Item existiert und das PickUp-Delay vorbei ist
                if (itemEntity.isAlive() && !itemEntity.hasPickUpDelay()) {

                    Vec3 abstand = spielerPos.subtract(itemEntity.position());
                    // Liegt das Item schon am Spieler, nicht mehr ziehen (sonst Division durch 0)
                    if (abstand.lengthSqr() < 0.25) continue;

                    itemEntity.setDeltaMovement(abstand.normalize().scale(GESCHWINDIGKEIT));
                    EntitySync.syncVelocity(itemEntity); // Bewegung sofort an die Clients schicken
                }
            }
        }
        super.inventoryTick(stack, level, entity, slot);
    }

    // Text, der beim Drüberfahren mit der Maus erscheint
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.itemmagnet.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.itemmagnet.range", (int) REICHWEITE)
                .withStyle(ChatFormatting.BLUE));
        tooltip.accept(Component.translatable("tooltip.itemmagnet.hint")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
