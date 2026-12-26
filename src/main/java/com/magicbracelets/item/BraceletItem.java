package com.magicbracelets.item;

import com.magicbracelets.magic.Element;
import com.magicbracelets.magic.PlayerMagic;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class BraceletItem extends Item {
    private final Element element;

    public BraceletItem(Element element, Settings settings) {
        super(settings);
        this.element = element;
    }

    public Element element() {
        return element;
    }

    /** Right click puts the bracelet on, swapping with the one already worn. */
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        PlayerMagic magic = (PlayerMagic) user;
        ItemStack worn = magic.magic$getBracelets().getStack(0).copy();
        magic.magic$getBracelets().setStack(0, held.copyWithCount(1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1f, 1.2f);
        return TypedActionResult.success(worn, world.isClient);
    }
}
