package com.magicbracelets.client;

import com.magicbracelets.magic.PlayerMagic;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;

public final class ManaHud {
    public static void render(DrawContext context, RenderTickCounter counter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden || client.interactionManager == null
                || !client.interactionManager.hasStatusBars()) {
            return;
        }
        int x = context.getScaledWindowWidth() / 2 + 10;
        int y = context.getScaledWindowHeight() - 48;
        // Move up when the air bubbles are showing.
        if (player.isSubmergedIn(FluidTags.WATER) || player.getAir() < player.getMaxAir()) {
            y -= 10;
        }
        float mana = ((PlayerMagic) player).magic$getMana();
        int filled = Math.round(79 * mana / PlayerMagic.MAX_MANA);

        context.fill(x, y, x + 81, y + 7, 0xFF10102A);
        context.fill(x + 1, y + 1, x + 80, y + 6, 0xFF2A2A55);
        if (filled > 0) {
            context.fill(x + 1, y + 1, x + 1 + filled, y + 6, 0xFF3566E8);
            context.fill(x + 1, y + 1, x + 1 + filled, y + 3, 0xFF62B0FF);
        }
        for (int i = 8; i < 80; i += 8) {
            context.fill(x + i, y + 1, x + i + 1, y + 6, 0x66000000);
        }
    }
}
