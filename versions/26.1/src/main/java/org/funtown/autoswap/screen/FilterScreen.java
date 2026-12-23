package org.funtown.autoswap.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import org.funtown.autoswap.config.ItemFilter;
import org.funtown.autoswap.config.ModTranslation;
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
import java.util.function.Consumer;

public class FilterScreen extends BaseScreen {

    private static final int[] DURABILITY_STEPS = {0, 25, 50, 75, 90};
    private static final int MAX_ENCHANTS = 8;

    private final Screen parent;
    private final ItemFilter work;
    private final Consumer<ItemFilter> onDone;

    private UITextInput nameInput;
    private UITextInput cmdInput;
    private final List<UIButton> actionButtons = new ArrayList<>();
    private UIScrollArea enchantsScroll;

    public FilterScreen(Screen parent, ItemFilter initial, Consumer<ItemFilter> onDone) {
        super(ModTranslation.t("autoswap.screen.filter.title"));
        this.parent = parent;
        this.onDone = onDone;
        this.work = initial == null ? new ItemFilter() : initial.copy();
    }

    @Override
    protected void init() {
        actionButtons.clear();

        float winW = Math.min(width - 24, 420);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float contentX = winX + 16;
        float contentW = winW - 32;

        float scrollH = Math.min(90.0f, Math.max(30.0f, work.enchants.size() * 24.0f));
        scrollH = Math.min(scrollH, winH - 174);
        enchantsScroll = new UIScrollArea(contentX, winY + 44, contentW, scrollH);

        float ey = winY + 44 + scrollH + 4;
        if (work.enchants.size() < MAX_ENCHANTS) {
            UIButton addEnchantBtn = new UIButton(
                    ModTranslation.get("autoswap.screen.filter.add_enchant"),
                    contentX, ey, contentW, 20,
                    () -> client.setScreen(new EnchantPickerScreen(this, id -> {
                        for (ItemFilter.EnchantReq r : work.enchants) if (r.id.equals(id)) return;
                        work.enchants.add(new ItemFilter.EnchantReq(id, 1));
                        clearAndInit();
                    }))
            ).setIcon(IconGlyphs.ENCHANT).setVariant(UIButton.Variant.SECONDARY);
            actionButtons.add(addEnchantBtn);
            ey += 24;
        }

        UIButton durBtn = new UIButton(
                durabilityLabel(),
                contentX, ey, contentW, 20,
                () -> {
                    int next = 0;
                    for (int threshold : DURABILITY_STEPS) {
                        if (threshold > work.minDurabilityPercent) {
                            next = threshold;
                            break;
                        }
                    }
                    work.minDurabilityPercent = next;
                    clearAndInit();
                }
        ).setIcon(IconGlyphs.DURABILITY).setVariant(UIButton.Variant.SECONDARY);
        actionButtons.add(durBtn);
        ey += 24;

        float nameW = contentW - 84;
        nameInput = new UITextInput(contentX, ey, nameW, 20, ModTranslation.get("autoswap.screen.filter.name"), t -> work.nameContains = t);
        nameInput.setIcon(IconGlyphs.NAME);
        nameInput.setText(work.nameContains == null ? "" : work.nameContains);

        UIButton presetsBtn = new UIButton(
                ModTranslation.get("autoswap.screen.filter.presets"),
                contentX + nameW + 4, ey, 80, 20,
                () -> client.setScreen(new PresetPickerScreen(this, name -> {
                    work.nameContains = name;
                    nameInput.setText(name);
                }))
        ).setIcon(IconGlyphs.NAME).setVariant(UIButton.Variant.SECONDARY);
        actionButtons.add(presetsBtn);
        ey += 24;

        float cmdW = 100.0f;
        cmdInput = new UITextInput(contentX, ey, cmdW, 20, ModTranslation.get("autoswap.screen.filter.cmd"), t -> {
            try {
                work.cmd = (t.isEmpty() || t.equals("-")) ? null : Integer.valueOf(t);
            } catch (NumberFormatException e) {
                work.cmd = null;
            }
        });
        cmdInput.setText(work.cmd == null ? "" : String.valueOf(work.cmd));

        UIButton fromHandBtn = new UIButton(
                ModTranslation.get("autoswap.screen.filter.from_hand"),
                contentX + cmdW + 6, ey, contentW - cmdW - 6, 20,
                () -> {
                    if (client.player == null) return;
                    ItemStack held = client.player.getMainHandItem();
                    if (held.isEmpty()) return;
                    ItemFilter id = ItemFilter.identityOf(held, false);
                    work.cmd = id.cmd;
                    work.minDurabilityPercent = held.isDamageableItem() ? ItemFilter.durabilityPercent(held) : 0;
                    work.nameContains = id.nameContains;
                    clearAndInit();
                }
        ).setIcon(IconGlyphs.SWAP).setVariant(UIButton.Variant.SECONDARY);
        actionButtons.add(fromHandBtn);

        float btnW = Math.min(90, (contentW - 16) / 3.0f);
        float btnY = winY + winH - 30;

        UIButton clearBtn = new UIButton(
                ModTranslation.get("autoswap.screen.filter.clear"),
                contentX, btnY, btnW, 20,
                () -> {
                    work.clear();
                    clearAndInit();
                }
        ).setIcon(IconGlyphs.CLEAR).setVariant(UIButton.Variant.DANGER);
        actionButtons.add(clearBtn);

        UIButton cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.filter.cancel"),
                winX + winW - 16 - btnW * 2 - 8, btnY, btnW, 20,
                () -> client.setScreen(parent)
        ).setIcon(IconGlyphs.CLOSE).setVariant(UIButton.Variant.SECONDARY);
        actionButtons.add(cancelBtn);

        UIButton doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.filter.done"),
                winX + winW - 16 - btnW, btnY, btnW, 20,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);
        actionButtons.add(doneBtn);
    }

    private String durabilityLabel() {
        String value = work.minDurabilityPercent <= 0
                ? ModTranslation.get("autoswap.screen.filter.any")
                : work.minDurabilityPercent + "%";
        return String.format(ModTranslation.get("autoswap.screen.filter.durability"), value);
    }

    private float[] enchantButtonsX() {
        float rightEdge = enchantsScroll.getX() + enchantsScroll.getWidth() - 8;
        float delX = rightEdge - 16;
        float plusX = delX - 4 - 16;
        float lvlCenter = plusX - 4 - 13;
        float minusX = lvlCenter - 13 - 4 - 16;
        return new float[]{minusX, lvlCenter, plusX, delX};
    }

    private boolean drawMiniButton(MinecraftDrawAdapter r, boolean rowHovered, int mx, int my,
                                   float x, float y, float size, boolean danger) {
        boolean hov = rowHovered && mx >= x && mx <= x + size && my >= y && my <= y + size;
        int bg = hov ? (danger ? ColorPalette.DANGER_SUBTLE : ColorPalette.PANEL_BG) : ColorPalette.INPUT_BG;
        int border = hov ? (danger ? ColorPalette.DANGER : ColorPalette.ACCENT) : ColorPalette.BORDER_DEFAULT;
        r.drawRoundedRect(x, y, size, size, 4.0f, bg);
        r.drawRoundedOutline(x, y, size, size, 4.0f, 1.0f, border);
        return hov;
    }

    @Override
    public void render(MinecraftDrawAdapter r, int mouseX, int mouseY, float delta) {
        float winW = Math.min(width - 24, 420);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawCenteredIcon(IconGlyphs.FILTER, winX + winW / 2.0f - r.getTextWidth(title) / 2.0f - 10, winY + 12 + r.getFontHeight() / 2.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawCenteredText(title, winX + winW / 2.0f + 6, winY + 12, ColorPalette.TEXT_PRIMARY, true);
        r.drawCenteredText(ModTranslation.t("autoswap.screen.filter.hint"), winX + winW / 2.0f, winY + 26, ColorPalette.TEXT_MUTED, false);

        float totalH = work.enchants.size() * 24.0f;
        enchantsScroll.setContentHeight(totalH);

        enchantsScroll.beginRender(r);
        float startY = enchantsScroll.getY() - enchantsScroll.getScrollOffset();

        for (int i = 0; i < work.enchants.size(); i++) {
            ItemFilter.EnchantReq req = work.enchants.get(i);
            float ry = startY + i * 24.0f;

            if (ry + 22 < enchantsScroll.getY() || ry > enchantsScroll.getY() + enchantsScroll.getHeight()) continue;

            r.drawRoundedRect(enchantsScroll.getX(), ry, enchantsScroll.getWidth(), 22, 6.0f, ColorPalette.CARD_BG);
            r.drawRoundedOutline(enchantsScroll.getX(), ry, enchantsScroll.getWidth(), 22, 6.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

            float fh = r.getFontHeight();
            float rowH = 22.0f;
            float btn = 16.0f;
            float btnY = ry + (rowH - btn) / 2.0f;
            float[] cols = enchantButtonsX();

            float nameMax = cols[0] - 6 - (enchantsScroll.getX() + 8);
            r.drawText(r.ellipsize(ItemFilter.enchantName(req.id), nameMax), enchantsScroll.getX() + 8, ry + (rowH - fh) / 2.0f, ColorPalette.TEXT_PRIMARY, false);

            boolean rowHov = enchantsScroll.isHovered(mouseX, mouseY);
            drawMiniButton(r, rowHov, mouseX, mouseY, cols[0], btnY, btn, false);
            r.drawCenteredText("−", cols[0] + btn / 2.0f, btnY + (btn - fh) / 2.0f, ColorPalette.TEXT_SECONDARY, false);

            r.drawCenteredText(ItemFilter.levelText(req.minLevel) + "+", cols[1], ry + (rowH - fh) / 2.0f, ColorPalette.ACCENT, false);

            drawMiniButton(r, rowHov, mouseX, mouseY, cols[2], btnY, btn, false);
            r.drawCenteredText("+", cols[2] + btn / 2.0f, btnY + (btn - fh) / 2.0f, ColorPalette.TEXT_SECONDARY, false);

            boolean delHov = drawMiniButton(r, rowHov, mouseX, mouseY, cols[3], btnY, btn, true);
            r.drawCenteredIcon(IconGlyphs.CLOSE, cols[3] + btn / 2.0f, btnY + btn / 2.0f, 8.0f, Fonts.Type.AUTOSWAP_ICONS, delHov ? ColorPalette.DANGER : ColorPalette.TEXT_MUTED);
        }
        enchantsScroll.endRender(r);
        enchantsScroll.render(r, mouseX, mouseY, delta);

        nameInput.render(r, mouseX, mouseY, delta);
        cmdInput.render(r, mouseX, mouseY, delta);

        for (UIButton btn : actionButtons) {
            btn.render(r, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (nameInput.mouseClicked(mx, my, btn)) return true;
        if (cmdInput.mouseClicked(mx, my, btn)) return true;

        for (UIButton b : actionButtons) {
            if (b.mouseClicked(mx, my, btn)) return true;
        }

        if (enchantsScroll.isHovered(mx, my)) {
            float startY = enchantsScroll.getY() - enchantsScroll.getScrollOffset();
            for (int i = 0; i < work.enchants.size(); i++) {
                ItemFilter.EnchantReq req = work.enchants.get(i);
                float ry = startY + i * 24.0f;
                if (ry + 22 < enchantsScroll.getY() || ry > enchantsScroll.getY() + enchantsScroll.getHeight()) continue;

                float[] cols = enchantButtonsX();
                float minusX = cols[0], plusX = cols[2], delX = cols[3];
                if (my >= ry && my <= ry + 22) {
                    if (mx >= delX && mx <= delX + 16 && btn == 0) {
                        UIButton.playClickSound();
                        work.enchants.remove(i);
                        clearAndInit();
                        return true;
                    }
                    if (mx >= plusX && mx <= plusX + 16 && btn == 0) {
                        UIButton.playClickSound();
                        req.minLevel = Math.min(10, req.minLevel + 1);
                        return true;
                    }
                    if (mx >= minusX && mx <= minusX + 16 && btn == 0) {
                        UIButton.playClickSound();
                        req.minLevel = Math.max(1, req.minLevel - 1);
                        return true;
                    }
                }
            }
        }

        if (enchantsScroll.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        enchantsScroll.mouseReleased(mx, my, btn);
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (enchantsScroll.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (nameInput.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (cmdInput.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int mod) {
        if (nameInput.charTyped(chr, mod)) return true;
        if (cmdInput.charTyped(chr, mod)) return true;
        return super.charTyped(chr, mod);
    }

    @Override
    public void close() {
        onDone.accept(work.isEmpty() ? null : work);
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
