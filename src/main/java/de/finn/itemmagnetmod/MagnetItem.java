package de.finn.itemmagnetmod;

import de.finn.itemmagnetmod.compat.EntitySync;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class MagnetItem extends Item {

    public MagnetItem(Properties properties) {
        super(properties);
    }

    // ---------- Zustand ----------

    public static boolean isActive(ItemStack stack) {
        return stack.getOrDefault(ModComponents.MAGNET_ACTIVE, false);
    }

    public static void setActive(ItemStack stack, boolean active) {
        stack.set(ModComponents.MAGNET_ACTIVE, active);
        // Leuchten wie verzaubert, solange der Magnet an ist
        if (active) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        } else {
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    // ---------- Rechtsklick: an/aus ----------

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            boolean nowActive = !isActive(stack);
            setActive(stack, nowActive);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    nowActive ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.PLAYERS, 0.6f, 1.6f);

            player.sendOverlayMessage(Component.translatable(nowActive
                            ? "message.itemmagnetmod2.on"
                            : "message.itemmagnetmod2.off")
                    .withStyle(nowActive ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }

    // ---------- Anziehen ----------

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if (!(owner instanceof Player player) || player.isSpectator() || !isActive(stack)) return;

        MagnetConfig cfg = MagnetConfig.get();
        // slot ist nur bei Haupt-/Nebenhand (und Ruestung) gesetzt, sonst null
        if (cfg.onlyInHand && slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) return;
        if (cfg.pauseWhileSneaking && player.isShiftKeyDown()) return;

        Vec3 target = player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
        double rangeSq = cfg.range * cfg.range;
        AABB box = player.getBoundingBox().inflate(cfg.range);

        // Items mit Aufheb-Verzoegerung (gerade weggeworfen) werden ignoriert
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box,
                e -> e.isAlive() && !e.hasPickUpDelay());

        // Partikel nur alle 4 Ticks und fuer hoechstens 8 Items, damit es bei vielen Items nicht ausartet
        boolean particleTick = cfg.particles && level.getGameTime() % 4 == 0;
        int pulled = 0;
        int withParticles = 0;

        for (ItemEntity item : items) {
            if (pulled >= cfg.maxItemsPerTick) break;

            Vec3 diff = target.subtract(item.position());
            double distSq = diff.lengthSqr();
            if (distSq > rangeSq || distSq < 0.36) continue; // ausserhalb oder schon am Spieler

            item.setDeltaMovement(diff.normalize().scale(cfg.strength));
            EntitySync.syncVelocity(item); // Bewegung sofort an die Clients schicken
            pulled++;

            if (particleTick && withParticles < 8) {
                level.sendParticles(ParticleTypes.PORTAL,
                        item.getX(), item.getY() + 0.2, item.getZ(),
                        2, 0.1, 0.1, 0.1, 0.0);
                withParticles++;
            }
        }
    }

    // ---------- Tooltip ----------

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        String range = String.format(Locale.ROOT, "%.1f", MagnetConfig.get().range).replace(".0", "");
        tooltip.accept(Component.translatable("tooltip.itemmagnetmod2.range", range)
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(isActive(stack)
                ? Component.translatable("tooltip.itemmagnetmod2.active").withStyle(ChatFormatting.GREEN)
                : Component.translatable("tooltip.itemmagnetmod2.inactive").withStyle(ChatFormatting.RED));
        tooltip.accept(Component.translatable("tooltip.itemmagnetmod2.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
