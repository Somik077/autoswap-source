package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.ui.component.UIButton;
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
import java.util.stream.Collectors;

public class ItemPickerScreen extends Screen {

    private static final int CELL = 22;
    private static final int COLS = 14;

    private final Screen parent;
    private final Consumer<Item> callback;
    private final List<Item> allItems;
    private List<Item> filtered;
    private int scrollRow = 0;
    private Item hoveredItem = null;

    private UITextInput searchInput;
    private UIButton cancelBtn;

    public ItemPickerScreen(Screen parent, Consumer<Item> callback) {
        super(ModTranslation.t("autoswap.screen.picker.title"));
        this.parent = parent;
        this.callback = callback;

        allItems = new ArrayList<>();
        Registries.ITEM.forEach(item -> {
            if (item != Items.AIR) allItems.add(item);
        });

        allItems.sort((a, b) -> {
            if (a == Items.PLAYER_HEAD && b != Items.PLAYER_HEAD) return -1;
            if (a != Items.PLAYER_HEAD && b == Items.PLAYER_HEAD) return 1;
            return a.getName().getString().compareToIgnoreCase(b.getName().getString());
        });
        filtered = new ArrayList<>(allItems);
    }

    @Override
    protected void init() {
        float winW = Math.min(width - 24, 370);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        searchInput = new UITextInput(
                winX + 14, winY + 36, winW - 28, 20,
                ModTranslation.get("autoswap.screen.picker.search"),
                q -> {
                    scrollRow = 0;
                    String query = q.trim().toLowerCase(Locale.ROOT);
                    filtered = query.isEmpty() ? new ArrayList<>(allItems) :
                            allItems.stream().filter(item ->
                                    item.getName().getString().toLowerCase(Locale.ROOT).contains(query) ||
                                            Registries.ITEM.getId(item).toString().toLowerCase(Locale.ROOT).contains(query)
                            ).collect(Collectors.toList());
                }
        ).setIcon(IconGlyphs.SEARCH);
        searchInput.setFocused(true);

        cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.picker.cancel"),
                winX + (winW - 100) / 2.0f, winY + winH - 30, 100, 20,
                () -> client.setScreen(parent)
        ).setIcon(IconGlyphs.CLOSE).setVariant(UIButton.Variant.SECONDARY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 370);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawText(title, winX + 16, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        searchInput.render(r, mouseX, mouseY, delta);

        float gridX = winX + (winW - COLS * CELL) / 2.0f;
        float gridTop = winY + 64;
        float gridBottom = winY + winH - 38;
        int visRows = (int) ((gridBottom - gridTop) / CELL);

        hoveredItem = null;

        r.pushScissor((int) winX + 10, (int) gridTop, (int) winW - 20, (int) (gridBottom - gridTop));

        for (int row = 0; row < visRows; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = (scrollRow + row) * COLS + col;
                if (idx >= filtered.size()) break;
                Item item = filtered.get(idx);
                float ix = gridX + col * CELL;
                float iy = gridTop + row * CELL;

                boolean hov = mouseX >= ix && mouseX < ix + CELL && mouseY >= iy && mouseY < iy + CELL;

                int tileBg = hov ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
                int tileBorder = hov ? ColorPalette.BORDER_FOCUS : ColorPalette.BORDER_DEFAULT;
                r.drawRoundedRect(ix + 1, iy + 1, CELL - 2, CELL - 2, 4.0f, tileBg);
                r.drawRoundedOutline(ix + 1, iy + 1, CELL - 2, CELL - 2, 4.0f, 1.0f, tileBorder);

                if (hov) {
                    hoveredItem = item;
                }

                r.drawItem(new ItemStack(item), ix + 3, iy + 3, 0.9f);
            }
        }

        r.popScissor();

        int maxRows = maxScrollRow();
        if (maxRows > 0) {
            float barW = 4.0f;
            float barX = winX + winW - 12;
            float trackH = gridBottom - gridTop;
            int totalRows = (filtered.size() + COLS - 1) / COLS;
            float thumbH = Math.max(16.0f, trackH * visRows / totalRows);
            float thumbY = gridTop + (trackH - thumbH) * scrollRow / maxRows;

            r.drawRoundedRect(barX, thumbY, barW, thumbH, 2.0f, ColorPalette.BORDER_HOVER);
        }

        cancelBtn.render(r, mouseX, mouseY, delta);

        if (hoveredItem != null) {
            List<Text> tip = new ArrayList<>();
            tip.add(hoveredItem.getName());
            if (hoveredItem == Items.PLAYER_HEAD) {
                tip.add(Text.literal("Used for server custom items").styled(s -> s.withColor(0x888888).withItalic(true)));
                tip.add(Text.literal("(custom spheres, talismans, etc.)").styled(s -> s.withColor(0x888888).withItalic(true)));
            }
            ctx.drawTooltip(textRenderer, tip, mouseX, mouseY);
        }
    }

    private int maxScrollRow() {
        float winH = Math.min(height - 24, 340);
        float gridTop = (height - winH) / 2.0f + 64;
        float gridBottom = (height - winH) / 2.0f + winH - 38;
        int visRows = (int) ((gridBottom - gridTop) / CELL);
        return Math.max(0, (filtered.size() + COLS - 1) / COLS - visRows);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (searchInput.mouseClicked(mx, my, btn)) return true;
        if (cancelBtn.mouseClicked(mx, my, btn)) return true;

        float winW = Math.min(width - 24, 370);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;
        float gridX = winX + (winW - COLS * CELL) / 2.0f;
        float gridTop = winY + 64;
        float gridBottom = winY + winH - 38;
        int visRows = (int) ((gridBottom - gridTop) / CELL);

        for (int row = 0; row < visRows; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = (scrollRow + row) * COLS + col;
                if (idx >= filtered.size()) break;
                float ix = gridX + col * CELL;
                float iy = gridTop + row * CELL;
                if (mx >= ix && mx < ix + CELL && my >= iy && my < iy + CELL && btn == 0) {
                    UIButton.playClickSound();
                    callback.accept(filtered.get(idx));
                    client.setScreen(parent);
                    return true;
                }
            }
        }

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scrollRow = MathHelper.clamp(scrollRow - (int) Math.signum(v), 0, maxScrollRow());
        return true;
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
