package dev.oleg;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OlegSpeechPayload(String text) implements CustomPayload {
    public static final Id<OlegSpeechPayload> ID =
            new Id<>(Identifier.of(OlegCompanion.MOD_ID, "speech"));
    public static final PacketCodec<RegistryByteBuf, OlegSpeechPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, OlegSpeechPayload::text, OlegSpeechPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
