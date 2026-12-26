package com.magicbracelets.entity;

import com.magicbracelets.MagicMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RootsEntity extends Entity {
    public static final int LIFETIME = 50;
    private static final int STRIKE_TICK = 8;

    private static final TrackedData<Float> WIDTH = DataTracker.registerData(RootsEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> HEIGHT = DataTracker.registerData(RootsEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private LivingEntity target;
    private PlayerEntity caster;

    public RootsEntity(EntityType<? extends RootsEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    /** Creates roots in the ground under the target (up to 5 blocks down if it is in the air). */
    public static RootsEntity under(World world, PlayerEntity caster, LivingEntity target) {
        RootsEntity roots = new RootsEntity(MagicMod.ROOTS, world);
        double groundY = target.getY();
        BlockPos pos = target.getBlockPos();
        for (int i = 0; i <= 5; i++) {
            BlockPos below = pos.down(i + 1);
            if (!world.getBlockState(below).getCollisionShape(world, below).isEmpty()) {
                groundY = Math.min(target.getY(), below.getY() + 1);
                break;
            }
        }
        roots.setPosition(target.getX(), groundY, target.getZ());
        roots.target = target;
        roots.caster = caster;
        roots.dataTracker.set(WIDTH, target.getWidth());
        roots.dataTracker.set(HEIGHT, (float) (target.getY() - groundY) + target.getHeight());
        return roots;
    }

    public float targetWidth() {
        return dataTracker.get(WIDTH);
    }

    public float reachHeight() {
        return dataTracker.get(HEIGHT);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (age == 1) {
            world.playSound(null, getX(), getY(), getZ(),
                    SoundEvents.BLOCK_ROOTS_BREAK, SoundCategory.PLAYERS, 2f, 0.6f);
        }
        if (age == STRIKE_TICK && target != null && target.isAlive() && target.getWorld() == world) {
            target.damage(world.getDamageSources().indirectMagic(this, caster), 8f);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 6));
        }
        if (age >= LIFETIME) {
            discard();
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(WIDTH, 0.6f);
        builder.add(HEIGHT, 1.8f);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
