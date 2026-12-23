package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.RadialConfig;
import org.funtown.autoswap.config.RadialSlot;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UIScrollArea;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class RadialSettingsScreen extends Screen {

    private final Screen parent;
    private boolean waitingKey = false;
    private UIScrollArea slotsScrollArea;
    private UIButton keyButton;
    private final List<UIButton> actionButtons = new ArrayList<>();

    public RadialSettingsScreen(Screen parent) {
        super(ModTranslation.t("autoswap.screen.radial.title"));
        this.parent = parent;
    }

    private RadialConfig cfg() {
        return AutoSwapConfig.getInstance().radial;
    }

    @Override
    protected void init() {
        actionButtons.clear();

        float winW = Math.min(width - 24, 520);
        float winH = Math.min(height - 24, 350);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float topY = winY + 36;
        keyButton = new UIButton(
                waitingKey ? ModTranslation.get("autoswap.screen.config.press_key") : cfg().getKeyDisplayName(),
                winX + (winW < 400 ? 70 : 110), topY, winW < 400 ? 64 : 90, 20,
                () -> waitingKey = !waitingKey
        ).setIcon(IconGlyphs.KEYBIND).setVariant(waitingKey ? UIButton.Variant.PRIMARY : UIButton.Variant.SECONDARY);

        UIButton secMinusBtn = new UIButton("◀", winX + winW - 130, topY, 20, 20, () -> {
            cfg().sectors = Math.max(3, cfg().sectors - 1);
            AutoSwapConfig.save();
            clearAndInit();
        }).setVariant(UIButton.Variant.SECONDARY);

        UIButton secPlusBtn = new UIButton("▶", winX + winW - 60, topY, 20, 20, () -> {
            cfg().sectors = Math.min(RadialConfig.MAX_SLOTS, cfg().sectors + 1);
            AutoSwapConfig.save();
            clearAndInit();
        }).setVariant(UIButton.Variant.SECONDARY);

        actionButtons.add(keyButton);
        actionButtons.add(secMinusBtn);
        actionButtons.add(secPlusBtn);

        float listY = winY + 68;
        float listH = winH - 68 - 40;
        float listW = winW - (winW < 400 ? 104 : 190);
        slotsScrollArea = new UIScrollArea(winX + 14, listY, listW, listH);

        UIButton doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.settings.done"),
                winX + winW - 14 - 80, winY + winH - 32, 80, 22,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);
        actionButtons.add(doneBtn);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 520);
        float winH = Math.min(height - 24, 350);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawIcon(IconGlyphs.RADIAL, winX + 16, winY + 14, 12.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawText(title, winX + 32, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        float topY = winY + 36;
        r.drawText(ModTranslation.get("autoswap.screen.radial.key"), winX + 16, topY + 6, ColorPalette.TEXT_SECONDARY, false);

        String sectors = ModTranslation.get("autoswap.screen.radial.sectors");
        float labelX = winX + winW - 140 - r.getTextWidth(sectors);
        if (labelX >= keyButton.getX() + keyButton.getWidth() + 6) {
            r.drawText(sectors, labelX, topY + 6, ColorPalette.TEXT_SECONDARY, false);
        }
        r.drawCenteredText(String.valueOf(cfg().sectors), winX + winW - 85, topY + 6, ColorPalette.TEXT_PRIMARY, true);

        for (UIButton btn : actionButtons) {
            btn.render(r, mouseX, mouseY, delta);
        }

        RadialConfig cfg = cfg();
        float rowH = 26.0f;
        float totalH = cfg.sectors * (rowH + 4.0f);
        slotsScrollArea.setContentHeight(totalH);

        slotsScrollArea.beginRender(r);

        float startY = slotsScrollArea.getY() - slotsScrollArea.getScrollOffset();

        for (int i = 0; i < cfg.sectors; i++) {
            RadialSlot rs = cfg.slots.get(i);
            float ry = startY + i * (rowH + 4.0f);

            if (ry + rowH < slotsScrollArea.getY() || ry > slotsScrollArea.getY() + slotsScrollArea.getHeight()) continue;

            boolean hovered = slotsScrollArea.isHovered(mouseX, mouseY)
                    && mouseX >= slotsScrollArea.getX() && mouseX <= slotsScrollArea.getX() + slotsScrollArea.getWidth()
                    && mouseY >= ry && mouseY <= ry + rowH;

            int bg = hovered ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
            int border = hovered ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT;
            r.drawRoundedRect(slotsScrollArea.getX(), ry, slotsScrollArea.getWidth(), rowH, 6.0f, bg);
            r.drawRoundedOutline(slotsScrollArea.getX(), ry, slotsScrollArea.getWidth(), rowH, 6.0f, 1.0f, border);

            r.drawText(String.valueOf(i + 1), slotsScrollArea.getX() + 6, ry + (rowH - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_MUTED, false);

            Item item = rs.item();
            float boxSize = 20.0f;
            float boxX = slotsScrollArea.getX() + 20;
            float boxY = ry + (rowH - boxSize) / 2.0f;
            r.drawRoundedRect(boxX, boxY, boxSize, boxSize, 4.0f, ColorPalette.INPUT_BG);
            r.drawRoundedOutline(boxX, boxY, boxSize, boxSize, 4.0f, 1.0f, ColorPalette.BORDER_DEFAULT);
            if (item != null) {
                float itemScaled = 16.0f * 0.9f;
                r.drawItem(rs.displayStack(), boxX + (boxSize - itemScaled) / 2.0f, boxY + (boxSize - itemScaled) / 2.0f, 0.9f);
            } else {
                r.drawCenteredIcon(IconGlyphs.ADD, boxX + boxSize / 2.0f, boxY + boxSize / 2.0f, 9.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
            }

            String nameText = (item == null) ? ModTranslation.get("autoswap.screen.radial.empty_slot") : rs.displayName();
            int nameColor = (item == null) ? ColorPalette.TEXT_MUTED : ColorPalette.TEXT_PRIMARY;
            float pickWPre = Math.max(54.0f, r.getTextWidth(ModTranslation.get("autoswap.screen.radial.pick")) + 16.0f);
            float nameRight = slotsScrollArea.getX() + slotsScrollArea.getWidth() - 6 - 16 - 4 - 16 - 6 - pickWPre - 8;
            r.drawText(r.ellipsize(nameText, nameRight - (boxX + boxSize + 6)), boxX + boxSize + 6, ry + (rowH - r.getFontHeight()) / 2.0f, nameColor, false);

            float delSize = 16.0f;
            float delX = slotsScrollArea.getX() + slotsScrollArea.getWidth() - 6 - delSize;
            float delY = ry + (rowH - delSize) / 2.0f;
            boolean delHov = hovered && mouseX >= delX && mouseX <= delX + delSize && mouseY >= delY && mouseY <= delY + delSize;
            r.drawRoundedRect(delX, delY, delSize, delSize, 4.0f, delHov ? ColorPalette.DANGER_SUBTLE : ColorPalette.INPUT_BG);
            r.drawRoundedOutline(delX, delY, delSize, delSize, 4.0f, 1.0f, delHov ? ColorPalette.DANGER : ColorPalette.BORDER_DEFAULT);
            r.drawCenteredIcon(IconGlyphs.CLEAR, delX + delSize / 2.0f, delY + delSize / 2.0f, 9.0f, Fonts.Type.AUTOSWAP_ICONS, delHov ? ColorPalette.DANGER : ColorPalette.TEXT_MUTED);

            float filtW = 16.0f;
            float filtX = delX - 4 - filtW;
            boolean filtHov = hovered && mouseX >= filtX && mouseX <= filtX + filtW && mouseY >= delY && mouseY <= delY + delSize;
            int filtColor = rs.hasFilter() ? ColorPalette.ACCENT : (filtHov ? ColorPalette.TEXT_PRIMARY : ColorPalette.TEXT_MUTED);
            r.drawRoundedRect(filtX, delY, filtW, delSize, 4.0f, filtHov ? ColorPalette.PANEL_BG : ColorPalette.INPUT_BG);
            r.drawRoundedOutline(filtX, delY, filtW, delSize, 4.0f, 1.0f, filtHov ? ColorPalette.ACCENT : ColorPalette.BORDER_DEFAULT);
            float fcx = filtX + filtW / 2.0f;
            float fcy = delY + delSize / 2.0f;
            r.drawCenteredIcon(IconGlyphs.FILTER, fcx, fcy, 9.0f, Fonts.Type.AUTOSWAP_ICONS, filtColor);

            String pickText = ModTranslation.get("autoswap.screen.radial.pick");
            float pickIconW = r.getIconWidth(IconGlyphs.SEARCH, 8.0f, Fonts.Type.AUTOSWAP_ICONS);
            float pickW = Math.max(54.0f, r.getTextWidth(pickText) + pickIconW + 14.0f);
            float pickX = filtX - 6.0f - pickW;
            boolean pickHov = hovered && mouseX >= pickX && mouseX <= pickX + pickW && mouseY >= delY && mouseY <= delY + delSize;
            r.drawRoundedRect(pickX, delY, pickW, delSize, 5.0f, pickHov ? ColorPalette.ACCENT_SUBTLE : ColorPalette.INPUT_BG);
            r.drawRoundedOutline(pickX, delY, pickW, delSize, 5.0f, 1.0f, pickHov ? ColorPalette.ACCENT : ColorPalette.BORDER_DEFAULT);
            int pickColor = pickHov ? ColorPalette.TEXT_ACCENT : ColorPalette.TEXT_SECONDARY;
            float totalPickW = pickIconW + 3.0f + r.getTextWidth(pickText);
            float pickStartX = pickX + (pickW - totalPickW) / 2.0f;
            r.drawIcon(IconGlyphs.SEARCH, pickStartX, delY + (delSize - r.getFontHeight()) / 2.0f, 8.0f, Fonts.Type.AUTOSWAP_ICONS, pickColor);
            r.drawText(pickText, pickStartX + pickIconW + 3.0f, delY + (delSize - r.getFontHeight()) / 2.0f, pickColor, false);
        }

        slotsScrollArea.endRender(r);
        slotsScrollArea.render(r, mouseX, mouseY, delta);

        float outerR = Math.min(winW < 400 ? 34 : 52, slotsScrollArea.getHeight() / 2 - 2);
        float visibleRows = Math.min(totalH - 4, slotsScrollArea.getHeight());
        float previewCx = winX + winW - (winW < 400 ? 46 : 85);
        float previewCy = slotsScrollArea.getY() + Math.max(outerR + 2, visibleRows / 2);
        float innerR = outerR * 0.42f;
        int n = cfg.sectors;
        double step = Math.PI * 2 / n;
        double gap = 0.04;

        r.drawCircle(previewCx, previewCy, outerR + 2, ColorPalette.PANEL_BG);

        for (int i = 0; i < n; i++) {
            double a0 = (i - 0.5) * step + gap;
            double a1 = (i + 0.5) * step - gap;
            RadialSlot slot = cfg.slots.get(i);
            int secColor = slot.item() != null ? ColorPalette.ACCENT_SUBTLE : ColorPalette.CARD_BG;
            r.drawArcSector(previewCx, previewCy, innerR, outerR, a0, a1, secColor);

            double rMid = (innerR + outerR) / 2.0;
            float ix = previewCx + (float) Math.round(Math.sin(i * step) * rMid);
            float iy = previewCy - (float) Math.round(Math.cos(i * step) * rMid);

            if (slot.item() != null) {
                float itemScaled = 16.0f * 0.8f;
                r.drawItem(slot.displayStack(), ix - itemScaled / 2.0f, iy - itemScaled / 2.0f, 0.8f);
            } else {
                r.drawCenteredText("+", ix, iy - r.getFontHeight() / 2.0f, ColorPalette.TEXT_MUTED, false);
            }
        }

        r.drawCircle(previewCx, previewCy, innerR - 2, ColorPalette.WINDOW_BG);
        r.drawCircleOutline(previewCx, previewCy, innerR - 2, 1.0f, ColorPalette.BORDER_DEFAULT);

        float maxHintW = winW - 120.0f;
        String hint = r.ellipsize(ModTranslation.get("autoswap.screen.radial.info"), maxHintW);
        r.drawText(hint, winX + 16, winY + winH - 24, ColorPalette.TEXT_MUTED, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (waitingKey) {
            if (btn > 0) {
                cfg().keyName = "key.mouse." + (btn + 1);
                AutoSwapConfig.save();
                waitingKey = false;
                clearAndInit();
                return true;
            }
        }

        for (UIButton b : actionButtons) {
            if (b.mouseClicked(mx, my, btn)) return true;
        }

        if (slotsScrollArea.isHovered(mx, my)) {
            RadialConfig cfg = cfg();
            float rowH = 26.0f;
            float startY = slotsScrollArea.getY() - slotsScrollArea.getScrollOffset();

            for (int i = 0; i < cfg.sectors; i++) {
                RadialSlot rs = cfg.slots.get(i);
                float ry = startY + i * (rowH + 4.0f);
                if (ry + rowH < slotsScrollArea.getY() || ry > slotsScrollArea.getY() + slotsScrollArea.getHeight()) continue;

                float delSize = 16.0f;
                float delX = slotsScrollArea.getX() + slotsScrollArea.getWidth() - 6 - delSize;
                float delY = ry + (rowH - delSize) / 2.0f;
                float filtW = 16.0f;
                float filtX = delX - 4 - filtW;
                String pickText = ModTranslation.get("autoswap.screen.radial.pick");
                float pickW = Math.max(54.0f, MinecraftDrawAdapter.textWidth(pickText) + 16.0f);
                float pickX = filtX - 6.0f - pickW;

                if (mx >= pickX && mx <= pickX + pickW && my >= delY && my <= delY + delSize && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new ItemPickerScreen(this, item -> {
                        rs.itemId = Registries.ITEM.getId(item).toString();
                        rs.filter = null;
                        rs.name = "";
                        rs.setStack(null);
                        AutoSwapConfig.save();
                    }));
                    return true;
                }

                if (mx >= filtX && mx <= filtX + filtW && my >= delY && my <= delY + delSize && btn == 0) {
                    if (!rs.isEmpty()) {
                        UIButton.playClickSound();
                        client.setScreen(new FilterScreen(this, rs.filter, f -> {
                            rs.filter = f;
                            AutoSwapConfig.save();
                        }));
                        return true;
                    }
                }

                if (mx >= delX && mx <= delX + delSize && my >= delY && my <= delY + delSize && btn == 0) {
                    UIButton.playClickSound();
                    rs.clear();
                    AutoSwapConfig.save();
                    clearAndInit();
                    return true;
                }
            }
        }

        if (slotsScrollArea.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(Click click) {
        slotsScrollArea.mouseReleased(click.x(), click.y(), click.button());
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (slotsScrollArea.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (waitingKey) {
            InputUtil.Key key = InputUtil.fromKeyCode(input);
            if (key.getCode() != GLFW.GLFW_KEY_ESCAPE) {
                cfg().keyName = key.getTranslationKey();
                AutoSwapConfig.save();
            }
            waitingKey = false;
            clearAndInit();
            return true;
        }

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
        if (client != null) {
            client.setScreen(parent);
        }
    }
}

