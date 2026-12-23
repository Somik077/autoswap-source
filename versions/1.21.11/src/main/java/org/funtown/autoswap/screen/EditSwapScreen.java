package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ItemFilter;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.SwapEntry;
import org.funtown.autoswap.config.SwapPair;
import org.funtown.autoswap.swap.SlotDetector;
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

public class EditSwapScreen extends Screen {

    private final Screen parent;
    private final SwapEntry entry;

    private UITextInput labelInput;
    private UIScrollArea scrollArea;
    private final List<UIButton> bottomButtons = new ArrayList<>();

    public EditSwapScreen(Screen parent, SwapEntry entry) {
        super(ModTranslation.t("autoswap.screen.edit.title"));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        bottomButtons.clear();

        float winW = Math.min(width - 24, 490);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        String currentLabel = entry.label.equals("autoswap.entry.default_label") ? "" : entry.label;
        labelInput = new UITextInput(
                winX + 14, winY + 36, winW - 28, 22,
                ModTranslation.get("autoswap.screen.edit.label_placeholder"),
                text -> {
                    entry.label = text.isEmpty() ? "autoswap.entry.default_label" : text;
                    AutoSwapConfig.save();
                }
        ).setIcon(IconGlyphs.NAME);
        labelInput.setText(currentLabel);

        float listY = winY + 66;
        float listH = winH - 66 - 42;
        scrollArea = new UIScrollArea(winX + 14, listY, winW - 28, listH);

        float btnY = winY + winH - 34;
        UIButton addPairBtn = new UIButton(
                ModTranslation.get("autoswap.screen.edit.add_pair"),
                winX + 14, btnY, 120, 22,
                () -> {
                    entry.pairs.add(new SwapPair());
                    AutoSwapConfig.save();
                }
        ).setIcon(IconGlyphs.ADD).setVariant(UIButton.Variant.PRIMARY);

        UIButton doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.edit.done"),
                winX + winW - 14 - 90, btnY, 90, 22,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.SECONDARY);

        bottomButtons.add(addPairBtn);
        bottomButtons.add(doneBtn);
    }

    private record RowLayout(float itemW, float arrowX, float bx, float slotX, float slotW, float delX, float delSize) {}

    private RowLayout rowLayout() {
        float areaX = scrollArea.getX();
        float areaW = scrollArea.getWidth();
        float delSize = 20.0f;
        float slotW = 86.0f;
        float fixed = 6 + 22 + 10 + slotW + 8 + delSize + 6;
        float itemW = Math.max(64.0f, Math.min(110.0f, (areaW - fixed) / 2.0f));
        float cx = areaX + 6;
        float arrowX = cx + itemW + 6;
        float bx = arrowX + 16;
        float slotX = bx + itemW + 10;
        float delX = areaX + areaW - 6 - delSize;
        slotW = Math.max(56.0f, Math.min(slotW, delX - 8 - slotX));
        return new RowLayout(itemW, arrowX, bx, slotX, slotW, delX, delSize);
    }

    private boolean isShiftDown() {
        if (client == null) return false;
        return InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    private String filterLabel(ItemFilter f) {
        if (f == null || f.isEmpty()) {
            return ModTranslation.get("autoswap.filter.none");
        }
        return f.describe();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 490);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawIcon(IconGlyphs.EDIT, winX + 16, winY + 15, 12.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawText(title, winX + 32, winY + 15, ColorPalette.TEXT_PRIMARY, true);

        labelInput.render(r, mouseX, mouseY, delta);

        float pairCardH = 46.0f;
        float pairGap = 6.0f;
        float totalH = entry.pairs.isEmpty() ? 80.0f : entry.pairs.size() * (pairCardH + pairGap);
        scrollArea.setContentHeight(totalH);

        scrollArea.beginRender(r);

        if (entry.pairs.isEmpty()) {
            r.drawCenteredText(ModTranslation.t("autoswap.screen.edit.empty"), winX + winW / 2.0f, scrollArea.getY() + 24, ColorPalette.TEXT_MUTED, false);
        } else {
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();

            for (int i = 0; i < entry.pairs.size(); i++) {
                SwapPair pair = entry.pairs.get(i);
                float cy = startY + i * (pairCardH + pairGap);

                if (cy + pairCardH < scrollArea.getY() || cy > scrollArea.getY() + scrollArea.getHeight()) continue;

                boolean hovered = scrollArea.isHovered(mouseX, mouseY) && mouseX >= scrollArea.getX() && mouseX <= scrollArea.getX() + scrollArea.getWidth()
                        && mouseY >= cy && mouseY <= cy + pairCardH;

                int bg = hovered ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
                int border = hovered ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT;
                r.drawRoundedRect(scrollArea.getX(), cy, scrollArea.getWidth(), pairCardH, 8.0f, bg);
                r.drawRoundedOutline(scrollArea.getX(), cy, scrollArea.getWidth(), pairCardH, 8.0f, 1.0f, border);

                RowLayout L = rowLayout();
                float cx = scrollArea.getX() + 6;
                float itemH = 18.0f;
                float filterH = 15.0f;
                float fh = r.getFontHeight();

                drawItemButton(r, hovered, mouseX, mouseY, cx, cy + 4, L.itemW(), itemH, resolveStack(pair.itemId), pair.getItemAName());
                drawFilterButton(r, hovered, mouseX, mouseY, cx, cy + 26, L.itemW(), filterH, pair.filterA);

                r.drawCenteredIcon(IconGlyphs.SWAP, L.arrowX() + 8, cy + 4 + 18.0f / 2.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);

                drawItemButton(r, hovered, mouseX, mouseY, L.bx(), cy + 4, L.itemW(), itemH, resolveStack(pair.itemId2), pair.getItemBName());
                drawFilterButton(r, hovered, mouseX, mouseY, L.bx(), cy + 26, L.itemW(), filterH, pair.filterB);

                float slotH = 20.0f;
                float slotY = cy + 13;
                boolean slotHov = hovered && mouseX >= L.slotX() && mouseX <= L.slotX() + L.slotW() && mouseY >= slotY && mouseY <= slotY + slotH;
                r.drawRoundedRect(L.slotX(), slotY, L.slotW(), slotH, 6.0f, slotHov ? ColorPalette.PANEL_BG : ColorPalette.CARD_BG_HOVER);
                r.drawRoundedOutline(L.slotX(), slotY, L.slotW(), slotH, 6.0f, 1.0f, slotHov ? ColorPalette.ACCENT : ColorPalette.BORDER_DEFAULT);
                r.drawCenteredText(r.ellipsize(pair.targetSlot.getDisplayName(), L.slotW() - 10.0f), L.slotX() + L.slotW() / 2.0f,
                        slotY + (slotH - fh) / 2.0f, ColorPalette.TEXT_ACCENT, false);

                float delY = cy + 13;
                boolean delHov = hovered && mouseX >= L.delX() && mouseX <= L.delX() + L.delSize() && mouseY >= delY && mouseY <= delY + L.delSize();
                r.drawRoundedRect(L.delX(), delY, L.delSize(), L.delSize(), 6.0f, delHov ? ColorPalette.DANGER_SUBTLE : ColorPalette.INPUT_BG);
                r.drawRoundedOutline(L.delX(), delY, L.delSize(), L.delSize(), 6.0f, 1.0f, delHov ? ColorPalette.DANGER : ColorPalette.BORDER_DEFAULT);
                r.drawCenteredIcon(IconGlyphs.DELETE, L.delX() + L.delSize() / 2.0f, delY + L.delSize() / 2.0f, 10.0f, Fonts.Type.AUTOSWAP_ICONS, delHov ? ColorPalette.DANGER : ColorPalette.TEXT_MUTED);
            }
        }

        scrollArea.endRender(r);
        scrollArea.render(r, mouseX, mouseY, delta);

        for (UIButton btn : bottomButtons) {
            btn.render(r, mouseX, mouseY, delta);
        }
    }

    private void drawItemButton(MinecraftDrawAdapter r, boolean rowHovered, int mx, int my,
                                float x, float y, float w, float h, ItemStack stack, String name) {
        boolean hov = rowHovered && mx >= x && mx <= x + w && my >= y && my <= y + h;
        r.drawRoundedRect(x, y, w, h, 6.0f, hov ? ColorPalette.PANEL_BG : ColorPalette.INPUT_BG);
        r.drawRoundedOutline(x, y, w, h, 6.0f, 1.0f, hov ? ColorPalette.BORDER_FOCUS : ColorPalette.BORDER_DEFAULT);
        float textX = x + 8;
        if (!stack.isEmpty()) {
            r.drawItem(stack, x + 3, y + (h - 13.6f) / 2.0f, 0.85f);
            textX = x + 19;
        }
        r.drawText(r.ellipsize(name, x + w - 5 - textX), textX, y + (h - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_PRIMARY, false);
    }

    private void drawFilterButton(MinecraftDrawAdapter r, boolean rowHovered, int mx, int my,
                                  float x, float y, float w, float h, ItemFilter filter) {
        boolean hov = rowHovered && mx >= x && mx <= x + w && my >= y && my <= y + h;
        boolean active = filter != null && !filter.isEmpty();
        r.drawRoundedRect(x, y, w, h, 5.0f, hov ? ColorPalette.PANEL_BG : ColorPalette.INPUT_BG);
        r.drawRoundedOutline(x, y, w, h, 5.0f, 1.0f, hov ? ColorPalette.BORDER_FOCUS : (active ? ColorPalette.ACCENT_GLOW : ColorPalette.BORDER_DEFAULT));
        int color = active ? ColorPalette.ACCENT : (hov ? ColorPalette.TEXT_SECONDARY : ColorPalette.TEXT_MUTED);
        float iconW = r.getIconWidth(IconGlyphs.FILTER, 9.0f, Fonts.Type.AUTOSWAP_ICONS);
        String label = filterLabel(filter);
        float maxTextW = Math.max(10.0f, w - iconW - 10.0f);
        String shown = r.ellipsize(label, maxTextW);
        float textW = r.getTextWidth(shown);
        float totalW = iconW + 4.0f + textW;
        float startX = x + (w - totalW) / 2.0f;
        r.drawIcon(IconGlyphs.FILTER, startX, y + (h - r.getFontHeight()) / 2.0f, 9.0f, Fonts.Type.AUTOSWAP_ICONS, color);
        r.drawText(shown, startX + iconW + 4.0f, y + (h - r.getFontHeight()) / 2.0f, color, false);
    }

    private ItemStack resolveStack(String id) {
        if (id == null || id.isEmpty() || "minecraft:air".equals(id)) return ItemStack.EMPTY;
        try {
            Item item = Registries.ITEM.get(Identifier.of(id));
            return new ItemStack(item);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (labelInput.mouseClicked(mx, my, btn)) return true;

        for (UIButton b : bottomButtons) {
            if (b.mouseClicked(mx, my, btn)) return true;
        }

        if (scrollArea.isHovered(mx, my)) {
            float pairCardH = 46.0f;
            float pairGap = 6.0f;
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();

            for (int i = 0; i < entry.pairs.size(); i++) {
                SwapPair pair = entry.pairs.get(i);
                float cy = startY + i * (pairCardH + pairGap);
                if (cy + pairCardH < scrollArea.getY() || cy > scrollArea.getY() + scrollArea.getHeight()) continue;

                RowLayout L = rowLayout();
                float cx = scrollArea.getX() + 6;
                float itemAW = L.itemW(), itemH = 18.0f;
                float filterAW = L.itemW(), filterH = 15.0f;
                float bx = L.bx();
                float itemBW = L.itemW();
                float slotX = L.slotX(), slotW = L.slotW(), slotH = 20.0f;
                float delSize = L.delSize();
                float delX = L.delX(), delY = cy + 13;
                if (mx >= cx && mx <= cx + itemAW && my >= cy + 4 && my <= cy + 4 + itemH && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new ItemPickerScreen(this, item -> {
                        pair.itemId = Registries.ITEM.getId(item).toString();
                        if (!pair.targetSlot.isHotbarLike()) pair.targetSlot = SlotDetector.detectSlot(item);
                        AutoSwapConfig.save();
                    }));
                    return true;
                }

                if (mx >= cx && mx <= cx + filterAW && my >= cy + 26 && my <= cy + 26 + filterH && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new FilterScreen(this, pair.filterA, f -> {
                        pair.filterA = f;
                        AutoSwapConfig.save();
                    }));
                    return true;
                }

                if (mx >= bx && mx <= bx + itemBW && my >= cy + 4 && my <= cy + 4 + itemH && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new ItemPickerScreen(this, item -> {
                        pair.itemId2 = Registries.ITEM.getId(item).toString();
                        if (!pair.targetSlot.isHotbarLike()) pair.targetSlot = SlotDetector.detectSlot(item);
                        AutoSwapConfig.save();
                    }));
                    return true;
                }

                if (mx >= bx && mx <= bx + itemBW && my >= cy + 26 && my <= cy + 26 + filterH && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new FilterScreen(this, pair.filterB, f -> {
                        pair.filterB = f;
                        AutoSwapConfig.save();
                    }));
                    return true;
                }

                if (mx >= slotX && mx <= slotX + slotW && my >= cy + 13 && my <= cy + 13 + slotH && btn == 0) {
                    UIButton.playClickSound();
                    pair.targetSlot = isShiftDown() ? pair.targetSlot.prev() : pair.targetSlot.next();
                    AutoSwapConfig.save();
                    return true;
                }

                if (mx >= delX && mx <= delX + delSize && my >= delY && my <= delY + delSize && btn == 0) {
                    UIButton.playClickSound();
                    entry.pairs.remove(i);
                    AutoSwapConfig.save();
                    return true;
                }
            }
        }

        if (scrollArea.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(Click click) {
        scrollArea.mouseReleased(click.x(), click.y(), click.button());
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (scrollArea.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (labelInput.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;
        InputUtil.Key key = InputUtil.fromKeyCode(input);
        if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (labelInput.charTyped((char) input.codepoint(), input.modifiers())) return true;
        return super.charTyped(input);
    }

    @Override
    public void close() {
        AutoSwapConfig.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
