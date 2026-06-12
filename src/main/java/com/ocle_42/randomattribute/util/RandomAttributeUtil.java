package com.ocle_42.randomattribute.util;

import com.ocle_42.oclelib.attribute.OcleAttributeStorage;
import com.ocle_42.oclelib.attribute.OcleStoredAttribute;
import com.ocle_42.oclelib.util.OcleAttributeHelper;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.RandomAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.ToIntFunction;

public final class RandomAttributeUtil {
    private RandomAttributeUtil() {
    }

    public record ResolvedModifier(OcleStoredAttribute stored, ResourceLocation attributeId, Attribute attribute) {
        public double amount() {
            return stored.amount();
        }

        public AttributeModifier.Operation operation() {
            return stored.operation();
        }
    }

    public static List<OcleStoredAttribute> getStoredModifiers(ItemStack stack) {
        return OcleAttributeStorage.get(stack, RandomAttributes.NBT_MODIFIERS_LIST);
    }

    public static List<OcleStoredAttribute> getStoredModifiers(ItemStack stack, String key) {
        return OcleAttributeStorage.get(stack, key);
    }

    public static void setStoredModifiers(ItemStack stack, List<OcleStoredAttribute> modifiers) {
        OcleAttributeStorage.set(stack, RandomAttributes.NBT_MODIFIERS_LIST, modifiers);
    }

    public static void setStoredModifiers(ItemStack stack, String key, List<OcleStoredAttribute> modifiers) {
        OcleAttributeStorage.set(stack, key, modifiers);
    }

    public static Optional<ResolvedModifier> resolveStoredModifier(OcleStoredAttribute stored) {
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(stored.attributeId());
        if (attribute == null) {
            return Optional.empty();
        }
        return Optional.of(new ResolvedModifier(stored, stored.attributeId(), attribute));
    }

    public static List<ResolvedModifier> resolveStoredModifiers(List<OcleStoredAttribute> storedModifiers) {
        List<ResolvedModifier> resolved = new ArrayList<>();
        for (OcleStoredAttribute stored : storedModifiers) {
            resolveStoredModifier(stored).ifPresent(resolved::add);
        }
        return resolved;
    }

    public static OcleStoredAttribute createModifier(Holder<Attribute> attribute, EquipmentSlotGroup slotGroup, double amount, AttributeModifier.Operation operation) {
        return OcleAttributeHelper.createStoredModifier(attribute.value(), roundFour(amount), operation, slotGroup);
    }

    public static OcleStoredAttribute scaleModifier(OcleStoredAttribute modifier, double multiplier) {
        double amount = modifier.amount();
        if (amount > 0) {
            return modifier.withAmount(roundFour(amount * multiplier));
        }
        if (amount < 0) {
            return modifier.withAmount(roundFour(amount / multiplier));
        }
        return modifier;
    }

    public static List<Holder<Attribute>> pickWeightedAttributes(
            List<Holder<Attribute>> availablePool,
            int count,
            ToIntFunction<Holder<Attribute>> weightGetter,
            Random random
    ) {
        List<Holder<Attribute>> selected = new ArrayList<>();
        List<Holder<Attribute>> mutablePool = new ArrayList<>(availablePool);

        for (int i = 0; i < count && !mutablePool.isEmpty(); i++) {
            int totalWeight = 0;
            for (Holder<Attribute> attribute : mutablePool) {
                totalWeight += Math.max(1, weightGetter.applyAsInt(attribute));
            }

            int target = random.nextInt(Math.max(1, totalWeight));
            int cursor = 0;
            Holder<Attribute> chosen = mutablePool.getLast();
            for (Holder<Attribute> attribute : mutablePool) {
                cursor += Math.max(1, weightGetter.applyAsInt(attribute));
                if (target < cursor) {
                    chosen = attribute;
                    break;
                }
            }

            selected.add(chosen);
            mutablePool.remove(chosen);
        }
        return selected;
    }

    public static int getConfiguredMaxSlots(ItemStack stack) {
        int maxSlots = OcleItemData.getInt(stack, RandomAttributes.NBT_MAX_SLOTS);
        return maxSlots == 0 ? RandomAttributes.getDefaultSlots(stack) : maxSlots;
    }

    public static boolean isPercentageDisplay(ResourceLocation key, AttributeModifier.Operation operation) {
        return operation == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                || operation == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                || isFractionalAttribute(key);
    }

    public static double getVanillaTooltipValue(ResourceLocation key, double amount, AttributeModifier.Operation operation) {
        if (operation == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                || operation == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
            return amount * 100.0;
        }
        if (key != null && key.toString().equals("minecraft:knockback_resistance")) {
            return amount * 10.0;
        }
        return amount;
    }

    public static String formatSignedValue(DecimalFormat format, double amount, boolean isPercentage) {
        String value = isPercentage ? Math.round(amount * 100) + "%" : format.format(amount);
        return amount > 0 ? "+" + value : value;
    }

    public static boolean isCustomTooltipAttribute(ResourceLocation key) {
        return key != null && key.getNamespace().equals(RandomAttributes.MOD_NS);
    }

    public static boolean isFractionalAttribute(ResourceLocation key) {
        if (key == null) {
            return false;
        }
        if (key.getNamespace().equals(RandomAttributes.MOD_NS)) {
            return true;
        }
        String path = key.getPath();
        return containsAny(path, "chance", "speed", "retention", "boost", "discount", "resistance", "efficiency");
    }

    public static boolean isRangedWeapon(ItemStack stack) {
        return itemOf(stack) instanceof ProjectileWeaponItem
                || hasTag(stack, RandomAttributes.Tags.Items.C_BOWS)
                || hasTag(stack, RandomAttributes.Tags.Items.C_BOW)
                || hasTag(stack, RandomAttributes.Tags.Items.C_CROSSBOWS)
                || hasTag(stack, RandomAttributes.Tags.Items.C_CROSSBOW)
                || hasTag(stack, RandomAttributes.Tags.Items.C_RANGED_WEAPONS)
                || hasTag(stack, RandomAttributes.Tags.Items.C_TOOLS_BOW)
                || hasTag(stack, RandomAttributes.Tags.Items.C_TOOLS_CROSSBOW);
    }

    public static boolean isTridentLike(ItemStack stack) {
        Item item = itemOf(stack);
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(Objects.requireNonNull(item));
        String itemName = key == null ? "" : key.getPath().toLowerCase();
        return item instanceof TridentItem
                || itemName.contains("trident")
                || itemName.contains("spear")
                || itemName.contains("halberd")
                || itemName.contains("lance");
    }

    public static ResourceLocation getAttributeId(Holder<Attribute> attribute) {
        return attribute.unwrapKey().map(key -> key.location()).orElse(null);
    }

    public static String basePath(ResourceLocation attributeId) {
        if (attributeId == null) {
            return "";
        }
        String path = attributeId.getPath();
        int dot = path.lastIndexOf('.');
        return dot >= 0 ? path.substring(dot + 1) : path;
    }

    public static boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTag(ItemStack stack, TagKey<Item> tag) {
        return !stack.isEmpty() && stack.is(tag);
    }

    private static Item itemOf(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : stack.getItem();
    }

    private static double roundFour(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }
}
