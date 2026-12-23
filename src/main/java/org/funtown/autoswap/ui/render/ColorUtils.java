package org.funtown.autoswap.ui.render;

import java.awt.Color;

public final class ColorUtils {

    private ColorUtils() {}

    public static int rgba(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public static int rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static int red(int argb) {
        return (argb >> 16) & 0xFF;
    }

    public static int green(int argb) {
        return (argb >> 8) & 0xFF;
    }

    public static int blue(int argb) {
        return argb & 0xFF;
    }

    public static int alpha(int argb) {
        return (argb >> 24) & 0xFF;
    }

    public static float redF(int argb) {
        return red(argb) / 255.0f;
    }

    public static float greenF(int argb) {
        return green(argb) / 255.0f;
    }

    public static float blueF(int argb) {
        return blue(argb) / 255.0f;
    }

    public static float alphaF(int argb) {
        return alpha(argb) / 255.0f;
    }

    public static int applyOpacity(int argb, float opacity) {
        opacity = Math.max(0.0f, Math.min(1.0f, opacity));
        int a = (int) (alpha(argb) * opacity);
        return ((a & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    public static int multAlpha(int argb, float factor) {
        return applyOpacity(argb, factor);
    }

    public static int multiplyAlpha(int argb, float factor) {
        return applyOpacity(argb, factor);
    }

    public static int withAlpha(int argb, int newAlpha) {
        return ((newAlpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a1 = alpha(c1), a2 = alpha(c2);
        int r1 = red(c1),   r2 = red(c2);
        int g1 = green(c1), g2 = green(c2);
        int b1 = blue(c1),  b2 = blue(c2);

        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);

        return rgba(r, g, b, a);
    }

    public static int hex(String hex) {
        if (hex == null || hex.isEmpty()) return 0xFFFFFFFF;
        if (hex.startsWith("#")) hex = hex.substring(1);
        try {
            if (hex.length() == 6) {
                int rgb = Integer.parseInt(hex, 16);
                return 0xFF000000 | rgb;
            } else if (hex.length() == 8) {
                return (int) Long.parseLong(hex, 16);
            }
        } catch (NumberFormatException ignored) {}
        return 0xFFFFFFFF;
    }

    public static int brighten(int argb, float factor) {
        int a = alpha(argb);
        int r = Math.min(255, (int) (red(argb) * (1.0f + factor)));
        int g = Math.min(255, (int) (green(argb) * (1.0f + factor)));
        int b = Math.min(255, (int) (blue(argb) * (1.0f + factor)));
        return rgba(r, g, b, a);
    }

    public static int darken(int argb, float factor) {
        int a = alpha(argb);
        int r = Math.max(0, (int) (red(argb) * (1.0f - factor)));
        int g = Math.max(0, (int) (green(argb) * (1.0f - factor)));
        int b = Math.max(0, (int) (blue(argb) * (1.0f - factor)));
        return rgba(r, g, b, a);
    }

    public static String toHex(int argb, boolean includeAlpha) {
        if (includeAlpha) {
            return String.format("#%08X", argb);
        } else {
            return String.format("#%06X", argb & 0x00FFFFFF);
        }
    }

    public static String toHex(int argb) {
        return toHex(argb, false);
    }
}

