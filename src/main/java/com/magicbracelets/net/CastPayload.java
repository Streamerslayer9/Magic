package com.magicbracelets.net;

import com.magicbracelets.MagicMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CastPayload() implements CustomPayload {
    public static final Id<CastPayload> ID = new Id<>(MagicMod.id("cast"));
    public static final PacketCodec<RegistryByteBuf, CastPayload> CODEC = PacketCodec.unit(new CastPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
