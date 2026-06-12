package com.ocle_42.randomattribute.reload;

import java.util.Set;

public enum EquipmentType {
    WEAPON(Set.of(
            "attack_damage", "attack_speed", "critical_strike_chance", "life_steal",
            "armor_penetration", "adrenaline", "entity_interaction_range",
            "auto_smelt_chance", "luck", "experience_boost", "durability_retention")),
    RANGED(Set.of(
            "projectile_damage", "draw_speed", "critical_strike_chance",
            "luck", "experience_boost", "durability_retention")),
    TOOL(Set.of(
            "block_break_speed", "block_interaction_range", "auto_smelt_chance",
            "luck", "experience_boost", "durability_retention")),
    MULTITOOL(Set.of(
            "attack_damage", "attack_speed", "critical_strike_chance", "armor_penetration",
            "adrenaline", "entity_interaction_range", "block_break_speed",
            "block_interaction_range", "auto_smelt_chance",
            "luck", "experience_boost", "durability_retention")),
    SHIELD(Set.of(
            "armor", "armor_toughness", "knockback_resistance", "bulwark",
            "experience_boost", "durability_retention")),
    ARMOR(Set.of(
            "armor", "armor_toughness", "max_health", "movement_speed", "knockback_resistance",
            "healing_bonus", "bulwark", "adrenaline", "water_movement_efficiency",
            "oxygen_bonus", "luck", "experience_boost", "durability_retention")),
    NONE(Set.of());

    private final Set<String> legal;

    EquipmentType(Set<String> legal) {
        this.legal = legal;
    }

    public Set<String> legal() {
        return legal;
    }

    public boolean allows(String attributePath) {
        return legal.contains(attributePath);
    }
}
