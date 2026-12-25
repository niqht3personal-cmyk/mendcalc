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
        // Calculate from only the armor item being hovered. No armor inventory lookup.
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
            if (equippable == null || !isArmorSlot(equippable.slot()) || !stack.isDamageable()) {
                return;
            }

            int missingDurability = stack.getDamage();
            int maxDurability = stack.getMaxDamage();
            int remainingDurability = maxDurability - missingDurability;

            lines.add(Text.literal("§6[MendCalc] Perfect Mend Calculator"));

            if (missingDurability <= 0) {
                lines.add(Text.literal("§aAlready fully repaired"));
                return;
            }

            // Mending repairs 2 durability per XP point, up to the remaining damage.
            int xpNeeded = ceilDiv(missingDurability, 2);

            // Bottle o' Enchanting gives 3-11 XP (average 7).
            int minimumBottles = ceilDiv(xpNeeded, 11);
            int averageBottles = ceilDiv(xpNeeded, 7);
            int maximumBottles = ceilDiv(xpNeeded, 3);

            lines.add(Text.literal("§7Durability: §f" + remainingDurability + "/" + maxDurability));
            lines.add(Text.literal("§aXP needed for a full mend: §e" + xpNeeded + " XP"));
            lines.add(Text.literal("§7Bottle estimate: §b" + minimumBottles + "-" + maximumBottles
                + " §7(avg. §a" + averageBottles + "§7)"));
            lines.add(Text.literal("§cFight tip: §7Other damaged Mending gear can share your XP."));
            lines.add(Text.literal("§8For this exact amount, this piece must receive all Mending XP."));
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
