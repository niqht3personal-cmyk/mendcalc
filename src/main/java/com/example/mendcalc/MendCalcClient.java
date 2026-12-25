package com.example.mendcalc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class MendCalcClient implements ClientModInitializer {
    private static final Config CONFIG = new Config();
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("mendcalc", "general"));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mendcalc.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ConfigScreen(null));
            }
        });

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!CONFIG.showTooltips) return;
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
            if (!CONFIG.showHud || client.player == null || client.options.hudHidden) return;

            int x = drawContext.getScaledWindowWidth() / 2 - 91 + CONFIG.offsetX;
            int y = drawContext.getScaledWindowHeight() - 88 + CONFIG.offsetY;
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

    private static class Config {
        boolean showHud = true;
        boolean showTooltips = true;
        int offsetX = 0;
        int offsetY = 0;
        private final Path file = FabricLoader.getInstance().getConfigDir().resolve("mendcalc.properties");

        void load() {
            if (!Files.exists(file)) return;
            Properties p = new Properties();
            try (Reader reader = Files.newBufferedReader(file)) {
                p.load(reader);
                showHud = Boolean.parseBoolean(p.getProperty("showHud", "true"));
                showTooltips = Boolean.parseBoolean(p.getProperty("showTooltips", "true"));
                offsetX = Integer.parseInt(p.getProperty("offsetX", "0"));
                offsetY = Integer.parseInt(p.getProperty("offsetY", "0"));
            } catch (Exception ignored) {
                showHud = true;
                showTooltips = true;
                offsetX = 0;
                offsetY = 0;
            }
        }

        void save() {
            Properties p = new Properties();
            p.setProperty("showHud", Boolean.toString(showHud));
            p.setProperty("showTooltips", Boolean.toString(showTooltips));
            p.setProperty("offsetX", Integer.toString(offsetX));
            p.setProperty("offsetY", Integer.toString(offsetY));
            try {
                Files.createDirectories(file.getParent());
                try (Writer writer = Files.newBufferedWriter(file)) {
                    p.store(writer, "MendCalc settings");
                }
            } catch (Exception ignored) {
                // The mod remains usable with the current in-memory settings.
            }
        }
    }

    private static class ConfigScreen extends Screen {
        private final Screen parent;

        ConfigScreen(Screen parent) {
            super(Text.literal("MendCalc Settings"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int center = width / 2;
            int top = height / 2 - 72;
            addDrawableChild(ButtonWidget.builder(hudLabel(), button -> {
                CONFIG.showHud = !CONFIG.showHud;
                button.setMessage(hudLabel());
                CONFIG.save();
            }).dimensions(center - 100, top, 200, 20).build());

            addDrawableChild(ButtonWidget.builder(tooltipLabel(), button -> {
                CONFIG.showTooltips = !CONFIG.showTooltips;
                button.setMessage(tooltipLabel());
                CONFIG.save();
            }).dimensions(center - 100, top + 24, 200, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("HUD X: " + CONFIG.offsetX + "  (- / +)"), button -> {
                CONFIG.offsetX = CONFIG.offsetX >= 100 ? -100 : CONFIG.offsetX + 10;
                button.setMessage(Text.literal("HUD X offset: " + CONFIG.offsetX));
                CONFIG.save();
            }).dimensions(center - 100, top + 48, 200, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("HUD Y: " + CONFIG.offsetY + "  (- / +)"), button -> {
                CONFIG.offsetY = CONFIG.offsetY >= 100 ? -100 : CONFIG.offsetY + 10;
                button.setMessage(Text.literal("HUD Y offset: " + CONFIG.offsetY));
                CONFIG.save();
            }).dimensions(center - 100, top + 72, 200, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Reset HUD position"), button -> {
                CONFIG.offsetX = 0;
                CONFIG.offsetY = 0;
                CONFIG.save();
                clearAndInit();
            }).dimensions(center - 100, top + 96, 200, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 120, 200, 20).build());
        }

        private static Text hudLabel() {
            return Text.literal("HUD: " + (CONFIG.showHud ? "ON" : "OFF"));
        }

        private static Text tooltipLabel() {
            return Text.literal("Armor tooltips: " + (CONFIG.showTooltips ? "ON" : "OFF"));
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 96, 0xFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Press O to open this menu in-game"), width / 2, height / 2 + 78, 0xA0A0A0);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public void close() {
            client.setScreen(parent);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
