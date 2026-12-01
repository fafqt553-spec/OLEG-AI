package dev.oleg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class OlegClient implements ClientModInitializer {
    private static KeyBinding talkKey;
    private static boolean wasDown;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(OlegEntities.OLEG, OlegRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(OlegSpeechPayload.ID,
                (payload, context) -> OlegSpeech.speak(payload.text()));
        talkKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.oleg_companion.push_to_talk",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.oleg_companion.controls"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = talkKey.isPressed();
            if (down != wasDown && client.player != null && ClientPlayNetworking.canSend(OlegVoicePayload.ID)) {
                ClientPlayNetworking.send(new OlegVoicePayload(down));
                if (down) client.player.sendMessage(net.minecraft.text.Text.literal("§bОлег: §7Слушаю..."), true);
            }
            wasDown = down;
        });
    }
}
