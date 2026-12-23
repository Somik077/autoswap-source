package org.funtown.autoswap.ui.animation;

public enum Easing {
    LINEAR {
        @Override
        public float ease(float t) {
            return t;
        }
    },
    DECELERATE {
        @Override
        public float ease(float t) {
            t = Math.max(0.0f, Math.min(1.0f, t));
            return 1.0f - (1.0f - t) * (1.0f - t);
        }
    },
    ACCELERATE {
        @Override
        public float ease(float t) {
            t = Math.max(0.0f, Math.min(1.0f, t));
            return t * t;
        }
    },
    EASE_IN_OUT {
        @Override
        public float ease(float t) {
            t = Math.max(0.0f, Math.min(1.0f, t));
            return t < 0.5f ? 2.0f * t * t : 1.0f - (float) Math.pow(-2.0 * t + 2.0, 2) / 2.0f;
        }
    };

    public abstract float ease(float t);
}
