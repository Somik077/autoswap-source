package org.funtown.autoswap.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.funtown.autoswap.swap.SwapExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientInput.class)
public abstract class ClientInputMixin {

    @Shadow protected Vec2 moveVector;

    @Inject(method = "tick", at = @At("TAIL"))
    private void autoswap$silenceInput(CallbackInfo ci) {
        if (SwapExecutor.isSwapActive()) {
            ClientInput self = (ClientInput) (Object) this;
            self.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
        }
    }
}
