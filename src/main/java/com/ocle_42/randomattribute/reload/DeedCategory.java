package com.ocle_42.randomattribute.reload;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public enum DeedCategory {
    COMBAT("combat", ChatFormatting.RED, "⚔"),
    RANGED("ranged", ChatFormatting.GREEN, "➳"),
    MINING("mining", ChatFormatting.GOLD, "⛏"),
    DEFENSE("defense", ChatFormatting.AQUA, "⛨");

    private final String key;
    private final ChatFormatting color;
    private final String symbol;

    DeedCategory(String key, ChatFormatting color, String symbol) {
        this.key = key;
        this.color = color;
        this.symbol = symbol;
    }

    public String key() {
        return key;
    }

    public String nbtKey() {
        return "Deed_" + key;
    }

    public ChatFormatting color() {
        return color;
    }

    public String symbol() {
        return symbol;
    }

    @Nullable
    public static DeedCategory classify(@Nullable ResourceLocation attributeId) {
        if (attributeId == null) {
            return null;
        }

        return switch (com.ocle_42.randomattribute.util.RandomAttributeUtil.basePath(attributeId)) {
            case "attack_damage", "attack_speed", "critical_strike_chance", "life_steal", "armor_penetration", "adrenaline" -> COMBAT;
            case "projectile_damage", "draw_speed" -> RANGED;
            case "block_break_speed", "auto_smelt_chance", "luck", "block_interaction_range" -> MINING;
            case "armor", "armor_toughness", "max_health", "movement_speed", "knockback_resistance",
                 "healing_bonus", "bulwark", "water_movement_efficiency", "oxygen_bonus" -> DEFENSE;
            default -> null;
        };
    }
}
