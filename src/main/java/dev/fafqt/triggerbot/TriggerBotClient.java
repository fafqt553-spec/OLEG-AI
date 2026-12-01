package dev.fafqt.triggerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotClient implements ClientModInitializer {
    public static final TriggerBotConfig CONFIG = new TriggerBotConfig();
    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;
    private static int attackTimer;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.triggerbot.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R,
                "category.triggerbot"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.triggerbot.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.triggerbot"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client));
    }

    private static void tick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            CONFIG.enabled = !CONFIG.enabled;
            CONFIG.save();
            if (client.player != null) {
                client.player.sendMessage(Text.literal("TriggerBot: " + (CONFIG.enabled ? "ON" : "OFF")), true);
            }
        }
        while (menuKey.wasPressed()) {
            client.setScreen(new TriggerBotScreen());
        }

        if (attackTimer > 0) attackTimer--;
        if (!CONFIG.enabled || attackTimer > 0 || client.player == null
                || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null || client.player.isUsingItem()) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || hit.getType() != HitResult.Type.ENTITY) return;

        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (client.player.squaredDistanceTo(target) > CONFIG.range * CONFIG.range) return;

        boolean allowed = (target instanceof PlayerEntity && CONFIG.attackPlayers)
                || (target instanceof MobEntity && CONFIG.attackMobs);
        if (!allowed || client.player.getAttackCooldownProgress(0.5F) < 1.0F) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        attackTimer = CONFIG.delayTicks;
    }
}
