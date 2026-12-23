package org.funtown.autoswap.radial;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.RadialConfig;
import org.funtown.autoswap.config.RadialSlot;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.funtown.autoswap.ui.render.UIRenderer;

public final class RadialRenderer {

    private RadialRenderer() {}

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        if (!RadialMenu.isOpen()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        UIRenderer r = new MinecraftDrawAdapter(ctx);
        RadialConfig cfg = AutoSwapConfig.getInstance().radial;

        int n = cfg.sectors;
        int cx = r.getScreenWidth() / 2;
        int cy = r.getScreenHeight() / 2;
        int hovered = RadialMenu.hovered();

        double step = Math.PI * 2 / n;
        double gap = 0.035;

        for (int i = 0; i < n; i++) {
            boolean isHovered = (i == hovered);
            double a0 = (i - 0.5) * step + gap;
            double a1 = (i + 0.5) * step - gap;

            float rIn = RadialMenu.R_IN;
            float rOut = isHovered ? RadialMenu.R_OUT + 4 : RadialMenu.R_OUT;

            RadialSlot slot = cfg.slots.get(i);
            int color;
            if (isHovered) {
                color = slot.item() != null ? ColorPalette.ACCENT : ColorPalette.CARD_BG_HOVER;
            } else {
                color = slot.item() != null ? 0xCC1E232E : 0xAA13161E;
            }

            r.drawArcSector(cx, cy, rIn, rOut, a0, a1, color);
        }

        double rMid = (RadialMenu.R_IN + RadialMenu.R_OUT) / 2.0;
        for (int i = 0; i < n; i++) {
            boolean isHovered = (i == hovered);
            float currentMid = isHovered ? (float) (rMid + 2.0) : (float) rMid;

            int ix = cx + (int) Math.round(Math.sin(i * step) * currentMid);
            int iy = cy - (int) Math.round(Math.cos(i * step) * currentMid);

            RadialSlot slot = cfg.slots.get(i);
            Item item = slot.item();
            if (item == null) {
                r.drawCenteredIcon(IconGlyphs.ADD, ix, iy, 10.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
            } else {
                r.drawItem(slot.displayStack(), ix - 8, iy - 8, 1.0f);
                if (slot.hasFilter()) {
                    r.drawCircle(ix + 8, iy + 8, 2.5f, ColorPalette.WARNING);
                }
            }
        }

        r.drawCircle(cx, cy, RadialMenu.R_IN - 3, 0xF012151D);
        r.drawCircleOutline(cx, cy, RadialMenu.R_IN - 3, 1.0f, ColorPalette.BORDER_DEFAULT);

        if (hovered >= 0) {
            RadialSlot slot = cfg.slots.get(hovered);
            Item item = slot.item();
            if (item != null) {
                r.drawItem(slot.displayStack(), cx - 10, cy - 10, 1.25f);
            }
        }

        int dotX = cx + (int) RadialMenu.cursorX();
        int dotY = cy + (int) RadialMenu.cursorY();
        r.drawCircle(dotX, dotY, 3.5f, ColorPalette.ACCENT);
        r.drawCircle(dotX, dotY, 2.0f, ColorPalette.TEXT_PRIMARY);

        float textY = cy + RadialMenu.R_OUT + 14;
        if (hovered >= 0) {
            RadialSlot slot = cfg.slots.get(hovered);
            Item item = slot.item();
            String mainText = (item != null) ? slot.displayName() : ModTranslation.get("autoswap.screen.radial.empty_slot");
            float cardW = Math.max(140.0f, r.getTextWidth(mainText) + 28);
            float cardH = (slot.hasFilter()) ? 32.0f : 20.0f;
            float cardX = cx - cardW / 2.0f;

            r.drawRoundedRect(cardX, textY, cardW, cardH, 6.0f, 0xEE12151D);
            r.drawRoundedOutline(cardX, textY, cardW, cardH, 6.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

            r.drawCenteredText(r.ellipsize(mainText, cardW - 16), cx, textY + (slot.hasFilter() ? 5 : 6), (item != null) ? ColorPalette.TEXT_PRIMARY : ColorPalette.TEXT_MUTED, true);

            if (slot.hasFilter()) {
                r.drawCenteredText(r.ellipsize(slot.filter.describe(), cardW - 16), cx, textY + 18, ColorPalette.WARNING, true);
            }

            textY += cardH + 4;
        }

        r.drawCenteredText(ModTranslation.t("autoswap.radial.hint"), cx, textY + 6, ColorPalette.TEXT_MUTED, true);
    }
}

