package dev.oleg;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;

public final class OlegVoicePlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return "oleg_ai";
    }

    @Override
    public void initialize(VoicechatApi api) {
        OlegVoiceRecorder.setApi(api);
        OlegCompanion.LOGGER.info("OLEG AI connected to Simple Voice Chat.");
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, OlegVoiceRecorder::onMicrophonePacket);
    }
}
