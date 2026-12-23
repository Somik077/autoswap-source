package org.funtown.autoswap.swap;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;

public class SlotDetector {

    public static TargetSlot detectSlot(Item item) {
        if (item instanceof ArmorItem armor) {
            EquipmentSlot slot = armor.getSlotType();
            return switch (slot) {
                case HEAD    -> TargetSlot.HELMET;
                case CHEST   -> TargetSlot.CHESTPLATE;
                case LEGS    -> TargetSlot.LEGGINGS;
                case FEET    -> TargetSlot.BOOTS;
                default      -> TargetSlot.OFFHAND;
            };
        }
        if (item instanceof ElytraItem) {
            return TargetSlot.CHESTPLATE;
        }
        return TargetSlot.OFFHAND;
    }
}

