package org.funtown.autoswap.ui.component;

import org.funtown.autoswap.ui.animation.Easing;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.UIRenderer;

import java.util.function.Consumer;

public class UISwitch extends UIComponent {

    private boolean checked;
    private Consumer<Boolean> onToggle;
    private final UIAnimation toggleAnim;

    public UISwitch(float x, float y, boolean initialChecked, Consumer<Boolean> onToggle) {
        super(x, y, 32, 18);
        this.checked = initialChecked;
        this.onToggle = onToggle;
        this.toggleAnim = new UIAnimation(180, Easing.DECELERATE, initialChecked);
    }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) {
        this.checked = checked;
        this.toggleAnim.setForward(checked);
    }

    public void setOnToggle(Consumer<Boolean> onToggle) { this.onToggle = onToggle; }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible) return;

        float t = toggleAnim.getValue();
        float radius = height / 2.0f;

        int offBg = ColorPalette.CARD_BG_HOVER;
        int onBg = ColorPalette.SUCCESS;
        int trackColor = ColorUtils.lerp(offBg, onBg, t);

        int offBorder = ColorPalette.BORDER_DEFAULT;
        int onBorder = ColorPalette.SUCCESS;
        int borderColor = ColorUtils.lerp(offBorder, onBorder, t);

        r.drawRoundedRect(x, y, width, height, radius, trackColor);
        r.drawRoundedOutline(x, y, width, height, radius, 1.0f, borderColor);

        float padding = 2.0f;
        float knobSize = height - padding * 2.0f;
        float minX = x + padding;
        float maxX = x + width - padding - knobSize;
        float knobX = minX + (maxX - minX) * t;
        float knobY = y + padding;

        int knobColor = ColorPalette.TEXT_PRIMARY;
        r.drawCircle(knobX + knobSize / 2.0f, knobY + knobSize / 2.0f, knobSize / 2.0f, knobColor);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (visible && enabled && button == 0 && isHovered(mouseX, mouseY)) {
            UIButton.playClickSound();
            setChecked(!checked);
            if (onToggle != null) onToggle.accept(checked);
            return true;
        }
        return false;
    }
}
