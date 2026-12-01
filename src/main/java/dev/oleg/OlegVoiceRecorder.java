package dev.oleg;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OlegVoiceRecorder {
    private static final int SAMPLE_RATE = 48_000;
    private static final int MAX_SAMPLES = SAMPLE_RATE * 12;
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();
    private static volatile VoicechatApi api;

    private OlegVoiceRecorder() {}

    public static void setApi(VoicechatApi voicechatApi) {
        api = voicechatApi;
    }

    public static void setRecording(ServerPlayerEntity player, boolean recording) {
        UUID id = player.getUuid();
        if (recording) {
            VoicechatApi currentApi = api;
            if (currentApi == null) {
                player.sendMessage(Text.literal("§cOLEG AI: Simple Voice Chat ещё не подключился."), true);
                return;
            }
            Session previous = SESSIONS.put(id, new Session());
            if (previous != null) previous.close();
            player.sendMessage(Text.literal("§bОлег: §7Слушаю тебя..."), true);
            return;
        }

        Session session = SESSIONS.remove(id);
        if (session == null) return;
        byte[] wav = session.finish();
        if (wav.length < 2_000) {
            player.sendMessage(Text.literal("§bОлег: §7Я почти ничего не расслышал. Попробуй ещё раз."), true);
            return;
        }
        OlegAiClient.transcribeVoice(player, wav);
    }

    public static void onMicrophonePacket(MicrophonePacketEvent event) {
        if (event.getSenderConnection() == null || event.getSenderConnection().getPlayer() == null) return;
        UUID playerId = event.getSenderConnection().getPlayer().getUuid();
        Session session = SESSIONS.get(playerId);
        VoicechatApi currentApi = api;
        if (session == null || currentApi == null) return;

        synchronized (session) {
            if (session.closed) return;
            try {
                if (session.decoder == null) session.decoder = currentApi.createDecoder();
                short[] decoded = session.decoder.decode(event.getPacket().getOpusEncodedData());
                if (decoded == null || session.sampleCount >= MAX_SAMPLES) return;
                int count = Math.min(decoded.length, MAX_SAMPLES - session.sampleCount);
                for (int i = 0; i < count; i++) {
                    int sample = decoded[i];
                    session.pcm.write(sample & 0xFF);
                    session.pcm.write((sample >>> 8) & 0xFF);
                }
                session.sampleCount += count;
            } catch (Exception e) {
                OlegCompanion.LOGGER.warn("Could not decode OLEG AI microphone packet.", e);
            }
        }
    }

    private static final class Session {
        private final ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        private OpusDecoder decoder;
        private int sampleCount;
        private boolean closed;

        private synchronized byte[] finish() {
            if (closed) return new byte[0];
            closed = true;
            closeDecoder();
            byte[] data = pcm.toByteArray();
            ByteBuffer wav = ByteBuffer.allocate(44 + data.length).order(ByteOrder.LITTLE_ENDIAN);
            wav.put("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            wav.putInt(36 + data.length);
            wav.put("WAVE".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            wav.put("fmt ".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            wav.putInt(16);
            wav.putShort((short) 1);
            wav.putShort((short) 1);
            wav.putInt(SAMPLE_RATE);
            wav.putInt(SAMPLE_RATE * 2);
            wav.putShort((short) 2);
            wav.putShort((short) 16);
            wav.put("data".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            wav.putInt(data.length);
            wav.put(data);
            return wav.array();
        }

        private synchronized void close() {
            closed = true;
            closeDecoder();
        }

        private void closeDecoder() {
            if (decoder != null) {
                try { decoder.close(); } catch (Exception ignored) {}
                decoder = null;
            }
        }
    }
}
