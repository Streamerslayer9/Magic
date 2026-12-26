package com.magicbracelets.magic;

import com.magicbracelets.net.BraceletPayload;
import com.magicbracelets.net.ManaPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class MagicTicker {
    /** 0.25 per tick = 5 mana per second, empty to full in 20 seconds. */
    private static final float REGEN_PER_TICK = 0.25f;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(MagicTicker::tick);
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            PlayerMagic from = (PlayerMagic) oldPlayer;
            PlayerMagic to = (PlayerMagic) newPlayer;
            // If the bracelet was dropped on death the old slot is already empty.
            to.magic$getBracelets().setStack(0, from.magic$getBracelets().getStack(0).copy());
            to.magic$setMana(alive ? from.magic$getMana() : PlayerMagic.MAX_MANA);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            SpellCasting.reset();
            Drowning.reset();
        });
    }

    private static void tick(MinecraftServer server) {
        Drowning.tick(server);
        // Resent once a second so respawns and newly seen players are always up to date.
        boolean resend = server.getTicks() % 20 == 0;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            PlayerMagic magic = (PlayerMagic) player;
            magic.magic$setMana(magic.magic$getMana() + REGEN_PER_TICK);
            SpellCasting.syncIfChanged(player, resend);

            if (resend) {
                BraceletPayload payload = new BraceletPayload(player.getId(), magic.magic$getBracelets().getStack(0).copy());
                ServerPlayNetworking.send(player, payload);
                for (ServerPlayerEntity watcher : PlayerLookup.tracking(player)) {
                    if (watcher != player) {
                        ServerPlayNetworking.send(watcher, payload);
                    }
                }
            } else if (server.getTicks() % 2 == 0) {
                SpellCasting.syncBraceletIfChanged(player);
            }
        }
    }
}
