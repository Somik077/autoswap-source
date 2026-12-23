package org.funtown.autoswap.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.AutoSwapSettings;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.funtown.autoswap.ui.render.UIRenderer;
import org.funtown.autoswap.ui.sound.SoundManager;

import java.util.ArrayList;
import java.util.List;

public class SwapHud {

    public record SwapRecord(ItemStack from, ItemStack to, int fromCount, int toCount) {
        public SwapRecord(ItemStack from, ItemStack to) {
            this(from, to, 0, 0);
        }
    }

    private static final List<SwapRecord> activeSwaps = new ArrayList<>();
    private static String notFoundText = null;
    private static int ticksLeft = 0;

    private static final int HOLD_TICKS  = 50;
    private static final int FADE_TICKS  = 20;
    private static final int TOTAL_TICKS = HOLD_TICKS + FADE_TICKS;

    public static final float ITEM_SIZE = 16.0f;
    public static final float TOAST_H   = 26.0f;
    public static final float PAD_H     = 8.0f;
    public static final float GAP       = 6.0f;
    public static final float ARROW_W   = 12.0f;

    public static int countInInventory(Item item) {
        if (item == null || item == Items.AIR) return 0;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return 0;
        PlayerInventory inv = client.player.getInventory();
        int count = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s != null && s.isOf(item)) count += s.getCount();
        }
        return count;
    }

    public static void showSwaps(List<SwapRecord> swaps) {
        if (swaps == null || swaps.isEmpty()) return;
        activeSwaps.clear();
        for (SwapRecord s : swaps) {
            ItemStack f = (s.from() != null) ? s.from().copy() : ItemStack.EMPTY;
            ItemStack t = (s.to() != null) ? s.to().copy() : ItemStack.EMPTY;
            int fc = s.fromCount() > 0 ? s.fromCount() : (f.isEmpty() ? 0 : countInInventory(f.getItem()));
            int tc = s.toCount() > 0 ? s.toCount() : (t.isEmpty() ? 0 : countInInventory(t.getItem()));
            activeSwaps.add(new SwapRecord(f, t, fc, tc));
        }
        notFoundText = null;
        ticksLeft = TOTAL_TICKS;
        SoundManager.playSwap();
    }

    public static void showSwap(ItemStack from, ItemStack to) {
        activeSwaps.clear();
        ItemStack f = (from != null) ? from.copy() : ItemStack.EMPTY;
        ItemStack t = (to != null) ? to.copy() : ItemStack.EMPTY;
        int fc = f.isEmpty() ? 0 : countInInventory(f.getItem());
        int tc = t.isEmpty() ? 0 : countInInventory(t.getItem());
        activeSwaps.add(new SwapRecord(f, t, fc, tc));
        notFoundText = null;
        ticksLeft = TOTAL_TICKS;
        SoundManager.playSwap();
    }

    public static void showSuccess(List<ItemStack> icons, List<String> names) {
        activeSwaps.clear();
        for (ItemStack stack : icons) {
            int count = stack.isEmpty() ? 0 : countInInventory(stack.getItem());
            activeSwaps.add(new SwapRecord(ItemStack.EMPTY, stack, 0, count));
        }
        notFoundText = null;
        ticksLeft = TOTAL_TICKS;
        SoundManager.playSwap();
    }

    public static void showNotFound(String itemName) {
        activeSwaps.clear();
        String template = ModTranslation.get("autoswap.hud.not_found");
        notFoundText = template.contains("%s") ? template.replace("%s", itemName)
                : itemName + " — " + template;
        ticksLeft = TOTAL_TICKS;
        SoundManager.playNotFound();
    }

    public static void tick() {
        if (ticksLeft > 0) ticksLeft--;
    }

    public static float calculateWidth(int swapCount) {
        if (swapCount <= 0) return 0;
        float pairW = ITEM_SIZE + GAP + ARROW_W + GAP + ITEM_SIZE;
        float total = PAD_H * 2.0f + pairW * swapCount;
        if (swapCount > 1) {
            total += (swapCount - 1) * 10.0f;
        }
        return total;
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (ticksLeft <= 0) return;
        if (activeSwaps.isEmpty() && notFoundText == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        UIRenderer r = new MinecraftDrawAdapter(context);

        float alpha = ticksLeft <= FADE_TICKS ? (float) ticksLeft / FADE_TICKS : 1.0f;
        if (alpha <= 0.01f) return;

        int screenW = r.getScreenWidth();
        int screenH = r.getScreenHeight();

        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;

        if (notFoundText != null) {
            renderNotFoundToast(r, screenW, screenH, s, alpha);
        } else {
            renderSwapsToast(r, screenW, screenH, s, alpha, activeSwaps);
        }
    }

    private static void renderSwapsToast(UIRenderer r, int screenW, int screenH,
                                        AutoSwapSettings s, float alpha, List<SwapRecord> swaps) {
        float toastW = calculateWidth(swaps.size());
        float toastH = TOAST_H;

        float baseX, baseY;
        if (s.hudCustomPos) {
            baseX = MathHelper.clamp(s.hudRelX * (screenW - toastW), 0, screenW - toastW);
            baseY = MathHelper.clamp(s.hudRelY * (screenH - toastH), 0, screenH - toastH);
        } else {
            baseX = (screenW - toastW) / 2.0f;
            baseY = screenH - 72.0f;
        }

        float slideProgress = Math.min(1.0f, (float) (TOTAL_TICKS - ticksLeft) / 8.0f);
        float toastY = baseY + (1.0f - slideProgress) * 5.0f;

        drawSwapsAt(r, baseX, toastY, toastW, toastH, alpha, swaps);
    }

    public static void drawSwapsAt(UIRenderer r, float x, float y, float w, float h, float alpha, List<SwapRecord> swaps) {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        int bg = ColorUtils.applyOpacity(0xEE12151D, alpha);
        int border = ColorUtils.applyOpacity(ColorPalette.BORDER_FOCUS, alpha * 0.85f);
        float radius = h / 2.0f;

        if (s.gradientEnabled) {
            int top = ColorUtils.applyOpacity(ColorPalette.ACCENT, alpha * 0.9f);
            int bot = ColorUtils.applyOpacity(ColorPalette.GRADIENT_COLOR2, alpha * 0.9f);
            r.drawRoundedRect(x, y, w, h, radius, bg);
            r.drawRoundedOutline(x, y, w, h, radius, 1.0f, top);
        } else {
            r.drawRoundedRect(x, y, w, h, radius, bg);
            r.drawRoundedOutline(x, y, w, h, radius, 1.0f, border);
        }

        float curX = x + PAD_H;
        float itemY = y + (h - ITEM_SIZE) / 2.0f;
        float centerY = y + h / 2.0f;
        int arrowColor = ColorUtils.applyOpacity(ColorPalette.ACCENT, alpha);

        for (int i = 0; i < swaps.size(); i++) {
            SwapRecord pair = swaps.get(i);

            if (pair.from() != null && !pair.from().isEmpty()) {
                r.drawItem(pair.from(), curX, itemY, 1.0f);
                r.drawItemOverlay(pair.from(), curX, itemY);
                if (s.hudItemCounts) {
                    drawCountBadge(r, pair.fromCount(), curX, itemY, alpha);
                }
            } else {
                r.drawRoundedRect(curX, itemY, ITEM_SIZE, ITEM_SIZE, 3.0f, ColorUtils.applyOpacity(0x22FFFFFF, alpha));
                r.drawRoundedOutline(curX, itemY, ITEM_SIZE, ITEM_SIZE, 3.0f, 1.0f, ColorUtils.applyOpacity(0x44FFFFFF, alpha));
            }
            curX += ITEM_SIZE + GAP;

            r.drawCenteredIcon(IconGlyphs.SWAP, curX + ARROW_W / 2.0f, centerY, 12.0f, Fonts.Type.AUTOSWAP_ICONS, arrowColor);
            curX += ARROW_W + GAP;

            if (pair.to() != null && !pair.to().isEmpty()) {
                r.drawItem(pair.to(), curX, itemY, 1.0f);
                r.drawItemOverlay(pair.to(), curX, itemY);
                if (s.hudItemCounts) {
                    drawCountBadge(r, pair.toCount(), curX, itemY, alpha);
                }
            } else {
                r.drawRoundedRect(curX, itemY, ITEM_SIZE, ITEM_SIZE, 3.0f, ColorUtils.applyOpacity(0x22FFFFFF, alpha));
                r.drawRoundedOutline(curX, itemY, ITEM_SIZE, ITEM_SIZE, 3.0f, 1.0f, ColorUtils.applyOpacity(0x44FFFFFF, alpha));
            }
            curX += ITEM_SIZE;

            if (i < swaps.size() - 1) {
                curX += 4.0f;
                r.fill(curX, y + 5.0f, 1.0f, h - 10.0f, ColorUtils.applyOpacity(ColorPalette.BORDER_DEFAULT, alpha));
                curX += 6.0f;
            }
        }
    }

    private static void drawCountBadge(UIRenderer r, int count, float itemX, float itemY, float alpha) {
        if (count <= 0) return;
        String str = String.valueOf(count);
        float fontH = r.getFontHeight();
        float textW = r.getTextWidth(str);
        float badgePad = 2.0f;
        float badgeW = textW + badgePad * 2.0f;
        float badgeH = fontH + 1.0f;
        float bx = itemX + ITEM_SIZE - badgeW + 3.0f;
        float by = itemY - 3.0f;

        int badgeBg = ColorUtils.applyOpacity(0xD80B0E14, alpha);
        int badgeBorder = ColorUtils.applyOpacity(ColorPalette.BORDER_FOCUS, alpha * 0.7f);
        int textColor = ColorUtils.applyOpacity(ColorPalette.TEXT_PRIMARY, alpha);

        r.drawRoundedRect(bx, by, badgeW, badgeH, 3.0f, badgeBg);
        r.drawRoundedOutline(bx, by, badgeW, badgeH, 3.0f, 0.5f, badgeBorder);
        r.drawText(str, bx + badgePad, by + 0.5f, textColor, true);
    }

    private static void renderNotFoundToast(UIRenderer r, int screenW, int screenH,
                                           AutoSwapSettings s, float alpha) {
        float fontH = r.getFontHeight();
        float textW = r.getTextWidth(notFoundText);
        float toastW = PAD_H * 2.0f + 14.0f + 6.0f + textW;
        float toastH = TOAST_H;

        float baseX, baseY;
        if (s.hudCustomPos) {
            baseX = MathHelper.clamp(s.hudRelX * (screenW - toastW), 0, screenW - toastW);
            baseY = MathHelper.clamp(s.hudRelY * (screenH - toastH), 0, screenH - toastH);
        } else {
            baseX = (screenW - toastW) / 2.0f;
            baseY = screenH - 72.0f;
        }

        float slideProgress = Math.min(1.0f, (float) (TOTAL_TICKS - ticksLeft) / 8.0f);
        float toastY = baseY + (1.0f - slideProgress) * 5.0f;

        int bg = ColorUtils.applyOpacity(0xEE1E1214, alpha);
        int border = ColorUtils.applyOpacity(ColorPalette.DANGER, alpha * 0.85f);
        float radius = toastH / 2.0f;

        r.drawRoundedRect(baseX, toastY, toastW, toastH, radius, bg);
        r.drawRoundedOutline(baseX, toastY, toastW, toastH, radius, 1.0f, border);

        float curX = baseX + PAD_H;
        float centerY = toastY + toastH / 2.0f;

        r.drawCenteredIcon(IconGlyphs.CLOSE, curX + 7.0f, centerY, 9.0f, Fonts.Type.AUTOSWAP_ICONS, ColorUtils.applyOpacity(ColorPalette.DANGER, alpha));
        curX += 14.0f + 6.0f;

        float textY = toastY + (toastH - fontH) / 2.0f;
        int textColor = ColorUtils.applyOpacity(ColorPalette.TEXT_PRIMARY, alpha);
        r.drawText(notFoundText, curX, textY, textColor, true);
    }

    public static void renderSample(UIRenderer r, float x, float y, float alpha) {
        List<SwapRecord> sample = List.of(
                new SwapRecord(new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.SHIELD), 3, 1)
        );
        float w = calculateWidth(sample.size());
        drawSwapsAt(r, x, y, w, TOAST_H, alpha, sample);
    }

    public static float getSampleWidth() {
        return calculateWidth(1);
    }

    public static float getSampleHeight() {
        return TOAST_H;
    }
}

