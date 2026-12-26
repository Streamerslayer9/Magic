package com.magicbracelets.magic;

import com.magicbracelets.entity.RootsEntity;
import com.magicbracelets.entity.SpellOrbEntity;
import com.magicbracelets.item.BraceletItem;
import com.magicbracelets.net.BraceletPayload;
import com.magicbracelets.net.ManaPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpellCasting {
    private static final double ROOT_RANGE = 24;
    private static final int COOLDOWN_TICKS = 40;

    private static final Map<UUID, Integer> readyAt = new HashMap<>();
    private static final Map<UUID, Integer> sentMana = new HashMap<>();
    private static final Map<UUID, ItemStack> sentBracelet = new HashMap<>();

    public static void reset() {
        readyAt.clear();
        sentMana.clear();
        sentBracelet.clear();
    }

    public static void syncIfChanged(ServerPlayerEntity player, boolean force) {
        int mana = (int) ((PlayerMagic) player).magic$getMana();
        Integer last = sentMana.put(player.getUuid(), mana);
        if (force || last == null || last != mana) {
            ServerPlayNetworking.send(player, new ManaPayload(mana));
        }
    }

    public static void syncBraceletIfChanged(ServerPlayerEntity player) {
        ItemStack now = ((PlayerMagic) player).magic$getBracelets().getStack(0);
        ItemStack last = sentBracelet.get(player.getUuid());
        if (last != null && ItemStack.areEqual(last, now)) {
            return;
        }
        sentBracelet.put(player.getUuid(), now.copy());
        BraceletPayload payload = new BraceletPayload(player.getId(), now.copy());
        ServerPlayNetworking.send(player, payload);
        for (ServerPlayerEntity watcher : PlayerLookup.tracking(player)) {
            if (watcher != player) {
                ServerPlayNetworking.send(watcher, payload);
            }
        }
    }

    public static void cast(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        PlayerMagic magic = (PlayerMagic) player;
        if (!(magic.magic$getBracelets().getStack(0).getItem() instanceof BraceletItem bracelet)) {
            player.sendMessage(Text.translatable("message.magicbracelets.no_bracelet"), true);
            return;
        }
        int now = player.getServer().getTicks();
        if (now < readyAt.getOrDefault(player.getUuid(), 0)) {
            return;
        }
        Element element = bracelet.element();
        boolean free = player.getAbilities().creativeMode;
        if (!free && magic.magic$getMana() < element.manaCost) {
            player.sendMessage(Text.translatable("message.magicbracelets.no_mana"), true);
            return;
        }

        ServerWorld world = player.getServerWorld();
        if (element == Element.NATURE) {
            LivingEntity target = lookedAt(player);
            if (target == null) {
                player.sendMessage(Text.translatable("message.magicbracelets.no_target"), true);
                return;
            }
            world.spawnEntity(RootsEntity.under(world, player, target));
        } else {
            world.spawnEntity(SpellOrbEntity.create(world, player, element));
        }

        if (!free) {
            magic.magic$setMana(magic.magic$getMana() - element.manaCost);
        }
        readyAt.put(player.getUuid(), now + COOLDOWN_TICKS);
    }

    private static LivingEntity lookedAt(ServerPlayerEntity player) {
        Vec3d start = player.getEyePos();
        Vec3d end = start.add(player.getRotationVec(1f).multiply(ROOT_RANGE));
        HitResult wall = player.getWorld().raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        if (wall.getType() != HitResult.Type.MISS) {
            end = wall.getPos();
        }
        Box area = new Box(start, end).expand(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityCollision(player.getWorld(), player, start, end, area,
                (Entity e) -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }
}
