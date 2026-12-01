package dev.oleg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class OlegClient implements ClientModInitializer {
    private static KeyBinding talkKey;
    private static boolean wasDown;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(OlegEntities.OLEG, OlegRenderer::new);
        talkKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.oleg_companion.push_to_talk",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.oleg_companion.controls"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = talkKey.isPressed();
            if (down && !wasDown) OlegCompanion.LOGGER.info("OLEG AI push-to-talk pressed.");
            else if (!down && wasDown) OlegCompanion.LOGGER.info("OLEG AI push-to-talk released.");
            wasDown = down;
        });
    }
}
