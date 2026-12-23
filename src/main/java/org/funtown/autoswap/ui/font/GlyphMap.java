package org.funtown.autoswap.ui.font;

import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.LineMetrics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.awt.RenderingHints.*;

public class GlyphMap {
    private static int idCounter = 0;

    private static final int PAD = 2;
    private static final int MAX_ATLAS_W = 1024;
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private static final String[] PREFERRED_FALLBACKS = {
            Font.DIALOG, "Segoe UI Symbol", "Segoe UI", "Arial Unicode MS", "Noto Sans", "Noto Sans Symbols",
            "Noto Sans Symbols2", "DejaVu Sans", "Apple Symbols", "Menlo", "Arial", "Tahoma",
            "Microsoft YaHei", "Malgun Gothic", "Meiryo"
    };
    private static final Map<Character, String> FALLBACK_FAMILY = new HashMap<>();
    private static final String NONE = "";
    private static String[] allFamilies;

    private final char fromIncl, toExcl;
    private final Font font;
    private final boolean stripped;
    private final Char2ObjectOpenHashMap<Glyph> glyphs = new Char2ObjectOpenHashMap<>();
    private final Set<Character> attempted = new HashSet<>();
    private final Set<Character> fallbackWanted = new HashSet<>();

    public Identifier textureIdentifier;
    public int width, height;
    private boolean generated = false;
    private boolean dirty = false;

    public GlyphMap(char from, char to, Font physicalFont, boolean stripped) {
        this.fromIncl = from;
        this.toExcl = to;
        this.font = physicalFont;
        this.stripped = stripped;
    }

    public boolean contains(char c) {
        return c >= fromIncl && c < toExcl;
    }

    public static boolean isSkippable(char c) {
        return Character.isISOControl(c) || Character.isSurrogate(c) || c == '\uFFFF' || c == '\uFFFE';
    }

    public void request(char c) {
        if (isSkippable(c) || !attempted.add(c)) return;
        if (!font.canDisplay(c)) {
            fallbackWanted.add(c);
            dirty = true;
        }
    }

    public void commit() {
        if (!generated || dirty) generate();
    }

    public Glyph getGlyph(char c) {
        commit();
        return glyphs.get(c);
    }

    public Identifier getTextureIdentifier() {
        commit();
        return textureIdentifier;
    }

    private Font fontFor(char c) {
        if (font.canDisplay(c)) return font;
        if (!fallbackWanted.contains(c)) return null;
        String family = fallbackFamily(c);
        if (family == null) return null;
        return new Font(family, font.getStyle() & ~Font.ITALIC, 1).deriveFont(font.getSize2D());
    }

    private static String fallbackFamily(char c) {
        String cached = FALLBACK_FAMILY.get(c);
        if (cached != null) return cached.isEmpty() ? null : cached;

        String found = NONE;
        for (String name : PREFERRED_FALLBACKS) {
            if (new Font(name, Font.PLAIN, 12).canDisplay(c)) {
                found = name;
                break;
            }
        }
        if (found.isEmpty()) {
            if (allFamilies == null) {
                allFamilies = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            }
            for (String name : allFamilies) {
                if (new Font(name, Font.PLAIN, 12).canDisplay(c)) {
                    found = name;
                    break;
                }
            }
        }
        FALLBACK_FAMILY.put(c, found);
        return found.isEmpty() ? null : found;
    }

    private record Raw(char c, Font f, float advance, float shift, int xLeft, int xRight, int yTop, int yBottom, boolean blank) {}

    private void generate() {
        glyphs.clear();
        dirty = false;
        generated = true;

        List<Raw> raws = new ArrayList<>();
        for (char c = fromIncl; c < toExcl; c++) {
            if (isSkippable(c)) continue;
            Font f = fontFor(c);
            if (f == null) continue;

            String s = String.valueOf(c);
            GlyphVector gv = f.createGlyphVector(FRC, s);
            float advance = (float) gv.getGlyphMetrics(0).getAdvance();
            if (c == ' ') advance = Math.max(advance, f.getSize2D() * 0.27f);
            float shift = 0.0f;
            if (stripped && f == font) {
                java.awt.geom.Rectangle2D vb = gv.getVisualBounds();
                shift = Math.max(0.0f, (advance - (float) (vb.getX() + vb.getWidth())) / 2.0f);
            }
            Rectangle ink = gv.getPixelBounds(FRC, shift, 0);
            LineMetrics lm = f.getLineMetrics(s, FRC);

            boolean blank = ink.width <= 0 || ink.height <= 0;
            int xLeft = blank ? 0 : Math.min(0, ink.x);
            int xRight = Math.max((int) Math.ceil(advance), blank ? 0 : ink.x + ink.width);
            int yTop = Math.min(-(int) Math.ceil(lm.getAscent()), blank ? 0 : ink.y);
            int yBottom = Math.max((int) Math.ceil(lm.getDescent()), blank ? 0 : ink.y + ink.height);
            raws.add(new Raw(c, f, advance, shift, xLeft, xRight, yTop, yBottom, blank));
        }

        int x = 0, y = 0, rowH = 0, maxX = 1;
        List<Glyph> placed = new ArrayList<>();
        for (Raw r : raws) {
            int cellW = (r.xRight - r.xLeft) + PAD * 2;
            int cellH = (r.yBottom - r.yTop) + PAD * 2;
            if (x + cellW > MAX_ATLAS_W) {
                x = 0;
                y += rowH;
                rowH = 0;
            }
            placed.add(new Glyph(x, y, cellW, cellH, PAD - r.xLeft, PAD - r.yTop, r.advance, r.blank, r.c, this));
            x += cellW;
            rowH = Math.max(rowH, cellH);
            maxX = Math.max(maxX, x);
        }
        width = Math.max(1, maxX);
        height = Math.max(1, y + rowH);

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(KEY_ANTIALIASING, VALUE_ANTIALIAS_ON);
        g.setRenderingHint(KEY_TEXT_ANTIALIASING, VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(KEY_FRACTIONALMETRICS, VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(KEY_RENDERING, VALUE_RENDER_QUALITY);
        g.setRenderingHint(KEY_STROKE_CONTROL, VALUE_STROKE_PURE);
        g.setColor(java.awt.Color.WHITE);
        for (int i = 0; i < raws.size(); i++) {
            Raw r = raws.get(i);
            Glyph gl = placed.get(i);
            glyphs.put(r.c, gl);
            if (r.blank) continue;
            g.setFont(r.f);
            g.drawString(String.valueOf(r.c), gl.u() + gl.padL() + r.shift, (float) (gl.v() + gl.baseline()));
        }
        g.dispose();

        upload(img);
    }

    private void upload(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, w, h, false);
        for (int yy = 0; yy < h; yy++) {
            for (int xx = 0; xx < w; xx++) {
                int rgb = img.getRGB(xx, yy);
                int a = (rgb >>> 24) & 0xFF;
                int r = (rgb >>> 16) & 0xFF;
                int g = (rgb >>> 8) & 0xFF;
                int b = rgb & 0xFF;
                nativeImage.setColor(xx, yy, (a << 24) | (b << 16) | (g << 8) | r);
            }
        }

        NativeImageBackedTexture texture = new NativeImageBackedTexture(nativeImage);
        texture.upload();

        Identifier id = Identifier.of("autoswap", "font_atlas_" + (++idCounter));
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getTextureManager() != null) {
            mc.getTextureManager().registerTexture(id, texture);
        }
        this.textureIdentifier = id;
    }
}

