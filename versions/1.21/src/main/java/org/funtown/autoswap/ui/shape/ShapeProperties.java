package org.funtown.autoswap.ui.shape;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3x2fc;
import org.joml.Vector4f;
import org.joml.Vector4i;

public class ShapeProperties {
    private MatrixStack matrix;
    private Matrix3x2fc matrix3x2;
    private float x, y, width, height;
    private float softness, thickness;
    private float start, end;
    private float quality = 20;
    private Vector4f round;
    private int outlineColor = -1;
    private Vector4i color;

    private ShapeProperties(MatrixStack matrix, Matrix3x2fc matrix3x2, float x, float y, float width, float height,
                            float softness, float thickness, float start, float end, float quality,
                            Vector4f round, int outlineColor, Vector4i color) {
        this.matrix = matrix;
        this.matrix3x2 = matrix3x2;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.softness = softness;
        this.thickness = thickness;
        this.start = start;
        this.end = end;
        this.quality = quality;
        this.round = round != null ? round : new Vector4f(0);
        this.outlineColor = outlineColor;
        this.color = color != null ? color : new Vector4i(-1);
    }

    public MatrixStack getMatrix() { return matrix; }
    public Matrix3x2fc getMatrix3x2() { return matrix3x2; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public float getSoftness() { return softness; }
    public float getThickness() { return thickness; }
    public float getStart() { return start; }
    public float getEnd() { return end; }
    public float getQuality() { return quality; }
    public Vector4f getRound() { return round; }
    public int getOutlineColor() { return outlineColor; }
    public Vector4i getColor() { return color; }

    public static ShapePropertiesBuilder builder() {
        return new ShapePropertiesBuilder();
    }

    public static ShapePropertiesBuilder create(MatrixStack matrix, double x, double y, double width, double height) {
        return new ShapePropertiesBuilder().matrix(matrix).x((float) x).y((float) y).width((float) width).height((float) height);
    }

    public static ShapePropertiesBuilder create(Matrix3x2fc matrix, double x, double y, double width, double height) {
        return new ShapePropertiesBuilder().matrix3x2(matrix).x((float) x).y((float) y).width((float) width).height((float) height);
    }

    public static ShapePropertiesBuilder create(double x, double y, double width, double height) {
        return new ShapePropertiesBuilder().x((float) x).y((float) y).width((float) width).height((float) height);
    }

    public static class ShapePropertiesBuilder {
        private MatrixStack matrix;
        private Matrix3x2fc matrix3x2;
        private float x, y, width, height;
        private float softness, thickness;
        private float start, end;
        private float quality = 20;
        private Vector4f round;
        private int outlineColor = -1;
        private Vector4i color;

        public ShapePropertiesBuilder matrix(MatrixStack matrix) { this.matrix = matrix; return this; }
        public ShapePropertiesBuilder matrix3x2(Matrix3x2fc matrix3x2) { this.matrix3x2 = matrix3x2; return this; }
        public ShapePropertiesBuilder x(float x) { this.x = x; return this; }
        public ShapePropertiesBuilder y(float y) { this.y = y; return this; }
        public ShapePropertiesBuilder width(float width) { this.width = width; return this; }
        public ShapePropertiesBuilder height(float height) { this.height = height; return this; }
        public ShapePropertiesBuilder softness(float softness) { this.softness = softness; return this; }
        public ShapePropertiesBuilder thickness(float thickness) { this.thickness = thickness; return this; }
        public ShapePropertiesBuilder start(float start) { this.start = start; return this; }
        public ShapePropertiesBuilder end(float end) { this.end = end; return this; }
        public ShapePropertiesBuilder quality(float quality) { this.quality = quality; return this; }
        public ShapePropertiesBuilder outlineColor(int outlineColor) { this.outlineColor = outlineColor; return this; }

        public ShapePropertiesBuilder color(int color) {
            this.color = new Vector4i(color, color, color, color);
            return this;
        }

        public ShapePropertiesBuilder color(Vector4i color) {
            this.color = color;
            return this;
        }

        public ShapePropertiesBuilder color(int c1, int c2, int c3, int c4) {
            this.color = new Vector4i(c1, c2, c3, c4);
            return this;
        }

        public ShapePropertiesBuilder round(float round) {
            this.round = new Vector4f(round, round, round, round);
            return this;
        }

        public ShapePropertiesBuilder round(Vector4f round) {
            this.round = new Vector4f(round);
            return this;
        }

        public ShapePropertiesBuilder round(float rtl, float rtr, float rbr, float rbl) {
            this.round = new Vector4f(rtl, rtr, rbr, rbl);
            return this;
        }

        public ShapeProperties build() {
            return new ShapeProperties(matrix, matrix3x2, x, y, width, height, softness, thickness, start, end, quality, round, outlineColor, color);
        }
    }
}

