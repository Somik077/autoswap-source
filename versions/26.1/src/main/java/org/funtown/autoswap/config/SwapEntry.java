package org.funtown.autoswap.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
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

    public boolean wasJustPressed(Minecraft client) {
        if ("key.keyboard.unknown".equals(keyName)) { prevPressed = false; return false; }
        InputConstants.Key key = resolveKey(keyName);
        if (key.equals(InputConstants.UNKNOWN)) { prevPressed = false; return false; }

        boolean pressed = false;
        if (key.getType() == InputConstants.Type.MOUSE) {
            pressed = GLFW.glfwGetMouseButton(client.getWindow().handle(), key.getValue()) == GLFW.GLFW_PRESS;
        } else {
            pressed = InputConstants.isKeyDown(client.getWindow(), key.getValue());
        }

        if (pressed) {
            boolean shiftDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean ctrlDown  = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_CONTROL);
            boolean altDown   = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
                    || InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);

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
        InputConstants.Key key = resolveKey(keyName);
        if (key.equals(InputConstants.UNKNOWN)) return ModTranslation.get("autoswap.key.unbound");

        StringBuilder sb = new StringBuilder();
        if (ctrlModifier) sb.append("Ctrl + ");
        if (altModifier) sb.append("Alt + ");
        if (shiftModifier) sb.append("Shift + ");
        sb.append(key.getDisplayName().getString());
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

    private static InputConstants.Key resolveKey(String name) {
        try { return InputConstants.getKey(name); }
        catch (Exception e) { return InputConstants.UNKNOWN; }
    }
}
