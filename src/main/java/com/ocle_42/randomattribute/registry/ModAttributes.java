package com.ocle_42.randomattribute.registry;

import com.ocle_42.randomattribute.RandomAttributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = RandomAttributes.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, RandomAttributes.MODID);

    public static final RegistryObject<Attribute> MINING_SPEED = ATTRIBUTES.register("mining_speed", () -> new RangedAttribute("attribute.name.randomattributes.mining_speed", 1.0D, 0.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> DODGE_CHANCE = ATTRIBUTES.register("dodge_chance", () -> new RangedAttribute("attribute.name.randomattributes.dodge_chance", 0.0D, 0.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> DURABILITY_RETENTION = ATTRIBUTES.register("durability_retention", () -> new RangedAttribute("attribute.name.randomattributes.durability_retention", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> EXPERIENCE_BOOST = ATTRIBUTES.register("experience_boost", () -> new RangedAttribute("attribute.name.randomattributes.experience_boost", 0.0D, -1.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> CRITICAL_STRIKE_CHANCE = ATTRIBUTES.register("critical_strike_chance", () -> new RangedAttribute("attribute.name.randomattributes.critical_strike_chance", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> LIFE_STEAL = ATTRIBUTES.register("life_steal", () -> new RangedAttribute("attribute.name.randomattributes.life_steal", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> ARMOR_PENETRATION = ATTRIBUTES.register("armor_penetration", () -> new RangedAttribute("attribute.name.randomattributes.armor_penetration", 0.0D, 0.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> PROJECTILE_DAMAGE = ATTRIBUTES.register("projectile_damage", () -> new RangedAttribute("attribute.name.randomattributes.projectile_damage", 0.0D, -1.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> PROJECTILE_SPEED = ATTRIBUTES.register("projectile_speed", () -> new RangedAttribute("attribute.name.randomattributes.projectile_speed", 0.0D, -1.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> DRAW_SPEED = ATTRIBUTES.register("draw_speed", () -> new RangedAttribute("attribute.name.randomattributes.draw_speed", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> VENOMOUS_STRIKE = ATTRIBUTES.register("venomous_strike", () -> new RangedAttribute("attribute.name.randomattributes.venomous_strike", 0.0D, 0.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> MAGIC_RESISTANCE = ATTRIBUTES.register("magic_resistance", () -> new RangedAttribute("attribute.name.randomattributes.magic_resistance", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> HEALING_BONUS = ATTRIBUTES.register("healing_bonus", () -> new RangedAttribute("attribute.name.randomattributes.healing_bonus", 0.0D, -1.0D, 5.0D).setSyncable(true));
    public static final RegistryObject<Attribute> FIRE_SUPPRESSION = ATTRIBUTES.register("fire_suppression", () -> new RangedAttribute("attribute.name.randomattributes.fire_suppression", 0.0D, 0.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> TRADE_DISCOUNT = ATTRIBUTES.register("trade_discount", () -> new RangedAttribute("attribute.name.randomattributes.trade_discount", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> STEALTH = ATTRIBUTES.register("stealth", () -> new RangedAttribute("attribute.name.randomattributes.stealth", 0.0D, 0.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> METABOLISM = ATTRIBUTES.register("metabolism", () -> new RangedAttribute("attribute.name.randomattributes.metabolism", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> ITEM_MAGNET = ATTRIBUTES.register("item_magnet", () -> new RangedAttribute("attribute.name.randomattributes.item_magnet", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> AUTO_SMELT_CHANCE = ATTRIBUTES.register("auto_smelt_chance", () -> new RangedAttribute("attribute.name.randomattributes.auto_smelt_chance", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> SWIM_SPEED = ATTRIBUTES.register("swim_speed", () -> new RangedAttribute("attribute.name.randomattributes.swim_speed", 0.0D, -1.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> OXYGEN_BONUS = ATTRIBUTES.register("oxygen_bonus", () -> new RangedAttribute("attribute.name.randomattributes.oxygen_bonus", 0.0D, 0.0D, 10.0D).setSyncable(true));
    public static final RegistryObject<Attribute> COOLDOWN_REDUCTION = ATTRIBUTES.register("cooldown_reduction", () -> new RangedAttribute("attribute.name.randomattributes.cooldown_reduction", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> THORNS = ATTRIBUTES.register("thorns", () -> new RangedAttribute("attribute.name.randomattributes.thorns", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> FALL_RESISTANCE = ATTRIBUTES.register("fall_resistance", () -> new RangedAttribute("attribute.name.randomattributes.fall_resistance", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> EXECUTIONER = ATTRIBUTES.register("executioner", () -> new RangedAttribute("attribute.name.randomattributes.executioner", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> FROST_STRIKE = ATTRIBUTES.register("frost_strike", () -> new RangedAttribute("attribute.name.randomattributes.frost_strike", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> FIRST_STRIKE = ATTRIBUTES.register("first_strike", () -> new RangedAttribute("attribute.name.randomattributes.first_strike", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> CLEAVE = ATTRIBUTES.register("cleave", () -> new RangedAttribute("attribute.name.randomattributes.cleave", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> MIDAS_STRIKE = ATTRIBUTES.register("midas_strike", () -> new RangedAttribute("attribute.name.randomattributes.midas_strike", 0.0D, -1.0D, 1.0D).setSyncable(true));
    public static final RegistryObject<Attribute> ENDER_INTERFERENCE = ATTRIBUTES.register("ender_interference", () -> new RangedAttribute("attribute.name.randomattributes.ender_interference", 0.0D, -1.0D, 1.0D).setSyncable(true));

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }

    @SubscribeEvent
    public static void modifyAttributes(EntityAttributeModificationEvent event) {
        for (RegistryObject<Attribute> attr : ATTRIBUTES.getEntries()) {
            event.add(EntityType.PLAYER, attr.get());
        }
    }
}
