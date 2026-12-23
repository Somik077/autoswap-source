package org.funtown.autoswap.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;

public abstract class BaseScreen extends Screen {

    protected Minecraft client;
    protected Font textRenderer;

    protected BaseScreen(Component title) {
        super(title);
        this.client = Minecraft.getInstance();
        this.textRenderer = this.client.font;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(context, textRenderer);
        render(r, mouseX, mouseY, delta);
    }

    public abstract void render(MinecraftDrawAdapter r, int mouseX, int mouseY, float delta);

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean consumed) {
        if (mouseClicked(click.x(), click.y(), click.button())) {
            return true;
        }
        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (mouseReleased(click.x(), click.y(), click.button())) {
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double dx, double dy) {
        if (mouseDragged(click.x(), click.y(), click.button(), dx, dy)) {
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }


    @Override
    public boolean keyPressed(KeyEvent input) {
        if (keyPressed(input.key(), input.scancode(), input.modifiers())) {
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (charTyped((char) input.codepoint(), 0)) {
            return true;
        }
        return super.charTyped(input);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        return false;
    }

    public void close() {
        this.onClose();
    }

    public void clearAndInit() {
        this.clearWidgets();
        this.init();
    }
}
