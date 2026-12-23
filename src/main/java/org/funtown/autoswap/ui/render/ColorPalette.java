package org.funtown.autoswap.ui.render;

import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.AutoSwapSettings;

public final class ColorPalette {

    private ColorPalette() {}

    public static final int OVERLAY_BG       = 0xB00B0E14;
    public static final int WINDOW_BG        = 0xF012151D;
    public static final int CARD_BG          = 0xCC1A1E28;
    public static final int CARD_BG_HOVER    = 0xCC232936;
    public static final int PANEL_BG         = 0xDD151821;
    public static final int INPUT_BG         = 0xEE161922;

    public static final int BORDER_SUBTLE    = 0x30FFFFFF;
    public static final int BORDER_DEFAULT   = 0x4D353C4D;
    public static final int BORDER_HOVER     = 0x805C667E;
    public static int       BORDER_FOCUS     = 0xFF6366F1;

    public static int       ACCENT           = 0xFF6366F1;
    public static int       ACCENT_HOVER     = 0xFF4F46E5;
    public static int       ACCENT_ACTIVE    = 0xFF4338CA;
    public static int       ACCENT_SUBTLE    = 0x2E6366F1;
    public static int       ACCENT_GLOW      = 0x556366F1;

    public static boolean   GRADIENT_ENABLED = false;
    public static int       GRADIENT_COLOR2  = 0xFF8B5CF6;

    public static final int BTN_SECONDARY    = 0xDD272D3B;
    public static final int BTN_SEC_HOVER    = 0xDD343C4E;

    public static final int SUCCESS          = 0xFF10B981;
    public static final int SUCCESS_SUBTLE   = 0x2E10B981;
    public static final int DANGER           = 0xFFEF4444;
    public static final int DANGER_HOVER     = 0xFFDC2626;
    public static final int DANGER_SUBTLE    = 0x2EEF4444;
    public static final int WARNING          = 0xFFF59E0B;
    public static final int WARNING_SUBTLE   = 0x2EF59E0B;
    public static final int INFO             = 0xFF06B6D4;

    public static final int TEXT_PRIMARY     = 0xFFF8FAFC;
    public static final int TEXT_SECONDARY   = 0xFF94A3B8;
    public static final int TEXT_MUTED       = 0xFF64748B;
    public static int       TEXT_ACCENT      = 0xFF818CF8;

    public static void reload() {
        if (AutoSwapConfig.getInstance() == null) return;
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        if (s == null) return;
        int base = s.accentColor != 0 ? s.accentColor : 0xFF6366F1;
        ACCENT = base;
        ACCENT_HOVER = ColorUtils.brighten(base, 0.12f);
        ACCENT_ACTIVE = ColorUtils.darken(base, 0.15f);
        ACCENT_SUBTLE = ColorUtils.withAlpha(base, 0x2E);
        ACCENT_GLOW = ColorUtils.withAlpha(base, 0x55);
        BORDER_FOCUS = base;
        TEXT_ACCENT = ColorUtils.brighten(base, 0.25f);
        GRADIENT_ENABLED = s.gradientEnabled;
        GRADIENT_COLOR2 = s.gradientColor2 != 0 ? s.gradientColor2 : 0xFF8B5CF6;
    }
}

