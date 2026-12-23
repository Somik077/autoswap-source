package org.funtown.autoswap.ui.component;

import org.funtown.autoswap.config.Profile;
import org.funtown.autoswap.ui.animation.UIAnimation;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.UIRenderer;

import java.util.List;
import java.util.function.Consumer;

public class UITabs extends UIComponent {

    private List<Profile> profiles;
    private int selectedIndex;
    private float animatedPillX;
    private float animatedPillW;
    private Consumer<Integer> onSelect;
    private Runnable onAdd;
    private Consumer<Integer> onDelete;

    public UITabs(float x, float y, float width, float height,
                  List<Profile> profiles, int selectedIndex,
                  Consumer<Integer> onSelect, Runnable onAdd, Consumer<Integer> onDelete) {
        super(x, y, width, height);
        this.profiles = profiles;
        this.selectedIndex = Math.max(0, Math.min(selectedIndex, (profiles != null && !profiles.isEmpty()) ? profiles.size() - 1 : 0));
        this.onSelect = onSelect;
        this.onAdd = onAdd;
        this.onDelete = onDelete;

        int totalCount = (profiles != null) ? Math.max(1, profiles.size()) : 1;
        float addBtnW = 22.0f;
        float availableW = width - 4.0f - addBtnW - 4.0f;
        float tabW = Math.min(90.0f, availableW / totalCount);

        this.animatedPillX = x + 2.0f + this.selectedIndex * tabW;
        this.animatedPillW = tabW;
    }

    public void setProfiles(List<Profile> profiles, int selectedIndex) {
        this.profiles = profiles;
        this.selectedIndex = Math.max(0, Math.min(selectedIndex, profiles.size() - 1));
    }

    public int getSelectedIndex() { return selectedIndex; }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible || profiles == null || profiles.isEmpty()) return;

        r.drawRoundedRect(x, y, width, height, height / 2.0f, ColorPalette.PANEL_BG);
        r.drawRoundedOutline(x, y, width, height, height / 2.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        int totalCount = profiles.size();
        float addBtnW = 22.0f;
        float availableW = width - 4.0f - addBtnW - 4.0f;
        float tabW = Math.min(90.0f, availableW / totalCount);

        float targetPillX = x + 2.0f + selectedIndex * tabW;
        float targetPillW = tabW;

        animatedPillX = UIAnimation.lerp(animatedPillX, targetPillX, 0.35f);
        animatedPillW = UIAnimation.lerp(animatedPillW, targetPillW, 0.35f);

        r.drawRoundedRect(animatedPillX, y + 2.0f, animatedPillW, height - 4.0f, (height - 4.0f) / 2.0f, ColorPalette.ACCENT);

        float fontH = r.getFontHeight();
        float textY = y + (height - fontH) / 2.0f;

        for (int i = 0; i < totalCount; i++) {
            float tx = x + 2.0f + i * tabW;
            boolean selected = (i == selectedIndex);
            boolean hovered = mouseX >= tx && mouseX <= tx + tabW && mouseY >= y && mouseY <= y + height;

            String name = profiles.get(i).name;
            boolean showDel = totalCount > 1 && (selected || hovered);
            float maxTextW = showDel ? tabW - 26.0f : tabW - 12.0f;
            name = r.ellipsize(name, maxTextW);

            int textColor = (selected || hovered) ? ColorPalette.TEXT_PRIMARY : ColorPalette.TEXT_SECONDARY;
            float nameX = showDel ? tx + (tabW - 16.0f) / 2.0f : tx + tabW / 2.0f;
            r.drawCenteredText(name, nameX, textY, textColor, true);

            if (showDel) {
                float cxDel = tx + tabW - 12.0f;
                float cyDel = y + height / 2.0f;
                boolean delHover = mouseX >= tx + tabW - 20.0f && mouseX <= tx + tabW && mouseY >= y && mouseY <= y + height;
                if (delHover) {
                    r.drawCircle(cxDel, cyDel, 7.0f, selected ? 0x40000000 : ColorPalette.DANGER_SUBTLE);
                }
                int crossColor = delHover ? (selected ? ColorPalette.TEXT_PRIMARY : ColorPalette.DANGER)
                        : (selected ? 0xCCFFFFFF : ColorPalette.TEXT_MUTED);
                r.drawCenteredIcon(IconGlyphs.CLOSE, cxDel, cyDel, 8.0f, Fonts.Type.AUTOSWAP_ICONS, crossColor);
            }
        }

        float addX = x + 2.0f + totalCount * tabW + 3.0f;
        if (addX + addBtnW <= x + width) {
            boolean addHover = mouseX >= addX && mouseX <= addX + addBtnW && mouseY >= y + 2 && mouseY <= y + height - 2;
            int addBg = addHover ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
            int addBorder = addHover ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT;

            r.drawRoundedRect(addX, y + 2.0f, addBtnW, height - 4.0f, (height - 4.0f) / 2.0f, addBg);
            r.drawRoundedOutline(addX, y + 2.0f, addBtnW, height - 4.0f, (height - 4.0f) / 2.0f, 1.0f, addBorder);
            r.drawCenteredIcon(IconGlyphs.ADD, addX + addBtnW / 2.0f, y + height / 2.0f, 9.0f, Fonts.Type.AUTOSWAP_ICONS, addHover ? ColorPalette.ACCENT : ColorPalette.TEXT_SECONDARY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !enabled || profiles == null || profiles.isEmpty()) return false;

        int totalCount = profiles.size();
        float addBtnW = 22.0f;
        float availableW = width - 4.0f - addBtnW - 4.0f;
        float tabW = Math.min(90.0f, availableW / totalCount);

        float addX = x + 2.0f + totalCount * tabW + 3.0f;
        if (mouseX >= addX && mouseX <= addX + addBtnW && mouseY >= y && mouseY <= y + height) {
            UIButton.playClickSound();
            if (onAdd != null) onAdd.run();
            return true;
        }

        for (int i = 0; i < totalCount; i++) {
            float tx = x + 2.0f + i * tabW;
            if (mouseX >= tx && mouseX <= tx + tabW && mouseY >= y && mouseY <= y + height) {
                if (totalCount > 1 && mouseX >= tx + tabW - 20.0f) {
                    UIButton.playClickSound();
                    if (onDelete != null) onDelete.accept(i);
                    return true;
                }

                UIButton.playClickSound();
                selectedIndex = i;
                if (onSelect != null) onSelect.accept(i);
                return true;
            }
        }

        return false;
    }
}

