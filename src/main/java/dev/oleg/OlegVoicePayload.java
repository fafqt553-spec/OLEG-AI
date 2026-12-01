package dev.oleg;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OlegVoicePayload(boolean recording) implements CustomPayload {
    public static final Id<OlegVoicePayload> ID =
            new Id<>(Identifier.of(OlegCompanion.MOD_ID, "voice_state"));
    public static final PacketCodec<RegistryByteBuf, OlegVoicePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BOOLEAN, OlegVoicePayload::recording, OlegVoicePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
