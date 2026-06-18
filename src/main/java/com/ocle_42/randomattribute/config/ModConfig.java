package com.ocle_42.randomattribute.config;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

@SuppressWarnings({"all", "null", "unchecked", "deprecation"})
public class ModConfig {

    public enum BalanceMode {
        CASUAL(3.0f, 0.10, 0.50, 0.00,  5, 1, 10,  1, 1, 10,  2, 0.00, 4.0, 0.1),
        EASY  (2.0f, 0.05, 0.35, 0.20, 15, 1, 25,  2, 2, 20,  5, 0.15, 3.0, 0.5),
        NORMAL(1.0f, 0.01, 0.23, 0.50, 30, 2, 45,  5, 3, 30, 10, 0.30, 2.5, 1.5),
        HARD  (0.4f, 0.01, 0.12, 0.80, 60, 5, 80, 15, 6, 60, 25, 0.70, 1.5, 3.0);

        public final float xpMultiplier;
        public final double minAttribute, maxAttribute, negativeChance;
        public final int cursedCost, cleanseCost, awakenCost, baseReforgeCost, reforgeCostIncrement, maxReforgeCost, echoCostAddition;
        public final double echoShatterChance, cursePositiveMult, curseNegativeMult;

        BalanceMode(float xpMultiplier, double minAttribute, double maxAttribute, double negativeChance,
                    int cursedCost, int cleanseCost, int awakenCost, int baseReforgeCost, int reforgeCostIncrement, 
                    int maxReforgeCost, int echoCostAddition, double echoShatterChance, 
                    double cursePositiveMult, double curseNegativeMult) {
            this.xpMultiplier = xpMultiplier;
            this.minAttribute = minAttribute;
            this.maxAttribute = maxAttribute;
            this.negativeChance = negativeChance;
            this.cursedCost = cursedCost;
            this.cleanseCost = cleanseCost;
            this.awakenCost = awakenCost;
            this.baseReforgeCost = baseReforgeCost;
            this.reforgeCostIncrement = reforgeCostIncrement;
            this.maxReforgeCost = maxReforgeCost;
            this.echoCostAddition = echoCostAddition;
            this.echoShatterChance = echoShatterChance;
            this.cursePositiveMult = cursePositiveMult;
            this.curseNegativeMult = curseNegativeMult;
        }
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<BalanceMode> BALANCE_MODE;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_ATTRIBUTE_FOR_XP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ECHO_SHARD_SHATTER;
    public static final ForgeConfigSpec.BooleanValue EXPERIMENTAL_REBALANCE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MATERIAL_FATIGUE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ELITE_MOBS;
    public static final ForgeConfigSpec.DoubleValue ELITE_MOB_CHANCE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DISTANCE_SCALING;
    public static final ForgeConfigSpec.DoubleValue NETHER_STAR_EXCLUSIVE_CHANCE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_EXCLUSIVE_RAINBOW_GLINT;
    
    public static final ForgeConfigSpec.IntValue XP_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue MAX_ITEM_LEVEL;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEM_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA_WEAPONS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA_ARMOR;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA_AXES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA_TOOLS;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MAGIC_CONFLICTS;
    public static final ForgeConfigSpec.DoubleValue MAGIC_CONFLICT_PENALTY;
    public static final ForgeConfigSpec.IntValue ORE_BONUS_XP_MIN;
    public static final ForgeConfigSpec.IntValue ORE_BONUS_XP_MAX;
    public static final ForgeConfigSpec.DoubleValue CUSTOM_MAX_ATTRIBUTE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LOOT_GENERATION;
    public static final ForgeConfigSpec.DoubleValue LOOT_CHANCE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("General");
        BALANCE_MODE = builder.comment("Global balance preset. Adjusts XP gain, attribute ranges, anvil costs, and break chances.").translation("config.randomattributes.balance_mode").defineEnum("balanceMode", BalanceMode.NORMAL);
        REQUIRE_ATTRIBUTE_FOR_XP = builder.comment("If true, players must have the 'Experience Boost' attribute to gain XP orbs.").translation("config.randomattributes.require_xp").define("requireAttributeForXp", false);
        ENABLE_ECHO_SHARD_SHATTER = builder.comment("If true, using an Echo Shard has a chance to permanently destroy the item based on Balance Mode.").translation("config.randomattributes.echo_shatter").define("enableEchoShardShatter", false);
        NETHER_STAR_EXCLUSIVE_CHANCE = builder.comment("Chance for a Nether Star reforge to grant one exclusive rainbow attribute (0.01 = 1%). Set to 0.0 to disable exclusive attributes.").translation("config.randomattributes.nether_star_exclusive_chance").defineInRange("netherStarExclusiveChance", 0.01, 0.0, 1.0);
        ENABLE_EXCLUSIVE_RAINBOW_GLINT = builder.comment("If true, items with a Nether Star exclusive attribute get enchanted glint. Disabled by default.").translation("config.randomattributes.exclusive_rainbow_glint").define("enableExclusiveRainbowGlint", false);
        builder.pop();

        builder.push("Experimental");
        EXPERIMENTAL_REBALANCE = builder.comment("WARNING: Massive rebalance! Enables hard-caps for attributes and lowers XP stat multipliers.").translation("config.randomattributes.experimental_rebalance").define("experimentalRebalance", false);
        ENABLE_MATERIAL_FATIGUE = builder.comment("Material Fatigue: Attribute power scales with item durability.").translation("config.randomattributes.enable_material_fatigue").define("enableMaterialFatigue", false);
        ENABLE_ELITE_MOBS = builder.comment("Elite Mobs: Monsters have a chance to spawn as glowing Elites with random gear.").translation("config.randomattributes.enable_elite_mobs").define("enableEliteMobs", true);
        ELITE_MOB_CHANCE = builder.comment("Chance for a monster to become an Elite (0.05 = 5%)").translation("config.randomattributes.elite_mob_chance").defineInRange("eliteMobChance", 0.05, 0.0, 1.0);
        ENABLE_DISTANCE_SCALING = builder.comment("Distance Scaling: Loot found further from spawn will have a higher starting item level.").translation("config.randomattributes.enable_distance_scaling").define("enableDistanceScaling", true);
        builder.pop();

        builder.push("Leveling");
        XP_PER_LEVEL = builder.comment("How much XP a device needs to reach the next level.").translation("config.randomattributes.xp_per_level").defineInRange("xpPerLevel", 500, 10, 100000);
        MAX_ITEM_LEVEL = builder.comment("The maximum level a device can reach.").translation("config.randomattributes.max_item_level").defineInRange("maxItemLevel", 5, 1, 100);
        builder.pop();

        builder.push("Custom_Lists");
        ITEM_BLACKLIST = builder.comment("Items that can NEVER get random attributes.").translation("config.randomattributes.item_blacklist").defineList("itemBlacklist", List.of(), obj -> obj instanceof String);
        EXTRA_WEAPONS = builder.comment("Extra items to treat as melee/ranged weapons.").translation("config.randomattributes.extra_weapons").defineList("extraWeapons", List.of(), obj -> obj instanceof String);
        EXTRA_ARMOR = builder.comment("Extra items to treat as armor or shields.").translation("config.randomattributes.extra_armor").defineList("extraArmor", List.of(), obj -> obj instanceof String);
        EXTRA_AXES = builder.comment("Extra items to treat as axes.").translation("config.randomattributes.extra_axes").defineList("extraAxes", List.of(), obj -> obj instanceof String);
        EXTRA_TOOLS = builder.comment("Extra items to treat as mining tools.").translation("config.randomattributes.extra_tools").defineList("extraTools", List.of(), obj -> obj instanceof String);
        builder.pop();

        builder.push("Modpack_Settings");
        MAGIC_CONFLICT_PENALTY = builder.comment("How much effectiveness is lost per level of conflicting enchantment (0.25 = 25%)").translation("config.randomattributes.magic_conflict_penalty").defineInRange("magicConflictPenalty", 0.25, 0.01, 1.0);
        MAGIC_CONFLICTS = builder.comment("List of magic conflicts. Format: 'attribute_keyword=enchant_keyword'").translation("config.randomattributes.magic_conflicts").defineList("magicConflicts", List.of(
                "mining_speed=efficiency,haste,speed", "attack_damage=sharpness,smite,bane,breach,density,damage,strike,cleave,edge", "armor=protection,defense,ward,shield", "projectile_damage=power,impaling,piercing,multishot,arrow,shot", "draw_speed=quick,charge,draw,pull", "swim_speed=depth,aqua,water,swim,tide,ocean", "oxygen_bonus=respiration,breath,air,lung,gills", "movement_speed=speed,swift,sneak,step,dash,fleet", "stealth=sneak,stealth,shadow,muffle,silent,ninja", "dodge_chance=feather,fall,dodge,evasion,agil,acrobat", "luck=loot,fortune,luck,scaveng,treasure,bounty", "durability_retention=unbreaking,mend,repair,durab,sturdy,indestructible", "fire_suppression=fire,flame,burn,heat,scorch,magma", "venomous_strike=fire,flame,poison,venom,toxic,wither,decay,blight", "auto_smelt_chance=fortune,smelt,auto,furnace,melt"
        ), obj -> obj instanceof String);
        CUSTOM_MAX_ATTRIBUTE = builder.comment("Custom maximum value for random attributes. Set to 0.0 to use default values.").translation("config.randomattributes.custom_max_attribute").defineInRange("customMaxAttribute", 0.0, 0.0, 10000.0);
        ORE_BONUS_XP_MIN = builder.comment("Minimum bonus XP dropped from ores with Experience Boost").translation("config.randomattributes.ore_bonus_xp_min").defineInRange("oreBonusXpMin", 1, 0, 1000);
        ORE_BONUS_XP_MAX = builder.comment("Maximum bonus XP dropped from ores with Experience Boost").translation("config.randomattributes.ore_bonus_xp_max").defineInRange("oreBonusXpMax", 3, 0, 1000);
        builder.pop();

        builder.push("Loot");
        ENABLE_LOOT_GENERATION = builder.comment("Should items found in chests or dropped by mobs spawn with random attributes?").translation("config.randomattributes.enable_loot_generation").define("enableLootGeneration", true);
        LOOT_CHANCE = builder.comment("Chance for an eligible item in loot to get attributes (0.25 = 25%)").translation("config.randomattributes.loot_chance").defineInRange("lootChance", 0.25, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }
}
