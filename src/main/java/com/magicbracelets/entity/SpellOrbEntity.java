package com.magicbracelets.entity;

import com.magicbracelets.MagicMod;
import com.magicbracelets.item.BraceletItem;
import com.magicbracelets.magic.Element;
import com.magicbracelets.magic.PlayerMagic;
import com.magicbracelets.magic.SpellImpacts;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

/** A ball that gathers beside the caster's hand, then flies where they aim. */
public class SpellOrbEntity extends Entity {
    public static final int CHARGE_TICKS = 30;
    private static final int MAX_FLIGHT_TICKS = 80;
    private static final double SPEED = 1.3;

    private static final TrackedData<Integer> ELEMENT = DataTracker.registerData(SpellOrbEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> OWNER = DataTracker.registerData(SpellOrbEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> LAUNCHED = DataTracker.registerData(SpellOrbEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Vector3f> FLIGHT = DataTracker.registerData(SpellOrbEntity.class, TrackedDataHandlerRegistry.VECTOR3F);

    private int flightTicks;

    public SpellOrbEntity(EntityType<? extends SpellOrbEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    public static SpellOrbEntity create(World world, PlayerEntity owner, Element element) {
        SpellOrbEntity orb = new SpellOrbEntity(MagicMod.SPELL_ORB, world);
        orb.dataTracker.set(ELEMENT, element.ordinal());
        orb.dataTracker.set(OWNER, owner.getId());
        orb.setPosition(handPosition(owner));
        return orb;
    }

    private static Vec3d handPosition(PlayerEntity owner) {
        Vec3d look = owner.getRotationVec(1f);
        double yaw = Math.toRadians(owner.getYaw());
        double side = owner.getMainArm() == Arm.RIGHT ? 0.5 : -0.5;
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        return owner.getEyePos().add(look.multiply(1.2)).add(right.multiply(side)).add(0, -0.35, 0);
    }

    public Element element() {
        return Element.values()[dataTracker.get(ELEMENT)];
    }

    public boolean isLaunched() {
        return dataTracker.get(LAUNCHED);
    }

    /** 0 to 1: how much of the ball has been built. */
    public float charge(float tickDelta) {
        return isLaunched() ? 1f : Math.min(1f, (age + tickDelta) / CHARGE_TICKS);
    }

    @Override
    public void tick() {
        super.tick();
        Entity owner = getWorld().getEntityById(dataTracker.get(OWNER));

        if (!isLaunched()) {
            if (owner instanceof PlayerEntity player && player.isAlive()) {
                setPosition(handPosition(player));
                if (getWorld() instanceof ServerWorld) {
                    if (!stillWearing(player)) {
                        discard();
                    } else if (age >= CHARGE_TICKS) {
                        launch(player);
                    }
                }
            } else if (!getWorld().isClient) {
                discard();
            }
            return;
        }

        Vec3d step = new Vec3d(dataTracker.get(FLIGHT));
        if (getWorld() instanceof ServerWorld world) {
            if (++flightTicks > MAX_FLIGHT_TICKS) {
                discard();
                return;
            }
            if (collide(world, owner, getPos(), getPos().add(step))) {
                return;
            }
        }
        setPosition(getPos().add(step));
    }

    private boolean stillWearing(PlayerEntity player) {
        return ((PlayerMagic) player).magic$getBracelets().getStack(0).getItem() instanceof BraceletItem bracelet
                && bracelet.element() == element();
    }

    private void launch(PlayerEntity player) {
        Vec3d eye = player.getEyePos();
        Vec3d far = eye.add(player.getRotationVec(1f).multiply(48));
        BlockHitResult aim = getWorld().raycast(new RaycastContext(eye, far,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        Vec3d direction = aim.getPos().subtract(getPos()).normalize();
        if (aim.getPos().squaredDistanceTo(eye) < 4) {
            direction = player.getRotationVec(1f);
        }
        dataTracker.set(FLIGHT, direction.multiply(SPEED).toVector3f());
        dataTracker.set(LAUNCHED, true);
        getWorld().playSound(null, getX(), getY(), getZ(),
                SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.8f, 1f);
        // Stops the ball appearing on the far side of a wall the caster is facing.
        collide((ServerWorld) getWorld(), player, eye, getPos());
    }

    private boolean collide(ServerWorld world, Entity owner, Vec3d from, Vec3d to) {
        BlockHitResult block = world.raycast(new RaycastContext(from, to,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
        Vec3d end = block.getType() == HitResult.Type.MISS ? to : block.getPos();
        EntityHitResult hit = ProjectileUtil.getEntityCollision(world, this, from, end,
                new Box(from, end).expand(1.0),
                e -> e != owner && e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            SpellImpacts.hitEntity(world, this, owner, target);
        } else if (block.getType() != HitResult.Type.MISS) {
            SpellImpacts.hitBlock(world, element(), block);
        } else {
            return false;
        }
        discard();
        return true;
    }

    // The client moves the ball itself, which is smoother than following server packets.
    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(ELEMENT, 0);
        builder.add(OWNER, -1);
        builder.add(LAUNCHED, false);
        builder.add(FLIGHT, new Vector3f());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
