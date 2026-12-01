package dev.fafqt.triggerbot;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TriggerBotScreen extends Screen {
    private final TriggerBotConfig config = TriggerBotClient.CONFIG;

    public TriggerBotScreen() { super(Component.literal("TriggerBot Settings")); }

    @Override
    protected void init() {
        int x = width / 2 - 110;
        int y = height / 2 - 68;
        int w = 220;

        addRenderableWidget(Button.builder(enabledText(), b -> {
            config.enabled = !config.enabled; b.setMessage(enabledText()); config.save();
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(playersText(), b -> {
            config.attackPlayers = !config.attackPlayers; b.setMessage(playersText()); config.save();
        }).bounds(x, y + 25, w, 20).build());

        addRenderableWidget(Button.builder(mobsText(), b -> {
            config.attackMobs = !config.attackMobs; b.setMessage(mobsText()); config.save();
        }).bounds(x, y + 50, w, 20).build());

        addRenderableWidget(Button.builder(rangeText(), b -> {
            config.range = config.range >= 6.0 ? 1.0 : Math.min(6.0, config.range + 0.5);
            b.setMessage(rangeText()); config.save();
        }).bounds(x, y + 75, w, 20).build());

        addRenderableWidget(Button.builder(delayText(), b -> {
            config.delayTicks = config.delayTicks >= 10 ? 0 : config.delayTicks + 1;
            b.setMessage(delayText()); config.save();
        }).bounds(x, y + 100, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, y + 129, w, 20).build());
    }

    private Component enabledText() { return Component.literal("TriggerBot: " + (config.enabled ? "ON" : "OFF")); }
    private Component playersText() { return Component.literal("Players: " + (config.attackPlayers ? "ON" : "OFF")); }
    private Component mobsText() { return Component.literal("Mobs: " + (config.attackMobs ? "ON" : "OFF")); }
    private Component rangeText() { return Component.literal(String.format(java.util.Locale.ROOT, "Range: %.1f blocks", config.range)); }
    private Component delayText() { return Component.literal("Delay: " + config.delayTicks + " ticks"); }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = width / 2;
        graphics.fill(cx - 125, height / 2 - 94, cx + 125, height / 2 + 88, 0xE8171B27);
        graphics.drawCenteredString(font, title, cx, height / 2 - 88, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, Component.literal("R: toggle  |  Right Shift: menu"),
                cx, height / 2 + 94, 0xFFB7C2D8);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
