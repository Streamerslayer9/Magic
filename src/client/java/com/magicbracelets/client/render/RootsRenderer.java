package com.magicbracelets.client.render;

import com.magicbracelets.entity.RootsEntity;
import com.magicbracelets.magic.Element;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class RootsRenderer extends EntityRenderer<RootsEntity> {
    private static final int ROOTS = 6;
    private static final int SEGMENTS = 28;

    public RootsRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(RootsEntity roots, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        float time = roots.age + tickDelta;
        // Shoot up quickly, hold, then sink back into the ground.
        float grow = Math.min(1f, time / 8f);
        float sink = Math.max(0f, (RootsEntity.LIFETIME - time) / 10f);
        int shown = (int) (SEGMENTS * Math.min(grow, sink));
        float width = roots.targetWidth();
        float height = roots.reachHeight() * 0.85f;
        VertexConsumer out = consumers.getBuffer(Voxels.layer());

        for (int root = 0; root < ROOTS; root++) {
            float start = root * MathHelper.TAU / ROOTS;
            for (int s = 0; s < shown; s++) {
                float t = s / (float) SEGMENTS;
                float radius = width * 0.55f + 0.6f * (1f - t) * (1f - t);
                float angle = start + t * 3.2f;
                float x = MathHelper.cos(angle) * radius;
                float z = MathHelper.sin(angle) * radius;
                float y = t * height * (0.7f + 0.3f * Voxels.noise(root, 0, 0));
                float size = 0.11f * (1f - t * 0.65f);
                int color = Element.NATURE.colors[Voxels.noise(root, s, 1) > 0.5f ? 1 : 0];
                Voxels.cube(out, matrices.peek(), x, y, z, size, color, light);
                if (Voxels.noise(root, s, 2) > 0.8f) {
                    Voxels.cube(out, matrices.peek(), x * 1.15f, y + size, z * 1.15f, 0.05f,
                            Element.NATURE.colors[2 + (s & 1)], light);
                }
            }
        }
        super.render(roots, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(RootsEntity entity) {
        return Voxels.WHITE;
    }
}
