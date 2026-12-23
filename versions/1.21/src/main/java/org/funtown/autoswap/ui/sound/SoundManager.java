package org.funtown.autoswap.ui.sound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.funtown.autoswap.config.AutoSwapConfig;
import org.funtown.autoswap.config.AutoSwapSettings;

public final class SoundManager {

    private SoundManager() {}

    public static void playClick() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        String p = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";
        switch (p) {
            case "OFF" -> {}
            case "VANILLA" -> play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 0.4f);
            case "MECHANICAL" -> play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.2f, 0.5f);
            case "MODERN" -> play(SoundEvents.BLOCK_CHERRY_WOOD_BUTTON_CLICK_ON, 1.4f, 0.6f);
            default -> play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 0.4f);
        }
    }

    public static void playHover() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        String p = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";
        if ("OFF".equals(p) || "VANILLA".equals(p)) return;
        if ("MECHANICAL".equals(p)) {
            play(SoundEvents.BLOCK_TRIPWIRE_CLICK_ON, 1.8f, 0.15f);
        } else {
            play(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 1.9f, 0.15f);
        }
    }

    public static void playSwap() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        String p = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";
        switch (p) {
            case "OFF" -> {}
            case "VANILLA" -> play(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC.value(), 1.0f, 0.7f);
            case "MECHANICAL" -> play(SoundEvents.BLOCK_PISTON_EXTEND, 1.6f, 0.5f);
            case "MODERN" -> play(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.5f, 0.5f);
            default -> play(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC.value(), 1.0f, 0.7f);
        }
    }

    public static void playNotFound() {
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        String p = s.soundProfile != null ? s.soundProfile.toUpperCase() : "MODERN";
        if ("OFF".equals(p)) return;
        play(SoundEvents.BLOCK_DISPENSER_FAIL, 0.8f, 0.6f);
    }

    private static void play(SoundEvent sound, float pitch, float volume) {
        if (sound == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getSoundManager() == null) return;
        AutoSwapSettings s = AutoSwapConfig.getInstance().settings;
        if ("OFF".equalsIgnoreCase(s.soundProfile)) return;
        float finalVol = Math.max(0.0f, Math.min(1.0f, volume * s.soundVolume));
        if (finalVol <= 0.001f) return;
        try {
            client.getSoundManager().play(PositionedSoundInstance.master(sound, pitch, finalVol));
        } catch (Exception ignored) {}
    }
}

