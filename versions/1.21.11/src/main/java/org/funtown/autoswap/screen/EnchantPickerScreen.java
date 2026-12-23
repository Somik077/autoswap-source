package org.funtown.autoswap.screen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.funtown.autoswap.config.ItemFilter;
import org.funtown.autoswap.config.ModTranslation;
import org.funtown.autoswap.ui.component.UIButton;
import org.funtown.autoswap.ui.component.UIScrollArea;
import org.funtown.autoswap.ui.component.UITextInput;
import org.funtown.autoswap.ui.font.Fonts;
import org.funtown.autoswap.ui.font.IconGlyphs;
import org.funtown.autoswap.ui.render.ColorPalette;
import org.funtown.autoswap.ui.render.MinecraftDrawAdapter;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class EnchantPickerScreen extends Screen {

    private static final String[] VANILLA = {
            "minecraft:protection", "minecraft:fire_protection", "minecraft:blast_protection",
            "minecraft:projectile_protection", "minecraft:feather_falling", "minecraft:respiration",
            "minecraft:aqua_affinity", "minecraft:thorns", "minecraft:depth_strider",
            "minecraft:frost_walker", "minecraft:soul_speed", "minecraft:swift_sneak",
            "minecraft:sharpness", "minecraft:smite", "minecraft:bane_of_arthropods",
            "minecraft:knockback", "minecraft:fire_aspect", "minecraft:looting",
            "minecraft:sweeping_edge", "minecraft:lunge", "minecraft:efficiency", "minecraft:silk_touch",
            "minecraft:unbreaking", "minecraft:fortune", "minecraft:power", "minecraft:punch",
            "minecraft:flame", "minecraft:infinity", "minecraft:luck_of_the_sea", "minecraft:lure",
            "minecraft:loyalty", "minecraft:impaling", "minecraft:riptide", "minecraft:channeling",
            "minecraft:multishot", "minecraft:quick_charge", "minecraft:piercing",
            "minecraft:density", "minecraft:breach", "minecraft:wind_burst", "minecraft:mending",
            "minecraft:binding_curse", "minecraft:vanishing_curse"
    };

    private final Screen parent;
    private final Consumer<String> callback;
    private final List<String> all = new ArrayList<>();
    private List<String> filtered;

    private UITextInput searchInput;
    private UIScrollArea scrollArea;
    private UIButton cancelBtn;

    public EnchantPickerScreen(Screen parent, Consumer<String> callback) {
        super(ModTranslation.t("autoswap.screen.enchant.title"));
        this.parent = parent;
        this.callback = callback;
        all.addAll(Arrays.asList(VANILLA));
        all.sort((a, b) -> ItemFilter.enchantName(a).compareToIgnoreCase(ItemFilter.enchantName(b)));
        filtered = new ArrayList<>(all);
    }

    @Override
    protected void init() {
        float winW = Math.min(width - 24, 340);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        searchInput = new UITextInput(
                winX + 14, winY + 36, winW - 28, 20,
                ModTranslation.get("autoswap.screen.picker.search"),
                q -> {
                    String query = q.trim().toLowerCase(Locale.ROOT);
                    filtered = new ArrayList<>();
                    for (String id : all) {
                        String name = ItemFilter.enchantName(id).toLowerCase(Locale.ROOT);
                        if (query.isEmpty() || name.contains(query) || id.toLowerCase(Locale.ROOT).contains(query)) {
                            filtered.add(id);
                        }
                    }
                }
        ).setIcon(IconGlyphs.SEARCH);
        searchInput.setFocused(true);

        float listY = winY + 62;
        float listH = winH - 62 - 36;
        scrollArea = new UIScrollArea(winX + 14, listY, winW - 28, listH);

        cancelBtn = new UIButton(
                ModTranslation.get("autoswap.screen.picker.cancel"),
                winX + (winW - 90) / 2.0f, winY + winH - 28, 90, 20,
                () -> client.setScreen(parent)
        ).setIcon(IconGlyphs.CLOSE).setVariant(UIButton.Variant.SECONDARY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftDrawAdapter r = new MinecraftDrawAdapter(ctx);

        float winW = Math.min(width - 24, 340);
        float winH = Math.min(height - 24, 340);
        float winX = (width - winW) / 2.0f;
        float winY = (height - winH) / 2.0f;

        r.fill(0, 0, width, height, ColorPalette.OVERLAY_BG);

        r.drawRoundedRect(winX, winY, winW, winH, 12.0f, ColorPalette.WINDOW_BG);
        r.drawRoundedOutline(winX, winY, winW, winH, 12.0f, 1.0f, ColorPalette.BORDER_DEFAULT);

        r.drawText(title, winX + 16, winY + 14, ColorPalette.TEXT_PRIMARY, true);

        searchInput.render(r, mouseX, mouseY, delta);

        float itemH = 20.0f;
        float totalH = filtered.size() * (itemH + 4.0f);
        scrollArea.setContentHeight(totalH);

        scrollArea.beginRender(r);
        float startY = scrollArea.getY() - scrollArea.getScrollOffset();

        for (int i = 0; i < filtered.size(); i++) {
            String id = filtered.get(i);
            float iy = startY + i * (itemH + 4.0f);

            if (iy + itemH < scrollArea.getY() || iy > scrollArea.getY() + scrollArea.getHeight()) continue;

            boolean hov = scrollArea.isHovered(mouseX, mouseY) && mouseX >= scrollArea.getX() && mouseX <= scrollArea.getX() + scrollArea.getWidth()
                    && mouseY >= iy && mouseY <= iy + itemH;

            int bg = hov ? ColorPalette.CARD_BG_HOVER : ColorPalette.CARD_BG;
            int border = hov ? ColorPalette.BORDER_FOCUS : ColorPalette.BORDER_DEFAULT;

            r.drawRoundedRect(scrollArea.getX(), iy, scrollArea.getWidth(), itemH, 6.0f, bg);
            r.drawRoundedOutline(scrollArea.getX(), iy, scrollArea.getWidth(), itemH, 6.0f, 1.0f, border);

            r.drawText(ItemFilter.enchantName(id), scrollArea.getX() + 8, iy + 6, hov ? ColorPalette.TEXT_ACCENT : ColorPalette.TEXT_PRIMARY, false);
        }

        scrollArea.endRender(r);
        scrollArea.render(r, mouseX, mouseY, delta);

        cancelBtn.render(r, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean consumed) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (searchInput.mouseClicked(mx, my, btn)) return true;
        if (cancelBtn.mouseClicked(mx, my, btn)) return true;

        if (scrollArea.isHovered(mx, my)) {
            float itemH = 20.0f;
            float startY = scrollArea.getY() - scrollArea.getScrollOffset();

            for (int i = 0; i < filtered.size(); i++) {
                float iy = startY + i * (itemH + 4.0f);
                if (mx >= scrollArea.getX() && mx <= scrollArea.getX() + scrollArea.getWidth() && my >= iy && my <= iy + itemH && btn == 0) {
                    UIButton.playClickSound();
                    callback.accept(filtered.get(i));
                    client.setScreen(parent);
                    return true;
                }
            }
        }

        if (scrollArea.mouseClicked(mx, my, btn)) return true;

        return super.mouseClicked(click, consumed);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (scrollArea.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (searchInput.keyPressed(input.key(), input.scancode(), input.modifiers())) return true;
        InputUtil.Key key = InputUtil.fromKeyCode(input);
        if (key.getCode() == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(parent);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (searchInput.charTyped((char) input.codepoint(), input.modifiers())) return true;
        return super.charTyped(input);
    }
}

