package dev.oleg;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class OlegNetworking {
    private OlegNetworking() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(OlegVoicePayload.ID, OlegVoicePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(OlegVoicePayload.ID, (payload, context) ->
                OlegVoiceRecorder.setRecording(context.player(), payload.recording()));
    }
}
