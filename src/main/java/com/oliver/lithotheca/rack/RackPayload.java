package com.oliver.lithotheca.rack;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

// Fabric schedules handlers on the game thread. Keep only the bounded payload bytes
// across the handoff, never a slice of Netty's pooled input.
public record RackPayload(Id<RackPayload> channel, byte[] bytes) implements CustomPayload {
    public static Id<RackPayload> register(Identifier id, boolean snapshot) {
        Id<RackPayload> channel = new Id<>(id);
        var registry = snapshot ? PayloadTypeRegistry.playS2C() : PayloadTypeRegistry.playC2S();
        int limit = snapshot ? 1_048_576 : 32_767;
        PacketCodec<RegistryByteBuf, RackPayload> codec = PacketCodec.of(RackPayload::write, input -> {
            if (input.readableBytes() > limit) throw new IllegalArgumentException("Oversized rack message");
            return copy(id, input);
        });
        registry.register(channel, codec);
        return channel;
    }

    public static RackPayload copy(Identifier id, RegistryByteBuf input) {
        byte[] bytes = new byte[input.readableBytes()];
        input.readBytes(bytes);
        return new RackPayload(new Id<>(id), bytes);
    }

    private void write(RegistryByteBuf out) {
        out.writeBytes(bytes);
    }

    @Override public Id<RackPayload> getId() {
        return channel;
    }
}
