package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.AutoSwapSettings;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.hud.SwapHud;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

public class HudPositionScreen extends Screen {

    private final Screen parent;
    private float toastX;
    private float toastY;
    private boolean dragging = false;
    private float dragOffsetX;
    private float dragOffsetY;

    private UIButton doneBtn;
    private UIButton resetBtn;

    public HudPositionScreen(Screen parent) {
        super(ModTranslation.t("autoswap.screen.hud_pos.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        float sampleW = SwapHud.getSampleWidth();
        float sampleH = SwapHud.getSampleHeight();

        if (s.hudCustomPos) {
            toastX = MathHelper.clamp(s.hudRelX * (width - sampleW), 0, width - sampleW);
            toastY = MathHelper.clamp(s.hudRelY * (height - sampleH), 0, height - sampleH);
        } else {
            toastX = (width - sampleW) / 2.0f;
            toastY = height - 72.0f;
        }

        float btnW = 90.0f;
        float btnH = 22.0f;
        float btnY = height - 36.0f;

        doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.hud_pos.done"),
                width / 2.0f + 4.0f, btnY, btnW, btnH,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);

        resetBtn = new UIButton(
                ModTranslation.get("autoswap.screen.hud_pos.reset"),
                width / 2.0f - btnW - 4.0f, btnY, btnW, btnH,
                this::resetToCenter
        ).setIcon(IconGlyphs.CLEAR).setVariant(UIButton.Variant.SECONDARY);
    }

    private void resetToCenter() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        s.hudCustomPos = false;
        s.hudRelX = 0.5f;
        s.hudRelY = 0.88f;
        AutoSwapConfig.save();

        float sampleW = SwapHud.getSampleWidth();
        toastX = (width - sampleW) / 2.0f;
        toastY = height - 72.0f;
    }

    private void savePosition() {
        float sampleW = SwapHud.getSampleWidth();
        float sampleH = SwapHud.getSampleHeight();

        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        s.hudCustomPos = true;
        s.hudRelX = toastX / Math.max(1.0f, width - sampleW);
        s.hudRelY = toastY / Math.max(1.0f, height - sampleH);
        AutoSwapConfig.save();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float sampleW = SwapHud.getSampleWidth();
        float sampleH = SwapHud.getSampleHeight();

        r.fill(0, 0, width, height, 0x66000000);

        if (dragging) {
            toastX = mouseX - dragOffsetX;
            toastY = mouseY - dragOffsetY;

            toastX = Math.max(0, Math.min(width - sampleW, toastX));
            toastY = Math.max(0, Math.min(height - sampleH, toastY));

            float snapCenterX = (width - sampleW) / 2.0f;
            if (Math.abs(toastX - snapCenterX) < 8.0f) {
                toastX = snapCenterX;
                r.fill(width / 2.0f - 0.5f, 0, 1.0f, height, ColorPalette.ACCENT);
            }

            float snapCenterY = (height - sampleH) / 2.0f;
            if (Math.abs(toastY - snapCenterY) < 8.0f) {
                toastY = snapCenterY;
                r.fill(0, height / 2.0f - 0.5f, width, 1.0f, ColorPalette.ACCENT);
            }

            float snapDefaultY = height - 72.0f;
            if (Math.abs(toastY - snapDefaultY) < 6.0f) {
                toastY = snapDefaultY;
            }
        }

        float cardW = Math.min(width - 24, 380.0f);
        float cardH = 46.0f;
        float cardX = (width - cardW) / 2.0f;
        float cardY = 16.0f;

        r.drawRoundedRect(cardX, cardY, cardW, cardH, 10.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(cardX, cardY, cardW, cardH, 10.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawCenteredIcon(IconGlyphs.DRAG, width / 2.0f - r.getTextWidth(ModTranslation.get("autoswap.screen.hud_pos.title")) / 2.0f - 10,
                cardY + 12.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawCenteredText(ModTranslation.get("autoswap.screen.hud_pos.title"), width / 2.0f + 6.0f, cardY + 8.0f, ColorPalette.TEXT_PRIMARY, true);
        r.drawCenteredText(ModTranslation.get("autoswap.screen.hud_pos.hint"), width / 2.0f, cardY + 26.0f, ColorPalette.TEXT_MUTED, false);

        boolean hovered = mouseX >= toastX - 4 && mouseX <= toastX + sampleW + 4 &&
                          mouseY >= toastY - 4 && mouseY <= toastY + sampleH + 4;

        int highlightColor = (dragging || hovered) ? ColorPalette.ACCENT : ColorPalette.BORDER_FOCUS;
        r.drawRoundedOutline(toastX - 3.0f, toastY - 3.0f, sampleW + 6.0f, sampleH + 6.0f, 8.0f, 1.5f, highlightColor);

        String handleText = ModTranslation.get("autoswap.screen.hud_pos.drag_hint");
        float badgeW = r.getTextWidth(handleText) + 12.0f;
        float badgeH = 14.0f;
        float badgeX = toastX + (sampleW - badgeW) / 2.0f;
        float badgeY = toastY - 17.0f;
        r.drawRoundedRect(badgeX, badgeY, badgeW, badgeH, 4.0f, 0xEE12151D);
        r.drawRoundedOutline(badgeX, badgeY, badgeW, badgeH, 4.0f, 1.0f, ColorPalette.BORDER_DEFAULT);
        r.drawCenteredText(handleText, toastX + sampleW / 2.0f, badgeY + (badgeH - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_ACCENT, true);

        SwapHud.renderSample(r, toastX, toastY, 1.0f);

        doneBtn.render(r, mouseX, mouseY, delta);
        resetBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (doneBtn.mouseClicked(mx, my, btn)) return true;
        if (resetBtn.mouseClicked(mx, my, btn)) return true;

        float sampleW = SwapHud.getSampleWidth();
        float sampleH = SwapHud.getSampleHeight();

        if (btn == 0) {
            if (mx >= toastX - 6 && mx <= toastX + sampleW + 6 &&
                my >= toastY - 6 && my <= toastY + sampleH + 6) {
                dragging = true;
                dragOffsetX = (float) mx - toastX;
                dragOffsetY = (float) my - toastY;
                return true;
            }
        } else if (btn == 1) {
            resetToCenter();
            return true;
        }

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging) {
            dragging = false;
            savePosition();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        savePosition();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}

