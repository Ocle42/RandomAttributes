package com.ocle_42.randomattribute;

import com.ocle_42.oclelib.attribute.OcleAttributeStorage;
import com.ocle_42.oclelib.attribute.OcleStoredAttribute;
import com.ocle_42.oclelib.util.OcleAttributeHelper;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.config.ModConfig;
import com.ocle_42.randomattribute.registry.ModAttributes;
import com.ocle_42.randomattribute.reload.DeedCategory;
import com.ocle_42.randomattribute.reload.EquipmentType;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

@Mod("randomattributes")
@EventBusSubscriber(modid = "randomattributes")
public class RandomAttributes {
    public static final String MOD_NS = "randomattributes";
    public static final Random RANDOM = new Random();
    public static final DecimalFormat FORMAT = net.minecraft.Util.make(new DecimalFormat("#.##"), fmt -> fmt.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));

    public static final String NBT_PROCESSED = "ProcessedAttributes";
    public static final String NBT_MODIFIERS_LIST = "RandomModifiers";
    public static final String NBT_MAX_SLOTS = "MaxAttributeSlots";
    public static final String NBT_ITEM_XP = "ItemXp";
    public static final String NBT_ITEM_LEVEL = "ItemLevel";
    public static final String NBT_ATTUNED = "Attuned";
    public static final String NBT_REFORGE_COUNT = "ReforgeCount";

    private static final double GROWTH_PER_LEVEL = 0.06;
    private static final double REDEMPTION_FACTOR = 0.78;
    private static final double ATTUNEMENT_BONUS = 0.12;

    private static final double ROLL_MIN = 0.03;
    private static final double ROLL_MAX = 0.09;
    private static final double NEGATIVE_CHANCE = 0.10;

    private static final List<Holder<Attribute>> BASE_ATTRIBUTES = Arrays.asList(
            Attributes.MAX_HEALTH,
            Attributes.MOVEMENT_SPEED,
            Attributes.ATTACK_DAMAGE,
            Attributes.ATTACK_SPEED,
            Attributes.ARMOR,
            Attributes.ARMOR_TOUGHNESS,
            Attributes.KNOCKBACK_RESISTANCE,
            Attributes.LUCK,
            Attributes.BLOCK_BREAK_SPEED,
            Attributes.BLOCK_INTERACTION_RANGE,
            Attributes.ENTITY_INTERACTION_RANGE,
            Attributes.WATER_MOVEMENT_EFFICIENCY,
            Attributes.OXYGEN_BONUS,
            ModAttributes.DURABILITY_RETENTION,
            ModAttributes.EXPERIENCE_BOOST,
            ModAttributes.CRITICAL_STRIKE_CHANCE,
            ModAttributes.LIFE_STEAL,
            ModAttributes.ARMOR_PENETRATION,
            ModAttributes.ADRENALINE,
            ModAttributes.PROJECTILE_DAMAGE,
            ModAttributes.DRAW_SPEED,
            ModAttributes.AUTO_SMELT_CHANCE,
            ModAttributes.HEALING_BONUS,
            ModAttributes.BULWARK
    );

    public static class Tags {
        public static class Items {
            public static final TagKey<Item> ROLLABLE_ARMOR = create("rollable/armor");
            public static final TagKey<Item> ROLLABLE_WEAPONS = create("rollable/weapons");
            public static final TagKey<Item> ROLLABLE_AXES = create("rollable/axes");
            public static final TagKey<Item> ROLLABLE_TOOLS = create("rollable/tools");
            public static final TagKey<Item> BLACKLIST = create("blacklist");

            public static final TagKey<Item> C_BOWS = c("bows");
            public static final TagKey<Item> C_BOW = c("bow");
            public static final TagKey<Item> C_CROSSBOWS = c("crossbows");
            public static final TagKey<Item> C_CROSSBOW = c("crossbow");
            public static final TagKey<Item> C_RANGED_WEAPONS = c("ranged_weapons");
            public static final TagKey<Item> C_TOOLS_BOW = c("tools/bow");
            public static final TagKey<Item> C_TOOLS_CROSSBOW = c("tools/crossbow");

            private static TagKey<Item> create(String name) {
                return TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_NS, name));
            }

            private static TagKey<Item> c(String name) {
                return TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", name));
            }
        }
    }

    public RandomAttributes(IEventBus modEventBus, ModContainer modContainer) {
        ModAttributes.register(modEventBus);
        modEventBus.addListener(ModAttributes::modifyAttributes);
        modEventBus.addListener(com.ocle_42.randomattribute.net.ReforgePayload::register);
        modContainer.registerConfig(Type.COMMON, ModConfig.SPEC, "Ocle_42/RandomAttributesAwakening/main.toml");

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
            com.ocle_42.randomattribute.client.ClientModEvents.register(modEventBus);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) return;

        ItemStack stack = event.getItemStack();
        if (!OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;

        List<RandomAttributeUtil.ResolvedModifier> modifiers = RandomAttributeUtil.resolveStoredModifiers(RandomAttributeUtil.getStoredModifiers(stack));
        List<Component> tooltip = event.getToolTip();
        boolean attuned = OcleItemData.getBoolean(stack, NBT_ATTUNED);

        int level = OcleItemData.getInt(stack, NBT_ITEM_LEVEL);
        int maxLevel = ModConfig.MAX_ITEM_LEVEL.get();

        tooltip.add(Component.empty());
        if (attuned || level >= maxLevel) {
            tooltip.add(Component.literal(" ✦ ").withStyle(ChatFormatting.GOLD)
                    .append(Component.translatable("tooltip.randomattributes.attuned").withStyle(ChatFormatting.GOLD)));
        } else {
            int xp = OcleItemData.getInt(stack, NBT_ITEM_XP);
            int xpPerLevel = getRequiredXp(stack, level);
            tooltip.add(Component.literal(" ✦ ").withStyle(ChatFormatting.GOLD)
                    .append(Component.translatable("tooltip.randomattributes.level", level, xp, xpPerLevel).withStyle(ChatFormatting.YELLOW)));
        }
        DeedCategory dominant = dominantDeed(stack);
        if (dominant != null) {
            tooltip.add(Component.literal(" " + dominant.symbol() + " ").withStyle(dominant.color())
                    .append(Component.translatable("tooltip.randomattributes.deed." + dominant.key()).withStyle(ChatFormatting.GRAY)));
        }

        if (modifiers.isEmpty() && getConfiguredMaxSlots(stack) <= 0) return;

        if (!com.ocle_42.randomattribute.client.ModKeybinds.isExpandDown()) {
            tooltip.add(Component.translatable("tooltip.randomattributes.shift_prompt",
                    com.ocle_42.randomattribute.client.ModKeybinds.EXPAND.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.randomattributes.details_prompt",
                    com.ocle_42.randomattribute.client.ModKeybinds.OPEN_DETAILS.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        tooltip.add(Component.translatable("tooltip.randomattributes.header").withStyle(ChatFormatting.GRAY));
        for (RandomAttributeUtil.ResolvedModifier modifier : modifiers) {
            ResourceLocation id = modifier.attributeId();
            Attribute attribute = modifier.attribute();
            double amount = modifier.amount();
            boolean percentage = RandomAttributeUtil.isPercentageDisplay(id, modifier.operation());
            double displayValue = RandomAttributeUtil.getVanillaTooltipValue(id, amount, modifier.operation());
            String value = RandomAttributeUtil.formatSignedValue(FORMAT, percentage ? amount : displayValue, percentage);
            ChatFormatting color = amount >= 0 ? ChatFormatting.BLUE : ChatFormatting.RED;

            tooltip.add(Component.literal(" ◇ ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.translatable(attribute.getDescriptionId()).withStyle(color))
                    .append(Component.literal(" " + value).withStyle(color)));
        }

        int emptySlots = getConfiguredMaxSlots(stack) - modifiers.size();
        for (int i = 0; i < emptySlots; i++) {
            tooltip.add(Component.literal(" ◇ ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.translatable("tooltip.randomattributes.dormant_slot").withStyle(ChatFormatting.DARK_GRAY)));
        }

        tooltip.add(Component.translatable("tooltip.randomattributes.details_prompt",
                com.ocle_42.randomattribute.client.ModKeybinds.OPEN_DETAILS.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
    }

    @SubscribeEvent
    public static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (OcleItemData.getBoolean(stack, NBT_PROCESSED)) {
            OcleAttributeStorage.applyAll(event, stack, NBT_MODIFIERS_LIST);
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        applyCraftingResultAttributes(event.getCrafting());
    }

    public static int getReforgeCost(ItemStack stack) {
        int count = OcleItemData.getInt(stack, NBT_REFORGE_COUNT);
        long cost = ModConfig.REFORGE_BASE_COST.get() + (long) count * ModConfig.REFORGE_COST_STEP.get();
        return (int) Math.min(cost, ModConfig.REFORGE_MAX_COST.get());
    }

    public static void reforgeAttribute(Player player, int inventorySlot, int attributeIndex) {
        if (player == null || player.level().isClientSide()) return;

        ItemStack stack = player.getInventory().getItem(inventorySlot);
        if (stack.isEmpty() || !OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;

        List<OcleStoredAttribute> modifiers = new ArrayList<>(RandomAttributeUtil.getStoredModifiers(stack));
        if (attributeIndex < 0 || attributeIndex >= modifiers.size()) return;

        int cost = getReforgeCost(stack);
        if (!player.getAbilities().instabuild && player.experienceLevel < cost) {
            player.displayClientMessage(Component.translatable("message.randomattributes.reforge_no_xp", cost).withStyle(ChatFormatting.RED), true);
            return;
        }

        OcleStoredAttribute removed = modifiers.remove(attributeIndex);

        Set<ResourceLocation> existing = new HashSet<>();
        for (OcleStoredAttribute modifier : modifiers) {
            existing.add(modifier.attributeId());
        }
        List<Holder<Attribute>> pool = new ArrayList<>(getFilteredAttributes(stack));
        pool.removeIf(attribute -> existing.contains(RandomAttributeUtil.getAttributeId(attribute)));
        if (pool.isEmpty()) {
            modifiers.add(attributeIndex, removed);
            return;
        }

        DeedCategory dominant = dominantDeed(stack);
        Holder<Attribute> replacement = RandomAttributeUtil.pickWeightedAttributes(pool, 1, attribute -> awakenWeight(attribute, dominant), RANDOM).getFirst();
        modifiers.add(attributeIndex, createRolledModifier(replacement, determineSlotGroup(stack), RANDOM, false));
        RandomAttributeUtil.setStoredModifiers(stack, modifiers);
        OcleItemData.setInt(stack, NBT_REFORGE_COUNT, OcleItemData.getInt(stack, NBT_REFORGE_COUNT) + 1);

        if (!player.getAbilities().instabuild) {
            player.giveExperienceLevels(-cost);
        }

        Component oldName = RandomAttributeUtil.resolveStoredModifier(removed)
                .map(resolved -> (Component) Component.translatable(resolved.attribute().getDescriptionId()))
                .orElse(Component.literal("?"));
        announce(player, SoundEvents.GRINDSTONE_USE, 0.8f, 1.1f,
                Component.translatable("message.randomattributes.reforged", oldName,
                        Component.translatable(replacement.value().getDescriptionId())).withStyle(ChatFormatting.YELLOW));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }

        if (!player.getAbilities().instabuild && !ModConfig.GRANT_ON_ACQUIRE.get()) {
            return;
        }

        scanForGrants(player.getInventory().items);
        scanForGrants(player.getInventory().armor);
        scanForGrants(player.getInventory().offhand);
    }

    private static void scanForGrants(List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && !OcleItemData.getBoolean(stack, NBT_PROCESSED) && isEligibleItem(stack)) {
                applyRandomAttributes(stack, RANDOM);
            }
        }
    }

    public static boolean applyCraftingResultAttributes(ItemStack stack) {
        if (!ModConfig.ENABLE_CRAFTED_ROLLS.get()) return false;
        if (!isEligibleItem(stack) || OcleItemData.getBoolean(stack, NBT_PROCESSED)) return false;
        if (RANDOM.nextDouble() > ModConfig.CRAFTED_ROLL_CHANCE.get()) return false;

        applyRandomAttributes(stack, RANDOM);
        return true;
    }

    public static void applyRandomAttributes(ItemStack stack, Random random) {
        if (!isEligibleItem(stack)) return;

        int slots = getDefaultSlots(stack);

        List<Holder<Attribute>> pool = getFilteredAttributes(stack);
        if (pool.isEmpty()) return;

        int initial = Math.min(slots, slots >= 3 ? 2 : 1);
        List<Holder<Attribute>> selected = RandomAttributeUtil.pickWeightedAttributes(pool, Math.min(initial, pool.size()), attribute -> 1, random);

        EquipmentSlotGroup slotGroup = determineSlotGroup(stack);
        List<OcleStoredAttribute> modifiers = new ArrayList<>();
        for (Holder<Attribute> attribute : selected) {
            modifiers.add(createRolledModifier(attribute, slotGroup, random, false));
        }

        RandomAttributeUtil.setStoredModifiers(stack, modifiers);
        OcleItemData.setInt(stack, NBT_MAX_SLOTS, slots);
        OcleItemData.setInt(stack, NBT_ITEM_LEVEL, 0);
        OcleItemData.setInt(stack, NBT_ITEM_XP, 0);
        OcleItemData.setBoolean(stack, NBT_PROCESSED, true);
    }

    public static void recordDeed(ItemStack stack, Player player, DeedCategory category, int xp) {
        if (!OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;
        if (category != null) {
            OcleItemData.setInt(stack, category.nbtKey(), OcleItemData.getInt(stack, category.nbtKey()) + 1);
        }
        addItemXp(stack, player, xp);
    }

    private static void addItemXp(ItemStack stack, Player player, int amount) {
        int currentLevel = OcleItemData.getInt(stack, NBT_ITEM_LEVEL);
        if (currentLevel >= ModConfig.MAX_ITEM_LEVEL.get()) return;

        int scaledAmount = (int) Math.max(1, amount * ModConfig.ITEM_XP_MULTIPLIER.get());
        int xp = OcleItemData.getInt(stack, NBT_ITEM_XP) + scaledAmount;
        int xpPerLevel = getRequiredXp(stack, currentLevel);

        while (xp >= xpPerLevel && currentLevel < ModConfig.MAX_ITEM_LEVEL.get()) {
            xp -= xpPerLevel;
            currentLevel++;
            OcleItemData.setInt(stack, NBT_ITEM_LEVEL, currentLevel);
            onLevelUp(stack, player, currentLevel);
            xpPerLevel = getRequiredXp(stack, currentLevel);
        }
        OcleItemData.setInt(stack, NBT_ITEM_XP, xp);
    }

    private static void onLevelUp(ItemStack stack, Player player, int newLevel) {
        redeemNegatives(stack, player);

        boolean awakened = false;
        if (RandomAttributeUtil.getStoredModifiers(stack).size() < getConfiguredMaxSlots(stack)) {
            awakened = awakenAttribute(stack, player);
        }
        if (!awakened) {
            growAttributes(stack);
            announce(player, SoundEvents.PLAYER_LEVELUP, 0.4f, 1.5f,
                    Component.translatable("message.randomattributes.level_up", stack.getHoverName(), newLevel).withStyle(ChatFormatting.YELLOW));
        }

        if (newLevel >= ModConfig.MAX_ITEM_LEVEL.get()) {
            attune(stack, player);
        }
    }

    private static boolean awakenAttribute(ItemStack stack, Player player) {
        List<OcleStoredAttribute> modifiers = new ArrayList<>(RandomAttributeUtil.getStoredModifiers(stack));
        Set<ResourceLocation> existing = new HashSet<>();
        for (OcleStoredAttribute modifier : modifiers) {
            existing.add(modifier.attributeId());
        }

        List<Holder<Attribute>> pool = new ArrayList<>(getFilteredAttributes(stack));
        pool.removeIf(attribute -> existing.contains(RandomAttributeUtil.getAttributeId(attribute)));
        if (pool.isEmpty()) return false;

        DeedCategory dominant = dominantDeed(stack);
        Holder<Attribute> chosen = RandomAttributeUtil.pickWeightedAttributes(pool, 1, attribute -> awakenWeight(attribute, dominant), RANDOM).getFirst();

        OcleStoredAttribute fresh = createRolledModifier(chosen, determineSlotGroup(stack), RANDOM, true);
        modifiers.add(fresh);
        RandomAttributeUtil.setStoredModifiers(stack, modifiers);

        Component name = Component.translatable(chosen.value().getDescriptionId());
        announce(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.2f,
                Component.translatable("message.randomattributes.awaken", stack.getHoverName(), name).withStyle(ChatFormatting.AQUA));
        return true;
    }

    private static int awakenWeight(Holder<Attribute> attribute, DeedCategory dominant) {
        DeedCategory category = DeedCategory.classify(RandomAttributeUtil.getAttributeId(attribute));
        if (dominant != null && category == dominant) return 8;
        if (category == null) return 3;
        return 2;
    }

    private static void growAttributes(ItemStack stack) {
        List<OcleStoredAttribute> modifiers = RandomAttributeUtil.getStoredModifiers(stack);
        if (modifiers.isEmpty()) return;
        List<OcleStoredAttribute> updated = new ArrayList<>(modifiers.size());
        for (OcleStoredAttribute modifier : modifiers) {
            updated.add(modifier.amount() >= 0 ? RandomAttributeUtil.scaleModifier(modifier, 1.0 + GROWTH_PER_LEVEL) : modifier);
        }
        RandomAttributeUtil.setStoredModifiers(stack, updated);
    }

    private static void redeemNegatives(ItemStack stack, Player player) {
        List<OcleStoredAttribute> modifiers = RandomAttributeUtil.getStoredModifiers(stack);
        boolean redeemed = false;
        boolean changed = false;
        List<OcleStoredAttribute> updated = new ArrayList<>(modifiers.size());
        for (OcleStoredAttribute modifier : modifiers) {
            double amount = modifier.amount();
            if (amount >= 0) {
                updated.add(modifier);
                continue;
            }
            double healed = amount * REDEMPTION_FACTOR;
            changed = true;
            if (Math.abs(healed) < 0.01) {
                updated.add(modifier.withAmount(Math.abs(amount) * 0.5));
                redeemed = true;
            } else {
                updated.add(modifier.withAmount(healed));
            }
        }
        if (changed) {
            RandomAttributeUtil.setStoredModifiers(stack, updated);
        }
        if (redeemed) {
            announce(player, SoundEvents.BEACON_ACTIVATE, 0.5f, 1.4f,
                    Component.translatable("message.randomattributes.redeemed", stack.getHoverName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private static void attune(ItemStack stack, Player player) {
        if (OcleItemData.getBoolean(stack, NBT_ATTUNED)) return;
        OcleItemData.setBoolean(stack, NBT_ATTUNED, true);

        List<OcleStoredAttribute> modifiers = RandomAttributeUtil.getStoredModifiers(stack);
        List<OcleStoredAttribute> updated = new ArrayList<>(modifiers.size());
        for (OcleStoredAttribute modifier : modifiers) {
            updated.add(modifier.amount() >= 0 ? RandomAttributeUtil.scaleModifier(modifier, 1.0 + ATTUNEMENT_BONUS) : modifier);
        }
        RandomAttributeUtil.setStoredModifiers(stack, updated);
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

        announce(player, SoundEvents.TOTEM_USE, 0.6f, 1.0f,
                Component.translatable("message.randomattributes.attuned", stack.getHoverName()).withStyle(ChatFormatting.GOLD));
    }

    private static void announce(Player player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch, Component message) {
        if (player == null || player.level().isClientSide()) return;
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
        player.displayClientMessage(message, true);
    }

    public static DeedCategory dominantDeed(ItemStack stack) {
        DeedCategory best = null;
        int bestValue = 0;
        for (DeedCategory category : DeedCategory.values()) {
            int value = OcleItemData.getInt(stack, category.nbtKey());
            if (value > bestValue) {
                bestValue = value;
                best = category;
            }
        }
        return best;
    }

    private static OcleStoredAttribute createRolledModifier(Holder<Attribute> attribute, EquipmentSlotGroup slotGroup, Random random, boolean forcePositive) {
        ResourceLocation id = RandomAttributeUtil.getAttributeId(attribute);
        String path = RandomAttributeUtil.basePath(id);
        double percent = ROLL_MIN + random.nextDouble() * (ROLL_MAX - ROLL_MIN);
        percent = Math.round(percent * 10000.0) / 10000.0;
        if (!forcePositive && random.nextDouble() < NEGATIVE_CHANCE) {
            percent = -percent;
        }

        AttributeModifier.Operation operation = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        double amount = percent;
        if (isDirectValueAttribute(path)) {
            operation = AttributeModifier.Operation.ADD_VALUE;
            amount = directValue(path, percent);
        } else if (attribute.value().getDefaultValue() == 0.0 || (id != null && id.getNamespace().equals(MOD_NS))) {
            operation = AttributeModifier.Operation.ADD_VALUE;
        }
        return OcleAttributeHelper.createStoredModifier(attribute.value(), amount, operation, slotGroup);
    }

    private static boolean isDirectValueAttribute(String path) {
        return path.equals("max_health")
                || path.equals("armor")
                || path.equals("armor_toughness")
                || path.equals("luck")
                || path.equals("block_interaction_range")
                || path.equals("entity_interaction_range");
    }

    private static double directValue(String path, double percent) {
        double sign = percent < 0 ? -1.0 : 1.0;
        double abs = Math.abs(percent);
        return switch (path) {
            case "max_health" -> sign * Math.max(1.0, Math.round(abs * 24.0));
            case "armor" -> sign * Math.max(1.0, Math.round(abs * 12.0));
            case "armor_toughness" -> sign * Math.max(0.5, Math.round(abs * 20.0) / 2.0);
            case "luck" -> sign * Math.max(0.25, Math.round(abs * 12.0) / 4.0);
            case "block_interaction_range", "entity_interaction_range" -> sign * Math.max(0.25, Math.round(abs * 8.0) / 4.0);
            default -> percent;
        };
    }

    private static List<Holder<Attribute>> getFilteredAttributes(ItemStack stack) {
        EquipmentType type = classify(stack);
        if (type == EquipmentType.NONE) return List.of();

        boolean damageable = stack.isDamageableItem();
        List<Holder<Attribute>> filtered = new ArrayList<>();
        for (Holder<Attribute> attribute : BASE_ATTRIBUTES) {
            ResourceLocation key = RandomAttributeUtil.getAttributeId(attribute);

            String path = RandomAttributeUtil.basePath(key);
            if (key == null || !type.allows(path)) continue;
            if (path.equals("durability_retention") && !damageable) continue;
            filtered.add(attribute);
        }
        return filtered;
    }

    public static EquipmentType classify(ItemStack stack) {
        if (stack.isEmpty()) return EquipmentType.NONE;

        Item item = stack.getItem();

        if (item instanceof BlockItem) return EquipmentType.NONE;
        if (stack.has(DataComponents.FOOD)) return EquipmentType.NONE;
        net.minecraft.world.item.UseAnim anim = item.getUseAnimation(stack);
        if (anim == net.minecraft.world.item.UseAnim.EAT || anim == net.minecraft.world.item.UseAnim.DRINK) return EquipmentType.NONE;

        ResourceLocation regName = BuiltInRegistries.ITEM.getKey(item);
        String name = regName == null ? "" : regName.toString();
        boolean forcedTool = ModConfig.EXTRA_TOOLS.get().contains(name);
        boolean forcedWeapon = ModConfig.EXTRA_WEAPONS.get().contains(name);
        boolean forcedAxe = ModConfig.EXTRA_AXES.get().contains(name);
        boolean forcedArmor = ModConfig.EXTRA_ARMOR.get().contains(name);

        if ((item instanceof ShearsItem || item instanceof BrushItem || item instanceof FlintAndSteelItem || item instanceof FishingRodItem)
                && !(forcedTool || forcedWeapon)) {
            return EquipmentType.NONE;
        }

        if (forcedArmor || stack.is(Tags.Items.ROLLABLE_ARMOR)) return EquipmentType.ARMOR;
        if (forcedAxe || stack.is(Tags.Items.ROLLABLE_AXES)) return EquipmentType.MULTITOOL;
        if (forcedTool || stack.is(Tags.Items.ROLLABLE_TOOLS)) return EquipmentType.TOOL;
        if (forcedWeapon || stack.is(Tags.Items.ROLLABLE_WEAPONS)) return EquipmentType.WEAPON;

        if (stack.is(ItemTags.ARMOR_ENCHANTABLE) || stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR) || item instanceof ArmorItem) {
            return EquipmentType.ARMOR;
        }
        if (item instanceof ShieldItem) return EquipmentType.SHIELD;
        if (stack.is(ItemTags.TRIDENT_ENCHANTABLE)) return EquipmentType.WEAPON;
        if (stack.is(ItemTags.BOW_ENCHANTABLE) || stack.is(ItemTags.CROSSBOW_ENCHANTABLE)) return EquipmentType.RANGED;
        if (stack.is(ItemTags.AXES)) return EquipmentType.MULTITOOL;
        if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SWORD_ENCHANTABLE) || stack.is(ItemTags.MACE_ENCHANTABLE)) return EquipmentType.WEAPON;
        if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)) return EquipmentType.TOOL;

        if (stack.isDamageableItem()) {
            if (RandomAttributeUtil.isTridentLike(stack)) return EquipmentType.WEAPON;
            if (RandomAttributeUtil.isRangedWeapon(stack)) return EquipmentType.RANGED;
            if (item instanceof AxeItem) return EquipmentType.MULTITOOL;
            if (item instanceof SwordItem || item instanceof MaceItem) return EquipmentType.WEAPON;
            if (item instanceof DiggerItem) return EquipmentType.TOOL;
        }
        return EquipmentType.NONE;
    }

    public static boolean isEligibleItem(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Tags.Items.BLACKLIST)) return false;
        ResourceLocation regName = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (regName != null && ModConfig.ITEM_BLACKLIST.get().contains(regName.toString())) return false;
        return classify(stack) != EquipmentType.NONE;
    }

    private static EquipmentSlotGroup determineSlotGroup(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ArmorItem armorItem) {
            return switch (armorItem.getEquipmentSlot()) {
                case HEAD -> EquipmentSlotGroup.HEAD;
                case CHEST -> EquipmentSlotGroup.CHEST;
                case LEGS -> EquipmentSlotGroup.LEGS;
                case FEET -> EquipmentSlotGroup.FEET;
                default -> EquipmentSlotGroup.MAINHAND;
            };
        }
        return switch (classify(stack)) {
            case ARMOR -> EquipmentSlotGroup.ARMOR;
            case SHIELD -> EquipmentSlotGroup.OFFHAND;
            default -> EquipmentSlotGroup.MAINHAND;
        };
    }

    public static int getConfiguredMaxSlots(ItemStack stack) {
        int max = OcleItemData.getInt(stack, NBT_MAX_SLOTS);
        return max > 0 ? max : getDefaultSlots(stack);
    }

    public static int getDefaultSlots(ItemStack stack) {
        Item item = stack.getItem();
        int points = 2;
        if (item instanceof TieredItem tiered) {
            int uses = tiered.getTier().getUses();
            if (uses < 130) points = 1;
            else if (uses < 600) points = 2;
            else if (uses < 1900) points = 3;
            else points = 4;
        } else if (item instanceof ArmorItem armor) {
            float toughness = armor.getMaterial().value().toughness();
            if (toughness >= 3.0f) points = 4;
            else if (toughness > 0.0f) points = 3;
            else points = stack.getMaxDamage() > 250 ? 2 : 1;
        } else if (item instanceof ProjectileWeaponItem || item instanceof ShieldItem || item instanceof TridentItem || item instanceof MaceItem) {
            points = 3;
        }
        return Math.max(1, Math.min(5, points));
    }

    public static int getRequiredXp(ItemStack stack, int currentLevel) {
        int base = ModConfig.XP_PER_LEVEL.get();
        int slots = Math.max(1, getConfiguredMaxSlots(stack));
        return (int) Math.max(1, base * (1.0 + (slots - 1) * 0.18) * Math.pow(1.12, currentLevel));
    }
}
