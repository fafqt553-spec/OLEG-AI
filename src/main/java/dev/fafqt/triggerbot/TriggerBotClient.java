package dev.fafqt.triggerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotClient implements ClientModInitializer {
    public static final TriggerBotConfig CONFIG = new TriggerBotConfig();
    private static boolean rWasDown;
    private static boolean menuWasDown;
    private static int attackTimer;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        ClientTickEvents.END_CLIENT_TICK.register(TriggerBotClient::tick);
    }

    private static void tick(Minecraft client) {
        if (client.getWindow() == null) return;
        long window = client.getWindow().handle();
        boolean rDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_R) == GLFW.GLFW_PRESS;
        boolean menuDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

        if (rDown && !rWasDown) {
            CONFIG.enabled = !CONFIG.enabled;
            CONFIG.save();
            if (client.player != null) {
                client.player.displayClientMessage(
                    Component.literal("TriggerBot: " + (CONFIG.enabled ? "ON" : "OFF")), true);
            }
        }
        if (menuDown && !menuWasDown) client.setScreen(new TriggerBotScreen());
        rWasDown = rDown;
        menuWasDown = menuDown;

        if (attackTimer > 0) attackTimer--;
        if (!CONFIG.enabled || attackTimer > 0 || client.player == null
                || client.level == null || client.gameMode == null) return;
        if (client.screen != null || client.player.isUsingItem()) return;
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (client.player.distanceToSqr(target) > CONFIG.range * CONFIG.range) return;

        boolean allowed = (target instanceof Player && CONFIG.attackPlayers)
                || (target instanceof Mob && CONFIG.attackMobs);
        if (!allowed || client.player.getAttackStrengthScale(0.5F) < 1.0F) return;

        client.gameMode.attack(client.player, target);
        client.player.swing(InteractionHand.MAIN_HAND);
        attackTimer = CONFIG.delayTicks;
    }
}
