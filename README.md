# MendCalc (Fabric 1.21.11)

A client-side Minecraft mod that estimates how many Bottle o' Enchanting items are needed to fully repair each equipped armor piece with Mending.

## Use in game

1. Equip the armor you want to check.
2. Run **`/mendcalc`** in chat.
3. Read the chat output for boots, leggings, chestplate, and helmet.

The estimate uses 2 durability repaired per XP point and 3–11 XP per bottle (7 XP average). It reports a range and average for each damaged armor piece. Multiple damaged Mending items can share XP, so actual results can vary.

## Build

Java 21 and Gradle 9.2.1 are used. GitHub Actions builds the mod automatically on each push and publishes the JAR as a workflow artifact.
