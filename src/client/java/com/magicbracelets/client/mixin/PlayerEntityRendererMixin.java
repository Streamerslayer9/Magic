package com.magicbracelets.client.mixin;

import com.magicbracelets.client.render.BraceletFeatureRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows the bracelet on the first person arm. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "renderArm", at = @At("TAIL"))
    private void magic$renderBracelet(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                      AbstractClientPlayerEntity player, ModelPart arm, ModelPart sleeve,
                                      CallbackInfo ci) {
        boolean right = arm == ((PlayerEntityRenderer) (Object) this).getModel().rightArm;
        if (right == (player.getMainArm() == Arm.RIGHT)) {
            BraceletFeatureRenderer.draw(matrices, consumers, light, player, arm, right);
        }
    }
}
