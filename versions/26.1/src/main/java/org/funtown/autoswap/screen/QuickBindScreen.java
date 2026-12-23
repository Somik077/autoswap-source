package org.funtown.autoswap.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.config.SwapEntry;
import org.funtown.autoswap.config.SwapPair;
import org.funtown.autoswap.hud.SwapHud;
import org.funtown.autoswap.swap.SlotDetector;
import org.funtown.autoswap.swap.TargetSlot;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.funtown.autoswap.ui.sound.SoundManager;
import org.lwjgl.glfw.GLFW;

public class QuickBindScreen extends BaseScreen {

    private final Screen parent;
    private Item fromItem;
    private Item toItem;
    private TargetSlot targetSlot = TargetSlot.OFFHAND;

    private String boundKeyName = "key.keyboard.unknown";
    private boolean shiftModifier = false;
    private boolean ctrlModifier = false;
    private boolean altModifier = false;
    private boolean bindingKey = false;

    private UIButton createBtn;
    private UIButton cancelBtn;

    public QuickBindScreen(Screen parent) {
        super(ModTranslation.t("autoswap.screen.quick_bind.title"));
        this.parent = parent;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ItemStack held = mc.player.getMainHandItem();
            if (held != null && !held.isEmpty() && held.getItem() != Items.AIR) {
                this.fromItem = held.getItem();
                this.targetSlot = SlotDetector.detectSlot(this.fromItem);
            }
        }
    }

    public QuickBindScreen() {
        this(null);
    }

    @Override
    protected void init() {
        float winW = 280;
        float winH = 195;
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float btnW = 110;
        float btnH = 22;
        float btnY = winY + winH - 32;

        cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.quick_bind.cancel"),
                winX + 20, btnY, btnW, btnH,
                this::close
        ).setVariant(UIButton.Variant.SECONDARY);

        createBtn = new UIButton(
                ModTranslation.get("autoswap.screen.quick_bind.create"),
                winX + winW - 20 - btnW, btnY, btnW, btnH,
                this::createAndSave
        ).setIcon(IconGlyphs.DONE).setVariant(UIButton.Variant.PRIMARY);
    }

    private void updateTargetSlotAuto() {
        if (toItem != null && toItem != Items.AIR) {
            this.targetSlot = SlotDetector.detectSlot(toItem);
        } else if (fromItem != null && fromItem != Items.AIR) {
            this.targetSlot = SlotDetector.detectSlot(fromItem);
        }
    }

    private void createAndSave() {
        if (fromItem == null && toItem == null) return;
        if ("key.keyboard.unknown".equals(boundKeyName)) return;

        String idFrom = fromItem != null ? BuiltInRegistries.ITEM.getKey(fromItem).toString() : "";
        String idTo = toItem != null ? BuiltInRegistries.ITEM.getKey(toItem).toString() : "";

        SwapEntry entry = new SwapEntry();
        entry.keyName = boundKeyName;
        entry.shiftModifier = shiftModifier;
        entry.ctrlModifier = ctrlModifier;
        entry.altModifier = altModifier;

        String nameA = fromItem != null ? new ItemStack(fromItem).getHoverName().getString() : "-";
        String nameB = toItem != null ? new ItemStack(toItem).getHoverName().getString() : "-";
        entry.label = nameA + " ↔ " + nameB;

        SwapPair pair = new SwapPair(idFrom, idTo, targetSlot != null ? targetSlot : TargetSlot.OFFHAND);
        entry.pairs.add(pair);

        AutoSwapConfig.getInstance().getEntries().add(entry);
        AutoSwapConfig.save();

        SoundManager.playSwap();

        ItemStack sFrom = fromItem != null ? new ItemStack(fromItem) : ItemStack.EMPTY;
        ItemStack sTo = toItem != null ? new ItemStack(toItem) : ItemStack.EMPTY;
        SwapHud.showSwap(sFrom, sTo);

        close();
    }

    private String getKeyDisplay() {
        if (bindingKey) {
            return ModTranslation.get("autoswap.screen.config.press_key");
        }
        if ("key.keyboard.unknown".equals(boundKeyName)) {
            return ModTranslation.get("autoswap.key.unbound");
        }
        InputConstants.Key k;
        try {
            k = InputConstants.getKey(boundKeyName);
        } catch (Exception e) {
            k = InputConstants.UNKNOWN;
        }
        if (k.equals(InputConstants.UNKNOWN)) {
            return ModTranslation.get("autoswap.key.unbound");
        }
        StringBuilder sb = new StringBuilder();
        if (ctrlModifier) sb.append("Ctrl + ");
        if (altModifier) sb.append("Alt + ");
        if (shiftModifier) sb.append("Shift + ");
        sb.append(k.getDisplayName().getString());
        return sb.toString();
    }

    @Override
    public void render(MinecraftDrawAdapter r, int mouseX, int mouseY, float delta) {
        float winW = 280;
        float winH = 195;
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        if (ColorPalette.GRADIENT_ENABLED) {
            r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
            r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.ACCENT);
        } else {
            r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
            r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_FOCUS);
        }

        r.drawCenteredIcon(IconGlyphs.SWAP, winX + winW / 2.0f - r.getTextWidth(title) / 2.0f - 10, winY + 14 + r.getFontHeight() / 2.0f, 11.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);
        r.drawCenteredText(title, winX + winW / 2.0f + 6, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        float slotSize = 38.0f;
        float slotY = winY + 36.0f;
        float centerX = winX + winW / 2.0f;
        float slotFromX = centerX - slotSize - 22.0f;
        float slotToX = centerX + 22.0f;

        boolean hoverFrom = mouseX >= slotFromX && mouseX <= slotFromX + slotSize && mouseY >= slotY && mouseY <= slotY + slotSize;
        r.drawRoundedRect(slotFromX, slotY, slotSize, slotSize, 6.0f, hoverFrom ? ColorPalette.CARD_BG_HOVER : ColorPalette.PANEL_BG);
        r.drawRoundedOutline(slotFromX, slotY, slotSize, slotSize, 6.0f, 1.0f, hoverFrom ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT);

        if (fromItem != null && fromItem != Items.AIR) {
            r.drawItem(new ItemStack(fromItem), slotFromX + (slotSize - 16) / 2.0f, slotY + (slotSize - 16) / 2.0f, 1.0f);
        } else {
            r.drawCenteredIcon(IconGlyphs.ADD, slotFromX + slotSize / 2.0f, slotY + slotSize / 2.0f, 12.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
        }
        r.drawCenteredText(ModTranslation.get("autoswap.screen.quick_bind.from"), slotFromX + slotSize / 2.0f, slotY + slotSize + 3.0f, ColorPalette.TEXT_MUTED, false);

        r.drawCenteredIcon(IconGlyphs.SWAP, centerX, slotY + slotSize / 2.0f, 14.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.ACCENT);

        boolean hoverTo = mouseX >= slotToX && mouseX <= slotToX + slotSize && mouseY >= slotY && mouseY <= slotY + slotSize;
        r.drawRoundedRect(slotToX, slotY, slotSize, slotSize, 6.0f, hoverTo ? ColorPalette.CARD_BG_HOVER : ColorPalette.PANEL_BG);
        r.drawRoundedOutline(slotToX, slotY, slotSize, slotSize, 6.0f, 1.0f, hoverTo ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT);

        if (toItem != null && toItem != Items.AIR) {
            r.drawItem(new ItemStack(toItem), slotToX + (slotSize - 16) / 2.0f, slotY + (slotSize - 16) / 2.0f, 1.0f);
        } else {
            r.drawCenteredIcon(IconGlyphs.ADD, slotToX + slotSize / 2.0f, slotY + slotSize / 2.0f, 12.0f, Fonts.Type.AUTOSWAP_ICONS, ColorPalette.TEXT_MUTED);
        }
        r.drawCenteredText(ModTranslation.get("autoswap.screen.quick_bind.to"), slotToX + slotSize / 2.0f, slotY + slotSize + 3.0f, ColorPalette.TEXT_MUTED, false);

        float slotTagY = slotY + slotSize + 18.0f;
        String slotLabel = targetSlot.getDisplayName();
        float tagW = r.getTextWidth(slotLabel) + 16.0f;
        float tagH = 16.0f;
        float tagX = centerX - tagW / 2.0f;
        boolean hoverSlot = mouseX >= tagX && mouseX <= tagX + tagW && mouseY >= slotTagY && mouseY <= slotTagY + tagH;

        r.drawRoundedRect(tagX, slotTagY, tagW, tagH, 4.0f, hoverSlot ? ColorPalette.CARD_BG_HOVER : ColorPalette.PANEL_BG);
        r.drawRoundedOutline(tagX, slotTagY, tagW, tagH, 4.0f, 1.0f, hoverSlot ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT);
        r.drawCenteredText(slotLabel, tagX + tagW / 2.0f, slotTagY + (tagH - r.getFontHeight()) / 2.0f, ColorPalette.TEXT_ACCENT, false);

        float keyRowY = slotTagY + tagH + 8.0f;
        String keyLabel = ModTranslation.get("autoswap.screen.quick_bind.key") + ":";
        r.drawText(keyLabel, winX + 22, keyRowY + 4, ColorPalette.TEXT_SECONDARY, true);

        float keyBtnX = winX + 22 + r.getTextWidth(keyLabel) + 8;
        float keyBtnW = winW - (keyBtnX - winX) - 22;
        float keyBtnH = 20;
        boolean hoverKey = mouseX >= keyBtnX && mouseX <= keyBtnX + keyBtnW && mouseY >= keyRowY && mouseY <= keyRowY + keyBtnH;

        int kBg = bindingKey ? ColorPalette.WARNING_SUBTLE : (hoverKey ? ColorPalette.CARD_BG_HOVER : ColorPalette.PANEL_BG);
        int kBorder = bindingKey ? ColorPalette.WARNING : (hoverKey ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT);
        int kText = bindingKey ? ColorPalette.WARNING : ColorPalette.TEXT_PRIMARY;

        r.drawRoundedRect(keyBtnX, keyRowY, keyBtnW, keyBtnH, 4.0f, kBg);
        r.drawRoundedOutline(keyBtnX, keyRowY, keyBtnW, keyBtnH, 4.0f, 1.0f, kBorder);
        r.drawCenteredText(getKeyDisplay(), keyBtnX + keyBtnW / 2.0f, keyRowY + (keyBtnH - r.getFontHeight()) / 2.0f, kText, true);

        boolean canCreate = (fromItem != null || toItem != null) && !"key.keyboard.unknown".equals(boundKeyName);
        createBtn.setEnabled(canCreate);
        createBtn.render(r, mouseX, mouseY, delta);
        cancelBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        float winW = 280;
        float winH = 195;
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        float slotSize = 38.0f;
        float slotY = winY + 36.0f;
        float centerX = winX + winW / 2.0f;
        float slotFromX = centerX - slotSize - 22.0f;
        float slotToX = centerX + 22.0f;

        if (bindingKey) {
            if (btn > 0) {
                boolean shiftDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                        || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
                boolean ctrlDown  = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                        || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
                boolean altDown   = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                        || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);

                this.shiftModifier = shiftDown;
                this.ctrlModifier = ctrlDown;
                this.altModifier = altDown;
                this.boundKeyName = "key.mouse." + (btn + 1);
                this.bindingKey = false;
                UIButton.playClickSound();
                return true;
            }
        }

        if (mx >= slotFromX && mx <= slotFromX + slotSize && my >= slotY && my <= slotY + slotSize && btn == 0) {
            UIButton.playClickSound();
            client.setScreen(new ItemPickerScreen(this, item -> {
                this.fromItem = item;
                updateTargetSlotAuto();
                client.setScreen(this);
            }));
            return true;
        }

        if (mx >= slotToX && mx <= slotToX + slotSize && my >= slotY && my <= slotY + slotSize && btn == 0) {
            UIButton.playClickSound();
            client.setScreen(new ItemPickerScreen(this, item -> {
                this.toItem = item;
                updateTargetSlotAuto();
                client.setScreen(this);
            }));
            return true;
        }

        float slotTagY = slotY + slotSize + 18.0f;
        String slotLabel = targetSlot.getDisplayName();
        float tagW = MinecraftDrawAdapter.textWidth(slotLabel) + 16.0f;
        float tagH = 16.0f;
        float tagX = centerX - tagW / 2.0f;
        if (mx >= tagX && mx <= tagX + tagW && my >= slotTagY && my <= slotTagY + tagH && btn == 0) {
            UIButton.playClickSound();
            boolean shift = client != null && client.getWindow() != null
                    && (InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT));
            targetSlot = shift ? targetSlot.prev() : targetSlot.next();
            return true;
        }

        float keyRowY = slotTagY + tagH + 8.0f;
        String keyLabel = ModTranslation.get("autoswap.screen.quick_bind.key") + ":";
        float keyBtnX = winX + 22 + MinecraftDrawAdapter.textWidth(keyLabel) + 8;
        float keyBtnW = winW - (keyBtnX - winX) - 22;
        float keyBtnH = 20;

        if (mx >= keyBtnX && mx <= keyBtnX + keyBtnW && my >= keyRowY && my <= keyRowY + keyBtnH && btn == 0) {
            UIButton.playClickSound();
            this.bindingKey = !this.bindingKey;
            return true;
        }

        if (createBtn.mouseClicked(mx, my, btn)) return true;
        if (cancelBtn.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingKey) {
            boolean isShift = keyCode == GLFW.GLFW_KEY_LEFT_SHIFT || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT;
            boolean isCtrl  = keyCode == GLFW.GLFW_KEY_LEFT_CONTROL || keyCode == GLFW.GLFW_KEY_RIGHT_CONTROL;
            boolean isAlt   = keyCode == GLFW.GLFW_KEY_LEFT_ALT || keyCode == GLFW.GLFW_KEY_RIGHT_ALT;

            if (isShift || isCtrl || isAlt) {
                return true;
            }

            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingKey = false;
                UIButton.playClickSound();
                return true;
            }

            boolean shiftDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean ctrlDown  = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
            boolean altDown   = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);

            this.shiftModifier = shiftDown;
            this.ctrlModifier = ctrlDown;
            this.altModifier = altDown;
            this.boundKeyName = InputConstants.Type.KEYSYM.getOrCreate(keyCode).getName();
            this.bindingKey = false;
            UIButton.playClickSound();
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
