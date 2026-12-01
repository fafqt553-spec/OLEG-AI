package dev.nightvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class NightVisualsClient implements ClientModInitializer {
    private static final Map<String, Boolean> MODULES = new LinkedHashMap<>();
    private static final String[] NAMES = {
        "Watermark", "FPS Counter", "Coordinates", "Keystrokes", "Armor HUD",
        "Potion HUD", "Ping", "Clock", "Biome", "Direction",
        "Speed", "Health Bar", "Food HUD", "Durability", "Custom Crosshair",
        "Crosshair Dot", "Crosshair Ring", "Target HUD", "World Time", "Weather",
        "Light Level", "Chunk Coords", "Nether Coords", "Status Effects",
        "Item Name", "Experience HUD", "Jump Indicator", "Sneak Indicator",
        "Sprint Indicator", "XYZ Display", "Dimension", "Compass", "Low Fire",
        "Clean Screen", "Array List", "Module Counter", "Armor Count",
        "Attack Indicator", "Screen Resolution", "Session Timer"
    };
    private static KeyBinding menuKey;
    private static long sessionStart;
    private static int tick;
    private static boolean guiOpen;

    @Override
    public void onInitializeClient() {
        for (String name : NAMES) MODULES.put(name, defaultEnabled(name));
        sessionStart = System.currentTimeMillis();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.night_visuals.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.night_visuals"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGui());
                    guiOpen = true;
                } else if (client.currentScreen instanceof ClickGui) {
                    client.setScreen(null);
                    guiOpen = false;
                }
            }
            tick++;
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
    }

    private static boolean defaultEnabled(String name) {
        return switch (name) {
            case "Watermark", "FPS Counter", "Coordinates", "Keystrokes",
                 "Armor HUD", "Potion HUD", "Clock", "Custom Crosshair",
                 "Direction", "Health Bar", "Food HUD", "Ping" -> true;
            default -> false;
        };
    }

    private static boolean enabled(String name) { return MODULES.getOrDefault(name, false); }

    private static void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        PlayerEntity p = mc.player;
        int y = 8;

        if (enabled("Watermark")) {
            panel(ctx, 8, y, 112, 20);
            text(ctx, "NIGHT VISUALS", 14, y + 6, 0xFFB9D7FF);
            y += 25;
        }
        if (enabled("FPS Counter")) {
            panel(ctx, 8, y, 82, 18);
            text(ctx, "FPS  " + mc.getCurrentFps(), 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Coordinates") || enabled("XYZ Display")) {
            panel(ctx, 8, y, 160, 18);
            text(ctx, String.format("XYZ  %.1f  %.1f  %.1f", p.getX(), p.getY(), p.getZ()), 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Direction")) {
            String[] dirs = {"South", "West", "North", "East"};
            String dir = dirs[Math.floorMod((int)Math.floor(p.getYaw() / 90.0 + 0.5), 4)];
            panel(ctx, 8, y, 100, 18);
            text(ctx, "FACING  " + dir, 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Biome")) {
            String biome = mc.world.getBiome(p.getBlockPos()).getKey()
                .map(k -> k.getValue().getPath()).orElse("unknown");
            panel(ctx, 8, y, 150, 18);
            text(ctx, "BIOME  " + biome, 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Clock")) {
            panel(ctx, 8, y, 92, 18);
            text(ctx, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Health Bar")) {
            int hp = Math.max(0, (int)p.getHealth());
            int max = Math.max(1, (int)p.getMaxHealth());
            panel(ctx, 8, y, 124, 25);
            text(ctx, "HP  " + hp + "/" + max, 14, y + 4, 0xFFFFFFFF);
            ctx.fill(14, y + 16, 118, y + 21, 0xFF343943);
            ctx.fill(14, y + 16, 14 + (int)(104 * Math.min(1f, p.getHealth() / p.getMaxHealth())), y + 21, 0xFF69D69B);
            y += 30;
        }
        if (enabled("Food HUD")) {
            panel(ctx, 8, y, 100, 18);
            text(ctx, "FOOD  " + p.getHungerManager().getFoodLevel() + "/20", 14, y + 5, 0xFFFFFFFF);
            y += 23;
        }
        if (enabled("Ping") && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null) {
                panel(ctx, 8, y, 100, 18);
                text(ctx, "PING  " + entry.getLatency() + " ms", 14, y + 5, 0xFFFFFFFF);
            }
        }

        if (enabled("Keystrokes")) renderKeys(ctx, sw - 74, sh - 70);
        if (enabled("Armor HUD")) renderArmor(ctx, sw / 2 - 90, sh - 58);
        if (enabled("Potion HUD")) renderEffects(ctx, sw - 142, 8);
        if (enabled("Target HUD") && mc.crosshairTarget != null
            && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.ENTITY
            && mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit) {
            panel(ctx, sw / 2 - 74, 12, 148, 34);
            text(ctx, hit.getEntity().getName().getString(), sw / 2 - 66, 18, 0xFFFFFFFF);
            if (hit.getEntity() instanceof LivingEntityView view) {
                text(ctx, "Target", sw / 2 - 66, 31, 0xFFB9D7FF);
            }
        }
        if (enabled("Custom Crosshair")) renderCrosshair(ctx, sw / 2, sh / 2);
        if (enabled("Session Timer")) {
            long secs = (System.currentTimeMillis() - sessionStart) / 1000;
            text(ctx, String.format("SESSION %02d:%02d", secs / 60, secs % 60), sw - 112, sh - 14, 0xFFE4EAF5);
        }
        if (enabled("Module Counter")) {
            long count = MODULES.values().stream().filter(Boolean::booleanValue).count();
            text(ctx, "MODULES " + count + "/" + MODULES.size(), sw - 112, 8, 0xFFB9D7FF);
        }
    }

    // Marker helper keeps target rendering independent of entity-specific classes.
    private interface LivingEntityView {}

    private static void renderCrosshair(DrawContext ctx, int cx, int cy) {
        int color = 0xFFEAF3FF;
        ctx.fill(cx - 7, cy, cx - 2, cy + 1, color);
        ctx.fill(cx + 2, cy, cx + 7, cy + 1, color);
        ctx.fill(cx, cy - 7, cx + 1, cy - 2, color);
        ctx.fill(cx, cy + 2, cx + 1, cy + 7, color);
        if (enabled("Crosshair Dot")) ctx.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
        if (enabled("Crosshair Ring")) {
            ctx.fill(cx - 1, cy - 9, cx + 2, cy - 8, color);
            ctx.fill(cx - 1, cy + 8, cx + 2, cy + 9, color);
            ctx.fill(cx - 9, cy - 1, cx - 8, cy + 2, color);
            ctx.fill(cx + 8, cy - 1, cx + 9, cy + 2, color);
        }
    }

    private static void renderKeys(DrawContext ctx, int x, int y) {
        MinecraftClient mc = MinecraftClient.getInstance();
        panel(ctx, x, y, 66, 62);
        key(ctx, "W", x + 24, y + 5, mc.options.forwardKey.isPressed());
        key(ctx, "A", x + 5, y + 24, mc.options.leftKey.isPressed());
        key(ctx, "S", x + 24, y + 24, mc.options.backKey.isPressed());
        key(ctx, "D", x + 43, y + 24, mc.options.rightKey.isPressed());
        key(ctx, "SPC", x + 5, y + 43, mc.options.jumpKey.isPressed(), 56);
    }

    private static void key(DrawContext ctx, String label, int x, int y, boolean pressed) {
        key(ctx, label, x, y, pressed, 18);
    }

    private static void key(DrawContext ctx, String label, int x, int y, boolean pressed, int width) {
        ctx.fill(x, y, x + width, y + 16, pressed ? 0xFF527DB5 : 0xCC171E2B);
        ctx.drawBorder(x, y, width, 16, 0xFF7188A8);
        centered(ctx, label, x + width / 2, y + 4, 0xFFFFFFFF);
    }

    private static void renderArmor(DrawContext ctx, int x, int y) {
        PlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        panel(ctx, x, y, 180, 42);
        String[] slots = {"HELM", "CHEST", "LEGS", "BOOTS"};
        int i = 0;
        for (var stack : p.getInventory().armor) {
            int left = x + 6 + i * 44;
            String value = stack.isEmpty() ? "--" : String.valueOf(stack.getMaxDamage() - stack.getDamage());
            text(ctx, slots[i], left, y + 6, 0xFF9FB5D2);
            text(ctx, value, left, y + 21, 0xFFFFFFFF);
            i++;
        }
    }

    private static void renderEffects(DrawContext ctx, int x, int y) {
        PlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        int row = 0;
        for (StatusEffectInstance effect : p.getStatusEffects()) {
            if (row >= 5) break;
            String name = effect.getEffectType().value().getName().getString();
            int secs = effect.getDuration() / 20;
            panel(ctx, x, y + row * 21, 134, 19);
            text(ctx, name + " " + secs + "s", x + 6, y + row * 21 + 5, 0xFFFFFFFF);
            row++;
        }
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, 0xB9121825);
        ctx.fill(x, y, x + w, y + 1, 0xFF7E9FC8);
        ctx.fill(x, y + h - 1, x + w, y + h, 0x663B526F);
    }

    private static void text(DrawContext ctx, String value, int x, int y, int color) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, value, x, y, color, true);
    }

    private static void centered(DrawContext ctx, String value, int cx, int y, int color) {
        int width = MinecraftClient.getInstance().textRenderer.getWidth(value);
        text(ctx, value, cx - width / 2, y, color);
    }

    private static final class ClickGui extends Screen {
        private ClickGui() { super(Text.literal("NIGHT VISUALS")); }

        @Override
        protected void init() {
            int left = width / 2 - 210;
            int top = Math.max(30, height / 2 - 250);
            int colWidth = 200;
            for (int i = 0; i < NAMES.length; i++) {
                final String name = NAMES[i];
                int col = i % 2;
                int row = i / 2;
                int x = left + col * 210;
                int y = top + 38 + row * 24;
                addDrawableChild(ButtonWidget.builder(label(name), button -> {
                    MODULES.put(name, !enabled(name));
                    button.setMessage(label(name));
                }).dimensions(x, y, colWidth, 21).build());
            }
        }

        private Text label(String name) {
            return Text.literal((enabled(name) ? "§a[ON] " : "§7[OFF] ") + name);
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            renderBackground(ctx, mouseX, mouseY, delta);
            int left = width / 2 - 218;
            int top = Math.max(20, height / 2 - 265);
            ctx.fill(left, top, left + 436, top + 548, 0xE90B111C);
            ctx.fill(left, top, left + 436, top + 2, 0xFF86B8F4);
            centered(ctx, "NIGHT VISUALS  /  CLIENT MODULES", width / 2, top + 12, 0xFFEAF3FF);
            centered(ctx, "RIGHT SHIFT  •  Toggle modules", width / 2, top + 27, 0xFF9FB5D2);
            super.render(ctx, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}
