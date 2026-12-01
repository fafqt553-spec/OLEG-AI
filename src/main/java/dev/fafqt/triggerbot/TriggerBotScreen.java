package dev.fafqt.triggerbot;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class TriggerBotScreen extends Screen {
    private final TriggerBotConfig config = TriggerBotClient.CONFIG;

    public TriggerBotScreen() {
        super(Component.literal("TriggerBot Settings"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 110;
        int y = height / 2 - 80;
        int w = 220;

        addRenderableWidget(Button.builder(enabledText(), b -> {
            config.enabled = !config.enabled;
            b.setMessage(enabledText());
            config.save();
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(smartCritText(), b -> {
            config.smartCrit = !config.smartCrit;
            b.setMessage(smartCritText());
            config.save();
        }).bounds(x, y + 25, w, 20).build());

        addRenderableWidget(Button.builder(playersText(), b -> {
            config.attackPlayers = !config.attackPlayers;
            b.setMessage(playersText());
            config.save();
        }).bounds(x, y + 50, w, 20).build());

        addRenderableWidget(Button.builder(mobsText(), b -> {
            config.attackMobs = !config.attackMobs;
            b.setMessage(mobsText());
            config.save();
        }).bounds(x, y + 75, w, 20).build());

        addRenderableWidget(Button.builder(rangeText(), b -> {
            config.range = config.range >= 3.0 ? 1.0 : Math.min(3.0, config.range + 0.5);
            b.setMessage(rangeText());
            config.save();
        }).bounds(x, y + 100, w, 20).build());

        addRenderableWidget(Button.builder(delayText(), b -> {
            config.delayTicks = config.delayTicks >= 10 ? 0 : config.delayTicks + 1;
            b.setMessage(delayText());
            config.save();
        }).bounds(x, y + 125, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x, y + 154, w, 20).build());
    }

    private Component enabledText() {
        return Component.literal("TriggerBot: " + (config.enabled ? "ON" : "OFF"));
    }

    private Component smartCritText() {
        return Component.literal("SmartCrit: " + (config.smartCrit ? "ON" : "OFF"));
    }

    private Component playersText() {
        return Component.literal("Players: " + (config.attackPlayers ? "ON" : "OFF"));
    }

    private Component mobsText() {
        return Component.literal("Mobs: " + (config.attackMobs ? "ON" : "OFF"));
    }

    private Component rangeText() {
        return Component.literal(String.format(Locale.ROOT, "Range: %.1f blocks", config.range));
    }

    private Component delayText() {
        return Component.literal("Extra delay: " + config.delayTicks + " ticks");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
