package org.funtown.autoswap.mixin;

import net.minecraft.client.input.Input;
import org.funtown.autoswap.swap.SwapExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Input.class)
public abstract class InputMixin {

    @Shadow public float movementSideways;
    @Shadow public float movementForward;
    @Shadow public boolean pressingForward;
    @Shadow public boolean pressingBack;
    @Shadow public boolean pressingLeft;
    @Shadow public boolean pressingRight;
    @Shadow public boolean jumping;
    @Shadow public boolean sneaking;

    @Inject(method = "tick", at = @At("TAIL"))
    private void autoswap$silenceInput(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (SwapExecutor.isSwapActive()) {
            this.movementSideways = 0.0f;
            this.movementForward = 0.0f;
            this.pressingForward = false;
            this.pressingBack = false;
            this.pressingLeft = false;
            this.pressingRight = false;
            this.jumping = false;
            this.sneaking = false;
        }
    }
}

