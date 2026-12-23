package org.funtown.autoswap.mixin;

import net.minecraft.client.input.KeyboardInput;
import org.funtown.autoswap.AutoSwapMod;
import org.funtown.autoswap.swap.SwapExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void autoswap$silenceInput(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (!SwapExecutor.isSwapActive()) return;
        InputAccessor accessor = (InputAccessor) (Object) this;
        accessor.setMovementSideways(0.0f);
        accessor.setMovementForward(0.0f);
        accessor.setPressingForward(false);
        accessor.setPressingBack(false);
        accessor.setPressingLeft(false);
        accessor.setPressingRight(false);
        accessor.setJumping(false);
        accessor.setSneaking(false);
        if (SwapExecutor.reportSilenced("movement")) {
            AutoSwapMod.LOGGER.info("[AutoSwap] input silenced");
        }
    }
}

