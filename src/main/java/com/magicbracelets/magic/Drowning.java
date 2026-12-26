package com.magicbracelets.magic;

import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** The after effect of a water ball: a few seconds of drowning on dry land. */
public final class Drowning {
    private static final int DURATION = 100;
    private static final Map<LivingEntity, Integer> victims = new HashMap<>();

    public static void apply(LivingEntity entity) {
        victims.put(entity, DURATION);
    }

    public static void reset() {
        victims.clear();
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<LivingEntity, Integer>> it = victims.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Integer> entry = it.next();
            LivingEntity victim = entry.getKey();
            int left = entry.getValue() - 1;
            if (left <= 0 || !victim.isAlive() || victim.isRemoved()
                    || !(victim.getWorld() instanceof ServerWorld world)) {
                it.remove();
                continue;
            }
            entry.setValue(left);
            victim.setAir(0); // empties the bubble bar
            if (left % 20 == 0) {
                victim.damage(world.getDamageSources().drown(), 2f);
            }
            if (left % 3 == 0) {
                world.spawnParticles(ParticleTypes.SPLASH, victim.getX(), victim.getEyeY(), victim.getZ(),
                        8, 0.25, 0.2, 0.25, 0.0);
            }
        }
    }
}
