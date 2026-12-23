package org.funtown.autoswap.ui.animation;

@FunctionalInterface
public interface Easing {

    float ease(float x);

    Easing LINEAR = x -> x;

    Easing SINE_OUT = x -> (float) Math.sin((x * Math.PI) / 2.0);

    Easing SINE_IN_OUT = x -> (float) (-(Math.cos(Math.PI * x) - 1.0) / 2.0);

    Easing QUAD_OUT = x -> 1.0f - (1.0f - x) * (1.0f - x);

    Easing CUBIC_OUT = x -> (float) (1.0 - Math.pow(1.0 - x, 3.0));

    Easing DECELERATE = x -> (float) (1.0 - Math.pow(1.0 - x, 2.5));

    Easing BACK_OUT = x -> {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return (float) (1.0 + c3 * Math.pow(x - 1.0, 3.0) + c1 * Math.pow(x - 1.0, 2.0));
    };
}

