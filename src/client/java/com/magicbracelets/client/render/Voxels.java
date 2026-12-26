package com.magicbracelets.client.render;

import com.magicbracelets.MagicMod;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Draws small coloured cubes: the "3D pixels" every spell is built from. */
public final class Voxels {
    public static final Identifier WHITE = MagicMod.id("textures/entity/white.png");

    public static RenderLayer layer() {
        return RenderLayer.getEntityCutoutNoCull(WHITE);
    }

    public static void cube(VertexConsumer out, MatrixStack.Entry entry, float x, float y, float z,
                            float half, int rgb, int light) {
        float x0 = x - half, x1 = x + half;
        float y0 = y - half, y1 = y + half;
        float z0 = z - half, z1 = z + half;
        quad(out, entry, rgb, light, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(out, entry, rgb, light, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(out, entry, rgb, light, 0, 0, -1, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(out, entry, rgb, light, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(out, entry, rgb, light, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(out, entry, rgb, light, 1, 0, 0, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(VertexConsumer out, MatrixStack.Entry entry, int rgb, int light,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 12; i += 3) {
            out.vertex(entry.getPositionMatrix(), p[i], p[i + 1], p[i + 2])
                    .color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, 255)
                    .texture(0.5f, 0.5f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(entry, nx, ny, nz);
        }
    }

    /** Stable pseudo random number from 0 to 1. */
    public static float noise(int a, int b, int c) {
        int h = a * 73428767 ^ b * 912931 ^ c * 423287;
        h ^= h >>> 13;
        h *= 1274126177;
        return ((h >>> 8) & 0xFFFF) / 65535f;
    }
}
