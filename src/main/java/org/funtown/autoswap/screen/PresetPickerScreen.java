package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.ServerPresets;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UIScrollArea;
import org.funtown.autoswap.ui.component.UITextInput;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class PresetPickerScreen extends Screen {

    private final Screen parent;
    private final Consumer<String> callback;
    private List<ServerPresets.Preset> filtered = new ArrayList<>(ServerPresets.all());

    private UITextInput searchInput;
    private UIScrollArea scrollArea;
    private UIButton cancelBtn;

    public PresetPickerScreen(Screen parent, Consumer<String> callback) {
        super(ModTranslation.t("autoswap.screen.preset.title"));
        this.parent = parent;
        this.callback = callback;
    }

    @Override
    protected void init() {
        float winW = Math.min(width - 24, 340);
        float winH = Math.min(height - 24, 320);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        searchInput = new UITextInput(
                winX + 14, winY + 36, winW - 28, 20,
                ModTranslation.get("autoswap.screen.picker.search"),
                q -> {
                    String query = q.trim().toLowerCase(Locale.ROOT);
                    filtered = new ArrayList<>();
                    for (ServerPresets.Preset p : ServerPresets.all()) {
                        if (query.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(query)) {
                            filtered.add(p);
                        }
                    }
                }
        ).setIcon(IconGlyphs.SEARCH);
        searchInput.setFocused(true);

        float listY = winY + 62;
        float listH = winH - 62 - 36;
        scrollArea = new UIScrollArea(winX + 14, listY, winW - 28, listH);

        cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.picker.cancel"),
                winX + (winW - 90) / 2.0f, winY + winH - 28, 90, 20,
                () -> client.setScreen(parent)
        ).setIcon(IconGlyphs.CLOSE).setVariant(UIButton.Variant.SECONDARY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 340);
        float winH = Math.min(height - 24, 320);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawText(title, winX + 16, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        searchInput.render(r, mouseX, mouseY, delta);

        float itemH = 20.0f;
        float totalH = filtered.size() * (itemH + 4.0f);
        scrollArea.setContentHeight(totalH);

        scrollArea.beginRender(r);
        float startY = scrollArea.getY() - scrollArea.getScrollOffset();

        for (int i = 0; i < filtered.size(); i++) {
            ServerPresets.Preset p = filtered.get(i);
            float iy = startY + i * (itemH + 4.0f);

            if (iy + itemH < scrollArea.getY() || iy > scrollArea.getY() + scrollArea.getHeight()) continue;

            boolean hov = scrollArea.isHovered(mouseX, mouseY) && mouseX >= scrollArea.getX() && mouseX <= scrollArea.getX() + scrollArea.getWidth()
                    && mouseY >= iy && mouseY <= iy + itemH;

            int bg = hov ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
            int border = hov ? ColorPalette.BORDER_FOCUS : ColorPalette.BORDER_DEFAULT;

            r.drawRoundedRect(scrollArea.getX(), iy, scrollArea.getWidth(), itemH, 6.0f, bg);
            r.drawRoundedOutline(scrollArea.getX(), iy, scrollArea.getWidth(), itemH, 6.0f, 1.0f, border);

            r.drawText(p.name(), scrollArea.getX() + 8, iy + 6, hov ? ColorPalette.TEXT_ACCENT : ColorPalette.TEXT_PRIMARY, false);
        }

        scrollArea.endRender(r);
        scrollArea.render(r, mouseX, mouseY, delta);

        cancelBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (searchInput.mouseClicked(mx, my, btn)) return true;
        if (cancelBtn.mouseClicked(mx, my, btn)) return true;

        if (scrollArea.isHovered(mx, my)) {
            float itemH = 20.0f;
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();

            for (int i = 0; i < filtered.size(); i++) {
                float iy = startY + i * (itemH + 4.0f);
                if (mx >= scrollArea.getX() && mx <= scrollArea.getX() + scrollArea.getWidth() && my >= iy && my <= iy + itemH && btn == 0) {
                    UIButton.playClickSound();
                    callback.accept(filtered.get(i).name());
                    client.setScreen(parent);
                    return true;
                }
            }
        }

        if (scrollArea.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (scrollArea.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (searchInput.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;
        InputUtil.Key key = InputUtil.fromKeyCode(input);
        if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(parent);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (searchInput.charTyped((char) input.codepoint(), input.modifiers())) return true;
        return super.charTyped(input);
    }
}

