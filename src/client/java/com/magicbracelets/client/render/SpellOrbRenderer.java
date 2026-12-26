package com.magicbracelets.client.render;

import com.magicbracelets.entity.SpellOrbEntity;
import com.magicbracelets.magic.Element;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class SpellOrbRenderer extends EntityRenderer<SpellOrbEntity> {
    private static final float PIXEL = 0.075f;
    private static final float RADIUS = 0.38f;

    public SpellOrbRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(SpellOrbEntity orb, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        Element element = orb.element();
        float charge = orb.charge(tickDelta);
        float time = orb.age + tickDelta;
        int glow = element == Element.FIRE ? LightmapTextureManager.MAX_LIGHT_COORDINATE : light;
        VertexConsumer out = consumers.getBuffer(Voxels.layer());

        // The ball: pixels appear one at a time as the charge rises.
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 9f));
        float radius = RADIUS * (0.4f + 0.6f * charge);
        int n = MathHelper.ceil(radius / (PIXEL * 2));
        int frame = element == Element.SAND ? 0 : (int) (time / 3);
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                for (int k = -n; k <= n; k++) {
                    float px = i * PIXEL * 2, py = j * PIXEL * 2, pz = k * PIXEL * 2;
                    float distance = MathHelper.sqrt(px * px + py * py + pz * pz);
                    if (distance > radius || distance < radius - PIXEL * 2.5f
                            || Voxels.noise(i, j, k) > charge) {
                        continue;
                    }
                    int color = element.colors[(int) (Voxels.noise(i + frame, j, k) * 3.99f)];
                    Voxels.cube(out, matrices.peek(), px, py, pz, PIXEL, color, glow);
                }
            }
        }
        matrices.pop();

        // Loose pixels swirling around it, pulled inwards while it forms.
        int count = 32;
        for (int i = 0; i < count; i++) {
            float phase = (time * 0.035f + Voxels.noise(i, 1, 0)) % 1f;
            float orbit = radius + 0.08f + (1f - phase) * (orb.isLaunched() ? 0.15f : 0.7f);
            float angle = time * 0.25f + i * 2.4f + phase * 4f;
            float height = (Voxels.noise(i, 2, 0) - 0.5f) * orbit * 1.4f;
            Voxels.cube(out, matrices.peek(),
                    MathHelper.cos(angle) * orbit, height, MathHelper.sin(angle) * orbit,
                    PIXEL * 0.45f, element.colors[i % 4], glow);
        }
        super.render(orb, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(SpellOrbEntity entity) {
        return Voxels.WHITE;
    }
}
