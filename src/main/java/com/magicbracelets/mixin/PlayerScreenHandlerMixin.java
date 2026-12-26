package com.magicbracelets.mixin;

import com.magicbracelets.inventory.BraceletInventory;
import com.magicbracelets.inventory.BraceletSlot;
import com.magicbracelets.item.BraceletItem;
import com.magicbracelets.magic.PlayerMagic;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin extends ScreenHandler {
    protected PlayerScreenHandlerMixin(ScreenHandlerType<?> type, int syncId) {
        super(type, syncId);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void magic$addSlot(PlayerInventory inventory, boolean onServer, PlayerEntity owner, CallbackInfo ci) {
        addSlot(new BraceletSlot(((PlayerMagic) owner).magic$getBracelets()));
    }

    /** Shift click moves a bracelet straight into the empty bracelet slot. */
    @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
    private void magic$quickMove(PlayerEntity player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (index < 9 || index > 44) {
            return;
        }
        Slot source = slots.get(index);
        if (!(source.getStack().getItem() instanceof BraceletItem)) {
            return;
        }
        for (Slot target : slots) {
            if (target.inventory instanceof BraceletInventory && !target.hasStack()) {
                target.setStack(source.getStack().copyWithCount(1));
                source.setStack(ItemStack.EMPTY);
                cir.setReturnValue(ItemStack.EMPTY);
                return;
            }
        }
    }
}
