package org.funtown.autoswap.ui.component;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.UIRenderer;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;
import java.util.function.Function;

public class UISlider extends UIComponent {

    private static final float KNOB_RADIUS = 5.0f;
    private String label;
    private float min;
    private float max;
    private float step;
    private float value;
    private Function<Float, String> valueFormatter;
    private Consumer<Float> onChange;
    private boolean dragging;
    private float animatedPercent;

    public UISlider(String label, float x, float y, float width, float height,
                     float min, float max, float step, float initialValue,
                     Function<Float, String> valueFormatter, Consumer<Float> onChange) {
        super(x, y, width, height);
        this.label = label;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = MathHelper.clamp(initialValue, min, max);
        this.valueFormatter = valueFormatter != null ? valueFormatter : v -> String.format("%.0f", v);
        this.onChange = onChange;
        this.animatedPercent = (this.value - min) / (max - min);
    }

    public float getValue() { return value; }
    public void setValue(float value) {
        this.value = snap(value);
        this.animatedPercent = (this.value - min) / (max - min);
    }

    public void setLabel(String label) { this.label = label; }

    private float snap(float val) {
        float clamped = MathHelper.clamp(val, min, max);
        if (step > 0.0001f) {
            clamped = Math.round((clamped - min) / step) * step + min;
        }
        return MathHelper.clamp(clamped, min, max);
    }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (dragging && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) {
            dragging = false;
        }

        float fontH = r.getFontHeight();
        float labelY = y + 1;

        if (label != null && !label.isEmpty()) {
            r.drawText(label, x, labelY, ColorPalette.TEXT_SECONDARY, true);
        }

        String valueStr = valueFormatter.apply(value);
        float valWidth = r.getTextWidth(valueStr);
        r.drawText(valueStr, x + width - valWidth, labelY, ColorPalette.TEXT_PRIMARY, true);

        float trackY = y + fontH + 5;
        float trackH = 4.0f;
        float trackX = x + KNOB_RADIUS;
        float trackW = Math.max(1.0f, width - 2 * KNOB_RADIUS);

        if (dragging) {
            float snapped = valueAt(mouseX);
            if (Math.abs(snapped - value) > 0.0001f) {
                value = snapped;
                if (onChange != null) onChange.accept(value);
            }
        }

        float targetPercent = (max > min) ? MathHelper.clamp((value - min) / (max - min), 0.0f, 1.0f) : 0.0f;
        animatedPercent = UIAnimation.lerp(animatedPercent, targetPercent, 0.35f);

        r.drawRoundedRect(trackX, trackY, trackW, trackH, 2.0f, ColorPalette.CARD_BG_HOVER);

        float fillW = trackW * animatedPercent;
        if (fillW > 0.5f) {
            r.drawRoundedRect(trackX, trackY, fillW, trackH, 2.0f, ColorPalette.ACCENT);
        }

        float knobX = trackX + fillW;
        float knobY = trackY + trackH / 2.0f;

        boolean hovered = isHoveredKnob(mouseX, mouseY, trackY);
        int knobColor = dragging || hovered ? ColorPalette.TEXT_PRIMARY : 0xFFE2E8F0;
        int knobBorder = dragging ? ColorPalette.ACCENT : ColorPalette.BORDER_FOCUS;

        r.drawCircle(knobX, knobY, KNOB_RADIUS, knobColor);
        r.drawCircleOutline(knobX, knobY, KNOB_RADIUS, 1.5f, knobBorder);
    }

    private float valueAt(double mouseX) {
        float trackW = Math.max(1.0f, width - 2 * KNOB_RADIUS);
        float ratio = MathHelper.clamp(((float) mouseX - x - KNOB_RADIUS) / trackW, 0.0f, 1.0f);
        return snap(min + ratio * (max - min));
    }

    private boolean isHoveredKnob(double mouseX, double mouseY, float trackY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= trackY - 6 && mouseY <= trackY + 12;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (visible && enabled && button == 0) {
            float trackY = y + org.funtown.autoswap.ui.font.Fonts.LINE_BOX + 5;
            if (isHoveredKnob(mouseX, mouseY, trackY)) {
                dragging = true;
                value = valueAt(mouseX);
                if (onChange != null) onChange.accept(value);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
        return false;
    }
}
