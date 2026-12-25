package com.example.mendcalc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class MendCalcClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Read only the item whose tooltip is being shown; no armor inventory lookup is used.
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
            if (equippable == null || !isArmorSlot(equippable.slot()) || !stack.isDamageable()) {
                return;
            }

            int missingDurability = stack.getDamage();
            int maxDurability = stack.getMaxDamage();
            int remainingDurability = maxDurability - missingDurability;

            lines.add(Text.literal("§6[MendCalc] Bottle o' Enchanting estimate"));

            if (missingDurability <= 0) {
                lines.add(Text.literal("§aAlready fully repaired"));
                return;
            }

            // One XP point repairs 2 durability. A Bottle o' Enchanting gives 3-11 XP.
            int minimumBottles = ceilDiv(missingDurability, 22);
            int averageBottles = ceilDiv(missingDurability, 14);
            int maximumBottles = ceilDiv(missingDurability, 6);

            lines.add(Text.literal("§7Durability left: §f" + remainingDurability + "/" + maxDurability));
            lines.add(Text.literal("§7Estimated bottles: §b" + minimumBottles + "-" + maximumBottles));
            lines.add(Text.literal("§7Average: §a" + averageBottles + " bottles"));
            lines.add(Text.literal("§8Assumes this armor piece receives all Mending XP."));
        });
    }

    private static boolean isArmorSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.FEET
            || slot == EquipmentSlot.LEGS
            || slot == EquipmentSlot.CHEST
            || slot == EquipmentSlot.HEAD;
    }

    private static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}
