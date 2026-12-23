package org.funtown.autoswap.ui.component;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.UIRenderer;

public class UIButton extends UIComponent {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        DANGER,
        GHOST,
        ACCENT_OUTLINE
    }

    private String text;
    private Runnable onClick;
    private Variant variant = Variant.SECONDARY;
    private float cornerRadius = 6.0f;
    private final UIAnimation hoverAnim = new UIAnimation(160);
    private boolean prevHovered = false;

    private String iconChar;
    private Fonts.Type iconType;
    private float iconSize = 11.0f;
    private boolean iconOnly = false;

    public UIButton(String text, float x, float y, float width, float height, Runnable onClick) {
        super(x, y, width, height);
        this.text = text;
        this.onClick = onClick;
    }

    public UIButton(String text, Runnable onClick) {
        this(text, 0, 0, 80, 20, onClick);
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Variant getVariant() { return variant; }
    public UIButton setVariant(Variant variant) {
        this.variant = variant;
        return this;
    }

    public float getCornerRadius() { return cornerRadius; }
    public UIButton setCornerRadius(float cornerRadius) {
        this.cornerRadius = cornerRadius;
        return this;
    }

    public UIButton setIcon(String iconChar) {
        return setIcon(iconChar, Fonts.Type.AUTOSWAP_ICONS, 10.0f);
    }

    public UIButton setIcon(String iconChar, Fonts.Type iconType) {
        return setIcon(iconChar, iconType, 10.0f);
    }

    public UIButton setIcon(String iconChar, Fonts.Type iconType, float iconSize) {
        this.iconChar = iconChar;
        this.iconType = iconType;
        this.iconSize = iconSize;
        return this;
    }

    public UIButton setIconOnly(boolean iconOnly) {
        this.iconOnly = iconOnly;
        return this;
    }

    public void setOnClick(Runnable onClick) { this.onClick = onClick; }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible) return;

        boolean hovered = enabled && isHovered(mouseX, mouseY);
        hoverAnim.setForward(hovered);
        float ht = hoverAnim.getValue();

        int bg, border, textColor;

        switch (variant) {
            case PRIMARY -> {
                bg = ColorUtils.lerp(ColorPalette.ACCENT, ColorPalette.ACCENT_HOVER, ht);
                border = ColorUtils.lerp(ColorPalette.ACCENT_GLOW, ColorPalette.ACCENT, ht);
                textColor = ColorPalette.TEXT_PRIMARY;
            }
            case DANGER -> {
                bg = ColorUtils.lerp(ColorPalette.DANGER, ColorPalette.DANGER_HOVER, ht);
                border = ColorUtils.applyOpacity(ColorPalette.DANGER, 0.4f + 0.3f * ht);
                textColor = ColorPalette.TEXT_PRIMARY;
            }
            case GHOST -> {
                bg = ColorUtils.applyOpacity(ColorPalette.CARD_BG_HOVER, ht * 0.7f);
                border = ColorUtils.applyOpacity(ColorPalette.BORDER_HOVER, ht * 0.5f);
                textColor = ColorUtils.lerp(ColorPalette.TEXT_SECONDARY, ColorPalette.TEXT_PRIMARY, ht);
            }
            case ACCENT_OUTLINE -> {
                bg = ColorUtils.applyOpacity(ColorPalette.ACCENT, 0.10f + 0.15f * ht);
                border = ColorUtils.lerp(ColorPalette.ACCENT, ColorPalette.ACCENT_HOVER, ht);
                textColor = ColorUtils.lerp(ColorPalette.TEXT_ACCENT, ColorPalette.TEXT_PRIMARY, ht);
            }
            case SECONDARY -> {
                bg = ColorUtils.lerp(ColorPalette.BTN_SECONDARY, ColorPalette.BTN_SEC_HOVER, ht);
                border = ColorUtils.lerp(ColorPalette.BORDER_DEFAULT, ColorPalette.BORDER_HOVER, ht);
                textColor = ColorUtils.lerp(ColorPalette.TEXT_SECONDARY, ColorPalette.TEXT_PRIMARY, ht);
            }
            default -> {
                bg = ColorPalette.BTN_SECONDARY;
                border = ColorPalette.BORDER_DEFAULT;
                textColor = ColorPalette.TEXT_PRIMARY;
            }
        }

        if (!enabled) {
            bg = ColorUtils.applyOpacity(bg, 0.4f);
            border = ColorUtils.applyOpacity(border, 0.3f);
            textColor = ColorPalette.TEXT_MUTED;
        }

        if (hovered && !prevHovered) {
            org.funtown.autoswap.ui.sound.SoundManager.playHover();
        }
        prevHovered = hovered;

        if (ColorPalette.GRADIENT_ENABLED && variant == Variant.PRIMARY && enabled) {
            int top = ColorUtils.lerp(ColorPalette.ACCENT, ColorPalette.ACCENT_HOVER, ht);
            int bot = ColorUtils.lerp(ColorPalette.GRADIENT_COLOR2, ColorUtils.brighten(ColorPalette.GRADIENT_COLOR2, 0.12f), ht);
            r.drawRoundedRectGradient(x, y, width, height, cornerRadius, top, bot);
        } else {
            r.drawRoundedRect(x, y, width, height, cornerRadius, bg);
        }
        r.drawRoundedOutline(x, y, width, height, cornerRadius, 1.0f, border);

        boolean hasIcon = iconChar != null && !iconChar.isEmpty() && iconType != null;
        boolean hasText = text != null && !text.isEmpty() && !iconOnly;

        if (hasIcon && hasText) {
            float iconW = r.getIconWidth(iconChar, iconSize, iconType);
            float fontH = r.getFontHeight();
            float gap = 5.0f;
            float maxTextW = Math.max(10.0f, width - iconW - gap - 10.0f);
            String shown = r.ellipsize(text, maxTextW);
            float textW = r.getTextWidth(shown);
            float totalW = iconW + gap + textW;

            float startX = x + (width - totalW) / 2.0f;
            float lineY = y + (height - fontH) / 2.0f;

            r.drawIcon(iconChar, startX, lineY, iconSize, iconType, textColor);
            r.drawText(shown, startX + iconW + gap, lineY, textColor, true);
        } else if (hasIcon) {
            r.drawCenteredIcon(iconChar, x + width / 2.0f, y + height / 2.0f, iconSize, iconType, textColor);
        } else if (hasText) {
            float fontH = r.getFontHeight();
            float textY = y + (height - fontH) / 2.0f;
            String shown = r.ellipsize(text, width - 8.0f);
            r.drawCenteredText(shown, x + width / 2.0f, textY, textColor, true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (visible && enabled && button == 0 && isHovered(mouseX, mouseY)) {
            playClickSound();
            if (onClick != null) onClick.run();
            return true;
        }
        return false;
    }

    public static void playClickSound() {
        org.funtown.autoswap.ui.sound.SoundManager.playClick();
    }
}

