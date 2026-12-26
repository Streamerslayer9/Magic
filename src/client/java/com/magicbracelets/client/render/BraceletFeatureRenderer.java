package com.magicbracelets.client.render;

import com.magicbracelets.magic.PlayerMagic;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;

/** Draws the worn bracelet around the wrist of the main arm. */
public class BraceletFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    public BraceletFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        boolean right = player.getMainArm() == Arm.RIGHT;
        ModelPart arm = right ? getContextModel().rightArm : getContextModel().leftArm;
        draw(matrices, consumers, light, player, arm, right);
    }

    public static void draw(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                            AbstractClientPlayerEntity player, ModelPart arm, boolean right) {
        ItemStack stack = ((PlayerMagic) player).magic$getBracelets().getStack(0);
        if (stack.isEmpty()) {
            return;
        }
        matrices.push();
        arm.rotate(matrices);
        matrices.translate((right ? -1f : 1f) / 16f, 7.5f / 16f, 0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f));
        if (!right) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        }
        MinecraftClient.getInstance().getItemRenderer().renderItem(stack, ModelTransformationMode.NONE,
                light, OverlayTexture.DEFAULT_UV, matrices, consumers, player.getWorld(), player.getId());
        matrices.pop();
    }
}
