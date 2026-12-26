package com.magicbracelets.inventory;

import com.magicbracelets.item.BraceletItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class BraceletSlot extends Slot {
    public static final int X = 77;
    public static final int Y = 44;

    public BraceletSlot(BraceletInventory inventory) {
        super(inventory, 0, X, Y);
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return stack.getItem() instanceof BraceletItem;
    }

    @Override
    public int getMaxItemCount() {
        return 1;
    }
}
