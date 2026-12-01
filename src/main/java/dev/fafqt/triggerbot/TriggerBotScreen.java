package dev.fafqt.triggerbot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class TriggerBotScreen extends Screen {
    private final TriggerBotConfig config = TriggerBotClient.CONFIG;

    public TriggerBotScreen() {
        super(Text.literal("TriggerBot Settings"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 68;
        int w = 220;
        int x = cx - w / 2;

        addDrawableChild(ButtonWidget.builder(enabledText(), b -> {
            config.enabled = !config.enabled;
            b.setMessage(enabledText());
            config.save();
        }).dimensions(x, y, w, 20).build());

        addDrawableChild(ButtonWidget.builder(playersText(), b -> {
            config.attackPlayers = !config.attackPlayers;
            b.setMessage(playersText());
            config.save();
        }).dimensions(x, y + 25, w, 20).build());

        addDrawableChild(ButtonWidget.builder(mobsText(), b -> {
            config.attackMobs = !config.attackMobs;
            b.setMessage(mobsText());
            config.save();
        }).dimensions(x, y + 50, w, 20).build());

        addDrawableChild(ButtonWidget.builder(rangeText(), b -> {
            config.range = config.range >= 6.0 ? 1.0 : Math.min(6.0, config.range + 0.5);
            b.setMessage(rangeText());
            config.save();
        }).dimensions(x, y + 75, w, 20).build());

        addDrawableChild(ButtonWidget.builder(delayText(), b -> {
            config.delayTicks = config.delayTicks >= 10 ? 0 : config.delayTicks + 1;
            b.setMessage(delayText());
            config.save();
        }).dimensions(x, y + 100, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 129, w, 20).build());
    }

    private Text enabledText() { return Text.literal("TriggerBot: " + (config.enabled ? "ON" : "OFF")); }
    private Text playersText() { return Text.literal("Players: " + (config.attackPlayers ? "ON" : "OFF")); }
    private Text mobsText() { return Text.literal("Mobs: " + (config.attackMobs ? "ON" : "OFF")); }
    private Text rangeText() { return Text.literal(String.format(java.util.Locale.ROOT, "Range: %.1f blocks", config.range)); }
    private Text delayText() { return Text.literal("Delay: " + config.delayTicks + " ticks"); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int cx = width / 2;
        context.fill(cx - 125, height / 2 - 94, cx + 125, height / 2 + 88, 0xE8171B27);
        context.drawCenteredTextWithShadow(textRenderer, title, cx, height / 2 - 88, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("R: toggle  |  Right Shift: menu"), cx, height / 2 + 94, 0xFFB7C2D8);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
