package org.funtown.autoswap.ui.shape;

public class Rectangle implements Shape {

    private static final Rectangle INSTANCE = new Rectangle();

    public static Rectangle getInstance() {
        return INSTANCE;
    }

    @Override
    public void render(ShapeProperties shape) {
    }
}
