package org.funtown.autoswap.ui.animation;

public class UIAnimation {

    private final int durationMs;
    private final Easing easing;
    private long startTime;
    private boolean forward;
    private float startValue;
    private float targetValue;

    public UIAnimation(int durationMs, Easing easing, boolean initialForward) {
        this.durationMs = Math.max(1, durationMs);
        this.easing = easing != null ? easing : Easing.DECELERATE;
        this.forward = initialForward;
        this.startValue = initialForward ? 1.0f : 0.0f;
        this.targetValue = this.startValue;
        this.startTime = System.currentTimeMillis() - this.durationMs;
    }

    public UIAnimation(int durationMs) {
        this(durationMs, Easing.DECELERATE, false);
    }

    public void setForward(boolean forward) {
        if (this.forward != forward) {
            this.forward = forward;
            this.startValue = getValue();
            this.targetValue = forward ? 1.0f : 0.0f;
            this.startTime = System.currentTimeMillis();
        }
    }

    public boolean isForward() {
        return forward;
    }

    public float getValue() {
        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed >= durationMs) {
            return targetValue;
        }
        float progress = (float) elapsed / durationMs;
        float eased = easing.ease(progress);
        return startValue + (targetValue - startValue) * eased;
    }

    public boolean isFinished() {
        return (System.currentTimeMillis() - startTime) >= durationMs;
    }

    public static float lerp(float current, float target, float speed) {
        return current + (target - current) * Math.max(0.0f, Math.min(1.0f, speed));
    }
}

