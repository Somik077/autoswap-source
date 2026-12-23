package org.funtown.autoswap.ui.font;

import net.minecraft.client.MinecraftClient;
import org.funtown.autoswap.AutoSwapMod;

import java.awt.Font;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class Fonts {

    public enum Type {
        DEFAULT("sf_medium"),
        REGULAR("sf_regular"),
        SEMI("sf_semibold"),
        BOLD("sf_bold"),
        MANROPEBOLD("manropebold"),
        INST("suisseintl"),
        GUIICONS("guiicons"),
        ICONS("icons"),
        ICONS2("icon2"),
        ICONSCATEGORY("categoryicons"),
        AUTOSWAP_ICONS("autoswap_icons");

        private final String fileName;

        Type(String fileName) {
            this.fileName = fileName;
        }

        public String getFileName() {
            return fileName;
        }
    }

    public static final float UI_SIZE = 10.0f;

    public static final float LINE_BOX = 8.0f;

    private record FontKey(int sizeTenths, int scale, Type type) {}

    private static final Map<FontKey, FontRenderer> FONT_CACHE = new HashMap<>();
    private static final Map<Type, Font> BASE_FONTS = new EnumMap<>(Type.class);
    private static int lastScale = -1;

    private Fonts() {}

    public static int guiScale() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getWindow() == null) return 1;
        return Math.max(1, (int) Math.round(mc.getWindow().getScaleFactor()));
    }

    public static FontRenderer ui() {
        return get(UI_SIZE, Type.DEFAULT);
    }

    public static FontRenderer icon() {
        return get(UI_SIZE, Type.AUTOSWAP_ICONS);
    }

    public static FontRenderer icon(float size) {
        return get(size, Type.AUTOSWAP_ICONS);
    }

    public static FontRenderer getSize(int size) {
        return get(size, Type.DEFAULT);
    }

    public static FontRenderer getSize(int size, Type type) {
        return get(size, type);
    }

    public static FontRenderer get(float size, Type type) {
        int scale = guiScale();
        if (scale != lastScale) {
            FONT_CACHE.clear();
            lastScale = scale;
        }
        FontKey key = new FontKey(Math.round(size * 10.0f), scale, type);
        return FONT_CACHE.computeIfAbsent(key, k -> new FontRenderer(baseFont(k.type), k.sizeTenths / 10.0f, k.scale));
    }

    private static Font baseFont(Type type) {
        return BASE_FONTS.computeIfAbsent(type, t -> {
            String path = "assets/autoswap/font/" + t.getFileName() + ".ttf";
            try (InputStream is = AutoSwapMod.class.getClassLoader().getResourceAsStream(path)) {
                if (is != null) {
                    return Font.createFont(Font.TRUETYPE_FONT, is);
                }
            } catch (Throwable ex) {
                System.err.println("AutoSwap Fonts: failed to load " + path + ": " + ex.getMessage());
            }
            return new Font(Font.SANS_SERIF, Font.PLAIN, 1);
        });
    }
}

