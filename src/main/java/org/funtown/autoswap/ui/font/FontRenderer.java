package org.funtown.autoswap.ui.font;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FontRenderer {

    private static final Map<Character, Integer> COLOR_CODES = new HashMap<>();

    static {
        COLOR_CODES.put('0', 0x000000);
        COLOR_CODES.put('1', 0x0000AA);
        COLOR_CODES.put('2', 0x00AA00);
        COLOR_CODES.put('3', 0x00AAAA);
        COLOR_CODES.put('4', 0xAA0000);
        COLOR_CODES.put('5', 0xAA00AA);
        COLOR_CODES.put('6', 0xFFAA00);
        COLOR_CODES.put('7', 0xAAAAAA);
        COLOR_CODES.put('8', 0x555555);
        COLOR_CODES.put('9', 0x5555FF);
        COLOR_CODES.put('A', 0x55FF55);
        COLOR_CODES.put('B', 0x55FFFF);
        COLOR_CODES.put('C', 0xFF5555);
        COLOR_CODES.put('D', 0xFF55FF);
        COLOR_CODES.put('E', 0xFFFF55);
        COLOR_CODES.put('F', 0xFFFFFF);
    }

    private final Font physicalFont;
    private final float scale;
    private final float lineBoxGui;
    private final int baselineOffset;
    private final Map<Integer, GlyphMap> pages = new ConcurrentHashMap<>();

    public FontRenderer(Font baseFont, float sizeGui, int guiScale) {
        this.scale = Math.max(1, guiScale);
        float ptSize = Math.max(4.0f, sizeGui * scale);
        this.physicalFont = baseFont.deriveFont(ptSize);

        FontRenderContext frc = new FontRenderContext(null, true, true);
        float capH;
        if (this.physicalFont.canDisplay('H')) {
            capH = (float) this.physicalFont.createGlyphVector(frc, "H").getVisualBounds().getHeight();
        } else if (this.physicalFont.canDisplay('A')) {
            capH = (float) this.physicalFont.createGlyphVector(frc, "A").getVisualBounds().getHeight();
        } else {
            capH = sizeGui * scale * 0.72f;
        }

        this.lineBoxGui = sizeGui == Fonts.UI_SIZE ? Fonts.LINE_BOX : sizeGui;
        this.baselineOffset = Math.round((lineBoxGui * scale + capH) / 2.0f);
    }

    public float getFontHeight() {
        return lineBoxGui;
    }

    public float getFontHeight(String text) {
        if (text == null || text.isEmpty()) return lineBoxGui;
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') lines++;
        }
        return lines * lineBoxGui + (lines - 1) * 2.0f;
    }

    private GlyphMap pageOf(char c) {
        return pages.computeIfAbsent(c >> 7, p -> new GlyphMap((char) (p << 7), (char) ((p << 7) + 128), physicalFont));
    }

    private void prepare(String text) {
        List<GlyphMap> touched = null;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 128 && c >= 32) continue;
            if (GlyphMap.isSkippable(c)) continue;
            GlyphMap map = pageOf(c);
            map.request(c);
            if (touched == null) touched = new ArrayList<>(2);
            if (!touched.contains(map)) touched.add(map);
        }
        if (touched != null) {
            for (GlyphMap m : touched) m.commit();
        }
    }

    private Glyph locate(char c) {
        if (GlyphMap.isSkippable(c)) return null;
        Glyph g = pageOf(c).getGlyph(c);
        if (g == null && c != '?') g = locate('?');
        return g;
    }

    public void drawString(GuiGraphicsExtractor context, String text, double x, double y, int color) {
        drawInternal(context, text, x, y, color, 0, 0, true);
    }

    public void drawStringWithShadow(GuiGraphicsExtractor context, String text, double x, double y, int color) {
        int alpha = (color >>> 24) & 0xFF;
        if (alpha == 0) alpha = 255;
        int shadowColor = ((alpha * 150 / 255) << 24);
        drawInternal(context, text, x, y, shadowColor, 1, 1, false);
        drawInternal(context, text, x, y, color, 0, 0, true);
    }

    public void drawCenteredString(GuiGraphicsExtractor context, String text, double cx, double y, int color) {
        drawString(context, text, cx - getStringWidth(text) / 2.0, y, color);
    }

    public void drawCenteredStringWithShadow(GuiGraphicsExtractor context, String text, double cx, double y, int color) {
        drawStringWithShadow(context, text, cx - getStringWidth(text) / 2.0, y, color);
    }

    public void drawText(GuiGraphicsExtractor context, Component text, double x, double y, int color, boolean shadow) {
        if (text == null) return;
        if (shadow) {
            drawStringWithShadow(context, text.getString(), x, y, color);
        } else {
            drawString(context, text.getString(), x, y, color);
        }
    }

    private void drawInternal(GuiGraphicsExtractor context, String text, double x, double y, int color,
                              int shiftXPx, int shiftYPx, boolean useColorCodes) {
        if (text == null || text.isEmpty() || context == null) return;
        prepare(text);

        if ((color >>> 24) == 0) color |= 0xFF000000;

        context.pose().pushMatrix();
        context.pose().scale(1.0f / scale, 1.0f / scale);

        int originX = Math.round((float) x * scale) + shiftXPx;
        int originY = Math.round((float) y * scale) + shiftYPx;
        int lineStep = Math.round((lineBoxGui + 2.0f) * scale);

        float pen = 0.0f;
        int line = 0;
        int clr = color;
        boolean colorFormat = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == '§') {
                colorFormat = true;
                continue;
            }
            if (colorFormat) {
                colorFormat = false;
                if (useColorCodes) {
                    char upper = Character.toUpperCase(c);
                    Integer rgb = COLOR_CODES.get(upper);
                    if (rgb != null) {
                        clr = (clr & 0xFF000000) | rgb;
                    } else if (upper == 'R') {
                        clr = color;
                    }
                }
                continue;
            }
            if (c == '\n') {
                line++;
                pen = 0.0f;
                continue;
            }

            Glyph g = locate(c);
            if (g == null) continue;

            if (!g.blank()) {
                int gx = originX + Math.round(pen) - g.padL();
                int gy = originY + line * lineStep + baselineOffset - g.baseline();
                GlyphMap map = g.owner();
                Identifier texId = map.getTextureIdentifier();

                if (texId != null) {
                    context.blit(RenderPipelines.GUI_TEXTURED, texId, gx, gy, (float) g.u(), (float) g.v(),
                            g.cellW(), g.cellH(), g.cellW(), g.cellH(), map.width, map.height, clr);
                }
            }
            pen += g.advance();
        }

        context.pose().popMatrix();
    }

    public float getStringWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        prepare(text);

        float current = 0;
        float max = 0;
        boolean skipNext = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (skipNext) {
                skipNext = false;
                continue;
            }
            if (c == '§') {
                skipNext = true;
                continue;
            }
            if (c == '\n') {
                max = Math.max(max, current);
                current = 0;
                continue;
            }
            Glyph g = locate(c);
            if (g != null) current += g.advance();
        }
        return Math.max(max, current) / scale;
    }

    public float getStringWidth(Component text) {
        return text != null ? getStringWidth(text.getString()) : 0;
    }

    public String trimToWidth(String text, float maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) return "";
        prepare(text);

        float left = maxWidth * scale;
        int length = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            Glyph g = locate(c);
            if (g != null) left -= g.advance();
            if (left < 0) break;
            length = i + 1;
        }
        return text.substring(0, length);
    }

    public String ellipsize(String text, float maxWidth) {
        if (text == null || text.isEmpty()) return "";
        if (getStringWidth(text) <= maxWidth) return text;
        float ell = getStringWidth("…");
        String head = trimToWidth(text, Math.max(0, maxWidth - ell));
        int end = head.length();
        while (end > 0 && head.charAt(end - 1) == ' ') end--;
        return head.substring(0, end) + "…";
    }
}
