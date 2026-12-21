package dev.aiforge;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ApplyVariantPayload(boolean upgrade, String baseItem, String name,
                                  String description, String stats) implements CustomPayload {
    public static final Id<ApplyVariantPayload> ID =
        new Id<>(Identifier.of(AIForge.MOD_ID, "apply_variant"));

    public static final PacketCodec<RegistryByteBuf, ApplyVariantPayload> CODEC = PacketCodec.of(
        (payload, buffer) -> {
            buffer.writeBoolean(payload.upgrade());
            buffer.writeString(payload.baseItem(), 128);
            buffer.writeString(payload.name(), 128);
            buffer.writeString(payload.description(), 256);
            buffer.writeString(payload.stats(), 160);
        },
        buffer -> new ApplyVariantPayload(
            buffer.readBoolean(),
            buffer.readString(128),
            buffer.readString(128),
            buffer.readString(256),
            buffer.readString(160)
        )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
