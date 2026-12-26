package com.magicbracelets.magic;

import com.magicbracelets.entity.SpellOrbEntity;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class SpellImpacts {

    public static void hitEntity(ServerWorld world, SpellOrbEntity orb, Entity owner, LivingEntity target) {
        Element element = orb.element();
        float damage = switch (element) {
            case FIRE -> 8f;
            case WATER -> 3f;
            case SAND -> 2f;
            case NATURE -> 0f;
        };
        boolean hurt = target.damage(world.getDamageSources().indirectMagic(orb, owner), damage);
        effects(world, element, target.getPos().add(0, target.getHeight() / 2, 0));
        // No after effects if the hit was blocked, e.g. PvP off or a creative player.
        if (!hurt) {
            return;
        }
        switch (element) {
            case FIRE -> target.setOnFireFor(5);
            case WATER -> {
                target.setVelocity(target.getVelocity().x, 0.9, target.getVelocity().z);
                target.velocityModified = true;
                Drowning.apply(target);
            }
            case SAND -> bury(world, target);
            case NATURE -> {
            }
        }
    }

    public static void hitBlock(ServerWorld world, Element element, BlockHitResult hit) {
        effects(world, element, hit.getPos());
        if (element != Element.FIRE) {
            return;
        }
        BlockPos center = hit.getBlockPos().offset(hit.getSide());
        for (BlockPos pos : BlockPos.iterate(center.add(-1, -1, -1), center.add(1, 1, 1))) {
            boolean isCenter = pos.equals(center);
            if ((isCenter || world.random.nextFloat() < 0.35f) && world.getBlockState(pos).isAir()
                    && AbstractFireBlock.getState(world, pos).canPlaceAt(world, pos)) {
                world.setBlockState(pos, AbstractFireBlock.getState(world, pos));
            }
        }
    }

    /** Packs sand into and around every block the target occupies, so they suffocate. */
    private static void bury(ServerWorld world, LivingEntity target) {
        if (target.getWidth() <= 1.0f) {
            target.requestTeleport(MathHelper.floor(target.getX()) + 0.5, target.getY(),
                    MathHelper.floor(target.getZ()) + 0.5);
        }
        Box box = target.getBoundingBox();
        BlockPos min = BlockPos.ofFloored(box.minX, box.minY + 0.01, box.minZ);
        BlockPos max = BlockPos.ofFloored(box.maxX, box.maxY - 0.01, box.maxZ);
        // iterate() goes from low to high on each axis, so the floor layer is placed first.
        for (BlockPos pos : BlockPos.iterate(min.add(-1, -1, -1), max.add(1, 1, 1))) {
            if (world.getBlockState(pos).isReplaceable()) {
                world.setBlockState(pos, Blocks.SAND.getDefaultState());
            }
        }
    }

    private static void effects(ServerWorld world, Element element, Vec3d at) {
        SoundEvent sound = switch (element) {
            case FIRE -> SoundEvents.ITEM_FIRECHARGE_USE;
            case WATER -> SoundEvents.ENTITY_GENERIC_SPLASH;
            case SAND -> SoundEvents.BLOCK_SAND_PLACE;
            case NATURE -> SoundEvents.BLOCK_ROOTS_BREAK;
        };
        world.playSound(null, at.x, at.y, at.z, sound, SoundCategory.PLAYERS, 1.5f, 0.9f);
        var particle = switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case WATER -> ParticleTypes.SPLASH;
            case SAND -> ParticleTypes.WHITE_ASH;
            case NATURE -> ParticleTypes.COMPOSTER;
        };
        world.spawnParticles(particle, at.x, at.y, at.z, 40, 0.4, 0.4, 0.4, 0.08);
    }
}
