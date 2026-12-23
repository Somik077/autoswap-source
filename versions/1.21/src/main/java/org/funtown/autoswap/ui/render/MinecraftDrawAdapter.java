package org.funtown.autoswap.ui.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.funtown.autoswap.ui.font.FontRenderer;
import org.funtown.autoswap.ui.font.Fonts;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.Deque;

public class MinecraftDrawAdapter implements UIRenderer {

    private final DrawContext context;
    private final MinecraftClient client;
    private final TextRenderer textRenderer;
    private final int gs;
    private final float inv;

    private int scissorDepth = 0;

    public MinecraftDrawAdapter(DrawContext context) {
        this.context = context;
        this.client = MinecraftClient.getInstance();
        this.textRenderer = client.textRenderer;
        this.gs = Fonts.guiScale();
        this.inv = 1.0f / gs;
    }

    public DrawContext getContext() {
        return context;
    }

    private int px(float v) {
        return Math.round(v * gs);
    }

    private void begin() {
        if (gs != 1) {
            MatrixStack m = context.getMatrices();
            m.push();
            m.scale(inv, inv, 1.0f);
        }
    }

    private void end() {
        if (gs != 1) context.getMatrices().pop();
    }

    private void rect(int x0, int y0, int x1, int y1, int color) {
        if (x1 <= x0 || y1 <= y0 || (color >>> 24) == 0) return;
        context.fill(x0, y0, x1, y1, color);
    }

    private void blit(net.minecraft.util.Identifier id, int x, int y, int u, int v, int w, int h, int texW, int texH, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) return;
        context.draw();

        float u1 = (float) u / texW;
        float u2 = (float) (u + w) / texW;
        float v1 = (float) v / texH;
        float v2 = (float) (v + h) / texH;
        int x1 = x;
        int x2 = x + w;
        int y1 = y;
        int y2 = y + h;

        RenderSystem.setShaderTexture(0, id);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_TEXTURE_COLOR
        );
        buf.vertex(mat, (float) x1, (float) y1, 0.0f).texture(u1, v1).color(color);
        buf.vertex(mat, (float) x1, (float) y2, 0.0f).texture(u1, v2).color(color);
        buf.vertex(mat, (float) x2, (float) y2, 0.0f).texture(u2, v2).color(color);
        buf.vertex(mat, (float) x2, (float) y1, 0.0f).texture(u2, v1).color(color);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    @Override
    public void fill(float x, float y, float width, float height, int color) {
        if (width <= 0 || height <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        if (x1 <= x0) x1 = x0 + 1;
        if (y1 <= y0) y1 = y0 + 1;
        begin();
        rect(x0, y0, x1, y1, color);
        end();
    }

    @Override
    public void fillGradient(float x, float y, float width, float height, int topColor, int bottomColor) {
        if (width <= 0 || height <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        if (x1 <= x0 || y1 <= y0) return;
        begin();
        context.fillGradient(x0, y0, x1, y1, topColor, bottomColor);
        end();
    }

    @Override
    public void drawBorder(float x, float y, float width, float height, float thickness, int color) {
        if (width <= 0 || height <= 0 || thickness <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        int t = Math.max(1, px(thickness));
        begin();
        borderRects(x0, y0, x1, y1, t, color);
        end();
    }

    private void borderRects(int x0, int y0, int x1, int y1, int t, int color) {
        t = Math.min(t, Math.min(x1 - x0, y1 - y0) / 2 + 1);
        rect(x0, y0, x1, y0 + t, color);
        rect(x0, y1 - t, x1, y1, color);
        rect(x0, y0 + t, x0 + t, y1 - t, color);
        rect(x1 - t, y0 + t, x1, y1 - t, color);
    }

    @Override
    public void drawRoundedRect(float x, float y, float width, float height, float radius, int color) {
        drawRoundedRect(x, y, width, height, radius, radius, radius, radius, color);
    }

    @Override
    public void drawRoundedRect(float x, float y, float width, float height,
                                float rtl, float rtr, float rbr, float rbl, int color) {
        if (width <= 0 || height <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        if (x1 <= x0 || y1 <= y0) return;
        begin();
        fillRound(x0, y0, x1, y1, px(rtl), px(rtr), px(rbr), px(rbl), color);
        end();
    }

    private void fillRound(int x0, int y0, int x1, int y1, int tl, int tr, int br, int bl, int color) {
        int w = x1 - x0, h = y1 - y0;
        if (w <= 0 || h <= 0) return;
        int maxR = Math.min(w, h) / 2;
        tl = clampInt(tl, 0, maxR);
        tr = clampInt(tr, 0, maxR);
        br = clampInt(br, 0, maxR);
        bl = clampInt(bl, 0, maxR);

        if (tl == 0 && tr == 0 && br == 0 && bl == 0) {
            rect(x0, y0, x1, y1, color);
            return;
        }

        int topH = Math.max(tl, tr);
        int botH = Math.max(bl, br);

        rect(x0, y0 + topH, x1, y1 - botH, color);

        rect(x0 + tl, y0, x1 - tr, y0 + topH, color);
        if (topH > tl) rect(x0, y0 + tl, x0 + tl, y0 + topH, color);
        if (topH > tr) rect(x1 - tr, y0 + tr, x1, y0 + topH, color);

        rect(x0 + bl, y1 - botH, x1 - br, y1, color);
        if (botH > bl) rect(x0, y1 - botH, x0 + bl, y1 - bl, color);
        if (botH > br) rect(x1 - br, y1 - botH, x1, y1 - br, color);

        if (tl > 0) blit(UIRenderAssets.discMask(tl), x0, y0, 0, 0, tl, tl, tl * 2, tl * 2, color);
        if (tr > 0) blit(UIRenderAssets.discMask(tr), x1 - tr, y0, tr, 0, tr, tr, tr * 2, tr * 2, color);
        if (br > 0) blit(UIRenderAssets.discMask(br), x1 - br, y1 - br, br, br, br, br, br * 2, br * 2, color);
        if (bl > 0) blit(UIRenderAssets.discMask(bl), x0, y1 - bl, 0, bl, bl, bl, bl * 2, bl * 2, color);
    }

    @Override
    public void drawRoundedRectGradient(float x, float y, float width, float height, float radius, int topColor, int bottomColor) {
        if (width <= 0 || height <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        int w = x1 - x0, h = y1 - y0;
        if (w <= 0 || h <= 0) return;
        int r = clampInt(px(radius), 0, Math.min(w, h) / 2);

        begin();
        if (r == 0) {
            context.fillGradient(x0, y0, x1, y1, topColor, bottomColor);
            end();
            return;
        }

        int cTop = ColorUtils.lerp(topColor, bottomColor, (r * 0.5f) / h);
        int cBot = ColorUtils.lerp(topColor, bottomColor, 1.0f - (r * 0.5f) / h);
        int cTopEdge = ColorUtils.lerp(topColor, bottomColor, (float) r / h);
        int cBotEdge = ColorUtils.lerp(topColor, bottomColor, 1.0f - (float) r / h);

        context.fillGradient(x0 + r, y0, x1 - r, y0 + r, topColor, cTopEdge);
        context.fillGradient(x0 + r, y1 - r, x1 - r, y1, cBotEdge, bottomColor);
        context.fillGradient(x0, y0 + r, x1, y1 - r, cTopEdge, cBotEdge);

        blit(UIRenderAssets.discMask(r), x0, y0, 0, 0, r, r, r * 2, r * 2, cTop);
        blit(UIRenderAssets.discMask(r), x1 - r, y0, r, 0, r, r, r * 2, r * 2, cTop);
        blit(UIRenderAssets.discMask(r), x0, y1 - r, 0, r, r, r, r * 2, r * 2, cBot);
        blit(UIRenderAssets.discMask(r), x1 - r, y1 - r, r, r, r, r, r * 2, r * 2, cBot);
        end();
    }

    @Override
    public void drawRoundedOutline(float x, float y, float width, float height, float radius, float thickness, int color) {
        if (width <= 0 || height <= 0 || thickness <= 0) return;
        int x0 = px(x), y0 = px(y), x1 = px(x + width), y1 = px(y + height);
        if (x1 <= x0 || y1 <= y0) return;
        begin();
        outlineRound(x0, y0, x1, y1, px(radius), Math.max(1, px(thickness)), color);
        end();
    }

    private void outlineRound(int x0, int y0, int x1, int y1, int r, int t, int color) {
        int w = x1 - x0, h = y1 - y0;
        int maxR = Math.min(w, h) / 2;
        r = clampInt(r, 0, maxR);

        if (r == 0) {
            borderRects(x0, y0, x1, y1, t, color);
            return;
        }
        t = clampInt(t, 1, r);

        rect(x0 + r, y0, x1 - r, y0 + t, color);
        rect(x0 + r, y1 - t, x1 - r, y1, color);
        rect(x0, y0 + r, x0 + t, y1 - r, color);
        rect(x1 - t, y0 + r, x1, y1 - r, color);

        net.minecraft.util.Identifier ring = UIRenderAssets.ringMask(r, t);
        int s = r * 2;
        blit(ring, x0, y0, 0, 0, r, r, s, s, color);
        blit(ring, x1 - r, y0, r, 0, r, r, s, s, color);
        blit(ring, x1 - r, y1 - r, r, r, r, r, s, s, color);
        blit(ring, x0, y1 - r, 0, r, r, r, s, s, color);
    }

    @Override
    public void drawCircle(float cx, float cy, float radius, int color) {
        if (radius <= 0) return;
        int r = Math.max(1, px(radius));
        int x0 = px(cx) - r, y0 = px(cy) - r;
        begin();
        fillRound(x0, y0, x0 + r * 2, y0 + r * 2, r, r, r, r, color);
        end();
    }

    @Override
    public void drawCircleOutline(float cx, float cy, float radius, float thickness, int color) {
        if (radius <= 0 || thickness <= 0) return;
        int r = Math.max(1, px(radius));
        int x0 = px(cx) - r, y0 = px(cy) - r;
        begin();
        outlineRound(x0, y0, x0 + r * 2, y0 + r * 2, r, Math.max(1, px(thickness)), color);
        end();
    }

    @Override
    public void drawArcSector(float cx, float cy, float innerR, float outerR, double startAngleRad, double endAngleRad, int color) {
        if (outerR <= 0 || outerR <= innerR) return;
        UIRenderAssets.SectorMask m = UIRenderAssets.sectorMask(innerR * gs, outerR * gs, startAngleRad, endAngleRad, 6.0f * gs);
        begin();
        blit(m.id(), px(cx) + m.offsetX(), px(cy) + m.offsetY(), 0, 0, m.width(), m.height(), m.width(), m.height(), color);
        end();
    }

    @Override
    public void drawCross(float cx, float cy, float size, float thickness, int color) {
        int s = Math.max(4, px(size));
        int tenths = Math.max(12, Math.round(thickness * gs * 10.0f));
        int x0 = px(cx) - s / 2, y0 = px(cy) - s / 2;
        begin();
        blit(UIRenderAssets.crossMask(s, tenths), x0, y0, 0, 0, s, s, s, s, color);
        end();
    }

    @Override
    public void drawText(String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        FontRenderer fr = Fonts.ui();
        if (shadow) {
            fr.drawStringWithShadow(context, text, x, y, color);
        } else {
            fr.drawString(context, text, x, y, color);
        }
    }

    @Override
    public void drawText(Text text, float x, float y, int color, boolean shadow) {
        if (text == null) return;
        drawText(text.getString(), x, y, color, shadow);
    }

    @Override
    public void drawCenteredText(String text, float cx, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        FontRenderer fr = Fonts.ui();
        if (shadow) {
            fr.drawCenteredStringWithShadow(context, text, cx, y, color);
        } else {
            fr.drawCenteredString(context, text, cx, y, color);
        }
    }

    @Override
    public void drawCenteredText(Text text, float cx, float y, int color, boolean shadow) {
        if (text == null) return;
        drawCenteredText(text.getString(), cx, y, color, shadow);
    }

    public static float textWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        return Fonts.ui().getStringWidth(text);
    }

    public static float textWidth(Text text) {
        if (text == null) return 0;
        return textWidth(text.getString());
    }

    @Override
    public float getTextWidth(String text) {
        return textWidth(text);
    }

    @Override
    public float getTextWidth(Text text) {
        return textWidth(text);
    }

    @Override
    public float getFontHeight() {
        return Fonts.LINE_BOX;
    }

    @Override
    public String ellipsize(String text, float maxWidth) {
        return Fonts.ui().ellipsize(text, maxWidth);
    }

    @Override
    public void drawIcon(String iconChar, float x, float y, float size, Fonts.Type type, int color) {
        if (iconChar == null || iconChar.isEmpty()) return;
        Fonts.get(size, type).drawString(context, iconChar, x, y, color);
    }

    @Override
    public void drawCenteredIcon(String iconChar, float cx, float cy, float size, Fonts.Type type, int color) {
        if (iconChar == null || iconChar.isEmpty()) return;
        FontRenderer fr = Fonts.get(size, type);
        fr.drawCenteredString(context, iconChar, cx, cy - fr.getFontHeight() / 2.0f, color);
    }

    @Override
    public float getIconWidth(String iconChar, float size, Fonts.Type type) {
        if (iconChar == null || iconChar.isEmpty()) return 0;
        return Fonts.get(size, type).getStringWidth(iconChar);
    }

    @Override
    public void drawItem(ItemStack stack, float x, float y, float scale) {
        if (stack == null || stack.isEmpty()) return;
        if (Math.abs(scale - 1.0f) > 0.001f) {
            context.getMatrices().push();
            context.getMatrices().translate(x, y, 0.0f);
            context.getMatrices().scale(scale, scale, 1.0f);
            context.drawItem(stack, 0, 0);
            context.getMatrices().pop();
        } else {
            context.drawItem(stack, (int) Math.round(x), (int) Math.round(y));
        }
    }

    @Override
    public void drawItemOverlay(ItemStack stack, float x, float y) {
        if (stack == null || stack.isEmpty()) return;
        context.drawItemInSlot(textRenderer, stack, (int) Math.round(x), (int) Math.round(y));
    }

    @Override
    public void pushScissor(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            context.enableScissor(0, 0, 0, 0);
        } else {
            context.enableScissor(x, y, x + width, y + height);
        }
        scissorDepth++;
    }

    @Override
    public void popScissor() {
        if (scissorDepth > 0) {
            scissorDepth--;
            context.disableScissor();
        }
    }

    @Override
    public void pushMatrix() {
        context.getMatrices().push();
    }

    @Override
    public void popMatrix() {
        context.getMatrices().pop();
    }

    @Override
    public void translate(float x, float y) {
        context.getMatrices().translate(x, y, 0.0f);
    }

    @Override
    public void scale(float sx, float sy) {
        context.getMatrices().scale(sx, sy, 1.0f);
    }

    @Override
    public int getScreenWidth() {
        return context.getScaledWindowWidth();
    }

    @Override
    public int getScreenHeight() {
        return context.getScaledWindowHeight();
    }

    private static int clampInt(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}

