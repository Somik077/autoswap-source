package org.funtown.autoswap.ui.render;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface UIRenderer {

    void fill(float x, float y, float width, float height, int color);
    void fillGradient(float x, float y, float width, float height, int topColor, int bottomColor);
    void drawBorder(float x, float y, float width, float height, float thickness, int color);

    void drawRoundedRect(float x, float y, float width, float height, float radius, int color);
    void drawRoundedRect(float x, float y, float width, float height, float rTopLeft, float rTopRight, float rBottomRight, float rBottomLeft, int color);
    void drawRoundedRectGradient(float x, float y, float width, float height, float radius, int topColor, int bottomColor);
    void drawRoundedOutline(float x, float y, float width, float height, float radius, float thickness, int color);

    void drawCircle(float cx, float cy, float radius, int color);
    void drawCircleOutline(float cx, float cy, float radius, float thickness, int color);
    void drawArcSector(float cx, float cy, float innerR, float outerR, double startAngleRad, double endAngleRad, int color);

    void drawText(String text, float x, float y, int color, boolean shadow);
    void drawText(Component text, float x, float y, int color, boolean shadow);
    void drawCenteredText(String text, float cx, float y, int color, boolean shadow);
    void drawCenteredText(Component text, float cx, float y, int color, boolean shadow);
    float getTextWidth(String text);
    float getTextWidth(Component text);

    float getFontHeight();

    String ellipsize(String text, float maxWidth);

    void drawCross(float cx, float cy, float size, float thickness, int color);

    void drawIcon(String iconChar, float x, float y, float size, org.funtown.autoswap.ui.font.Fonts.Type type, int color);
    void drawCenteredIcon(String iconChar, float cx, float cy, float size, org.funtown.autoswap.ui.font.Fonts.Type type, int color);
    float getIconWidth(String iconChar, float size, org.funtown.autoswap.ui.font.Fonts.Type type);

    void drawItem(ItemStack stack, float x, float y, float scale);
    void drawItemOverlay(ItemStack stack, float x, float y);

    void pushScissor(int x, int y, int width, int height);
    void popScissor();
    void pushMatrix();
    void popMatrix();
    void translate(float x, float y);
    void scale(float sx, float sy);

    int getScreenWidth();
    int getScreenHeight();

    void drawTooltip(java.util.List<Component> text, int mouseX, int mouseY);
    void drawTooltip(ItemStack stack, int mouseX, int mouseY);
}
