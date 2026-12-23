package org.funtown.autoswap.mixin;

import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Input.class)
public interface InputAccessor {

    @Accessor("movementSideways")
    void setMovementSideways(float v);

    @Accessor("movementForward")
    void setMovementForward(float v);

    @Accessor("pressingForward")
    void setPressingForward(boolean v);

    @Accessor("pressingBack")
    void setPressingBack(boolean v);

    @Accessor("pressingLeft")
    void setPressingLeft(boolean v);

    @Accessor("pressingRight")
    void setPressingRight(boolean v);

    @Accessor("jumping")
    void setJumping(boolean v);

    @Accessor("sneaking")
    void setSneaking(boolean v);
}

