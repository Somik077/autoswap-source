package org.funtown.autoswap.screen;

import net.minecraft.client.MinecraftClient;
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
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.Profile;
import org.funtown.autoswap.config.SwapEntry;
import org.funtown.autoswap.config.SwapPair;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UIScrollArea;
import org.funtown.autoswap.ui.component.UITabs;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class AutoSwapConfigScreen extends Screen {

    private final Screen parent;
    private UITabs profileTabs;
    private UIScrollArea scrollArea;
    private final List<UIButton> bottomButtons = new ArrayList<>();
    private UIButton langButton;

    private boolean searchOpen = false;
    private String filterText = "";
    private final UIAnimation searchAnim = new UIAnimation(180);
    private UIButton searchToggleBtn;

    private SwapEntry keyBindTarget = null;
    private int hoveredEntryIdx = -1;

    public AutoSwapConfigScreen(Screen parent) {
        super(ModTranslation.t("autoswap.screen.config.title"));
        this.parent = parent;
    }

    public void refresh() {
        clearAndInit();
    }

    @Override
    protected void init() {
        bottomButtons.clear();

        float winW = Math.min(width - 24, 480);
        float winH = Math.min(height - 24, 350);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        List<Profile> profiles = AutoSwapConfig.getInstance().profiles;
        int activeIdx = AutoSwapConfig.getInstance().activeProfile;

        float tabW = winW - 24 - 28;
        profileTabs = new UITabs(
                winX + 12, winY + 36, tabW, 24,
                profiles, activeIdx,
                idx -> {
                    AutoSwapConfig.getInstance().activeProfile = idx;
                    AutoSwapConfig.save();
                    refresh();
                },
                () -> {
                    profiles.add(new Profile("Profile " + (profiles.size() + 1)));
                    AutoSwapConfig.getInstance().activeProfile = profiles.size() - 1;
                    AutoSwapConfig.save();
                    refresh();
                },
                idx -> {
                    List<Profile> plist = AutoSwapConfig.getInstance().profiles;
                    if (plist.size() > 1) {
                        int removeIdx = idx.intValue();
                        if (removeIdx >= 0 && removeIdx < plist.size()) {
                            plist.remove(removeIdx);
                            int cur = AutoSwapConfig.getInstance().activeProfile;
                            if (cur >= plist.size()) {
                                cur = plist.size() - 1;
                            } else if (cur == removeIdx) {
                                cur = Math.max(0, removeIdx - 1);
                            } else if (cur > removeIdx) {
                                cur--;
                            }
                            AutoSwapConfig.getInstance().activeProfile = Math.max(0, cur);
                            AutoSwapConfig.save();
                            refresh();
                        }
                    }
                }
        );

        searchToggleBtn = new UIButton(
                "",
                winX + winW - 12 - 24, winY + 36, 24, 24,
                () -> {
                    searchOpen = !searchOpen;
                    searchAnim.setForward(searchOpen);
                    if (!searchOpen) {
                        filterText = "";
                    }
                }
        ).setIcon(IconGlyphs.SEARCH, Fonts.Type.AUTOSWAP_ICONS, 12.0f).setVariant(UIButton.Variant.GHOST).setCornerRadius(6.0f);

        langButton = new UIButton(
                isRu() ? "RU" : "EN",
                winX + winW - 48, winY + 10, 36, 18,
                () -> {
                    String next = isRu() ? "en_us" : "ru_ru";
                    AutoSwapConfig.getInstance().settings.language = next;
                    AutoSwapConfig.save();
                    ModTranslation.load(next);
                    refresh();
                }
        ).setVariant(UIButton.Variant.GHOST).setCornerRadius(6.0f);

        float listY = winY + 68;
        float listH = winH - 68 - 42;
        scrollArea = new UIScrollArea(winX + 12, listY, winW - 24, listH);

        float btnY = winY + winH - 34;
        float btnH = 22;
        float btnPad = 8.0f;
        float totalBottomW = winW - 24.0f;
        float btnW = (totalBottomW - 3 * btnPad) / 4.0f;

        UIButton addBtn = new UIButton(
                ModTranslation.get("autoswap.screen.config.add"),
                winX + 12, btnY, btnW, btnH,
                () -> {
                    AutoSwapConfig.getInstance().getEntries().add(new SwapEntry());
                    AutoSwapConfig.save();
                }
        ).setIcon(IconGlyphs.ADD).setVariant(UIButton.Variant.PRIMARY);

        UIButton radialBtn = new UIButton(
                ModTranslation.get("autoswap.screen.config.radial"),
                winX + 12 + btnW + btnPad, btnY, btnW, btnH,
                () -> client.setScreen(new RadialSettingsScreen(this))
        ).setIcon(IconGlyphs.RADIAL).setVariant(UIButton.Variant.SECONDARY);

        UIButton settingsBtn = new UIButton(
                ModTranslation.get("autoswap.screen.config.settings"),
                winX + 12 + (btnW + btnPad) * 2, btnY, btnW, btnH,
                () -> client.setScreen(new SettingsScreen(this))
        ).setIcon(IconGlyphs.SETTINGS).setVariant(UIButton.Variant.SECONDARY);

        UIButton doneBtn = new UIButton(
                ModTranslation.get("autoswap.screen.config.done"),
                winX + 12 + (btnW + btnPad) * 3, btnY, btnW, btnH,
                this::close
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.SECONDARY);

        bottomButtons.add(addBtn);
        bottomButtons.add(radialBtn);
        bottomButtons.add(settingsBtn);
        bottomButtons.add(doneBtn);
    }

    private boolean isRu() {
        return "ru_ru".equalsIgnoreCase(AutoSwapConfig.getInstance().settings.language);
    }

    private List<SwapEntry> getFilteredEntries() {
        List<SwapEntry> all = AutoSwapConfig.getInstance().getEntries();
        if (!searchOpen || filterText.isEmpty()) return all;
        String q = filterText.trim().toLowerCase();
        List<SwapEntry> filtered = new ArrayList<>();
        for (SwapEntry e : all) {
            if (e.getDisplayLabel().toLowerCase().contains(q) || (e.label != null && e.label.toLowerCase().contains(q))) {
                filtered.add(e);
                continue;
            }
            if (e.getKeyDisplayName().toLowerCase().contains(q)) {
                filtered.add(e);
                continue;
            }
            boolean matched = false;
            for (SwapPair p : e.pairs) {
                if ((p.itemId != null && p.itemId.toLowerCase().contains(q))
                        || (p.itemId2 != null && p.itemId2.toLowerCase().contains(q))
                        || p.getItemAName().toLowerCase().contains(q)
                        || p.getItemBName().toLowerCase().contains(q)) {
                    matched = true;
                    break;
                }
            }
            if (matched) filtered.add(e);
        }
        return filtered;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 480);
        float winH = Math.min(height - 24, 350);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawText("AutoSwap", winX + 16, winY + 15, ColorPalette.ACCENT, true);
        String versionBadge = "v1.21.11";
        r.drawRoundedRect(winX + 16 + r.getTextWidth("AutoSwap") + 6, winY + 13, r.getTextWidth(versionBadge) + 8, 12, 4.0f, ColorPalette.ACCENT_SUBTLE);
        r.drawText(versionBadge, winX + 16 + r.getTextWidth("AutoSwap") + 10, winY + 15, ColorPalette.TEXT_ACCENT, false);

        langButton.render(r, mouseX, mouseY, delta);

        float sProg = searchAnim.getValue();
        float maxSearchW = 120.0f;
        float curSearchW = 24.0f + (maxSearchW - 24.0f) * sProg;

        float tabW = winW - 24 - curSearchW - 6.0f;
        profileTabs.setWidth(tabW);
        profileTabs.render(r, mouseX, mouseY, delta);

        if (sProg > 0.01f) {
            float sx = (winX + winW - 12) - curSearchW;
            float sy = winY + 36;
            float sh = 24;

            r.drawRoundedRect(sx, sy, curSearchW, sh, 6.0f, ColorPalette.INPUT_BG);
            r.drawRoundedOutline(sx, sy, curSearchW, sh, 6.0f, 1.0f, ColorPalette.BORDER_FOCUS);

            r.drawCenteredIcon(IconGlyphs.SEARCH, sx + 12, sy + sh / 2.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);

            float textX = sx + 24;
            float textY = sy + (sh - r.getFontHeight()) / 2.0f;
            if (curSearchW > 45) {
                r.pushScissor((int) textX, (int) sy, (int) Math.max(1, curSearchW - 44), (int) sh);
                if (filterText.isEmpty()) {
                    r.drawText(ModTranslation.get("autoswap.screen.config.search_placeholder"), textX, textY, ColorPalette.TEXT_MUTED, false);
                } else {
                    String cursor = (System.currentTimeMillis() % 1000 < 500) ? "|" : "";
                    r.drawText(filterText + cursor, textX, textY, ColorPalette.TEXT_PRIMARY, false);
                }
                r.popScissor();
            }

            if (!filterText.isEmpty() && curSearchW > 60) {
                float clrX = sx + curSearchW - 14;
                r.drawCenteredIcon(IconGlyphs.CLOSE, clrX, sy + sh / 2.0f, 8.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
            }
        } else {
            searchToggleBtn.render(r, mouseX, mouseY, delta);
        }

        List<SwapEntry> entries = getFilteredEntries();
        float cardH = 36.0f;
        float cardGap = 5.0f;
        float totalContentH = entries.isEmpty() ? 100.0f : (entries.size() * (cardH + cardGap));
        scrollArea.setContentHeight(totalContentH);

        scrollArea.beginRender(r);

        if (entries.isEmpty()) {
            float emptyY = scrollArea.getY() + 30;
            String msg = (searchOpen && !filterText.isEmpty())
                    ? ModTranslation.get("autoswap.screen.picker.search") + " " + filterText
                    : ModTranslation.get("autoswap.screen.config.empty");
            r.drawCenteredText(msg, winX + winW / 2.0f, emptyY, ColorPalette.TEXT_MUTED, false);
        } else {
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();
            hoveredEntryIdx = -1;

            for (int i = 0; i < entries.size(); i++) {
                SwapEntry entry = entries.get(i);
                float cy = startY + i * (cardH + cardGap);

                if (cy + cardH < scrollArea.getY() || cy > scrollArea.getY() + scrollArea.getHeight()) {
                    continue;
                }

                boolean hovered = mouseX >= scrollArea.getX() && mouseX <= scrollArea.getX() + scrollArea.getWidth()
                        && mouseY >= cy && mouseY <= cy + cardH && scrollArea.isHovered(mouseX, mouseY);
                if (hovered) hoveredEntryIdx = i;

                int bg = hovered ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
                int border = hovered ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT;
                r.drawRoundedRect(scrollArea.getX(), cy, scrollArea.getWidth(), cardH, 6.0f, bg);
                r.drawRoundedOutline(scrollArea.getX(), cy, scrollArea.getWidth(), cardH, 6.0f, 1.0f, border);

                float centerY = cy + cardH / 2.0f;

                float keyW = keyBadgeWidth(entry);
                float keyH = 18.0f;
                float keyX = scrollArea.getX() + 8.0f;
                float keyY = centerY - keyH / 2.0f;
                boolean isKeyTarget = (keyBindTarget == entry);

                int keyBg = isKeyTarget ? ColorPalette.WARNING_SUBTLE : ColorPalette.PANEL_BG;
                int keyBorder = isKeyTarget ? ColorPalette.WARNING : ColorPalette.BORDER_SUBTLE;
                int keyColor = isKeyTarget ? ColorPalette.WARNING : ColorPalette.TEXT_PRIMARY;

                r.drawRoundedRect(keyX, keyY, keyW, keyH, 4.0f, keyBg);
                r.drawRoundedOutline(keyX, keyY, keyW, keyH, 4.0f, 1.0f, keyBorder);

                String keyStr = isKeyTarget
                        ? ModTranslation.get("autoswap.screen.config.press_key")
                        : entry.getKeyDisplayName();
                r.drawCenteredText(keyStr, keyX + keyW / 2.0f, centerY - r.getFontHeight() / 2.0f, keyColor, true);

                float btnSize = 18.0f;
                float delX = scrollArea.getX() + scrollArea.getWidth() - 8.0f - btnSize;
                float delY = centerY - btnSize / 2.0f;
                boolean delHover = mouseX >= delX && mouseX <= delX + btnSize && mouseY >= delY && mouseY <= delY + btnSize;

                r.drawRoundedRect(delX, delY, btnSize, btnSize, 4.0f, delHover ? ColorPalette.DANGER_HOVER : ColorPalette.PANEL_BG);
                r.drawCenteredIcon(IconGlyphs.DELETE, delX + btnSize / 2.0f, centerY, 9.0f, Fonts.Type.AUTOSWAP_ICONS, delHover ? ColorPalette.TEXT_PRIMARY : ColorPalette.DANGER);

                String editText = ModTranslation.get("autoswap.screen.config.edit");
                float editIconW = r.getIconWidth(IconGlyphs.EDIT, 9.0f, Fonts.Type.AUTOSWAP_ICONS);
                float editTextW = r.getTextWidth(editText);
                float editW = editIconW + 6.0f + editTextW + 16.0f;
                float editX = delX - 6.0f - editW;
                float editY = centerY - btnSize / 2.0f;
                boolean editHover = mouseX >= editX && mouseX <= editX + editW && mouseY >= editY && mouseY <= editY + btnSize;

                r.drawRoundedRect(editX, editY, editW, btnSize, 4.0f, editHover ? ColorPalette.CARD_BG_HOVER : ColorPalette.PANEL_BG);
                r.drawRoundedOutline(editX, editY, editW, btnSize, 4.0f, 1.0f, ColorPalette.BORDER_SUBTLE);
                float editContentX = editX + (editW - (editIconW + 5.0f + editTextW)) / 2.0f;
                r.drawIcon(IconGlyphs.EDIT, editContentX, centerY - r.getFontHeight() / 2.0f, 9.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_SECONDARY);
                r.drawText(editText, editContentX + editIconW + 5.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_SECONDARY, false);

                float curX = keyX + keyW + 8.0f;
                float maxRight = editX - 8.0f;

                String defLabel = ModTranslation.get("autoswap.entry.default_label");
                boolean hasCustomLabel = entry.label != null && !entry.label.isEmpty()
                        && !entry.label.equals("autoswap.entry.default_label")
                        && !entry.label.equals(defLabel);

                if (entry.pairs.isEmpty()) {
                    r.drawText(ModTranslation.get("autoswap.screen.config.no_pairs"), curX, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_MUTED, false);
                } else {
                    SwapPair p0 = entry.pairs.get(0);
                    ItemStack stackA = resolveStack(p0.itemId);
                    ItemStack stackB = resolveStack(p0.itemId2);
                    String slotName = p0.targetSlot.getDisplayName();
                    float tagW = r.getTextWidth(slotName) + 10.0f;
                    float tagH = 14.0f;
                    float tagY = centerY - tagH / 2.0f;

                    if (hasCustomLabel) {
                        r.drawText(entry.label, curX, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_PRIMARY, true);
                        curX += r.getTextWidth(entry.label) + 10.0f;

                        if (!stackA.isEmpty()) {
                            r.drawItem(stackA, curX, centerY - (16.0f * 0.85f) / 2.0f, 0.85f);
                            curX += 16.0f;
                        }
                        curX += 3.0f;
                        r.drawCenteredIcon(IconGlyphs.SWAP, curX + 5.0f, centerY, 9.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
                        curX += 13.0f;

                        if (!stackB.isEmpty()) {
                            r.drawItem(stackB, curX, centerY - (16.0f * 0.85f) / 2.0f, 0.85f);
                            curX += 16.0f;
                        }

                        r.drawRoundedRect(curX + 4.0f, tagY, tagW, tagH, 3.0f, ColorPalette.PANEL_BG);
                        r.drawRoundedOutline(curX + 4.0f, tagY, tagW, tagH, 3.0f, 1.0f, ColorPalette.BORDER_SUBTLE);
                        r.drawCenteredText(slotName, curX + 4.0f + tagW / 2.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_MUTED, false);
                        curX += 4.0f + tagW;

                        if (entry.pairs.size() > 1) {
                            r.drawText("+" + (entry.pairs.size() - 1), curX + 5.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_ACCENT, false);
                        }
                    } else {
                        float fixedNonTextW = (stackA.isEmpty() ? 0 : 16.0f) + (stackB.isEmpty() ? 0 : 16.0f) + 16.0f + tagW + 18.0f + (entry.pairs.size() > 1 ? 18.0f : 0.0f);
                        float remainForNames = Math.max(60.0f, maxRight - curX - fixedNonTextW);
                        float maxNameW = remainForNames / 2.0f;

                        if (!stackA.isEmpty()) {
                            r.drawItem(stackA, curX, centerY - (16.0f * 0.85f) / 2.0f, 0.85f);
                            curX += 16.0f;
                        }

                        String nameA = r.ellipsize(p0.getItemAName(), maxNameW);
                        float nameAW = r.getTextWidth(nameA);
                        r.drawText(nameA, curX + 2.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_SECONDARY, false);
                        curX += 2.0f + nameAW + 5.0f;

                        r.drawCenteredIcon(IconGlyphs.SWAP, curX + 5.0f, centerY, 9.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
                        curX += 13.0f;

                        if (!stackB.isEmpty()) {
                            r.drawItem(stackB, curX, centerY - (16.0f * 0.85f) / 2.0f, 0.85f);
                            curX += 16.0f;
                        }

                        String nameB = r.ellipsize(p0.getItemBName(), maxNameW);
                        float nameBW = r.getTextWidth(nameB);
                        r.drawText(nameB, curX + 2.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_SECONDARY, false);
                        curX += 2.0f + nameBW + 6.0f;

                        r.drawRoundedRect(curX, tagY, tagW, tagH, 3.0f, ColorPalette.PANEL_BG);
                        r.drawRoundedOutline(curX, tagY, tagW, tagH, 3.0f, 1.0f, ColorPalette.BORDER_SUBTLE);
                        r.drawCenteredText(slotName, curX + tagW / 2.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_MUTED, false);
                        curX += tagW;

                        if (entry.pairs.size() > 1) {
                            r.drawText("+" + (entry.pairs.size() - 1), curX + 5.0f, centerY - r.getFontHeight() / 2.0f, ColorPalette.TEXT_ACCENT, false);
                        }
                    }
                }
            }
        }

        scrollArea.endRender(r);
        scrollArea.render(r, mouseX, mouseY, delta);

        for (UIButton btn : bottomButtons) {
            btn.render(r, mouseX, mouseY, delta);
        }
    }

    private float keyBadgeWidth(SwapEntry entry) {
        String shown = (keyBindTarget == entry)
                ? ModTranslation.get("autoswap.screen.config.press_key")
                : entry.getKeyDisplayName();
        return Math.max(38.0f, MinecraftDrawAdapter.textWidth(shown) + 14);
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

        float winW = Math.min(width - 24, 480);
        float winH = Math.min(height - 24, 350);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        if (keyBindTarget != null) {
            if (btn > 0) {
                boolean shiftDown = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                        || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
                boolean ctrlDown  = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                        || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
                boolean altDown   = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                        || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);

                keyBindTarget.shiftModifier = shiftDown;
                keyBindTarget.ctrlModifier  = ctrlDown;
                keyBindTarget.altModifier   = altDown;
                keyBindTarget.keyName       = "key.mouse." + (btn + 1);
                AutoSwapConfig.save();
                keyBindTarget = null;
                UIButton.playClickSound();
                return true;
            }
        }

        if (langButton.mouseClicked(mx, my, btn)) return true;
        if (profileTabs.mouseClicked(mx, my, btn)) return true;

        if (searchOpen) {
            float maxSearchW = 120.0f;
            float sx = (winX + winW - 12) - maxSearchW;
            float sy = winY + 36;
            float sh = 24;
            if (mx >= sx && mx <= sx + maxSearchW && my >= sy && my <= sy + sh) {
                if (!filterText.isEmpty() && mx >= sx + maxSearchW - 20) {
                    filterText = "";
                    UIButton.playClickSound();
                }
                return true;
            } else if (searchToggleBtn.mouseClicked(mx, my, btn)) {
                return true;
            } else {
                if (filterText.isEmpty()) {
                    searchOpen = false;
                    searchAnim.setForward(false);
                }
            }
        } else {
            if (searchToggleBtn.mouseClicked(mx, my, btn)) return true;
        }

        for (UIButton b : bottomButtons) {
            if (b.mouseClicked(mx, my, btn)) return true;
        }

        if (scrollArea.isHovered(mx, my)) {
            List<SwapEntry> entries = getFilteredEntries();
            float cardH = 36.0f;
            float cardGap = 5.0f;
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();

            for (int i = 0; i < entries.size(); i++) {
                SwapEntry entry = entries.get(i);
                float cy = startY + i * (cardH + cardGap);

                if (cy + cardH < scrollArea.getY() || cy > scrollArea.getY() + scrollArea.getHeight()) continue;

                float centerY = cy + cardH / 2.0f;

                float keyW = keyBadgeWidth(entry);
                float keyH = 18.0f;
                float keyX = scrollArea.getX() + 8.0f;
                float keyY = centerY - keyH / 2.0f;
                if (mx >= keyX && mx <= keyX + keyW && my >= keyY && my <= keyY + keyH && btn == 0) {
                    UIButton.playClickSound();
                    keyBindTarget = (keyBindTarget == entry) ? null : entry;
                    return true;
                }

                float btnSize = 18.0f;
                float delX = scrollArea.getX() + scrollArea.getWidth() - 8.0f - btnSize;
                float delY = centerY - btnSize / 2.0f;
                if (mx >= delX && mx <= delX + btnSize && my >= delY && my <= delY + btnSize && btn == 0) {
                    UIButton.playClickSound();
                    AutoSwapConfig.getInstance().getEntries().remove(entry);
                    AutoSwapConfig.save();
                    return true;
                }

                String editText = ModTranslation.get("autoswap.screen.config.edit");
                float editIconW = 9.0f;
                float editTextW = MinecraftDrawAdapter.textWidth(editText);
                float editW = editIconW + 6.0f + editTextW + 16.0f;
                float editX = delX - 6.0f - editW;
                float editY = centerY - btnSize / 2.0f;
                if (mx >= editX && mx <= editX + editW && my >= editY && my <= editY + btnSize && btn == 0) {
                    UIButton.playClickSound();
                    client.setScreen(new EditSwapScreen(this, entry));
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
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        if (searchOpen && chr >= 32 && chr != 127) {
            filterText += chr;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        InputUtil.Key key = InputUtil.fromKeyCode(input);

        if (keyBindTarget != null) {
            int code = key.getCode();
            boolean isShift = code == GLFW.GLFW_KEY_LEFT_SHIFT || code == GLFW.GLFW_KEY_RIGHT_SHIFT;
            boolean isCtrl  = code == GLFW.GLFW_KEY_LEFT_CONTROL || code == GLFW.GLFW_KEY_RIGHT_CONTROL;
            boolean isAlt   = code == GLFW.GLFW_KEY_LEFT_ALT || code == GLFW.GLFW_KEY_RIGHT_ALT;

            if (isShift || isCtrl || isAlt) {
                return true;
            }

            if (code == GLFW.GLFW_KEY_ESCAPE) {
                keyBindTarget.keyName = "key.keyboard.unknown";
                keyBindTarget.shiftModifier = false;
                keyBindTarget.ctrlModifier = false;
                keyBindTarget.altModifier = false;
                AutoSwapConfig.save();
                keyBindTarget = null;
                UIButton.playClickSound();
                return true;
            }

            boolean shiftDown = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean ctrlDown  = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
            boolean altDown   = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                    || InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);

            keyBindTarget.shiftModifier = shiftDown;
            keyBindTarget.ctrlModifier  = ctrlDown;
            keyBindTarget.altModifier   = altDown;
            keyBindTarget.keyName       = key.getTranslationKey();
            AutoSwapConfig.save();
            keyBindTarget = null;
            UIButton.playClickSound();
            return true;
        }

        if (searchOpen) {
            if (key.getCode() == GLFW.GLFW_KEY_BACKSPACE) {
                if (!filterText.isEmpty()) {
                    filterText = filterText.substring(0, filterText.length() - 1);
                }
                return true;
            }
            if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
                searchOpen = false;
                filterText = "";
                searchAnim.setForward(false);
                return true;
            }
        }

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
