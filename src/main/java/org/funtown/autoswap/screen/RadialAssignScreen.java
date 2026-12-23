package org.funtown.autoswap.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ItemFilter;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.RadialSlot;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class RadialAssignScreen extends BaseScreen {

    private static final int CELL = 22, COLS = 9, GAP = 6;
    private final int sector;

    public RadialAssignScreen(int sector) {
        super(ModTranslation.t("autoswap.radial.assign.title", sector + 1));
        this.sector = sector;
    }

    private int gridX() { return (width - COLS * CELL) / 2; }
    private int gridTop() { return height / 2 - (4 * CELL + GAP) / 2; }

    private int cellX(int col) { return gridX() + col * CELL; }
    private int cellY(int row) { return row < 3 ? gridTop() + row * CELL : gridTop() + 3 * CELL + GAP; }

    private int slotAt(double mx, double my) {
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = cellX(col), y = cellY(row);
                if (mx >= x && mx < x + CELL && my >= y && my < y + CELL)
                    return row < 3 ? 9 + row * COLS + col : col;
            }
        }
        return -1;
    }

    private boolean shiftHeld() {
        if (client == null) return false;
        return InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @Override
    public void render(MinecraftDrawAdapter r, int mouseX, int mouseY, float delta) {
        if (client == null || client.player == null) return;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        float left = gridX() - 14;
        float right = gridX() + COLS * CELL + 14;
        float top = gridTop() - 32;
        float bottom = gridTop() + 4 * CELL + GAP + 18;
        float cardW = right - left;
        float cardH = bottom - top;

        r.drawRoundedRect(left, top, cardW, cardH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(left, top, cardW, cardH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawCenteredText(title, width / 2.0f, top + 10, ColorPalette.TEXT_PRIMARY, true);

        ItemStack hoveredStack = ItemStack.EMPTY;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = cellX(col), y = cellY(row);
                int slot = row < 3 ? 9 + row * COLS + col : col;

                boolean hov = mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY <= y + CELL;

                int tileBg = hov ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
                int tileBorder = hov ? ColorPalette.BORDER_FOCUS : ColorPalette.BORDER_DEFAULT;

                r.drawRoundedRect(x + 1, y + 1, CELL - 2, CELL - 2, 4.0f, tileBg);
                r.drawRoundedOutline(x + 1, y + 1, CELL - 2, CELL - 2, 4.0f, 1.0f, tileBorder);

                ItemStack stack = client.player.getInventory().getItem(slot);
                if (hov) {
                    hoveredStack = stack;
                }
                if (!stack.isEmpty()) {
                    r.drawItem(stack, x + 3, y + 3, 0.9f);
                }
            }
        }

        r.drawCenteredText(ModTranslation.t("autoswap.radial.assign.hint"), width / 2.0f, bottom - 14, ColorPalette.TEXT_MUTED, false);

        if (!hoveredStack.isEmpty()) {
            List<Component> tip = new ArrayList<>();
            tip.add(hoveredStack.getHoverName());
            int cmd = ItemFilter.cmdOf(hoveredStack);
            if (cmd != ItemFilter.NO_CMD) {
                tip.add(Component.literal("CMD: " + cmd).withStyle(s -> s.withColor(0x8FB4FF)));
            }
            ItemFilter f = ItemFilter.fromStack(hoveredStack);
            if (f != null && shiftHeld()) {
                tip.add(Component.literal("⚙ " + f.describe()).withStyle(s -> s.withColor(0xFFFF55)));
            }
            r.drawTooltip(tip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (client == null || client.player == null) return false;

        int slot = slotAt(mx, my);
        if (slot >= 0) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            if (!stack.isEmpty()) {
                RadialSlot rs = AutoSwapConfig.getInstance().radial.slots.get(sector);
                rs.itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                rs.filter = ItemFilter.identityOf(stack, shiftHeld());
                rs.name = stack.has(DataComponents.CUSTOM_NAME) ? stack.getHoverName().getString() : "";
                rs.setStack(stack);
                AutoSwapConfig.save();
                client.setScreen(null);
                return true;
            }
        }

        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
