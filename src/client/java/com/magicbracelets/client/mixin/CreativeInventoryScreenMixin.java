package com.magicbracelets.client.mixin;

import com.magicbracelets.inventory.BraceletInventory;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemGroup;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The creative screen cannot send changes for extra slots to the server, so the bracelet
 * slot is hidden there. Right click a bracelet to wear it instead.
 */
@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin
        extends AbstractInventoryScreen<CreativeInventoryScreen.CreativeScreenHandler> {
    private CreativeInventoryScreenMixin(CreativeInventoryScreen.CreativeScreenHandler handler,
                                         PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "setSelectedTab", at = @At("TAIL"))
    private void magic$hideSlot(ItemGroup group, CallbackInfo ci) {
        for (Slot slot : this.handler.slots) {
            if (slot.inventory instanceof BraceletInventory) {
                ((SlotAccessor) slot).magic$setX(-2000);
            }
        }
    }
}
