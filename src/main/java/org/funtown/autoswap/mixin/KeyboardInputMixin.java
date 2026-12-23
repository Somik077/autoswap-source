package org.funtown.autoswap.mixin;

import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import org.funtown.autoswap.AutoSwapMod;
import org.funtown.autoswap.swap.SwapExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void autoswap$silenceInput(CallbackInfo ci) {
        if (!SwapExecutor.isSwapActive()) return;
        InputAccessor accessor = (InputAccessor) (Object) this;
        PlayerInput before = accessor.getPlayerInput();
        accessor.setPlayerInput(PlayerInput.DEFAULT);
        accessor.setMovementSideways(0.0f);
        accessor.setMovementForward(0.0f);
        if (SwapExecutor.reportSilenced(before)) {
            AutoSwapMod.LOGGER.info("[AutoSwap] input silenced, was {}", before);
        }
    }
}
