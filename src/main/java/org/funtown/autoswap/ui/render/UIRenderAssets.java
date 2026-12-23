package org.funtown.autoswap.ui.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class UIRenderAssets {

    private static final Map<Integer, Identifier> SWAP_MASKS = new HashMap<>();
    private static final Map<Integer, Identifier> DISC_MASKS = new HashMap<>();
    private static final Map<Long, Identifier> RING_MASKS = new HashMap<>();
    private static final Map<Long, Identifier> CROSS_MASKS = new HashMap<>();
    private static final Map<String, SectorMask> SECTOR_MASKS = new HashMap<>();
    private static int idCounter = 0;

    public record SectorMask(Identifier id, int width, int height, int offsetX, int offsetY) {}

    private UIRenderAssets() {}

    public static void ensureInitialized() {}

    public static Identifier discMask(int r) {
        return DISC_MASKS.computeIfAbsent(r, k -> {
            int size = k * 2;
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float d = (float) Math.hypot(x + 0.5f - k, y + 0.5f - k);
                    img.setPixel(x, y, whiteWithAlpha(clamp01(k - d + 0.5f)));
                }
            }
            return register("disc", img);
        });
    }

    public static Identifier ringMask(int r, int t) {
        long key = ((long) r << 32) | (t & 0xFFFFFFFFL);
        return RING_MASKS.computeIfAbsent(key, k -> {
            int size = r * 2;
            float inner = Math.max(0, r - t);
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float d = (float) Math.hypot(x + 0.5f - r, y + 0.5f - r);
                    float outer = clamp01(r - d + 0.5f);
                    float in = inner <= 0 ? 1.0f : clamp01(d - inner + 0.5f);
                    img.setPixel(x, y, whiteWithAlpha(outer * in));
                }
            }
            return register("ring", img);
        });
    }

    public static Identifier crossMask(int size, int strokeTenths) {
        long key = ((long) size << 32) | strokeTenths;
        return CROSS_MASKS.computeIfAbsent(key, k -> {
            float stroke = strokeTenths / 10.0f;
            float m = stroke * 0.5f + 0.5f;
            float lo = m, hi = size - m;
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, size, size, false);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float px = x + 0.5f, py = y + 0.5f;
                    float d1 = distToSegment(px, py, lo, lo, hi, hi);
                    float d2 = distToSegment(px, py, hi, lo, lo, hi);
                    float d = Math.min(d1, d2);
                    img.setPixel(x, y, whiteWithAlpha(clamp01(stroke * 0.5f - d + 0.5f)));
                }
            }
            return register("cross", img);
        });
    }

    public static Identifier swapMask(int size) {
        return SWAP_MASKS.computeIfAbsent(size, side -> {
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, side, side, false);
            float halfStroke = Math.max(0.5f, side * 0.045f);
            for (int y = 0; y < side; y++) {
                for (int x = 0; x < side; x++) {
                    float px = x + 0.5f, py = y + 0.5f;
                    float d = Math.min(arrowDistance(px, py, side), arrowDistance(side - px, side - py, side));
                    img.setPixel(x, y, whiteWithAlpha(halfStroke + 0.5f - d));
                }
            }
            return register("swap", img);
        });
    }

    private static float arrowDistance(float x, float y, float size) {
        float tipX = 0.89f * size, tipY = 0.32f * size;
        float shaft = distToSegment(x, y, 0.11f * size, tipY, tipX, tipY);
        float head = distToSegment(x, y, 0.69f * size, 0.12f * size, tipX, tipY);
        return Math.min(shaft, head);
    }

    public static SectorMask sectorMask(float rIn, float rOut, double startRad, double endRad, float roundPx) {
        String key = Math.round(rIn * 4) + "_" + Math.round(rOut * 4) + "_" + Math.round(startRad * 2000)
                + "_" + Math.round(endRad * 2000) + "_" + Math.round(roundPx * 4);
        return SECTOR_MASKS.computeIfAbsent(key, k -> buildSector(rIn, rOut, startRad, endRad, roundPx));
    }

    private static SectorMask buildSector(float rIn, float rOut, double startRad, double endRad, float roundPx) {
        double mid = (startRad + endRad) * 0.5;
        double half = (endRad - startRad) * 0.5;
        float rc = Math.max(0.5f, Math.min(roundPx, (rOut - rIn) * 0.45f));

        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        int steps = 48;
        for (int i = 0; i <= steps; i++) {
            double a = startRad + (endRad - startRad) * i / steps;
            for (float rr : new float[]{rIn, rOut}) {
                float sx = (float) (Math.sin(a) * rr);
                float sy = (float) (-Math.cos(a) * rr);
                minX = Math.min(minX, sx);
                maxX = Math.max(maxX, sx);
                minY = Math.min(minY, sy);
                maxY = Math.max(maxY, sy);
            }
        }
        int x0 = (int) Math.floor(minX) - 3;
        int y0 = (int) Math.floor(minY) - 3;
        int w = (int) Math.ceil(maxX) + 3 - x0;
        int h = (int) Math.ceil(maxY) + 3 - y0;

        NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, false);
        for (int j = 0; j < h; j++) {
            float py = y0 + j + 0.5f;
            for (int i = 0; i < w; i++) {
                float px = x0 + i + 0.5f;

                float r = (float) Math.hypot(px, py);
                double ang = Math.atan2(px, -py);
                if (ang < 0.0) ang += Math.PI * 2.0;

                float rSkel = Math.max(rIn + rc, Math.min(rOut - rc, r));
                double dTheta = rc / Math.max(1.0f, rSkel);
                double clampedHalf = Math.max(0.0, half - dTheta);

                double diff = Math.IEEEremainder(ang - mid, Math.PI * 2.0);
                double clampedDiff = Math.max(-clampedHalf, Math.min(clampedHalf, diff));

                double target = mid + clampedDiff;
                float qx = (float) (Math.sin(target) * rSkel);
                float qy = (float) (-Math.cos(target) * rSkel);

                float dist = (float) Math.hypot(px - qx, py - qy) - rc;
                img.setPixel(i, j, whiteWithAlpha(clamp01(0.5f - dist)));
            }
        }
        return new SectorMask(register("sector", img), w, h, x0, y0);
    }

    private static Identifier register(String kind, NativeImage img) {
        Minecraft mc = Minecraft.getInstance();
        Identifier id = Identifier.fromNamespaceAndPath("autoswap", "ui_" + kind + "_" + (++idCounter));
        LinearDynamicTexture tex = new LinearDynamicTexture(() -> "autoswap_" + kind, img);
        if (mc != null && mc.getTextureManager() != null) {
            mc.getTextureManager().register(id, tex);
        }
        return id;
    }

    private static int whiteWithAlpha(float alpha) {
        int a = Math.round(clamp01(alpha) * 255.0f);
        return (a << 24) | 0x00FFFFFF;
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    private static float distToSegment(float px, float py, float ax, float ay, float bx, float by) {
        float abx = bx - ax, aby = by - ay;
        float t = ((px - ax) * abx + (py - ay) * aby) / (abx * abx + aby * aby);
        t = clamp01(t);
        return (float) Math.hypot(px - (ax + abx * t), py - (ay + aby * t));
    }
}
