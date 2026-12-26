package com.magicbracelets.client;

import com.magicbracelets.MagicMod;
import com.magicbracelets.client.render.BraceletFeatureRenderer;
import com.magicbracelets.client.render.RootsRenderer;
import com.magicbracelets.client.render.SpellOrbRenderer;
import com.magicbracelets.magic.PlayerMagic;
import com.magicbracelets.net.BraceletPayload;
import com.magicbracelets.net.CastPayload;
import com.magicbracelets.net.ManaPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

public class MagicClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding castKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.magicbracelets.cast", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.magicbracelets"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (castKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(new CastPayload());
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(ManaPayload.ID, (payload, context) ->
                ((PlayerMagic) context.player()).magic$setMana(payload.mana()));

        ClientPlayNetworking.registerGlobalReceiver(BraceletPayload.ID, (payload, context) -> {
            if (context.player().getWorld().getEntityById(payload.entityId()) instanceof PlayerEntity player) {
                ((PlayerMagic) player).magic$getBracelets().setStack(0, payload.stack());
            }
        });

        EntityRendererRegistry.register(MagicMod.SPELL_ORB, SpellOrbRenderer::new);
        EntityRendererRegistry.register(MagicMod.ROOTS, RootsRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new BraceletFeatureRenderer(playerRenderer));
            }
        });

        HudRenderCallback.EVENT.register(ManaHud::render);
    }
}
