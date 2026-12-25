package com.example.mendcalc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class MendCalcClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
            if (equippable == null || !isArmorSlot(equippable.slot()) || !stack.isDamageable()) return;

            int damage = stack.getDamage();
            int maxDamage = stack.getMaxDamage();
            lines.add(Text.literal("§6[MendCalc] Perfect Mend Calculator"));
            if (damage == 0) {
                lines.add(Text.literal("§aAlready fully repaired"));
                return;
            }

            int xp = ceilDiv(damage, 2);
            lines.add(Text.literal("§7Durability: §f" + (maxDamage - damage) + "/" + maxDamage));
            lines.add(Text.literal("§aXP needed for a full mend: §e" + xp + " XP"));
            lines.add(Text.literal("§7Bottle estimate: §b" + ceilDiv(xp, 11) + "-" + ceilDiv(xp, 3)
                + " §7(avg. §a" + ceilDiv(xp, 7) + "§7)"));
            lines.add(Text.literal("§cOther damaged Mending gear can share your XP."));
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            int x = drawContext.getScaledWindowWidth() / 2 - 91;
            int y = drawContext.getScaledWindowHeight() - 88;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] labels = {"Helmet", "Chest", "Legs", "Boots"};

            drawContext.drawTextWithShadow(client.textRenderer,
                Text.literal("§6MendCalc §7| §fXP bottles to full mend"), x, y, 0xFFFFFF);
            for (int i = 0; i < slots.length; i++) {
                ItemStack armor = client.player.getEquippedStack(slots[i]);
                String line;
                if (armor.isEmpty() || !armor.isDamageable()) {
                    line = "§8" + labels[i] + ": --";
                } else if (armor.getDamage() == 0) {
                    line = "§a" + labels[i] + ": Full";
                } else {
                    int xp = ceilDiv(armor.getDamage(), 2);
                    line = "§f" + labels[i] + ": §b" + ceilDiv(xp, 11) + "-" + ceilDiv(xp, 3)
                        + " §7bottles (avg " + ceilDiv(xp, 7) + ")";
                }
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(line),
                    x, y + 11 + i * 10, 0xFFFFFF);
            }
        });
    }

    private static boolean isArmorSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.FEET || slot == EquipmentSlot.LEGS
            || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.HEAD;
    }

    private static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}