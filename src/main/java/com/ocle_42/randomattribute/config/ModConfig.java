package com.ocle_42.randomattribute.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class ModConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_CRAFTED_ROLLS;
    public static final ModConfigSpec.DoubleValue CRAFTED_ROLL_CHANCE;
    public static final ModConfigSpec.BooleanValue GRANT_ON_ACQUIRE;
    public static final ModConfigSpec.IntValue MAX_ITEM_LEVEL;
    public static final ModConfigSpec.IntValue XP_PER_LEVEL;
    public static final ModConfigSpec.DoubleValue ITEM_XP_MULTIPLIER;
    public static final ModConfigSpec.IntValue ORE_BONUS_XP_MIN;
    public static final ModConfigSpec.IntValue ORE_BONUS_XP_MAX;
    public static final ModConfigSpec.IntValue REFORGE_BASE_COST;
    public static final ModConfigSpec.IntValue REFORGE_COST_STEP;
    public static final ModConfigSpec.IntValue REFORGE_MAX_COST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_WEAPONS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_ARMOR;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_AXES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_TOOLS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("Generation");
        ENABLE_CRAFTED_ROLLS = builder
                .comment("If true, eligible crafted equipment can receive random attributes when crafted.")
                .translation("config.randomattributes.enable_crafted_rolls")
                .define("enableCraftedRolls", true);
        CRAFTED_ROLL_CHANCE = builder
                .comment("Chance for eligible crafted equipment to receive attributes.")
                .translation("config.randomattributes.crafted_roll_chance")
                .defineInRange("craftedRollChance", 1.0, 0.0, 1.0);
        GRANT_ON_ACQUIRE = builder
                .comment("If true, eligible equipment from any source (loot, trades, gifts) also rolls",
                        "attributes the first time it ends up in a player's inventory. Only ever applies",
                        "to real equipment (weapons, tools, armor) — never to ordinary items or blocks.")
                .translation("config.randomattributes.grant_on_acquire")
                .define("grantOnAcquire", true);
        builder.pop();

        builder.push("Progression");
        XP_PER_LEVEL = builder
                .comment("Base item XP needed for the next level. Items awaken new attributes and grow as they level.")
                .translation("config.randomattributes.xp_per_level")
                .defineInRange("xpPerLevel", 350, 10, 100000);
        MAX_ITEM_LEVEL = builder
                .comment("Maximum item level. Items reaching this level become attuned.")
                .translation("config.randomattributes.max_item_level")
                .defineInRange("maxItemLevel", 10, 1, 100);
        ITEM_XP_MULTIPLIER = builder
                .comment("Multiplier applied to item XP gained from normal use.")
                .translation("config.randomattributes.item_xp_multiplier")
                .defineInRange("itemXpMultiplier", 1.0, 0.0, 100.0);
        ORE_BONUS_XP_MIN = builder
                .comment("Minimum bonus XP from ores when Experience Boost triggers.")
                .translation("config.randomattributes.ore_bonus_xp_min")
                .defineInRange("oreBonusXpMin", 1, 0, 1000);
        ORE_BONUS_XP_MAX = builder
                .comment("Maximum bonus XP from ores when Experience Boost triggers.")
                .translation("config.randomattributes.ore_bonus_xp_max")
                .defineInRange("oreBonusXpMax", 3, 0, 1000);
        REFORGE_BASE_COST = builder
                .comment("Experience levels the first reforge of an item costs.")
                .translation("config.randomattributes.reforge_base_cost")
                .defineInRange("reforgeBaseCost", 5, 0, 100);
        REFORGE_COST_STEP = builder
                .comment("Extra experience levels each completed reforge adds to the next one's price.")
                .translation("config.randomattributes.reforge_cost_step")
                .defineInRange("reforgeCostStep", 2, 0, 50);
        REFORGE_MAX_COST = builder
                .comment("Hard cap on the reforge price in experience levels.")
                .translation("config.randomattributes.reforge_max_cost")
                .defineInRange("reforgeMaxCost", 30, 1, 200);
        builder.pop();

        builder.push("Compatibility");
        ITEM_BLACKLIST = builder
                .comment("Items that can never receive random attributes.")
                .translation("config.randomattributes.item_blacklist")
                .defineList("itemBlacklist", List.of(), obj -> obj instanceof String);
        EXTRA_WEAPONS = builder
                .comment("Extra items to treat as weapons.")
                .translation("config.randomattributes.extra_weapons")
                .defineList("extraWeapons", List.of(), obj -> obj instanceof String);
        EXTRA_ARMOR = builder
                .comment("Extra items to treat as armor or shields.")
                .translation("config.randomattributes.extra_armor")
                .defineList("extraArmor", List.of(), obj -> obj instanceof String);
        EXTRA_AXES = builder
                .comment("Extra items to treat as axes.")
                .translation("config.randomattributes.extra_axes")
                .defineList("extraAxes", List.of(), obj -> obj instanceof String);
        EXTRA_TOOLS = builder
                .comment("Extra items to treat as tools.")
                .translation("config.randomattributes.extra_tools")
                .defineList("extraTools", List.of(), obj -> obj instanceof String);
        builder.pop();

        SPEC = builder.build();
    }
}
