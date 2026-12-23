package org.funtown.autoswap.ui.font;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class FontRenderer {

    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private static final Map<Character, Integer> COLOR_CODES = Map.ofEntries(
            Map.entry('0', 0x000000), Map.entry('1', 0x0000AA), Map.entry('2', 0x00AA00), Map.entry('3', 0x00AAAA),
            Map.entry('4', 0xAA0000), Map.entry('5', 0xAA00AA), Map.entry('6', 0xFFAA00), Map.entry('7', 0xAAAAAA),
            Map.entry('8', 0x555555), Map.entry('9', 0x5555FF), Map.entry('A', 0x55FF55), Map.entry('B', 0x55FFFF),
            Map.entry('C', 0xFF5555), Map.entry('D', 0xFF55FF), Map.entry('E', 0xFFFF55), Map.entry('F', 0xFFFFFF)
    );

    private final Map<Integer, GlyphMap> pages = new HashMap<>();
    private final Font physicalFont;
    private final float sizeGui;
    private final int scale;

    private final int baselineOffset;

    private final boolean strippedBearings;

    private final float lineBoxGui;

    public FontRenderer(Font base, float sizeGui, int scale) {
        this.sizeGui = sizeGui;
        this.scale = Math.max(1, scale);
        this.physicalFont = base.deriveFont(sizeGui * this.scale);
        this.lineBoxGui = (Math.abs(sizeGui - Fonts.UI_SIZE) < 0.01f) ? Fonts.LINE_BOX : sizeGui;

        float capHeight = 0.0f;
        for (String test : new String[]{"H", "A", "a", "D", "K", "B", "L"}) {
            if (physicalFont.canDisplay(test.charAt(0))) {
                float h = (float) physicalFont.createGlyphVector(FRC, test).getVisualBounds().getHeight();
                if (h > 0.5f) {
                    capHeight = h;
                    break;
                }
            }
        }
        if (capHeight <= 0.5f) capHeight = sizeGui * this.scale * 0.72f;

        boolean stripped = true;
        for (char probe : new char[]{'o', 'e', 'n', 'c'}) {
            if (physicalFont.canDisplay(probe) && physicalFont.createGlyphVector(FRC, String.valueOf(probe)).getVisualBounds().getX() > sizeGui * this.scale * 0.015) {
                stripped = false;
                break;
            }
        }
        this.strippedBearings = stripped;
        this.baselineOffset = Math.round(lineBoxGui * this.scale / 2.0f + capHeight / 2.0f);
    }

    public Font getFont() {
        return physicalFont;
    }

    public float getSize() {
        return sizeGui;
    }

    public int getScale() {
        return scale;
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
        return pages.computeIfAbsent(c >> 7, p -> new GlyphMap((char) (p << 7), (char) ((p << 7) + 128), physicalFont, strippedBearings));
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

    public void drawString(DrawContext context, String text, double x, double y, int color) {
        drawInternal(context, text, x, y, color, 0, 0, true);
    }

    public void drawStringWithShadow(DrawContext context, String text, double x, double y, int color) {
        int alpha = (color >>> 24) & 0xFF;
        if (alpha == 0) alpha = 255;
        int shadowColor = ((alpha * 150 / 255) << 24);
        drawInternal(context, text, x, y, shadowColor, 1, 1, false);
        drawInternal(context, text, x, y, color, 0, 0, true);
    }

    public void drawCenteredString(DrawContext context, String text, double cx, double y, int color) {
        drawString(context, text, cx - getStringWidth(text) / 2.0, y, color);
    }

    public void drawCenteredStringWithShadow(DrawContext context, String text, double cx, double y, int color) {
        drawStringWithShadow(context, text, cx - getStringWidth(text) / 2.0, y, color);
    }

    public void drawText(DrawContext context, Text text, double x, double y, int color, boolean shadow) {
        if (text == null) return;
        if (shadow) {
            drawStringWithShadow(context, text.getString(), x, y, color);
        } else {
            drawString(context, text.getString(), x, y, color);
        }
    }

    private void drawInternal(DrawContext context, String text, double x, double y, int color,
                              int shiftXPx, int shiftYPx, boolean useColorCodes) {
        if (text == null || text.isEmpty() || context == null) return;
        prepare(text);

        if ((color >>> 24) == 0) color |= 0xFF000000;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.scale(1.0f / scale, 1.0f / scale, 1.0f);

        int originX = Math.round((float) x * scale) + shiftXPx;
        int originY = Math.round((float) y * scale) + shiftYPx;
        int lineStep = Math.round((lineBoxGui + 2.0f) * scale);

        float pen = 0.0f;
        int line = 0;
        int clr = color;
        boolean colorFormat = false;

        context.draw();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Identifier currentTexture = null;
        BufferBuilder buf = null;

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

                if (texId != null && !texId.equals(currentTexture)) {
                    if (buf != null) {
                        BufferRenderer.drawWithGlobalProgram(buf.end());
                    }
                    currentTexture = texId;
                    RenderSystem.setShaderTexture(0, currentTexture);
                    buf = Tessellator.getInstance().begin(
                            VertexFormat.DrawMode.QUADS,
                            VertexFormats.POSITION_TEXTURE_COLOR
                    );
                }

                if (buf != null) {
                    float u1 = (float) g.u() / map.width;
                    float u2 = (float) (g.u() + g.cellW()) / map.width;
                    float v1 = (float) g.v() / map.height;
                    float v2 = (float) (g.v() + g.cellH()) / map.height;
                    float x1 = (float) gx;
                    float x2 = (float) (gx + g.cellW());
                    float y1 = (float) gy;
                    float y2 = (float) (gy + g.cellH());

                    buf.vertex(mat, x1, y1, 0.0f).texture(u1, v1).color(clr);
                    buf.vertex(mat, x1, y2, 0.0f).texture(u1, v2).color(clr);
                    buf.vertex(mat, x2, y2, 0.0f).texture(u2, v2).color(clr);
                    buf.vertex(mat, x2, y1, 0.0f).texture(u2, v1).color(clr);
                }
            }
            pen += g.advance();
        }

        if (buf != null) {
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        matrices.pop();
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

    public float getStringWidth(Text text) {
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

