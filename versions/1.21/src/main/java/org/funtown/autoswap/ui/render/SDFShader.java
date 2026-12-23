package org.funtown.autoswap.ui.render;

@Deprecated
public final class SDFShader {
    private static final SDFShader INSTANCE = new SDFShader();

    public static SDFShader getInstance() {
        return INSTANCE;
    }

    private SDFShader() {}
}

