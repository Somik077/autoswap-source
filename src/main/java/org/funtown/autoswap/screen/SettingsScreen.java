package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.AutoSwapSettings;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UIScrollArea;
import org.funtown.autoswap.ui.component.UISlider;
import org.funtown.autoswap.ui.component.UISwitch;
import org.funtown.autoswap.ui.component.UITextInput;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

public class SettingsScreen extends Screen {

    private final Screen parent;
    private UIScrollArea scrollArea;
    private UISlider delaySlider;
    private UISlider cooldownSlider;
    private UISwitch actionBarSwitch;
    private UISwitch hudItemCountsSwitch;
    private UIButton hudPosBtn;

    private UIButton soundModernBtn;
    private UIButton soundMechBtn;
    private UIButton soundVanillaBtn;
    private UIButton soundOffBtn;
    private UISlider soundVolumeSlider;

    private UITextInput hexColor1Input;
    private UIButton copyColor1Btn;
    private UIButton pasteColor1Btn;
    private UISwitch gradientSwitch;
    private UITextInput hexColor2Input;
    private UIButton copyColor2Btn;
    private UIButton pasteColor2Btn;

    private UIButton langRuBtn;
    private UIButton langEnBtn;
    private UIButton doneBtn;

    private float actLabelY;
    private float countsLabelY;
    private float soundLabelY;
    private float color1LabelY;
    private float swatch1X, swatch1Y;
    private float presetBaseY;
    private float gradLabelY;
    private float swatch2X, swatch2Y;
    private float langLabelY;

    private static final int[] PRESET_COLORS = new int[] {
            0xFF6366F1,
            0xFF06B6D4,
            0xFF10B981,
            0xFFF43F5E,
            0xFFF59E0B,
            0xFF8B5CF6
    };

    public SettingsScreen(Screen parent) {
        super(ModTranslation.t("autoswap.screen.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;

        float winW = Math.min(width - 24, 400);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float scrollW = winW - 24;
        float scrollH = winH - 40 - 36;
        scrollArea = new UIScrollArea(winX + 12, winY + 36, scrollW, scrollH);

        float contentW = scrollW - 14.0f;

        delaySlider = new UISlider(
                ModTranslation.get("autoswap.screen.settings.delay"),
                scrollArea.getX() + 4, scrollArea.getY(), contentW, 26,
                1.0f, 20.0f, 1.0f, s.stepDelayTicks,
                v -> String.format("%d tick(s)", Math.round(v)),
                v -> {
                    s.stepDelayTicks = Math.round(v);
                    AutoSwapConfig.save();
                }
        );

        cooldownSlider = new UISlider(
                ModTranslation.get("autoswap.screen.settings.cooldown"),
                scrollArea.getX() + 4, scrollArea.getY(), contentW, 26,
                0.0f, 3000.0f, 50.0f, s.swapCooldownMs,
                v -> String.format("%d ms", Math.round(v)),
                v -> {
                    s.swapCooldownMs = Math.round(v);
                    AutoSwapConfig.save();
                }
        );

        actionBarSwitch = new UISwitch(
                scrollArea.getX() + contentW - 32, scrollArea.getY(), s.showActionBar,
                checked -> {
                    s.showActionBar = checked;
                    AutoSwapConfig.save();
                }
        );

        hudItemCountsSwitch = new UISwitch(
                scrollArea.getX() + contentW - 32, scrollArea.getY(), s.hudItemCounts,
                checked -> {
                    s.hudItemCounts = checked;
                    AutoSwapConfig.save();
                }
        );

        hudPosBtn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.hud_pos"),
                scrollArea.getX() + 4, scrollArea.getY(), contentW, 22,
                () -> client.setScreen(new HudPositionScreen(this))
        ).setIcon(IconGlyphs.DRAG).setVariant(UIButton.Variant.SECONDARY);

        float soundBtnW = (contentW - 9) / 4.0f;
        String curSound = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";

        soundModernBtn = new UIButton("Modern", scrollArea.getX() + 4, scrollArea.getY(), soundBtnW, 20, () -> {
            s.soundProfile = "MODERN";
            AutoSwapConfig.save();
            refreshSoundButtons();
            UIButton.playClickSound();
        }).setVariant("MODERN".equals(curSound) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        soundMechBtn = new UIButton("Mech", scrollArea.getX() + 4, scrollArea.getY(), soundBtnW, 20, () -> {
            s.soundProfile = "MECHANICAL";
            AutoSwapConfig.save();
            refreshSoundButtons();
            UIButton.playClickSound();
        }).setVariant("MECHANICAL".equals(curSound) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        soundVanillaBtn = new UIButton("Vanilla", scrollArea.getX() + 4, scrollArea.getY(), soundBtnW, 20, () -> {
            s.soundProfile = "VANILLA";
            AutoSwapConfig.save();
            refreshSoundButtons();
            UIButton.playClickSound();
        }).setVariant("VANILLA".equals(curSound) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        soundOffBtn = new UIButton("Off", scrollArea.getX() + 4, scrollArea.getY(), soundBtnW, 20, () -> {
            s.soundProfile = "OFF";
            AutoSwapConfig.save();
            refreshSoundButtons();
        }).setVariant("OFF".equals(curSound) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        soundVolumeSlider = new UISlider(
                ModTranslation.get("autoswap.screen.settings.sound_volume"),
                scrollArea.getX() + 4, scrollArea.getY(), contentW, 26,
                0.0f, 1.0f, 0.05f, s.soundVolume,
                v -> String.format("%d%%", Math.round(v * 100)),
                v -> {
                    s.soundVolume = v;
                    AutoSwapConfig.save();
                }
        );

        float hexW = 86.0f;
        float copyW = 54.0f;
        float pasteW = 54.0f;
        float hexX = scrollArea.getX() + contentW - hexW - copyW - pasteW - 8.0f;

        hexColor1Input = new UITextInput(hexX, scrollArea.getY(), hexW, 20, "#HEX", text -> {
            int parsed = ColorUtils.hex(text);
            if (parsed != 0xFFFFFFFF || text.equalsIgnoreCase("#ffffff") || text.equalsIgnoreCase("ffffff")) {
                s.accentColor = parsed;
                ColorPalette.reload();
                AutoSwapConfig.save();
            }
        });
        hexColor1Input.setText(ColorUtils.toHex(s.accentColor));

        copyColor1Btn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.copy_hex"),
                hexX + hexW + 4, scrollArea.getY(), copyW, 20,
                () -> {
                    if (client != null && client.keyboard != null) {
                        client.keyboard.setClipboard(ColorUtils.toHex(s.accentColor));
                    }
                }
        ).setVariant(UIButton.Variant.SECONDARY);

        pasteColor1Btn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.paste_hex"),
                hexX + hexW + copyW + 8, scrollArea.getY(), pasteW, 20,
                () -> {
                    if (client != null && client.keyboard != null) {
                        String clip = client.keyboard.getClipboard();
                        int parsed = ColorUtils.hex(clip);
                        s.accentColor = parsed;
                        hexColor1Input.setText(ColorUtils.toHex(parsed));
                        ColorPalette.reload();
                        AutoSwapConfig.save();
                    }
                }
        ).setVariant(UIButton.Variant.SECONDARY);

        gradientSwitch = new UISwitch(
                scrollArea.getX() + contentW - 32, scrollArea.getY(), s.gradientEnabled,
                checked -> {
                    s.gradientEnabled = checked;
                    ColorPalette.reload();
                    AutoSwapConfig.save();
                    updateContentHeight();
                }
        );

        hexColor2Input = new UITextInput(hexX, scrollArea.getY(), hexW, 20, "#HEX", text -> {
            int parsed = ColorUtils.hex(text);
            if (parsed != 0xFFFFFFFF || text.equalsIgnoreCase("#ffffff") || text.equalsIgnoreCase("ffffff")) {
                s.gradientColor2 = parsed;
                ColorPalette.reload();
                AutoSwapConfig.save();
            }
        });
        hexColor2Input.setText(ColorUtils.toHex(s.gradientColor2));

        copyColor2Btn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.copy_hex"),
                hexX + hexW + 4, scrollArea.getY(), copyW, 20,
                () -> {
                    if (client != null && client.keyboard != null) {
                        client.keyboard.setClipboard(ColorUtils.toHex(s.gradientColor2));
                    }
                }
        ).setVariant(UIButton.Variant.SECONDARY);

        pasteColor2Btn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.paste_hex"),
                hexX + hexW + copyW + 8, scrollArea.getY(), pasteW, 20,
                () -> {
                    if (client != null && client.keyboard != null) {
                        String clip = client.keyboard.getClipboard();
                        int parsed = ColorUtils.hex(clip);
                        s.gradientColor2 = parsed;
                        hexColor2Input.setText(ColorUtils.toHex(parsed));
                        ColorPalette.reload();
                        AutoSwapConfig.save();
                    }
                }
        ).setVariant(UIButton.Variant.SECONDARY);

        boolean isRu = "ru_ru".equalsIgnoreCase(s.language);
        langRuBtn = new UIButton("Русский (RU)", scrollArea.getX() + 4, scrollArea.getY(), (contentW - 8) / 2.0f, 22, () -> {
            s.language = "ru_ru";
            AutoSwapConfig.save();
            ModTranslation.load("ru_ru");
            clearAndInit();
        }).setIcon(IconGlyphs.LANGUAGE).setVariant(isRu ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        langEnBtn = new UIButton("English (EN)", scrollArea.getX() + 4 + (contentW - 8) / 2.0f + 8, scrollArea.getY(), (contentW - 8) / 2.0f, 22, () -> {
            s.language = "en_us";
            AutoSwapConfig.save();
            ModTranslation.load("en_us");
            clearAndInit();
        }).setIcon(IconGlyphs.LANGUAGE).setVariant(!isRu ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        updateContentHeight();
        layoutContent(0.0f);

        doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.done"),
                winX + (winW - 120) / 2.0f, winY + winH - 30, 120, 22,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);
    }

    private void updateContentHeight() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        float h = 4.0f + 34 + 36 + 28 + 28 + 34 + 42 + 36 + 66 + 28;
        if (s.gradientEnabled) {
            h += 40;
        }
        h += 46 + 14.0f;
        scrollArea.setContentHeight(h);
    }

    private void layoutContent(float scrollOffset) {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        float contentW = scrollArea.getWidth() - 14.0f;
        float curY = scrollArea.getY() + 4.0f - scrollOffset;

        delaySlider.setBounds(scrollArea.getX() + 4, curY, contentW, 26);
        curY += 34;

        cooldownSlider.setBounds(scrollArea.getX() + 4, curY, contentW, 26);
        curY += 36;

        actLabelY = curY;
        actionBarSwitch.setBounds(scrollArea.getX() + contentW - 32, curY + 2, 32, 18);
        curY += 28;

        countsLabelY = curY;
        hudItemCountsSwitch.setBounds(scrollArea.getX() + contentW - 32, curY + 2, 32, 18);
        curY += 28;

        hudPosBtn.setBounds(scrollArea.getX() + 4, curY, contentW, 22);
        curY += 34;

        soundLabelY = curY;
        float soundBtnW = (contentW - 9) / 4.0f;
        soundModernBtn.setBounds(scrollArea.getX() + 4, curY + 16, soundBtnW, 20);
        soundMechBtn.setBounds(scrollArea.getX() + 4 + soundBtnW + 3, curY + 16, soundBtnW, 20);
        soundVanillaBtn.setBounds(scrollArea.getX() + 4 + (soundBtnW + 3) * 2, curY + 16, soundBtnW, 20);
        soundOffBtn.setBounds(scrollArea.getX() + 4 + (soundBtnW + 3) * 3, curY + 16, soundBtnW, 20);
        curY += 42;

        soundVolumeSlider.setBounds(scrollArea.getX() + 4, curY, contentW, 26);
        curY += 36;

        color1LabelY = curY;
        swatch1X = scrollArea.getX() + 4;
        swatch1Y = curY + 14;

        float hexW = 86.0f;
        float copyW = 54.0f;
        float pasteW = 54.0f;
        float hexX = scrollArea.getX() + contentW - hexW - copyW - pasteW - 8.0f;

        hexColor1Input.setBounds(hexX, curY + 14, hexW, 20);
        copyColor1Btn.setBounds(hexX + hexW + 4, curY + 14, copyW, 20);
        pasteColor1Btn.setBounds(hexX + hexW + copyW + 8, curY + 14, pasteW, 20);

        presetBaseY = swatch1Y + 26;
        curY += 66;

        gradLabelY = curY;
        gradientSwitch.setBounds(scrollArea.getX() + contentW - 32, curY + 2, 32, 18);
        curY += 28;

        if (s.gradientEnabled) {
            swatch2X = scrollArea.getX() + 4;
            swatch2Y = curY + 14;
            hexColor2Input.setBounds(hexX, curY + 14, hexW, 20);
            copyColor2Btn.setBounds(hexX + hexW + 4, curY + 14, copyW, 20);
            pasteColor2Btn.setBounds(hexX + hexW + copyW + 8, curY + 14, pasteW, 20);
            curY += 40;
        }

        langLabelY = curY;
        langRuBtn.setBounds(scrollArea.getX() + 4, curY + 16, (contentW - 8) / 2.0f, 22);
        langEnBtn.setBounds(scrollArea.getX() + 4 + (contentW - 8) / 2.0f + 8, curY + 16, (contentW - 8) / 2.0f, 22);
        curY += 46;
    }

    private void refreshSoundButtons() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        String cur = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";
        soundModernBtn.setVariant("MODERN".equals(cur) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);
        soundMechBtn.setVariant("MECHANICAL".equals(cur) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);
        soundVanillaBtn.setVariant("VANILLA".equals(cur) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);
        soundOffBtn.setVariant("OFF".equals(cur) ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 400);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawCenteredIcon(IconGlyphs.SETTINGS, winX + winW / 2.0f - r.getTextWidth(title) / 2.0f - 10, winY + 15 + r.getFontHeight() / 2.0f, 12.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawCenteredText(title, winX + winW / 2.0f + 6, winY + 15, ColorPalette.TEXT_PRIMARY, true);

        scrollArea.beginRender(r);

        layoutContent(scrollArea.getScrollOffset());
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;

        delaySlider.render(r, mouseX, mouseY, delta);
        cooldownSlider.render(r, mouseX, mouseY, delta);

        r.drawText(ModTranslation.get("autoswap.screen.settings.actionbar"), scrollArea.getX() + 4, actLabelY + 2 + (18 - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_SECONDARY, true);
        actionBarSwitch.render(r, mouseX, mouseY, delta);

        r.drawText(ModTranslation.get("autoswap.screen.settings.hud_counts"), scrollArea.getX() + 4, countsLabelY + 2 + (18 - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_SECONDARY, true);
        hudItemCountsSwitch.render(r, mouseX, mouseY, delta);

        hudPosBtn.render(r, mouseX, mouseY, delta);

        r.drawText(ModTranslation.get("autoswap.screen.settings.sound_profile"), scrollArea.getX() + 4, soundLabelY, ColorPalette.TEXT_SECONDARY, true);
        soundModernBtn.render(r, mouseX, mouseY, delta);
        soundMechBtn.render(r, mouseX, mouseY, delta);
        soundVanillaBtn.render(r, mouseX, mouseY, delta);
        soundOffBtn.render(r, mouseX, mouseY, delta);
        soundVolumeSlider.render(r, mouseX, mouseY, delta);

        r.drawText(ModTranslation.get("autoswap.screen.settings.theme_color"), scrollArea.getX() + 4, color1LabelY, ColorPalette.TEXT_SECONDARY, true);

        boolean swatch1Hovered = mouseX >= swatch1X && mouseX <= swatch1X + 20 && mouseY >= swatch1Y && mouseY <= swatch1Y + 20;
        r.drawRoundedRect(swatch1X, swatch1Y, 20, 20, 4.0f, s.accentColor);
        r.drawRoundedOutline(swatch1X, swatch1Y, 20, 20, 4.0f, swatch1Hovered ? 1.5f : 1.0f, swatch1Hovered ? 0xFFFFFFFF : ColorPalette.BORDER_DEFAULT);
        if (swatch1Hovered) {
            r.drawCenteredIcon(IconGlyphs.EDIT, swatch1X + 10, swatch1Y + 10, 8.0f, Fonts.Type.AUTOSWAP_ICONS, 0xFFFFFFFF);
        }

        hexColor1Input.render(r, mouseX, mouseY, delta);
        copyColor1Btn.render(r, mouseX, mouseY, delta);
        pasteColor1Btn.render(r, mouseX, mouseY, delta);

        for (int i = 0; i < PRESET_COLORS.length; i++) {
            float cx = swatch1X + 8 + i * 22;
            float cy = presetBaseY + 6;
            r.drawCircle(cx, cy, 7.0f, PRESET_COLORS[i]);
            if (s.accentColor == PRESET_COLORS[i]) {
                r.drawCircleOutline(cx, cy, 9.0f, 1.5f, ColorPalette.TEXT_PRIMARY);
            }
        }

        r.drawText(ModTranslation.get("autoswap.screen.settings.gradient"), scrollArea.getX() + 4, gradLabelY + 2 + (18 - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_SECONDARY, true);
        gradientSwitch.render(r, mouseX, mouseY, delta);

        if (s.gradientEnabled) {
            boolean swatch2Hovered = mouseX >= swatch2X && mouseX <= swatch2X + 20 && mouseY >= swatch2Y && mouseY <= swatch2Y + 20;
            r.drawRoundedRect(swatch2X, swatch2Y, 20, 20, 4.0f, s.gradientColor2);
            r.drawRoundedOutline(swatch2X, swatch2Y, 20, 20, 4.0f, swatch2Hovered ? 1.5f : 1.0f, swatch2Hovered ? 0xFFFFFFFF : ColorPalette.BORDER_DEFAULT);
            if (swatch2Hovered) {
                r.drawCenteredIcon(IconGlyphs.EDIT, swatch2X + 10, swatch2Y + 10, 8.0f, Fonts.Type.AUTOSWAP_ICONS, 0xFFFFFFFF);
            }

            hexColor2Input.render(r, mouseX, mouseY, delta);
            copyColor2Btn.render(r, mouseX, mouseY, delta);
            pasteColor2Btn.render(r, mouseX, mouseY, delta);
        }

        langRuBtn.render(r, mouseX, mouseY, delta);
        langEnBtn.render(r, mouseX, mouseY, delta);

        scrollArea.endRender(r);
        scrollArea.render(r, mouseX, mouseY, delta);

        doneBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (doneBtn.mouseClicked(mx, my, btn)) return true;

        if (scrollArea.isHovered(mx, my)) {
            layoutContent(scrollArea.getScrollOffset());
            AutoSwapSettings s = AutoSwapConfig.getInstance().settings;

            if (delaySlider.mouseClicked(mx, my, btn)) return true;
            if (cooldownSlider.mouseClicked(mx, my, btn)) return true;
            if (actionBarSwitch.mouseClicked(mx, my, btn)) return true;
            if (hudItemCountsSwitch.mouseClicked(mx, my, btn)) return true;
            if (hudPosBtn.mouseClicked(mx, my, btn)) return true;

            if (soundModernBtn.mouseClicked(mx, my, btn)) return true;
            if (soundMechBtn.mouseClicked(mx, my, btn)) return true;
            if (soundVanillaBtn.mouseClicked(mx, my, btn)) return true;
            if (soundOffBtn.mouseClicked(mx, my, btn)) return true;
            if (soundVolumeSlider.mouseClicked(mx, my, btn)) return true;

            if (mx >= swatch1X && mx <= swatch1X + 20 && my >= swatch1Y && my <= swatch1Y + 20 && btn == 0) {
                UIButton.playClickSound();
                if (client != null) {
                    client.setScreen(new ColorPickerScreen(this, s.accentColor, newColor -> {
                        s.accentColor = newColor;
                        hexColor1Input.setText(ColorUtils.toHex(newColor));
                        ColorPalette.reload();
                        AutoSwapConfig.save();
                    }));
                }
                return true;
            }

            if (hexColor1Input.mouseClicked(mx, my, btn)) return true;
            if (copyColor1Btn.mouseClicked(mx, my, btn)) return true;
            if (pasteColor1Btn.mouseClicked(mx, my, btn)) return true;

            for (int i = 0; i < PRESET_COLORS.length; i++) {
                float cx = swatch1X + 8 + i * 22;
                float cy = presetBaseY + 6;
                double distSq = (mx - cx) * (mx - cx) + (my - cy) * (my - cy);
                if (distSq <= 100) {
                    s.accentColor = PRESET_COLORS[i];
                    hexColor1Input.setText(ColorUtils.toHex(s.accentColor));
                    ColorPalette.reload();
                    AutoSwapConfig.save();
                    UIButton.playClickSound();
                    return true;
                }
            }

            if (gradientSwitch.mouseClicked(mx, my, btn)) return true;

            if (s.gradientEnabled) {
                if (mx >= swatch2X && mx <= swatch2X + 20 && my >= swatch2Y && my <= swatch2Y + 20 && btn == 0) {
                    UIButton.playClickSound();
                    if (client != null) {
                        client.setScreen(new ColorPickerScreen(this, s.gradientColor2, newColor -> {
                            s.gradientColor2 = newColor;
                            hexColor2Input.setText(ColorUtils.toHex(newColor));
                            ColorPalette.reload();
                            AutoSwapConfig.save();
                        }));
                    }
                    return true;
                }

                if (hexColor2Input.mouseClicked(mx, my, btn)) return true;
                if (copyColor2Btn.mouseClicked(mx, my, btn)) return true;
                if (pasteColor2Btn.mouseClicked(mx, my, btn)) return true;
            }

            if (langRuBtn.mouseClicked(mx, my, btn)) return true;
            if (langEnBtn.mouseClicked(mx, my, btn)) return true;
        }

        if (scrollArea.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(Click click) {
        delaySlider.mouseReleased(click.x(), click.y(), click.button());
        cooldownSlider.mouseReleased(click.x(), click.y(), click.button());
        soundVolumeSlider.mouseReleased(click.x(), click.y(), click.button());
        scrollArea.mouseReleased(click.x(), click.y(), click.button());
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (scrollArea.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        int mod = input.modifiers();
        if (hexColor1Input.charTyped(chr, mod)) return true;
        if (hexColor2Input != null && hexColor2Input.charTyped(chr, mod)) return true;
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (hexColor1Input.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;
        if (hexColor2Input != null && hexColor2Input.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;

        InputUtil.Key key = InputUtil.fromKeyCode(input);
        if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        AutoSwapConfig.save();
        ColorPalette.reload();
        if (client != null) {
            if (parent instanceof AutoSwapConfigScreen cfg) {
                cfg.refresh();
            }
            client.setScreen(parent);
        }
    }
}
