package org.funtown.autoswap.ui.font;

public record Glyph(int u, int v, int cellW, int cellH, int padL, int baseline,
                    float advance, boolean blank, char value, GlyphMap owner) {
}

