package com.magicbracelets.client.mixin;

import com.magicbracelets.inventory.BraceletSlot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends HandledScreen<PlayerScreenHandler> {
    private InventoryScreenMixin(PlayerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void magic$drawSlot(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        int left = this.x + BraceletSlot.X - 1;
        int top = this.y + BraceletSlot.Y - 1;
        context.fill(left, top, left + 18, top + 18, 0xFF373737);
        context.fill(left + 1, top + 1, left + 18, top + 18, 0xFFFFFFFF);
        context.fill(left + 1, top + 1, left + 17, top + 17, 0xFF8B8B8B);
    }
}
