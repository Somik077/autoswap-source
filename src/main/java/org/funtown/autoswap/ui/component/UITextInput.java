package org.funtown.autoswap.ui.component;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.ColorUtils;
import org.funtown.autoswap.ui.render.UIRenderer;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public class UITextInput extends UIComponent {

    private String text = "";
    private String placeholder = "";
    private int maxLength = 64;
    private boolean focused = false;
    private int cursorPosition = 0;
    private Consumer<String> onChanged;

    private String iconChar;
    private Fonts.Type iconType;
    private float iconSize = 10.0f;

    public UITextInput setIcon(String iconChar) {
        return setIcon(iconChar, Fonts.Type.AUTOSWAP_ICONS, 10.0f);
    }

    public UITextInput setIcon(String iconChar, Fonts.Type iconType) {
        this.iconChar = iconChar;
        this.iconType = iconType;
        return this;
    }

    public UITextInput setIcon(String iconChar, Fonts.Type iconType, float iconSize) {
        this.iconChar = iconChar;
        this.iconType = iconType;
        this.iconSize = iconSize;
        return this;
    }

    public UITextInput(float x, float y, float width, float height, String placeholder, Consumer<String> onChanged) {
        super(x, y, width, height);
        this.placeholder = placeholder != null ? placeholder : "";
        this.onChanged = onChanged;
    }

    public String getText() { return text; }
    public void setText(String text) {
        this.text = text != null ? text : "";
        this.cursorPosition = MathHelper.clamp(this.cursorPosition, 0, this.text.length());
    }

    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String placeholder) { this.placeholder = placeholder != null ? placeholder : ""; }

    public int getMaxLength() { return maxLength; }
    public void setMaxLength(int maxLength) { this.maxLength = maxLength; }

    public boolean isFocused() { return focused; }
    public void setFocused(boolean focused) { this.focused = focused; }

    public void setOnChanged(Consumer<String> onChanged) { this.onChanged = onChanged; }

    @Override
    public void render(UIRenderer r, int mouseX, int mouseY, float delta) {
        if (!visible) return;

        boolean hovered = isHovered(mouseX, mouseY);
        int bg = ColorPalette.INPUT_BG;
        int border = focused ? ColorPalette.BORDER_FOCUS : (hovered ? ColorPalette.BORDER_HOVER : ColorPalette.BORDER_DEFAULT);

        r.drawRoundedRect(x, y, width, height, 6.0f, bg);
        r.drawRoundedOutline(x, y, width, height, 6.0f, 1.0f, border);

        float padX = 6.0f;
        float iconOffset = 0.0f;
        float fontH = r.getFontHeight();
        float textY = y + (height - fontH) / 2.0f;

        if (iconChar != null && !iconChar.isEmpty() && iconType != null) {
            float iw = r.getIconWidth(iconChar, iconSize, iconType);
            float ix = x + padX;
            int iconColor = focused ? ColorPalette.ACCENT : ColorPalette.TEXT_MUTED;
            r.drawIcon(iconChar, ix, textY, iconSize, iconType, iconColor);
            iconOffset = iw + 5.0f;
        }

        float textStartX = x + padX + iconOffset;
        float viewW = Math.max(10.0f, width - padX * 2 - iconOffset);

        String before = text.substring(0, Math.min(cursorPosition, text.length()));
        float caretX = r.getTextWidth(before);
        float shift = Math.max(0.0f, caretX - (viewW - 2.0f));

        int sx = (int) Math.floor(textStartX);
        r.pushScissor(sx, (int) Math.floor(y), (int) Math.ceil(x + width - padX) - sx, (int) Math.ceil(height));
        if (text.isEmpty() && !placeholder.isEmpty() && !focused) {
            r.drawText(placeholder, textStartX, textY, ColorPalette.TEXT_MUTED, false);
        } else {
            r.drawText(text, textStartX - shift, textY, ColorPalette.TEXT_PRIMARY, false);
            if (focused && (System.currentTimeMillis() / 450) % 2 == 0) {
                r.fill(textStartX + caretX - shift, textY - 1.0f, 1.0f, fontH + 2.0f, ColorPalette.ACCENT);
            }
        }
        r.popScissor();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (visible && enabled && button == 0) {
            boolean wasHovered = isHovered(mouseX, mouseY);
            setFocused(wasHovered);
            if (wasHovered) {
                cursorPosition = text.length();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!visible || !enabled || !focused) return false;

        boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (ctrl && keyCode == GLFW.GLFW_KEY_A) {
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (cursorPosition > 0 && !text.isEmpty()) {
                text = text.substring(0, cursorPosition - 1) + text.substring(cursorPosition);
                cursorPosition--;
                if (onChanged != null) onChanged.accept(text);
                return true;
            }
        } else if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (cursorPosition < text.length()) {
                text = text.substring(0, cursorPosition) + text.substring(cursorPosition + 1);
                if (onChanged != null) onChanged.accept(text);
                return true;
            }
        } else if (keyCode == GLFW.GLFW_KEY_LEFT) {
            cursorPosition = Math.max(0, cursorPosition - 1);
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            cursorPosition = Math.min(text.length(), cursorPosition + 1);
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_HOME) {
            cursorPosition = 0;
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_END) {
            cursorPosition = text.length();
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
            setFocused(false);
            return true;
        }

        if (ctrl && keyCode == GLFW.GLFW_KEY_V) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.keyboard != null) {
                String clipboard = mc.keyboard.getClipboard();
                if (clipboard != null && !clipboard.isEmpty()) {
                    write(clipboard);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!visible || !enabled || !focused) return false;
        if (chr >= 32 && chr != 127) {
            write(Character.toString(chr));
            return true;
        }
        return false;
    }

    public void write(String str) {
        if (str == null || str.isEmpty()) return;
        int remaining = maxLength - text.length();
        if (remaining <= 0) return;

        if (str.length() > remaining) {
            str = str.substring(0, remaining);
        }

        text = text.substring(0, cursorPosition) + str + text.substring(cursorPosition);
        cursorPosition += str.length();
        if (onChanged != null) onChanged.accept(text);
    }
}

