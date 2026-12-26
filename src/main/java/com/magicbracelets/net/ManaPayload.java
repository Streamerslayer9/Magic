package com.magicbracelets.net;

import com.magicbracelets.MagicMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record ManaPayload(int mana) implements CustomPayload {
    public static final Id<ManaPayload> ID = new Id<>(MagicMod.id("mana"));
    public static final PacketCodec<RegistryByteBuf, ManaPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, ManaPayload::mana, ManaPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
