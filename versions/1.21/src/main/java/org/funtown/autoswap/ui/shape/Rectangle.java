package org.funtown.autoswap.ui.shape;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.joml.Vector4f;

public class Rectangle implements Shape {

    private static final Rectangle INSTANCE = new Rectangle();

    public static Rectangle getInstance() {
        return INSTANCE;
    }

    @Override
    public void render(ShapeProperties shape) {
        if (shape == null || shape.getWidth() <= 0 || shape.getHeight() <= 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;

    }
}

