package dev.fafqt.triggerbot;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public final class TriggerBotClient implements ClientModInitializer {
    public static final TriggerBotConfig CONFIG = new TriggerBotConfig();

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("triggerbot", "main"));
    private static final KeyMapping TOGGLE_KEY =
            new KeyMapping("key.triggerbot.toggle", InputConstants.KEY_R, CATEGORY);
    private static final KeyMapping MENU_KEY =
            new KeyMapping("key.triggerbot.menu", InputConstants.KEY_INSERT, CATEGORY);

    private static int attackTimer;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);
        KeyMappingHelper.registerKeyMapping(MENU_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(TriggerBotClient::tick);
    }

    private static void tick(Minecraft client) {
        while (TOGGLE_KEY.consumeClick()) {
            CONFIG.enabled = !CONFIG.enabled;
            CONFIG.save();
            if (client.player != null) {
                client.player.displayClientMessage(
                        Component.literal("TriggerBot " + (CONFIG.enabled ? "ON" : "OFF")), true);
            }
        }

        while (MENU_KEY.consumeClick()) {
            client.setScreen(new TriggerBotScreen());
        }

        if (attackTimer > 0) attackTimer--;
        if (!CONFIG.enabled || attackTimer > 0 || client.player == null
                || client.level == null || client.gameMode == null) return;
        if (client.screen != null || client.player.isUsingItem()) return;
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;

        // Stay within ordinary melee range; the mod does not extend reach.
        if (client.player.distanceToSqr(target) > CONFIG.range * CONFIG.range) return;

        boolean allowed = (target instanceof Player && CONFIG.attackPlayers)
                || (target instanceof Mob && CONFIG.attackMobs);
        if (!allowed || client.player.getAttackStrengthScale(0.5F) < 1.0F) return;

        // SmartCrit waits for a naturally occurring vanilla critical-hit window.
        // It never forces jumps, changes aim, or modifies attack packets.
        if (CONFIG.smartCrit && !isNaturalCritWindow(client)) return;

        client.gameMode.attack(client.player, target);
        attackTimer = CONFIG.delayTicks;
    }

    private static boolean isNaturalCritWindow(Minecraft client) {
        var player = client.player;
        return player != null
                && !player.onGround()
                && player.getDeltaMovement().y() < 0.0
                && !player.isInWater()
                && !player.isPassenger()
                && !player.isSprinting();
    }
}
