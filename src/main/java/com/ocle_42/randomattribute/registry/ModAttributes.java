package com.ocle_42.randomattribute.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "randomattributes");

    public static final DeferredHolder<Attribute, Attribute> CRITICAL_STRIKE_CHANCE = register("critical_strike_chance");
    public static final DeferredHolder<Attribute, Attribute> LIFE_STEAL = register("life_steal");
    public static final DeferredHolder<Attribute, Attribute> ARMOR_PENETRATION = register("armor_penetration");
    public static final DeferredHolder<Attribute, Attribute> ADRENALINE = register("adrenaline");

    public static final DeferredHolder<Attribute, Attribute> PROJECTILE_DAMAGE = register("projectile_damage");
    public static final DeferredHolder<Attribute, Attribute> DRAW_SPEED = register("draw_speed");

    public static final DeferredHolder<Attribute, Attribute> AUTO_SMELT_CHANCE = register("auto_smelt_chance");
    public static final DeferredHolder<Attribute, Attribute> EXPERIENCE_BOOST = register("experience_boost");
    public static final DeferredHolder<Attribute, Attribute> DURABILITY_RETENTION = register("durability_retention");

    public static final DeferredHolder<Attribute, Attribute> HEALING_BONUS = register("healing_bonus");
    public static final DeferredHolder<Attribute, Attribute> BULWARK = register("bulwark");

    public static final List<DeferredHolder<Attribute, Attribute>> ALL = List.of(
            CRITICAL_STRIKE_CHANCE, LIFE_STEAL, ARMOR_PENETRATION, ADRENALINE,
            PROJECTILE_DAMAGE, DRAW_SPEED,
            AUTO_SMELT_CHANCE, EXPERIENCE_BOOST, DURABILITY_RETENTION,
            HEALING_BONUS, BULWARK
    );

    private static DeferredHolder<Attribute, Attribute> register(String id) {
        return ATTRIBUTES.register(id, () -> new RangedAttribute("attribute.name.randomattributes." + id, 0.0, -1024.0, 1024.0).setSyncable(true));
    }

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }

    public static void modifyAttributes(EntityAttributeModificationEvent event) {
        for (DeferredHolder<Attribute, Attribute> attribute : ALL) {
            event.add(EntityType.PLAYER, attribute);
        }
    }
}
