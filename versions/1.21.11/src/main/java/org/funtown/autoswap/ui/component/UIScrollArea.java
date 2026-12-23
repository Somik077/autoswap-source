package org.funtown.autoswap.ui.component;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.UIRenderer;
import org.lwjgl.glfw.GLFW;

public class UIScrollArea extends UIComponent {

    private float contentHeight;
    private float scrollOffset;
    private float targetScrollOffset;
    private boolean draggingScrollbar;

    public UIScrollArea(float x, float y, float width, float height) {
        super(x, y, width, height);
        this.contentHeight = height;
    }

    public float getContentHeight() { return contentHeight; }
    public void setContentHeight(float contentHeight) {
        this.contentHeight = contentHeight;
        clampScroll();
    }

    public float getScrollOffset() { return scrollOffset; }
    public void setScrollOffset(float scrollOffset) {
        this.scrollOffset = scrollOffset;
        this.targetScrollOffset = scrollOffset;
        clampScroll();
    }

    public float getMaxScroll() {
        return Math.max(0, contentHeight - height);
    }

    private void clampScroll() {
        float max = getMaxScroll();
        targetScrollOffset = MathHelper.clamp(targetScrollOffset, 0, max);
        scrollOffset = MathHelper.clamp(scrollOffset, 0, max);
    }

    public void update() {
        scrollOffset = UIAnimation.lerp(scrollOffset, targetScrollOffset, 0.35f);
        if (Math.abs(scrollOffset - targetScrollOffset) < 0.1f) {
            scrollOffset = targetScrollOffset;
        }
    }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        update();

        if (draggingScrollbar) {
            MinecraftClient mc = MinecraftClient.getInstance();
            boolean down = mc != null && mc.getWindow() != null
                    && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down) {
                dragTo(mouseY);
            } else {
                draggingScrollbar = false;
            }
        }

        float maxScroll = getMaxScroll();
        if (maxScroll > 1.0f) {
            float barW = 4.0f;
            float barX = x + width - barW - 2.0f;
            float viewH = height;
            float thumbH = Math.max(20.0f, (viewH / contentHeight) * viewH);
            float thumbY = y + (scrollOffset / maxScroll) * (viewH - thumbH);

            boolean hovered = mouseX >= barX - 4 && mouseX <= barX + barW + 4 && mouseY >= y && mouseY <= y + height;
            int thumbColor = (draggingScrollbar || hovered) ? ColorPalette.ACCENT : ColorPalette.BORDER_DEFAULT;

            r.drawRoundedRect(barX, thumbY, barW, thumbH, 2.0f, thumbColor);
        }
    }

    public void beginRender(UIRenderer r) {
        update();
        int sx = (int) Math.floor(x);
        int sy = (int) Math.floor(y);
        r.pushScissor(sx, sy, (int) Math.ceil(x + width) - sx, (int) Math.ceil(y + height) - sy);
    }

    public void endRender(UIRenderer r) {
        r.popScissor();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!visible || !enabled) return false;
        if (isHovered(mouseX, mouseY) && getMaxScroll() > 0) {
            targetScrollOffset -= (float) (verticalAmount * 24.0);
            targetScrollOffset = MathHelper.clamp(targetScrollOffset, 0, getMaxScroll());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !enabled || button != 0) return false;

        float maxScroll = getMaxScroll();
        if (maxScroll > 1.0f) {
            float barW = 8.0f;
            float barX = x + width - barW - 1.0f;
            if (mouseX >= barX && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                draggingScrollbar = true;
                dragTo(mouseY);
                return true;
            }
        }
        return false;
    }

    private void dragTo(double mouseY) {
        float maxScroll = getMaxScroll();
        if (maxScroll <= 1.0f) return;
        float viewH = height;
        float thumbH = Math.max(20.0f, (viewH / contentHeight) * viewH);
        float track = viewH - thumbH;
        if (track <= 0) return;
        float t = ((float) mouseY - y - thumbH / 2.0f) / track;
        targetScrollOffset = MathHelper.clamp(t * maxScroll, 0, maxScroll);
        scrollOffset = targetScrollOffset;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingScrollbar) {
            dragTo(mouseY);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingScrollbar = false;
        }
        return false;
    }
}

