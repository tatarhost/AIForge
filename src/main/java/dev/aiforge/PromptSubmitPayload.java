package dev.aiforge;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PromptSubmitPayload(String prompt, boolean upgrade) implements CustomPayload {
    public static final Id<PromptSubmitPayload> ID =
        new Id<>(Identifier.of(AIForge.MOD_ID, "submit_prompt"));

    public static final PacketCodec<RegistryByteBuf, PromptSubmitPayload> CODEC = PacketCodec.of(
        (payload, buffer) -> {
            buffer.writeString(payload.prompt(), 512);
            buffer.writeBoolean(payload.upgrade());
        },
        buffer -> new PromptSubmitPayload(buffer.readString(512), buffer.readBoolean())
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
