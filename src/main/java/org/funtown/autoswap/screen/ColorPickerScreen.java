package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UISlider;
import org.funtown.autoswap.ui.component.UITextInput;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public class ColorPickerScreen extends Screen {

    private final Screen parent;
    private final int initialColor;
    private int currentColor;
    private final Consumer<Integer> onSelect;

    private UISlider rSlider;
    private UISlider gSlider;
    private UISlider bSlider;
    private UITextInput hexInput;
    private UIButton applyBtn;
    private UIButton cancelBtn;

    private static final int[] PRESETS = new int[] {
            0xFFEF4444,
            0xFFF97316,
            0xFFF59E0B,
            0xFFEAB308,
            0xFF84CC16,
            0xFF22C55E,

            0xFF10B981,
            0xFF06B6D4,
            0xFF0EA5E9,
            0xFF3B82F6,
            0xFF6366F1,
            0xFF8B5CF6,

            0xFFA855F7,
            0xFFD946EF,
            0xFFEC4899,
            0xFFF43F5E,
            0xFFFB7185,
            0xFF14B8A6,

            0xFFFFFFFF,
            0xFFCBD5E1,
            0xFF64748B,
            0xFF334155,
            0xFF0F172A,
            0xFFFBBF24
    };

    public ColorPickerScreen(Screen parent, int initialColor, Consumer<Integer> onSelect) {
        super(ModTranslation.t("autoswap.screen.color_picker.title"));
        this.parent = parent;
        this.initialColor = initialColor;
        this.currentColor = initialColor;
        this.onSelect = onSelect;
    }

    @Override
    protected void init() {
        float winW = Math.min(width - 24, 280);
        float winH = Math.min(height - 24, 305);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float contentW = winW - 32.0f;

        float previewY = winY + 34.0f;
        float hexW = 80.0f;
        float hexX = winX + winW - 16.0f - hexW;
        hexInput = new UITextInput(hexX, previewY + 1.0f, hexW, 20.0f, "#HEX", text -> {
            int parsed = ColorUtils.hex(text);
            if (parsed != 0xFFFFFFFF || text.equalsIgnoreCase("#ffffff") || text.equalsIgnoreCase("ffffff")) {
                setColorFromExternal(parsed);
            }
        });
        hexInput.setText(ColorUtils.toHex(currentColor));

        float sliderY = winY + 176.0f;
        int rVal = (currentColor >> 16) & 0xFF;
        int gVal = (currentColor >> 8) & 0xFF;
        int bVal = currentColor & 0xFF;

        rSlider = new UISlider(
                "R", winX + 16, sliderY, contentW, 22.0f,
                0.0f, 255.0f, 1.0f, rVal,
                v -> String.format("R: %d", Math.round(v)),
                v -> updateColorFromSliders()
        );

        gSlider = new UISlider(
                "G", winX + 16, sliderY + 26.0f, contentW, 22.0f,
                0.0f, 255.0f, 1.0f, gVal,
                v -> String.format("G: %d", Math.round(v)),
                v -> updateColorFromSliders()
        );

        bSlider = new UISlider(
                "B", winX + 16, sliderY + 52.0f, contentW, 22.0f,
                0.0f, 255.0f, 1.0f, bVal,
                v -> String.format("B: %d", Math.round(v)),
                v -> updateColorFromSliders()
        );

        float btnY = winY + winH - 28.0f;
        float btnW = (contentW - 8.0f) / 2.0f;

        cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.color_picker.cancel"),
                winX + 16, btnY, btnW, 20.0f,
                this::close
        ).setIcon(IconGlyphs.CLOSE).setVariant(UIButton.Variant.SECONDARY);

        applyBtn = new UIButton(
                ModTranslation.get("autoswap.screen.color_picker.apply"),
                winX + 16 + btnW + 8.0f, btnY, btnW, 20.0f,
                () -> {
                    if (onSelect != null) {
                        onSelect.accept(currentColor);
                    }
                    close();
                }
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);
    }

    private void updateColorFromSliders() {
        int r = Math.round(rSlider.getValue());
        int g = Math.round(gSlider.getValue());
        int b = Math.round(bSlider.getValue());
        currentColor = 0xFF000000 | (r << 16) | (g << 8) | b;
        hexInput.setText(ColorUtils.toHex(currentColor));
    }

    private void setColorFromExternal(int color) {
        currentColor = color;
        int r = (currentColor >> 16) & 0xFF;
        int g = (currentColor >> 8) & 0xFF;
        int b = currentColor & 0xFF;
        if (rSlider != null) rSlider.setValue(r);
        if (gSlider != null) gSlider.setValue(g);
        if (bSlider != null) bSlider.setValue(b);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 280);
        float winH = Math.min(height - 24, 305);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawCenteredIcon(IconGlyphs.SETTINGS, winX + winW / 2.0f - r.getTextWidth(title) / 2.0f - 10, winY + 14 + r.getFontHeight() / 2.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawCenteredText(title, winX + winW / 2.0f + 6, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        float previewY = winY + 34.0f;
        float oldW = 42.0f;
        float newW = 76.0f;
        float swatchH = 22.0f;

        r.drawRoundedRect(winX + 16, previewY, oldW, swatchH, 4.0f, initialColor);
        r.drawRoundedOutline(winX + 16, previewY, oldW, swatchH, 4.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawText("→", winX + 16 + oldW + 6, previewY + (swatchH - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_MUTED, false);

        float newX = winX + 16 + oldW + 20.0f;
        r.drawRoundedRect(newX, previewY, newW, swatchH, 4.0f, currentColor);
        r.drawRoundedOutline(newX, previewY, newW, swatchH, 4.0f, 1.5f, ColorPalette.BORDER_FOCUS);

        hexInput.render(r, mouseX, mouseY, delta);

        float palLabelY = previewY + 28.0f;
        r.drawText(ModTranslation.get("autoswap.screen.color_picker.presets"), winX + 16, palLabelY, ColorPalette.TEXT_SECONDARY, true);

        float gridY = palLabelY + 14.0f;
        float swatchW = 36.0f;
        float gridSwatchH = 17.0f;
        float gap = 6.0f;
        float startGridX = winX + 16.0f;

        for (int i = 0; i < PRESETS.length; i++) {
            int col = i % 6;
            int row = i / 6;
            float cx = startGridX + col * (swatchW + gap);
            float cy = gridY + row * (gridSwatchH + gap);

            boolean isCurrent = (currentColor == PRESETS[i]);
            boolean isHovered = mouseX >= cx && mouseX <= cx + swatchW && mouseY >= cy && mouseY <= cy + gridSwatchH;

            r.drawRoundedRect(cx, cy, swatchW, gridSwatchH, 3.5f, PRESETS[i]);

            if (isCurrent) {
                r.drawRoundedOutline(cx, cy, swatchW, gridSwatchH, 3.5f, 1.8f, 0xFFFFFFFF);
                r.drawCircle(cx + swatchW / 2.0f, cy + gridSwatchH / 2.0f, 2.5f, 0xFFFFFFFF);
            } else if (isHovered) {
                r.drawRoundedOutline(cx, cy, swatchW, gridSwatchH, 3.5f, 1.2f, ColorPalette.BORDER_FOCUS);
            } else {
                r.drawRoundedOutline(cx, cy, swatchW, gridSwatchH, 3.5f, 0.8f, ColorPalette.BORDER_SUBTLE);
            }
        }

        rSlider.render(r, mouseX, mouseY, delta);
        gSlider.render(r, mouseX, mouseY, delta);
        bSlider.render(r, mouseX, mouseY, delta);

        cancelBtn.render(r, mouseX, mouseY, delta);
        applyBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (cancelBtn.mouseClicked(mx, my, btn)) return true;
        if (applyBtn.mouseClicked(mx, my, btn)) return true;

        if (hexInput.mouseClicked(mx, my, btn)) return true;
        if (rSlider.mouseClicked(mx, my, btn)) return true;
        if (gSlider.mouseClicked(mx, my, btn)) return true;
        if (bSlider.mouseClicked(mx, my, btn)) return true;

        float winW = Math.min(width - 24, 280);
        float winH = Math.min(height - 24, 305);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float gridY = winY + 34.0f + 28.0f + 14.0f;
        float swatchW = 36.0f;
        float gridSwatchH = 17.0f;
        float gap = 6.0f;
        float startGridX = winX + 16.0f;

        for (int i = 0; i < PRESETS.length; i++) {
            int col = i % 6;
            int row = i / 6;
            float cx = startGridX + col * (swatchW + gap);
            float cy = gridY + row * (gridSwatchH + gap);

            if (mx >= cx && mx <= cx + swatchW && my >= cy && my <= cy + gridSwatchH && btn == 0) {
                setColorFromExternal(PRESETS[i]);
                hexInput.setText(ColorUtils.toHex(currentColor));
                UIButton.playClickSound();
                return true;
            }
        }

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(Click click) {
        rSlider.mouseReleased(click.x(), click.y(), click.button());
        gSlider.mouseReleased(click.x(), click.y(), click.button());
        bSlider.mouseReleased(click.x(), click.y(), click.button());
        return super.mouseReleased(click);
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        int mod = input.modifiers();
        if (hexInput.charTyped(chr, mod)) return true;
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (hexInput.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;

        InputUtil.Key key = InputUtil.fromKeyCode(input);
        if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}

