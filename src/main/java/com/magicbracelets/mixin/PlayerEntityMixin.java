package com.magicbracelets.mixin;

import com.magicbracelets.inventory.BraceletInventory;
import com.magicbracelets.magic.PlayerMagic;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements PlayerMagic {
    @Unique
    private BraceletInventory magic$bracelets;
    @Unique
    private float magic$mana;
    @Unique
    private boolean magic$manaSet;

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> type, World world) {
        super(type, world);
    }

    // Created lazily: the player's screen handler asks for it while the player is still being constructed.
    @Override
    public BraceletInventory magic$getBracelets() {
        if (magic$bracelets == null) {
            magic$bracelets = new BraceletInventory();
        }
        return magic$bracelets;
    }

    @Override
    public float magic$getMana() {
        return magic$manaSet ? magic$mana : MAX_MANA;
    }

    @Override
    public void magic$setMana(float mana) {
        magic$mana = Math.max(0f, Math.min(MAX_MANA, mana));
        magic$manaSet = true;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void magic$write(NbtCompound nbt, CallbackInfo ci) {
        nbt.putFloat("MagicMana", magic$getMana());
        ItemStack stack = magic$getBracelets().getStack(0);
        if (!stack.isEmpty()) {
            nbt.put("MagicBracelet", stack.encode(getRegistryManager()));
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void magic$read(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("MagicMana")) {
            magic$setMana(nbt.getFloat("MagicMana"));
        }
        ItemStack stack = nbt.contains("MagicBracelet")
                ? ItemStack.fromNbt(getRegistryManager(), nbt.get("MagicBracelet")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
        magic$getBracelets().setStack(0, stack);
    }

    @Inject(method = "dropInventory", at = @At("TAIL"))
    private void magic$drop(CallbackInfo ci) {
        if (!getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
            ItemStack stack = magic$getBracelets().removeStack(0);
            if (!stack.isEmpty()) {
                ((PlayerEntity) (Object) this).dropItem(stack, true, false);
            }
        }
    }
}
