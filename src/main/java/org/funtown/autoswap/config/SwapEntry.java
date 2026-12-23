package org.funtown.autoswap.config;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class SwapEntry {
    public String         label         = "autoswap.entry.default_label";
    public List<SwapPair> pairs         = new ArrayList<>();
    public String         keyName       = "key.keyboard.unknown";
    public boolean        shiftModifier = false;
    public boolean        ctrlModifier  = false;
    public boolean        altModifier   = false;
    private transient boolean prevPressed = false;

    public boolean wasJustPressed(MinecraftClient client) {
        if ("key.keyboard.unknown".equals(keyName)) { prevPressed = false; return false; }
        InputUtil.Key key = InputUtil.fromTranslationKey(keyName);
        if (key.equals(InputUtil.UNKNOWN_KEY)) { prevPressed = false; return false; }

        boolean pressed = false;
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            pressed = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), key.getCode()) == GLFW.GLFW_PRESS;
        } else {
            pressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), key.getCode());
        }

        if (pressed) {
            boolean shiftDown = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean ctrlDown  = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL);
            boolean altDown   = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_ALT)
                    || InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_ALT);

            if (shiftModifier && !shiftDown) pressed = false;
            if (ctrlModifier && !ctrlDown) pressed = false;
            if (altModifier && !altDown) pressed = false;

            if (!ctrlModifier && ctrlDown && hasConflictingEntry(keyName, false, true, false)) {
                pressed = false;
            }
            if (!shiftModifier && shiftDown && hasConflictingEntry(keyName, true, false, false)) {
                pressed = false;
            }
            if (!altModifier && altDown && hasConflictingEntry(keyName, false, false, true)) {
                pressed = false;
            }
        }

        boolean justPressed = pressed && !prevPressed;
        prevPressed = pressed;
        return justPressed;
    }

    private static boolean hasConflictingEntry(String keyName, boolean shift, boolean ctrl, boolean alt) {
        if (AutoSwapConfig.getInstance() == null) return false;
        for (SwapEntry e : AutoSwapConfig.getInstance().getEntries()) {
            if (e.keyName != null && e.keyName.equals(keyName)) {
                if (shift && e.shiftModifier) return true;
                if (ctrl && e.ctrlModifier) return true;
                if (alt && e.altModifier) return true;
            }
        }
        return false;
    }

    public String getKeyDisplayName() {
        if ("key.keyboard.unknown".equals(keyName)) return ModTranslation.get("autoswap.key.unbound");
        InputUtil.Key key = InputUtil.fromTranslationKey(keyName);
        if (key.equals(InputUtil.UNKNOWN_KEY)) return ModTranslation.get("autoswap.key.unbound");

        StringBuilder sb = new StringBuilder();
        if (ctrlModifier) sb.append("Ctrl + ");
        if (altModifier) sb.append("Alt + ");
        if (shiftModifier) sb.append("Shift + ");
        sb.append(key.getLocalizedText().getString());
        return sb.toString();
    }

    public String getDisplayLabel() {
        String def = ModTranslation.get("autoswap.entry.default_label");
        boolean isDefault = label.equals("autoswap.entry.default_label") || label.equals(def);
        if (isDefault && !pairs.isEmpty()) {
            SwapPair p = pairs.get(0);
            return p.getItemAName() + " ↔ " + p.getItemBName();
        }
        return isDefault ? def : label;
    }
}

