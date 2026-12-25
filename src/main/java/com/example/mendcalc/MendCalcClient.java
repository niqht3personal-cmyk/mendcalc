package com.example.mendcalc;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class MendCalcClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("mendcalc")
                .executes(context -> {
                    calculateAndPrint();
                    return Command.SINGLE_SUCCESS;
                }))
        );
    }

    private static void calculateAndPrint() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        var player = client.player;
        // Armor inventory order: boots, leggings, chestplate, helmet.
        String[] names = {"Boots", "Leggings", "Chestplate", "Helmet"};
        int totalDamage = 0;
        int totalAverageBottles = 0;

        player.sendMessage(Text.literal("§6§l[MendCalc] Bottle o' Enchanting estimate"), false);
        player.sendMessage(Text.literal("§7Assumes this is the only damaged Mending item receiving XP."), false);

        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.getInventory().armor.get(i);
            if (stack.isEmpty() || !stack.isDamageable()) {
                player.sendMessage(Text.literal("§8" + names[i] + ": empty / not damageable"), false);
                continue;
            }

            int missingDurability = stack.getDamage();
            int remaining = stack.getMaxDamage() - missingDurability;
            if (missingDurability <= 0) {
                player.sendMessage(Text.literal("§a" + names[i] + ": already fully repaired"), false);
                continue;
            }

            // One XP point repairs 2 durability. A bottle gives 3-11 XP (average 7).
            int minBottles = ceilDiv(missingDurability, 22);
            int averageBottles = ceilDiv(missingDurability, 14);
            int maxBottles = ceilDiv(missingDurability, 6);
            totalDamage += missingDurability;
            totalAverageBottles += averageBottles;

            player.sendMessage(Text.literal(String.format(
                "§e%s §7(%d/%d durability left): §b%d-%d bottles §7(avg. §a%d§7)",
                names[i], remaining, stack.getMaxDamage(), minBottles, maxBottles, averageBottles
            )), false);
        }

        if (totalDamage > 0) {
            player.sendMessage(Text.literal("§6Average if mending each piece separately: " + totalAverageBottles + " bottles"), false);
            player.sendMessage(Text.literal("§7With multiple damaged Mending pieces equipped, XP is shared randomly; actual per-piece counts can differ."), false);
        } else {
            player.sendMessage(Text.literal("§aAll equipped armor is already at full durability."), false);
        }
    }

    private static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }
}
