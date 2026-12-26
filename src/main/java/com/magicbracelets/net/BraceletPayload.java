package com.magicbracelets.net;

import com.magicbracelets.MagicMod;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record BraceletPayload(int entityId, ItemStack stack) implements CustomPayload {
    public static final Id<BraceletPayload> ID = new Id<>(MagicMod.id("bracelet"));
    public static final PacketCodec<RegistryByteBuf, BraceletPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, BraceletPayload::entityId,
            ItemStack.OPTIONAL_PACKET_CODEC, BraceletPayload::stack,
            BraceletPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
