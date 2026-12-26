package com.magicbracelets.magic;

import com.magicbracelets.inventory.BraceletInventory;

/** Extra data added to every player by PlayerEntityMixin. */
public interface PlayerMagic {
    float MAX_MANA = 100f;

    BraceletInventory magic$getBracelets();

    float magic$getMana();

    void magic$setMana(float mana);
}
