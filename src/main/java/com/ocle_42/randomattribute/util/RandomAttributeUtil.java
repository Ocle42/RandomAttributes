package com.ocle_42.randomattribute.util;

import com.ocle_42.oclelib.util.OcleAttributeHelper;
import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.oclelib.util.OcleItemFilter;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.config.ModConfig;
import com.ocle_42.randomattribute.recipe.ReforgeSmithingRecipe;
import com.ocle_42.randomattribute.registry.ModAttributes;
import com.ocle_42.randomattribute.registry.ModItems;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

@SuppressWarnings({"all", "null", "unchecked"})
@Mod.EventBusSubscriber(modid = RandomAttributes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RandomAttributeUtil {

    public static final String MOD_NS = "randomattributes";

    public static final net.minecraftforge.registries.DeferredRegister<com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier>> GLM = net.minecraftforge.registries.DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_NS);
    public static final net.minecraftforge.registries.RegistryObject<com.mojang.serialization.Codec<RandomizeLootModifier>> RANDOMIZE_LOOT = GLM.register("randomize_loot", () -> RandomizeLootModifier.CODEC);

    public static final net.minecraftforge.registries.RegistryObject<Item> REFORGE_TEMPLATE = ModItems.REFORGE_TEMPLATE;

    public static final net.minecraftforge.registries.DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS = net.minecraftforge.registries.DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_NS);
    public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.crafting.RecipeSerializer<ReforgeSmithingRecipe>> REFORGE_SERIALIZER = RECIPE_SERIALIZERS.register("reforge", () -> new net.minecraft.world.item.crafting.RecipeSerializer<ReforgeSmithingRecipe>() {
        @Override public ReforgeSmithingRecipe fromJson(ResourceLocation pRecipeId, com.google.gson.JsonObject pSerializedRecipe) { return new ReforgeSmithingRecipe(pRecipeId); }
        @Override public ReforgeSmithingRecipe fromNetwork(ResourceLocation pRecipeId, net.minecraft.network.FriendlyByteBuf pBuffer) { return new ReforgeSmithingRecipe(pRecipeId); }
        @Override public void toNetwork(net.minecraft.network.FriendlyByteBuf pBuffer, ReforgeSmithingRecipe pRecipe) {}
    });

    public static final Random RANDOM = new Random();
    
    public static final String NBT_PROCESSED = "ProcessedAttributes";
    public static final String NBT_MODIFIERS_LIST = "RandomModifiers";
    public static final String NBT_REFORGE_COUNT = "ReforgeCount";
    public static final String NBT_REFORGE_COST = "ReforgeCost";
    public static final String NBT_NEXT_REFORGE_SEED = "NextReforgeSeed";
    public static final String NBT_MAX_SLOTS = "MaxAttributeSlots";
    public static final String NBT_CURSED = "CursedItem";
    public static final String NBT_ITEM_XP = "ItemXp";
    public static final String NBT_ITEM_LEVEL = "ItemLevel";
    public static final String NBT_SMITHING_PREVIEW = "SmithingPreviewResult";
    public static final String NBT_PREVIEW_CHANGED_ATTRIBUTES = "PreviewChangedAttributes";
    public static final String NBT_PREVIEW_OLD_MODIFIERS = "PreviewOldModifiers";
    public static final String NBT_EXCLUSIVE_RAINBOW_GLINT = "ExclusiveRainbowGlint";

    private static final java.text.DecimalFormat FORMAT = net.minecraft.Util.make(new java.text.DecimalFormat("#.##"), fmt -> fmt.setDecimalFormatSymbols(java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT)));
    private static final int NETHER_STAR_EXCLUSIVE_COST = 45;
    private static final ChatFormatting[] RAINBOW_COLORS = {
            ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.YELLOW,
            ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE
    };

    private static final List<Item> CATALYSTS = Arrays.asList(
            Items.LAPIS_BLOCK, Items.MAGMA_CREAM, Items.GHAST_TEAR,
            Items.PHANTOM_MEMBRANE, Items.EMERALD, Items.AMETHYST_SHARD,
            Items.REDSTONE_BLOCK, Items.PRISMARINE_SHARD, Items.ECHO_SHARD,
            Items.NETHER_STAR
    );

    private static final List<java.util.function.Supplier<Attribute>> NETHER_STAR_EXCLUSIVE_ATTRIBUTES = Arrays.asList(
            ModAttributes.THORNS, ModAttributes.FALL_RESISTANCE,
            ModAttributes.EXECUTIONER, ModAttributes.FROST_STRIKE,
            ModAttributes.FIRST_STRIKE, ModAttributes.CLEAVE,
            ModAttributes.MIDAS_STRIKE, ModAttributes.ENDER_INTERFERENCE
    );

    public static class Tags {
        public static class Items {
            public static final TagKey<Item> ROLLABLE_ARMOR = ItemTags.create(location(MOD_NS, "rollable/armor"));
            public static final TagKey<Item> ROLLABLE_WEAPONS = ItemTags.create(location(MOD_NS, "rollable/weapons"));
            public static final TagKey<Item> ROLLABLE_AXES = ItemTags.create(location(MOD_NS, "rollable/axes"));
            public static final TagKey<Item> ROLLABLE_TOOLS = ItemTags.create(location(MOD_NS, "rollable/tools"));
            public static final TagKey<Item> BLACKLIST = ItemTags.create(location(MOD_NS, "blacklist"));

            public static final TagKey<Item> C_BOWS = ItemTags.create(location("c", "bows"));
            public static final TagKey<Item> C_BOW = ItemTags.create(location("c", "bow"));
            public static final TagKey<Item> C_CROSSBOWS = ItemTags.create(location("c", "crossbows"));
            public static final TagKey<Item> C_CROSSBOW = ItemTags.create(location("c", "crossbow"));
            public static final TagKey<Item> C_RANGED_WEAPONS = ItemTags.create(location("c", "ranged_weapons"));
            public static final TagKey<Item> C_TOOLS_BOW = ItemTags.create(location("c", "tools/bow"));
            public static final TagKey<Item> C_TOOLS_CROSSBOW = ItemTags.create(location("c", "tools/crossbow"));
            public static final TagKey<Item> FORGE_BOWS = ItemTags.create(location("forge", "bows"));
            public static final TagKey<Item> FORGE_CROSSBOWS = ItemTags.create(location("forge", "crossbows"));
        }
    }

    public static ItemStack createGuideBook() {
        Item modonomiconItem = ForgeRegistries.ITEMS.getValue(location("modonomicon", "modonomicon"));
        if (modonomiconItem != null && modonomiconItem != Items.AIR) {
            ItemStack book = new ItemStack(modonomiconItem);
            CompoundTag tag = book.getOrCreateTag();
            tag.putString("modonomicon:book_id", "randomattributes:guide");
            return book;
        } else {
            ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
            CompoundTag tag = book.getOrCreateTag();
            tag.putString("title", "Random Attributes");
            tag.putString("author", "Ocle_42");
            ListTag pages = new ListTag();
            pages.add(net.minecraft.nbt.StringTag.valueOf(Component.Serializer.toJson(Component.literal("Install Modonomicon to view the full guide."))));
            tag.put("pages", pages);
            return book;
        }
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        CompoundTag data = player.getPersistentData();
        CompoundTag persistentNBT;
        if (data.contains(Player.PERSISTED_NBT_TAG)) {
            persistentNBT = data.getCompound(Player.PERSISTED_NBT_TAG);
        } else {
            persistentNBT = new CompoundTag();
            data.put(Player.PERSISTED_NBT_TAG, persistentNBT);
        }

        if (!persistentNBT.getBoolean("GivenAttributeGuide")) {
            ItemStack book = createGuideBook();
            if (!player.getInventory().add(book)) {
                player.drop(book, false);
            }
            persistentNBT.putBoolean("GivenAttributeGuide", true);
        }

        if (!persistentNBT.getBoolean("RandomAttributesWelcomed")) {
            persistentNBT.putBoolean("RandomAttributesWelcomed", true);
            Component discordLink = Component.translatable("message.randomattributes.discord_link")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.BLUE).withUnderlined(true)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/km2VpUfSf2")));
            player.sendSystemMessage(Component.translatable("message.randomattributes.welcome", discordLink).withStyle(ChatFormatting.YELLOW));
        }

        if (ModConfig.EXPERIMENTAL_REBALANCE.get() && !persistentNBT.getBoolean("RandomAttributesExperimentalWarned")) {
            persistentNBT.putBoolean("RandomAttributesExperimentalWarned", true);
            Component discordLink = Component.translatable("message.randomattributes.discord_link")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.BLUE).withUnderlined(true)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/km2VpUfSf2")));
            player.sendSystemMessage(Component.translatable("message.randomattributes.experimental_warning", discordLink).withStyle(ChatFormatting.RED));
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("randomattributes")
                .then(Commands.literal("guide")
                        .executes(context -> {
                            if (context.getSource().getEntity() instanceof Player player) {
                                ItemStack book = createGuideBook();
                                if (!player.getInventory().add(book)) player.drop(book, false);
                                context.getSource().sendSuccess(() -> Component.translatable("command.randomattributes.guide_given"), false);
                                return 1;
                            }
                            return 0;
                        })
                )
                .then(Commands.literal("add")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("attribute", ResourceLocationArgument.id())
                                .suggests((context, builder) -> {
                                    for (ResourceLocation loc : ForgeRegistries.ATTRIBUTES.getKeys()) {
                                        builder.suggest(loc.toString());
                                    }
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            ServerPlayer player = context.getSource().getPlayerOrException();
                                            ResourceLocation attrId = ResourceLocationArgument.getId(context, "attribute");
                                            double amount = DoubleArgumentType.getDouble(context, "amount");

                                            if (!ForgeRegistries.ATTRIBUTES.containsKey(attrId)) {
                                                context.getSource().sendFailure(Component.literal("Invalid attribute: " + attrId));
                                                return 0;
                                            }
                                            Attribute attr = ForgeRegistries.ATTRIBUTES.getValue(attrId);

                                            ItemStack stack = player.getMainHandItem();
                                            if (stack.isEmpty()) {
                                                context.getSource().sendFailure(Component.literal("You must hold an item."));
                                                return 0;
                                            }

                                            List<CompoundTag> list = OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST);
                                            if (list == null) list = new ArrayList<>();

                                            EquipmentSlot slotGroup = determineSlot(stack.getItem());
                                            AttributeModifier.Operation op = attr.getDefaultValue() == 0.0 ? AttributeModifier.Operation.ADDITION : AttributeModifier.Operation.MULTIPLY_TOTAL;

                                            CompoundTag modifier = OcleAttributeHelper.createModifierNbt(attr, amount, op, slotGroup);
                                            
                                            boolean found = false;
                                            for (int i = 0; i < list.size(); i++) {
                                                if (list.get(i).getString("attribute").equals(attrId.toString())) {
                                                    list.set(i, modifier);
                                                    found = true;
                                                    break;
                                                }
                                            }
                                            
                                            if (!found) list.add(modifier);

                                            OcleItemData.setCompoundList(stack, NBT_MODIFIERS_LIST, list);
                                            OcleItemData.setBoolean(stack, NBT_PROCESSED, true);

                                            context.getSource().sendSuccess(() -> Component.literal("Added " + amount + " of " + attrId + " to the held item."), true);
                                            return 1;
                                        })
                                )
                        )
                )
                .then(Commands.literal("level")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("level", com.mojang.brigadier.arguments.IntegerArgumentType.integer(-1000, 1000))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int targetLevel = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "level");
                                    ItemStack stack = player.getMainHandItem();
                                    if (stack.isEmpty() || !OcleItemData.getBoolean(stack, NBT_PROCESSED)) {
                                        context.getSource().sendFailure(Component.literal("You must hold a valid processed item."));
                                        return 0;
                                    }
                                    setItemLevel(stack, targetLevel);
                                    context.getSource().sendSuccess(() -> Component.literal("Set item level to " + targetLevel), true);
                                    return 1;
                                })
                        )
                )
                .then(Commands.literal("durability")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "amount");
                                    ItemStack stack = player.getMainHandItem();
                                    if (stack.isEmpty() || !stack.isDamageableItem()) {
                                        context.getSource().sendFailure(Component.literal("You must hold a damageable item."));
                                        return 0;
                                    }
                                    int maxDamage = stack.getMaxDamage();
                                    int finalNewDamage = Math.max(0, Math.min(maxDamage, maxDamage - amount));
                                    stack.setDamageValue(finalNewDamage);
                                    context.getSource().sendSuccess(() -> Component.literal("Set item durability to " + (maxDamage - finalNewDamage) + "/" + maxDamage), true);
                                    return 1;
                                })
                        )
                )
        );
    }

    public static void setItemLevel(ItemStack stack, int targetLevel) {
        if (!OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;
        int currentLevel = OcleItemData.getInt(stack, NBT_ITEM_LEVEL);
        if (currentLevel == targetLevel) return;
        List<CompoundTag> list = OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST);
        if (list == null) return;
        double multiplier = ModConfig.EXPERIMENTAL_REBALANCE.get() ? 1.08 : 1.15;
        if (targetLevel > currentLevel) {
            for (int i = 0; i < targetLevel - currentLevel; i++) {
                for (CompoundTag tag : list) {
                    double amount = tag.getDouble("amount");
                    if (amount > 0) amount *= multiplier;
                    else { amount /= multiplier; if (amount > -0.01) amount = 0.01; }
                    tag.putDouble("amount", amount);
                }
            }
        } else {
            for (int i = 0; i < currentLevel - targetLevel; i++) {
                for (CompoundTag tag : list) {
                    double amount = tag.getDouble("amount");
                    if (amount > 0) amount /= multiplier;
                    else { if (amount == 0.01) amount = -0.01; amount *= multiplier; }
                    tag.putDouble("amount", amount);
                }
            }
        }
        OcleItemData.setCompoundList(stack, NBT_MODIFIERS_LIST, list);
        OcleItemData.setInt(stack, NBT_ITEM_LEVEL, targetLevel);
        OcleItemData.setInt(stack, NBT_ITEM_XP, 0);
    }

    public static double getDiminishedAmount(ItemStack stack, ResourceLocation attrId, double originalAmount) {
        double amount = originalAmount;
        if (ModConfig.EXPERIMENTAL_REBALANCE.get()) {
            java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack);
            if (!enchantments.isEmpty()) {
                int conflictLevel = 0;
                String path = attrId.getPath();
                for (java.util.Map.Entry<net.minecraft.world.item.enchantment.Enchantment, Integer> entry : enchantments.entrySet()) {
                    ResourceLocation enchRl = ForgeRegistries.ENCHANTMENTS.getKey(entry.getKey());
                    String enchPath = enchRl != null ? enchRl.getPath() : "";
                    int lvl = entry.getValue();
                    for (String rule : ModConfig.MAGIC_CONFLICTS.get()) {
                        String[] parts = rule.split("=");
                        if (parts.length == 2 && path.contains(parts[0].trim())) {
                            for (String e : parts[1].split(",")) { if (enchPath.contains(e.trim())) conflictLevel += lvl; }
                        }
                    }
                }
                if (conflictLevel > 0) amount = amount > 0 ? amount / (1.0 + (conflictLevel * ModConfig.MAGIC_CONFLICT_PENALTY.get())) : amount * (1.0 + (conflictLevel * ModConfig.MAGIC_CONFLICT_PENALTY.get()));
            }
        }
        if (ModConfig.ENABLE_MATERIAL_FATIGUE.get() && stack.isDamageableItem() && stack.getMaxDamage() > 0 && stack.getDamageValue() > 0) {
            double durabilityPercent = (double) (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
            amount *= amount > 0 ? (0.3 + (0.7 * durabilityPercent)) : (1.0 + (1.0 - durabilityPercent));
        }
        return amount;
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack stack = event.getCrafting();
        if (shouldProcessItem(stack)) applyRandomAttributes(stack, Items.LAPIS_BLOCK, RANDOM);

        if (stack.hasTag()) {
            CompoundTag tag = stack.getTag();
            if (tag.contains("RandomAttributes_XP_Cost")) {
                int cost = tag.getInt("RandomAttributes_XP_Cost");
                tag.remove("RandomAttributes_XP_Cost");
                Player player = event.getEntity();
                if (!player.isCreative() && player.experienceLevel >= cost) {
                    player.giveExperienceLevels(-cost);
                }
            }
            if (tag.getBoolean("EchoShatterRisk")) {
                tag.remove("EchoShatterRisk");
                ModConfig.BalanceMode mode = ModConfig.BALANCE_MODE.get();
                if (ModConfig.ENABLE_ECHO_SHARD_SHATTER.get() && RANDOM.nextDouble() < mode.echoShatterChance) {
                    tag.putBoolean("ShatteredItem", true);
                    event.getEntity().playSound(SoundEvents.ITEM_BREAK, 1.0f, 1.0f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;

        ItemStack carried = player.containerMenu.getCarried();
        boolean changed = false;
        if (!carried.isEmpty() && clearSmithingResultMetadata(carried)) {
            changed = true;
        }
        if (!carried.isEmpty() && isShattered(carried)) {
            carried.setCount(0);
            changed = true;
        }

        double oxygen = player.getAttributeValue(ModAttributes.OXYGEN_BONUS.get());
        if (oxygen > 0 && player.getAirSupply() < player.getMaxAirSupply()) {
            if (RANDOM.nextDouble() < oxygen) {
                player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 1));
            }
        }

        net.minecraft.world.entity.ai.attributes.AttributeInstance forgeSwim = player.getAttribute(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get());
        if (forgeSwim != null) {
            UUID SWIM_UUID = UUID.fromString("73921384-5a21-4f12-8e31-638921df3482");
            AttributeModifier mod = forgeSwim.getModifier(SWIM_UUID);
            double customSwim = player.getAttributeValue(ModAttributes.SWIM_SPEED.get());
            
            if (customSwim != 0) {
                if (mod == null || mod.getAmount() != customSwim) {
                    forgeSwim.removeModifier(SWIM_UUID);
                    forgeSwim.addTransientModifier(new AttributeModifier(SWIM_UUID, "RandomAttributes Swim Speed", customSwim, AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            } else if (mod != null) {
                forgeSwim.removeModifier(SWIM_UUID);
            }
        }

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            if (clearSmithingResultMetadata(stack)) {
                changed = true;
            }
            if (isShattered(stack)) {
                stack.setCount(0);
                changed = true;
            } else if (shouldProcessItem(stack)) {
                int delay = OcleItemData.getInt(stack, "RandomAttrDelay");
                if (delay < 2) {
                    OcleItemData.setInt(stack, "RandomAttrDelay", delay + 1);
                } else {
                    OcleItemData.removeTag(stack, "RandomAttrDelay");
                    applyRandomAttributes(stack, Items.LAPIS_BLOCK, RANDOM);
                    changed = true;
                }
            }
        }
        
        if (changed && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
            serverPlayer.containerMenu.broadcastChanges();
            for (int i = 0; i < serverPlayer.getInventory().getContainerSize(); i++) {
                serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(-2, 0, i, serverPlayer.getInventory().getItem(i).copy()));
            }
            serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(-1, 0, -1, serverPlayer.containerMenu.getCarried().copy()));
        }
    }

    private static boolean isShattered(ItemStack stack) {
        return OcleItemData.getBoolean(stack, "ShatteredItem");
    }

    public static boolean canReforge(ItemStack stack) {
        return isEligibleItem(stack) && OcleItemData.getBoolean(stack, NBT_PROCESSED);
    }

    private static boolean shouldProcessItem(ItemStack stack) {
        return !stack.isEmpty() && isEligibleItem(stack) && !OcleItemData.getBoolean(stack, NBT_PROCESSED);
    }

    private static ResourceLocation location(String id) {
        return Objects.requireNonNull(ResourceLocation.tryParse(id));
    }

    private static ResourceLocation location(String namespace, String path) {
        return Objects.requireNonNull(ResourceLocation.tryBuild(namespace, path));
    }

    public static boolean applyCraftingResultAttributes(ItemStack stack) {
        if (!shouldProcessItem(stack)) return false;
        applyRandomAttributes(stack, Items.LAPIS_BLOCK, RANDOM);
        return OcleItemData.getBoolean(stack, NBT_PROCESSED);
    }

    public static boolean clearSmithingResultMetadata(ItemStack stack) {
        return clearSmithingMetadata(stack, true);
    }

    public static void clearSmithingResultMetadata(Player player) {
        clearSmithingResultMetadata(player.containerMenu.getCarried());
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            clearSmithingResultMetadata(player.getInventory().getItem(i));
        }
    }

    private static boolean clearSmithingMetadata(ItemStack stack, boolean includeExperienceCost) {
        if (!stack.hasTag()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return false;

        boolean changed = false;
        if (tag.contains(NBT_SMITHING_PREVIEW)) {
            tag.remove(NBT_SMITHING_PREVIEW);
            changed = true;
        }
        if (tag.contains(NBT_PREVIEW_CHANGED_ATTRIBUTES)) {
            tag.remove(NBT_PREVIEW_CHANGED_ATTRIBUTES);
            changed = true;
        }
        if (tag.contains(NBT_PREVIEW_OLD_MODIFIERS)) {
            tag.remove(NBT_PREVIEW_OLD_MODIFIERS);
            changed = true;
        }
        if (includeExperienceCost && tag.contains("RandomAttributes_XP_Cost")) {
            tag.remove("RandomAttributes_XP_Cost");
            changed = true;
        }
        if (changed && tag.isEmpty()) {
            stack.setTag(null);
        }
        return changed;
    }

    private static void applySmithingPreview(ItemStack output, ItemStack base, Player player) {
        if (player == null || output.isEmpty()) return;

        List<CompoundTag> previous = OcleItemData.getCompoundList(base, NBT_MODIFIERS_LIST);
        List<CompoundTag> updated = OcleItemData.getCompoundList(output, NBT_MODIFIERS_LIST);
        Map<String, CompoundTag> previousById = new HashMap<>();
        for (CompoundTag tag : previous) {
            previousById.put(tag.getString("attribute"), tag);
        }

        List<String> changed = new ArrayList<>();
        List<CompoundTag> previousChanged = new ArrayList<>();
        for (CompoundTag tag : updated) {
            String id = tag.getString("attribute");
            CompoundTag old = previousById.get(id);
            if (old == null) continue;

            AttributeModifier.Operation oldOp = parseOperation(old);
            AttributeModifier.Operation newOp = parseOperation(tag);
            if (Double.compare(old.getDouble("amount"), tag.getDouble("amount")) != 0 || oldOp != newOp) {
                changed.add(id);
                previousChanged.add(old.copy());
            }
        }

        OcleItemData.setBoolean(output, NBT_SMITHING_PREVIEW, true);
        if (changed.isEmpty()) {
            OcleItemData.removeTag(output, NBT_PREVIEW_CHANGED_ATTRIBUTES);
            OcleItemData.removeTag(output, NBT_PREVIEW_OLD_MODIFIERS);
        } else {
            OcleItemData.setStringList(output, NBT_PREVIEW_CHANGED_ATTRIBUTES, changed);
            OcleItemData.setCompoundList(output, NBT_PREVIEW_OLD_MODIFIERS, previousChanged);
        }
    }

    @SubscribeEvent
    public static void onMobSpawn(net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn event) {
        if (!ModConfig.ENABLE_ELITE_MOBS.get()) return;
        if (!(event.getEntity() instanceof net.minecraft.world.entity.monster.Monster monster)) return;
        if (monster.level().isClientSide()) return;

        if (RANDOM.nextDouble() < ModConfig.ELITE_MOB_CHANCE.get()) {
            boolean gaveAttributes = false;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack stack = monster.getItemBySlot(slot);
                if (isEligibleItem(stack) && !OcleItemData.getBoolean(stack, NBT_PROCESSED)) {
                    applyRandomAttributes(stack, Items.LAPIS_BLOCK, RANDOM);
                    setItemLevel(stack, RANDOM.nextInt(3) + 1);
                    monster.setDropChance(slot, 0.75f);
                    gaveAttributes = true;
                }
            }
            if (gaveAttributes) {
                monster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, -1, 0, false, false));
                monster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, -1, 0, false, false));
                monster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HEALTH_BOOST, -1, 1, false, false));
                monster.setHealth(monster.getMaxHealth());
            }
        }
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;

        for (CompoundTag modTag : OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST)) {
            ResourceLocation rl = ResourceLocation.tryParse(modTag.getString("attribute"));
            if (rl != null) {
                double original = modTag.getDouble("amount");
                double diminished = getDiminishedAmount(stack, rl, original);
                if (diminished != original) {
                    CompoundTag clone = modTag.copy();
                    clone.putDouble("amount", diminished);
                    OcleAttributeHelper.applyModifierFromNbt(event, clone);
                    continue;
                }
            }
            OcleAttributeHelper.applyModifierFromNbt(event, modTag);
        }
    }
    
    private static AttributeModifier.Operation parseOperation(CompoundTag tag) {
        try {
            if (tag.contains("operation", 8)) {
                String s = tag.getString("operation");
                if (s.isEmpty()) return AttributeModifier.Operation.fromValue(tag.getInt("Operation"));
                if (s.equals("ADD_VALUE")) return AttributeModifier.Operation.ADDITION;
                if (s.equals("ADD_MULTIPLIED_BASE")) return AttributeModifier.Operation.MULTIPLY_BASE;
                if (s.equals("ADD_MULTIPLIED_TOTAL")) return AttributeModifier.Operation.MULTIPLY_TOTAL;
                return AttributeModifier.Operation.valueOf(s);
            } else if (tag.contains("Operation", 99)) return AttributeModifier.Operation.fromValue(tag.getInt("Operation"));
            else if (tag.contains("operation", 99)) return AttributeModifier.Operation.fromValue(tag.getInt("operation"));
        } catch (Exception e) {}
        return AttributeModifier.Operation.ADDITION;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (!OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;

        List<CompoundTag> list = OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST);
        if (list.isEmpty()) return;
        List<Component> tooltip = event.getToolTip();
        boolean previewStack = OcleItemData.getBoolean(stack, NBT_SMITHING_PREVIEW);
        Set<String> previewChanged = previewStack
                ? new HashSet<>(OcleItemData.getStringList(stack, NBT_PREVIEW_CHANGED_ATTRIBUTES))
                : Collections.emptySet();
        Map<String, CompoundTag> previewPrevious = new HashMap<>();
        if (previewStack) {
            for (CompoundTag previous : OcleItemData.getCompoundList(stack, NBT_PREVIEW_OLD_MODIFIERS)) {
                previewPrevious.put(previous.getString("attribute"), previous);
            }
        }

        for (CompoundTag modTag : list) {
            ResourceLocation rl = ResourceLocation.tryParse(modTag.getString("attribute"));
            if (rl == null) continue;
            Attribute attr = ForgeRegistries.ATTRIBUTES.getValue(rl);
            if (attr == null) continue;

            double amount = modTag.getDouble("amount");
            amount = getDiminishedAmount(stack, rl, amount);
            AttributeModifier.Operation op = parseOperation(modTag);
            
            double vanillaValue = amount;
            if (op == AttributeModifier.Operation.MULTIPLY_BASE || op == AttributeModifier.Operation.MULTIPLY_TOTAL) {
                vanillaValue = amount * 100.0;
            } else if (rl.toString().equals("minecraft:knockback_resistance")) {
                vanillaValue = amount * 10.0;
            }
            
            String attrName = Component.translatable(attr.getDescriptionId()).getString();
            String numStr = FORMAT.format(Math.abs(vanillaValue));
            boolean isCustomAttr = rl.getNamespace().equals(MOD_NS) || rl.getNamespace().equals("puffish_attributes");
            
            Iterator<Component> iterator = tooltip.iterator();
            while (iterator.hasNext()) {
                String text = iterator.next().getString();
                if (text.contains(attrName)) {
                    if (isCustomAttr) iterator.remove();
                    else if (text.contains(numStr) && (text.contains("+") || text.contains("-"))) { iterator.remove(); break; }
                }
            }
        }

        tooltip.add(Component.empty());
        if (OcleItemData.getBoolean(stack, NBT_CURSED)) {
            tooltip.add(Component.literal("☠ ").withStyle(ChatFormatting.DARK_RED)
                .append(Component.translatable("tooltip.randomattributes.cursed").withStyle(ChatFormatting.RED)));
        }

        int level = OcleItemData.getInt(stack, NBT_ITEM_LEVEL);
        int xp = OcleItemData.getInt(stack, NBT_ITEM_XP);
        int xpPerLevel = getRequiredXp(stack, level);
        tooltip.add(Component.literal("⭐ ").withStyle(ChatFormatting.GOLD)
            .append(Component.translatable("tooltip.randomattributes.level", level, xp, xpPerLevel).withStyle(ChatFormatting.YELLOW)));

        if (ModConfig.EXPERIMENTAL_REBALANCE.get() && !net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack).isEmpty()) {
            tooltip.add(Component.literal(" ⚖ ").withStyle(ChatFormatting.DARK_PURPLE)
                    .append(Component.translatable("tooltip.randomattributes.enchant_burden").withStyle(ChatFormatting.LIGHT_PURPLE)));
        }
        if (ModConfig.ENABLE_MATERIAL_FATIGUE.get() && stack.isDamageableItem() && stack.getDamageValue() > 0) {
            double durabilityPercent = (double) (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
            int eff = (int) Math.round((0.3 + 0.7 * durabilityPercent) * 100);
            tooltip.add(Component.literal(" \u303D ").withStyle(ChatFormatting.DARK_AQUA)
                    .append(Component.translatable("tooltip.randomattributes.material_fatigue", eff).withStyle(ChatFormatting.AQUA)));
        }

        if (net.minecraftforge.fml.loading.FMLEnvironment.dist != net.minecraftforge.api.distmarker.Dist.CLIENT) {
            return;
        }

        if (com.ocle_42.randomattribute.client.RandomAttributesKeyMappings.isRevealKeyDown()) {
            tooltip.add(Component.translatable("tooltip.randomattributes.header").withStyle(ChatFormatting.GRAY));

            for (CompoundTag modTag : list) {
                ResourceLocation rl = ResourceLocation.tryParse(modTag.getString("attribute"));
                if (rl == null) continue;
                Attribute attr = ForgeRegistries.ATTRIBUTES.getValue(rl);
                if (attr == null) continue;

                double amount = modTag.getDouble("amount");
                amount = getDiminishedAmount(stack, rl, amount);
                AttributeModifier.Operation op = parseOperation(modTag);
                
                boolean isFractional = false;
                if (rl.getNamespace().equals(MOD_NS)) {
                    isFractional = true;
                } else {
                    String name = rl.getPath().toLowerCase();
                    if (name.contains("chance") || name.contains("luck") || name.contains("steal") || name.contains("resistance") || name.contains("suppression") || name.contains("discount") || name.contains("stealth") || name.contains("experience")) {
                        isFractional = true;
                    }
                }

                boolean isPercentage = op == AttributeModifier.Operation.MULTIPLY_BASE || op == AttributeModifier.Operation.MULTIPLY_TOTAL || isFractional;
                boolean changedPreviewValue = previewChanged.contains(rl.toString());
                CompoundTag previousModifier = previewPrevious.get(rl.toString());
                boolean exclusiveAttribute = isNetherStarExclusiveAttribute(rl);
                String valStr = formatSignedValue(amount, isPercentage);

                MutableComponent line = Component.literal(exclusiveAttribute ? " ✦ " : " ◇ ")
                        .withStyle(exclusiveAttribute ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY)
                        .append(exclusiveAttribute
                                ? rainbowText(Component.translatable(attr.getDescriptionId()).getString())
                                : Component.translatable(attr.getDescriptionId())
                                        .withStyle(changedPreviewValue ? ChatFormatting.AQUA : vanillaAttributeColor(amount)));

                if (changedPreviewValue && previousModifier != null) {
                    double previousAmount = getDiminishedAmount(stack, rl, previousModifier.getDouble("amount"));
                    String previousValStr = formatSignedValue(previousAmount, isPercentage);
                    double deltaAmount = amount - previousAmount;
                    String deltaStr = formatSignedValue(deltaAmount, isPercentage);
                    ChatFormatting deltaColor = deltaAmount > 0 ? ChatFormatting.GREEN : deltaAmount < 0 ? ChatFormatting.RED : ChatFormatting.GRAY;

                    line.append(Component.literal(" " + previousValStr).withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(" -> ").withStyle(ChatFormatting.DARK_AQUA))
                            .append(Component.literal(valStr).withStyle(ChatFormatting.AQUA))
                            .append(Component.literal(" (").withStyle(ChatFormatting.DARK_AQUA))
                            .append(Component.literal(deltaStr).withStyle(deltaColor))
                            .append(Component.literal(")").withStyle(ChatFormatting.DARK_AQUA));
                } else {
                    ChatFormatting color = exclusiveAttribute ? ChatFormatting.GOLD : vanillaAttributeColor(amount);
                    line.append(Component.literal(" " + valStr).withStyle(color));
                }

                tooltip.add(line);
            }

            int maxSlots = OcleItemData.getInt(stack, NBT_MAX_SLOTS);
            if (maxSlots == 0) maxSlots = getDefaultSlots(stack);
            int emptySlots = maxSlots - countRegularModifiers(list);
            
            for (int i = 0; i < emptySlots; i++) {
                tooltip.add(Component.literal(" ◇ ").withStyle(ChatFormatting.DARK_GRAY)
                        .append(Component.translatable("tooltip.randomattributes.empty_slot").withStyle(ChatFormatting.GRAY)));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.randomattributes.reveal_prompt",
                    com.ocle_42.randomattribute.client.RandomAttributesKeyMappings.revealKeyName())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static ChatFormatting vanillaAttributeColor(double amount) {
        return amount >= 0 ? ChatFormatting.BLUE : ChatFormatting.RED;
    }

    private static String formatSignedValue(double amount, boolean percentage) {
        double displayed = percentage ? amount * 100.0 : amount;
        return (displayed > 0 ? "+" : "") + FORMAT.format(displayed) + (percentage ? "%" : "");
    }

    private static MutableComponent rainbowText(String text) {
        MutableComponent component = Component.empty();
        int offset = (int) ((System.currentTimeMillis() / 120L) % RAINBOW_COLORS.length);
        for (int i = 0; i < text.length(); i++) {
            String character = text.substring(i, i + 1);
            if (Character.isWhitespace(text.charAt(i))) {
                component.append(Component.literal(character));
            } else {
                component.append(Component.literal(character).withStyle(RAINBOW_COLORS[(i + offset) % RAINBOW_COLORS.length]));
            }
        }
        return component;
    }

    private static boolean isNetherStarExclusiveAttribute(ResourceLocation attributeId) {
        if (attributeId == null || !attributeId.getNamespace().equals(MOD_NS)) return false;
        return switch (attributeId.getPath()) {
            case "thorns", "fall_resistance", "executioner", "frost_strike",
                    "first_strike", "cleave", "midas_strike", "ender_interference" -> true;
            default -> false;
        };
    }

    public static boolean shouldShowExclusiveRainbowGlint(ItemStack stack) {
        return ModConfig.ENABLE_EXCLUSIVE_RAINBOW_GLINT.get() && hasNetherStarExclusiveAttribute(stack);
    }

    private static boolean hasNetherStarExclusiveAttribute(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (CompoundTag modifier : OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST)) {
            if (isNetherStarExclusiveAttribute(ResourceLocation.tryParse(modifier.getString("attribute")))) {
                return true;
            }
        }
        return false;
    }

    private static int countRegularModifiers(List<CompoundTag> modifiers) {
        int count = 0;
        for (CompoundTag modifier : modifiers) {
            if (!isNetherStarExclusiveAttribute(ResourceLocation.tryParse(modifier.getString("attribute")))) {
                count++;
            }
        }
        return count;
    }

    public static boolean isCatalyst(ItemStack stack) {
        Item item = stack.getItem();
        return CATALYSTS.contains(item) || item == Items.DRAGON_BREATH || item == Items.IRON_BLOCK || item == Items.FERMENTED_SPIDER_EYE;
    }

    public static ItemStack processSmithingReforge(ItemStack left, ItemStack right) {
        return processSmithingReforge(left, right, null);
    }

    public static ItemStack processSmithingReforge(ItemStack left, ItemStack right, Player player) {
        if (left.isEmpty() || right.isEmpty()) return ItemStack.EMPTY;
        if (OcleItemData.getBoolean(left, NBT_CURSED)) return ItemStack.EMPTY;

        ModConfig.BalanceMode mode = ModConfig.BALANCE_MODE.get();
        ItemStack result = ItemStack.EMPTY;
        int cost = 0;

        if (right.getItem() == Items.FERMENTED_SPIDER_EYE && canReforge(left)) {
            result = left.copy();
            OcleItemData.setBoolean(result, NBT_CURSED, true);
            OcleItemData.removeTag(result, NBT_MODIFIERS_LIST);
            OcleItemData.removeTag(result, NBT_ITEM_LEVEL);
            OcleItemData.removeTag(result, NBT_ITEM_XP);
            long seed = OcleItemData.getInt(left, NBT_NEXT_REFORGE_SEED);
            if (seed == 0) seed = left.hashCode();
            generateCursedAttributes(result, new Random(seed));
            cost = mode.cursedCost;
        } else if (right.getItem() == Items.IRON_BLOCK && canReforge(left)) {
            result = left.copy();
            OcleItemData.removeTag(result, NBT_MODIFIERS_LIST);
            OcleItemData.removeTag(result, NBT_REFORGE_COUNT);
            OcleItemData.removeTag(result, NBT_REFORGE_COST);
            OcleItemData.removeTag(result, NBT_NEXT_REFORGE_SEED);
            OcleItemData.removeTag(result, NBT_ITEM_LEVEL);
            OcleItemData.removeTag(result, NBT_ITEM_XP);
            OcleItemData.setBoolean(result, NBT_PROCESSED, true);
            if (ModConfig.EXPERIMENTAL_REBALANCE.get()) {
                int currentMax = OcleItemData.getInt(result, NBT_MAX_SLOTS);
                if (currentMax == 0) currentMax = getDefaultSlots(result);
                if (currentMax > 1) OcleItemData.setInt(result, NBT_MAX_SLOTS, currentMax - 1);
            }
            cost = mode.cleanseCost;
        } else if (right.getItem() == Items.DRAGON_BREATH && isEligibleItem(left)) {
            result = left.copy();
            int currentMax = OcleItemData.getInt(result, NBT_MAX_SLOTS);
            if (currentMax == 0) currentMax = getDefaultSlots(result);
            if (currentMax < 5) {
                OcleItemData.setInt(result, NBT_MAX_SLOTS, currentMax + 1);
                cost = mode.awakenCost;
            } else {
                return ItemStack.EMPTY;
            }
        } else if (CATALYSTS.contains(right.getItem()) && canReforge(left)) {
            if (right.getItem() == Items.ECHO_SHARD) {
                List<CompoundTag> list = OcleItemData.getCompoundList(left, NBT_MODIFIERS_LIST);
                int max = OcleItemData.getInt(left, NBT_MAX_SLOTS);
                if (max == 0) max = getDefaultSlots(left);
                if (list != null && list.size() >= max) return ItemStack.EMPTY;
            }
            result = left.copy();
            int reforgeCount = OcleItemData.getInt(left, NBT_REFORGE_COUNT);
            int maxCost = ModConfig.EXPERIMENTAL_REBALANCE.get() ? mode.maxReforgeCost * 3 : mode.maxReforgeCost;
            int currentCost = OcleItemData.getInt(left, NBT_REFORGE_COST) != 0 ? OcleItemData.getInt(left, NBT_REFORGE_COST) : Math.min(maxCost, mode.baseReforgeCost + (reforgeCount * mode.reforgeCostIncrement));
            long seed = OcleItemData.getInt(left, NBT_NEXT_REFORGE_SEED);
            if (seed == 0) seed = (long) left.hashCode() * 31L + reforgeCount;
            Random seededRandom = new Random(seed);
            int nextCostAddition;
            if (right.getItem() == Items.NETHER_STAR) {
                List<CompoundTag> existing = OcleItemData.getCompoundList(left, NBT_MODIFIERS_LIST);
                if (existing.isEmpty()) return ItemStack.EMPTY;

                List<CompoundTag> rerolled = new ArrayList<>();
                EquipmentSlot slotGroup = determineSlot(result.getItem());
                for (CompoundTag tag : existing) {
                    ResourceLocation attrId = ResourceLocation.tryParse(tag.getString("attribute"));
                    if (isNetherStarExclusiveAttribute(attrId)) continue;

                    Attribute attr = attrId == null ? null : ForgeRegistries.ATTRIBUTES.getValue(attrId);
                    if (attr != null) {
                        rerolled.add(createRandomModifier(attr, slotGroup, seededRandom, mode));
                    }
                }
                if (rerolled.isEmpty()) return ItemStack.EMPTY;

                boolean gainedExclusive = tryAddNetherStarExclusiveAttribute(result, rerolled, slotGroup, seededRandom);
                OcleItemData.setCompoundList(result, NBT_MODIFIERS_LIST, rerolled);
                OcleItemData.setBoolean(result, NBT_PROCESSED, true);
                currentCost = gainedExclusive ? NETHER_STAR_EXCLUSIVE_COST : maxCost;
                nextCostAddition = 0;
                OcleItemData.setBoolean(result, "NetherStarReroll", true);
            } else {
                OcleItemData.removeTag(result, NBT_PROCESSED);
                if (right.getItem() != Items.ECHO_SHARD) {
                    OcleItemData.removeTag(result, NBT_ITEM_LEVEL);
                    OcleItemData.removeTag(result, NBT_ITEM_XP);
                }

                nextCostAddition = right.getItem() == Items.ECHO_SHARD ? mode.echoCostAddition : Math.max(1, mode.reforgeCostIncrement - 1 + seededRandom.nextInt(3));
                if (ModConfig.EXPERIMENTAL_REBALANCE.get()) nextCostAddition = Math.max(1, (int)(nextCostAddition * 1.5));
                if (right.getItem() == Items.ECHO_SHARD) OcleItemData.setBoolean(result, "EchoShatterRisk", true);
                applyRandomAttributes(result, right.getItem(), seededRandom);
            }
            OcleItemData.setInt(result, NBT_REFORGE_COUNT, reforgeCount + 1);
            OcleItemData.setInt(result, NBT_REFORGE_COST, Math.min(maxCost, currentCost + nextCostAddition));
            OcleItemData.setInt(result, NBT_NEXT_REFORGE_SEED, (int)seededRandom.nextLong());
            cost = currentCost;
        }
        if (!result.isEmpty() && cost > 0) {
            CompoundTag tag = result.getOrCreateTag();
            tag.putInt("RandomAttributes_XP_Cost", cost);
        }
        if (!result.isEmpty()) applySmithingPreview(result, left, player);
        return result;
    }

    public static boolean isEligibleItem(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Tags.Items.BLACKLIST)) return false;
        
        ResourceLocation regName = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (regName != null && ModConfig.ITEM_BLACKLIST.get().contains(regName.toString())) return false;

        if (stack.isEdible() || stack.getItem() instanceof PotionItem) return false;

        if (stack.is(Tags.Items.ROLLABLE_ARMOR) || stack.is(Tags.Items.ROLLABLE_WEAPONS) || stack.is(Tags.Items.ROLLABLE_AXES) || stack.is(Tags.Items.ROLLABLE_TOOLS)) return true;

        Item item = stack.getItem();
        if (item instanceof ArmorItem || item instanceof TieredItem || item instanceof ShieldItem || item instanceof ProjectileWeaponItem || item instanceof TridentItem) return true;

        if (regName != null) {
            String nameStr = regName.toString();
            if (ModConfig.EXTRA_ARMOR.get().contains(nameStr) || ModConfig.EXTRA_WEAPONS.get().contains(nameStr) || ModConfig.EXTRA_AXES.get().contains(nameStr) || ModConfig.EXTRA_TOOLS.get().contains(nameStr)) return true;
        }
        return false;
    }

    public static void generateCursedAttributes(ItemStack stack, Random randomToUse) {
        ModConfig.BalanceMode mode = ModConfig.BALANCE_MODE.get();
        EquipmentSlot slot = determineSlot(stack.getItem());
        List<Attribute> pool = getFilteredAttributes(stack);
        if (pool.size() < 2) return;
        
        Collections.shuffle(pool, randomToUse);
        List<CompoundTag> newModifiers = new ArrayList<>();

        double posMult = mode.cursePositiveMult;
        double negMult = mode.curseNegativeMult;
        if (ModConfig.EXPERIMENTAL_REBALANCE.get()) {
            posMult *= 1.2;
            negMult *= 1.5;
        }

        newModifiers.add(createSpecificModifier(pool.get(0), slot, randomToUse, posMult));
        newModifiers.add(createSpecificModifier(pool.get(1), slot, randomToUse, -negMult));

        OcleItemData.setCompoundList(stack, NBT_MODIFIERS_LIST, newModifiers);
        OcleItemData.setBoolean(stack, NBT_PROCESSED, true);
    }

    private static CompoundTag createSpecificModifier(Attribute attr, EquipmentSlot slot, Random randomToUse, double multiplier) {
        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        
        boolean isFractional = false;
        if (key != null) {
            if (key.getNamespace().equals(MOD_NS)) isFractional = true;
            else {
                String name = key.getPath().toLowerCase();
                if (name.contains("chance") || name.contains("luck") || name.contains("steal") || name.contains("resistance") || name.contains("suppression") || name.contains("discount") || name.contains("stealth") || name.contains("experience")) {
                    isFractional = true;
                }
            }
        }

        double value;
        if (key != null && key.getPath().equals("experience_boost")) {
            value = 0.15 * Math.signum(multiplier);
        } else {
            double minAmt = 0.01;
            double customMax = ModConfig.CUSTOM_MAX_ATTRIBUTE.get();
            double maxAmt = customMax > 0 ? customMax : 0.23;
            double raw = minAmt + randomToUse.nextDouble() * (maxAmt - minAmt);
            if (randomToUse.nextBoolean()) raw = -raw;
            double rounded = Math.round(raw * 10000.0) / 10000.0;
            value = Math.abs(rounded) * multiplier;
        }

        AttributeModifier.Operation op;
        double finalValue;
        if (attr.getDefaultValue() == 0.0) {
            op = AttributeModifier.Operation.ADDITION;
            if (isFractional) finalValue = Math.round(value * 10000.0) / 10000.0;
            else finalValue = Math.round(value * 10000.0) / 100.0;
        } else {
            op = AttributeModifier.Operation.MULTIPLY_TOTAL;
            finalValue = Math.round(value * 10000.0) / 10000.0;
        }

        return OcleAttributeHelper.createModifierNbt(attr, finalValue, op, slot);
    }

    private static CompoundTag createRandomModifier(Attribute attr, EquipmentSlot slot, Random randomToUse, ModConfig.BalanceMode mode) {
        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        boolean isFractional = isFractionalAttribute(key);
        double baseValue;

        if (key != null && key.getPath().equals("experience_boost")) {
            double minBoost = 0.01;
            double maxBoost = 0.10;
            double raw = minBoost + randomToUse.nextDouble() * (maxBoost - minBoost);
            if (randomToUse.nextDouble() < mode.negativeChance) raw = -raw;
            baseValue = Math.round(raw * 10000.0) / 10000.0;
        } else {
            baseValue = randomAmountClamped(randomToUse, mode);
        }

        AttributeModifier.Operation op;
        double finalValue;
        if (attr.getDefaultValue() == 0.0) {
            op = AttributeModifier.Operation.ADDITION;
            finalValue = isFractional ? Math.round(baseValue * 10000.0) / 10000.0 : Math.round(baseValue * 10000.0) / 100.0;
        } else {
            op = AttributeModifier.Operation.MULTIPLY_TOTAL;
            finalValue = Math.round(baseValue * 10000.0) / 10000.0;
        }

        return OcleAttributeHelper.createModifierNbt(attr, finalValue, op, slot);
    }

    private static boolean tryAddNetherStarExclusiveAttribute(ItemStack stack, List<CompoundTag> modifiers, EquipmentSlot slotGroup, Random randomToUse) {
        double chance = ModConfig.NETHER_STAR_EXCLUSIVE_CHANCE.get();
        if (chance <= 0.0 || randomToUse.nextDouble() >= chance) return false;

        List<Attribute> pool = getFilteredNetherStarExclusiveAttributes(stack);
        if (pool.isEmpty()) return false;

        Attribute selected = pool.get(randomToUse.nextInt(pool.size()));
        modifiers.add(createSpecificModifier(selected, slotGroup, randomToUse, 1.0));
        return true;
    }

    private static List<Attribute> getFilteredNetherStarExclusiveAttributes(ItemStack stack) {
        List<Attribute> filtered = new ArrayList<>();
        for (java.util.function.Supplier<Attribute> supplier : NETHER_STAR_EXCLUSIVE_ATTRIBUTES) {
            Attribute attribute = supplier.get();
            if (isNetherStarExclusiveAttributeValidForItem(attribute, stack)) {
                filtered.add(attribute);
            }
        }
        return filtered;
    }

    private static boolean isNetherStarExclusiveAttributeValidForItem(Attribute attr, ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        if (key == null) return false;

        String name = key.getPath().toLowerCase();
        Item item = stack.getItem();
        boolean isArmor = stack.is(Tags.Items.ROLLABLE_ARMOR) || item instanceof ArmorItem || item instanceof ShieldItem;
        boolean isAxe = stack.is(Tags.Items.ROLLABLE_AXES) || item instanceof AxeItem;
        boolean isWeapon = stack.is(Tags.Items.ROLLABLE_WEAPONS) || item instanceof SwordItem || item instanceof TridentItem;
        boolean isTool = stack.is(Tags.Items.ROLLABLE_TOOLS) || item instanceof DiggerItem;
        boolean isRanged = item instanceof ProjectileWeaponItem
                || stack.is(Tags.Items.C_BOWS) || stack.is(Tags.Items.C_BOW)
                || stack.is(Tags.Items.C_CROSSBOWS) || stack.is(Tags.Items.C_CROSSBOW)
                || stack.is(Tags.Items.FORGE_BOWS) || stack.is(Tags.Items.FORGE_CROSSBOWS)
                || stack.is(Tags.Items.C_RANGED_WEAPONS) || stack.is(Tags.Items.C_TOOLS_BOW) || stack.is(Tags.Items.C_TOOLS_CROSSBOW);

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        if (itemId != null) {
            String itemName = itemId.toString();
            if (ModConfig.EXTRA_ARMOR.get().contains(itemName)) isArmor = true;
            if (ModConfig.EXTRA_AXES.get().contains(itemName)) isAxe = true;
            if (ModConfig.EXTRA_WEAPONS.get().contains(itemName)) isWeapon = true;
            if (ModConfig.EXTRA_TOOLS.get().contains(itemName)) isTool = true;
        }

        if (isArmor) return containsAny(name, "thorns", "fall_resistance", "ender_interference");
        if (isRanged) return containsAny(name, "executioner", "frost_strike", "first_strike", "midas_strike");
        if (isWeapon || isAxe) return containsAny(name, "executioner", "frost_strike", "first_strike", "cleave", "midas_strike");
        if (isTool) return containsAny(name, "executioner", "frost_strike", "first_strike", "midas_strike");
        return true;
    }

    private static boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) return true;
        }
        return false;
    }

    private static boolean isFractionalAttribute(ResourceLocation key) {
        if (key == null) return false;
        if (key.getNamespace().equals(MOD_NS)) return true;
        String name = key.getPath().toLowerCase();
        return name.contains("chance") || name.contains("luck") || name.contains("steal")
                || name.contains("resistance") || name.contains("suppression")
                || name.contains("discount") || name.contains("stealth")
                || name.contains("experience");
    }

    public static void applyRandomAttributes(ItemStack stack, Item catalyst, Random randomToUse) {
        ModConfig.BalanceMode mode = ModConfig.BALANCE_MODE.get();
        if (OcleItemData.getBoolean(stack, NBT_PROCESSED)) return;

        List<Attribute> availableAttributes = getFilteredAttributes(stack);
        if (availableAttributes.isEmpty()) return;

        int maxSlots = OcleItemData.getInt(stack, NBT_MAX_SLOTS);
        if (maxSlots == 0) maxSlots = getDefaultSlots(stack);
        int attributeCount = catalyst == Items.ECHO_SHARD ? maxSlots : randomToUse.nextInt(maxSlots) + 1;

        List<CompoundTag> newModifiers = new ArrayList<>();
        List<Attribute> availablePool = new ArrayList<>(availableAttributes);

        if (catalyst == Items.ECHO_SHARD) {
            List<CompoundTag> existing = OcleItemData.getCompoundList(stack, NBT_MODIFIERS_LIST);
            if (existing != null) {
                newModifiers.addAll(existing);
                for (CompoundTag tag : existing) {
                    String attrId = tag.getString("attribute");
                    availablePool.removeIf(a -> {
                        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(a);
                        return key != null && key.toString().equals(attrId);
                    });
                }
            }
            attributeCount = maxSlots - newModifiers.size();
            if (attributeCount <= 0) return;
        }

        List<Attribute> selected = new ArrayList<>();

        for (int i = 0; i < Math.min(attributeCount, availablePool.size()); i++) {
            if (availablePool.isEmpty()) break;
            int totalWeight = 0;
            for (Attribute a : availablePool) totalWeight += getWeight(a, catalyst);

            int r = randomToUse.nextInt(totalWeight);
            int currentWeight = 0;
            Attribute chosen = null;
            for (Attribute a : availablePool) {
                currentWeight += getWeight(a, catalyst);
                if (r < currentWeight) { chosen = a; break; }
            }
            if (chosen != null) {
                selected.add(chosen);
                availablePool.remove(chosen);
            }
        }

        EquipmentSlot slotGroup = determineSlot(stack.getItem());
        int currentLevel = OcleItemData.getInt(stack, NBT_ITEM_LEVEL);

        for (Attribute attr : selected) {
            double baseValue;
            ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
            
            boolean isFractional = false;
            if (key != null) {
                if (key.getNamespace().equals(MOD_NS)) isFractional = true;
                else {
                    String name = key.getPath().toLowerCase();
                    if (name.contains("chance") || name.contains("luck") || name.contains("steal") || name.contains("resistance") || name.contains("suppression") || name.contains("discount") || name.contains("stealth") || name.contains("experience")) {
                        isFractional = true;
                    }
                }
            }

            if (key != null && key.getPath().equals("experience_boost")) {
                double minBoost = 0.01;
                double maxBoost = 0.10;
                double raw = minBoost + randomToUse.nextDouble() * (maxBoost - minBoost);
                if (randomToUse.nextDouble() < mode.negativeChance) raw = -raw;
                baseValue = Math.round(raw * 10000.0) / 10000.0;
            } else {
                baseValue = randomAmountClamped(randomToUse, mode);
            }

            if (currentLevel > 0) {
                for (int lvl = 0; lvl < currentLevel; lvl++) {
                    if (baseValue > 0) {
                        baseValue *= 1.15;
                    } else {
                        baseValue /= 1.15;
                    }
                }
            }

            double finalValue;
            AttributeModifier.Operation op;
            if (attr.getDefaultValue() == 0.0) {
                op = AttributeModifier.Operation.ADDITION;
                if (isFractional) finalValue = Math.round(baseValue * 10000.0) / 10000.0;
                else finalValue = Math.round(baseValue * 10000.0) / 100.0;
            } else {
                op = AttributeModifier.Operation.MULTIPLY_TOTAL;
                finalValue = Math.round(baseValue * 10000.0) / 10000.0;
            }

            newModifiers.add(OcleAttributeHelper.createModifierNbt(attr, finalValue, op, slotGroup));
        }

        OcleItemData.setCompoundList(stack, NBT_MODIFIERS_LIST, newModifiers);
        OcleItemData.setBoolean(stack, NBT_PROCESSED, true);
        
        if (OcleItemData.getInt(stack, NBT_REFORGE_COST) == 0) OcleItemData.setInt(stack, NBT_REFORGE_COST, 5);
        if (OcleItemData.getInt(stack, NBT_NEXT_REFORGE_SEED) == 0) OcleItemData.setInt(stack, NBT_NEXT_REFORGE_SEED, (int)randomToUse.nextLong());
    }

    private static List<Attribute> CACHED_PUFFISH_ATTRIBUTES = null;
    private static List<Attribute> getFilteredAttributes(ItemStack stack) {
        List<Attribute> allAttributes = new ArrayList<>(Arrays.asList(
            Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE,
            Attributes.ATTACK_SPEED, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS,
            Attributes.KNOCKBACK_RESISTANCE, Attributes.LUCK
        ));
        for (var attr : ModAttributes.ATTRIBUTES.getEntries()) allAttributes.add(attr.get());

        if (CACHED_PUFFISH_ATTRIBUTES == null) {
            CACHED_PUFFISH_ATTRIBUTES = new ArrayList<>();
            for (Attribute attr : ForgeRegistries.ATTRIBUTES.getValues()) {
                ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
                if (key != null && key.getNamespace().equals("puffish_attributes")) CACHED_PUFFISH_ATTRIBUTES.add(attr);
            }
        }
        allAttributes.addAll(CACHED_PUFFISH_ATTRIBUTES);

        List<Attribute> filtered = new ArrayList<>();
        for (Attribute attr : allAttributes) {
            if (attr == ModAttributes.THORNS.get() || attr == ModAttributes.FALL_RESISTANCE.get() || attr == ModAttributes.EXECUTIONER.get() || attr == ModAttributes.FROST_STRIKE.get() || attr == ModAttributes.FIRST_STRIKE.get() || attr == ModAttributes.CLEAVE.get() || attr == ModAttributes.MIDAS_STRIKE.get() || attr == ModAttributes.ENDER_INTERFERENCE.get()) continue;
            if (isAttributeValidForItem(attr, stack)) filtered.add(attr);
        }
        return filtered;
    }

    private static boolean isAttributeValidForItem(Attribute attr, ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        if (key == null) return false;
        String ns = key.getNamespace();
        String name = key.getPath().toLowerCase();

        if (name.contains("durability") && !stack.isDamageableItem()) {
            return false;
        }

        if (ns.equals("puffish_attributes")) return true;

        String itemRegName = ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath().toLowerCase();
        boolean isTrident = stack.getItem() instanceof net.minecraft.world.item.TridentItem || itemRegName.contains("trident") || itemRegName.contains("spear") || itemRegName.contains("halberd") || itemRegName.contains("lance");
        boolean isRangedWeapon = stack.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem
                              || stack.is(Tags.Items.C_BOWS) || stack.is(Tags.Items.C_BOW) 
                              || stack.is(Tags.Items.C_CROSSBOWS) || stack.is(Tags.Items.C_CROSSBOW) 
                              || stack.is(Tags.Items.FORGE_BOWS) || stack.is(Tags.Items.FORGE_CROSSBOWS)
                              || stack.is(Tags.Items.C_RANGED_WEAPONS) || stack.is(Tags.Items.C_TOOLS_BOW) || stack.is(Tags.Items.C_TOOLS_CROSSBOW);

        if (isTrident) {
            return name.contains("attack_damage") || name.contains("attack_speed") || name.contains("projectile_damage") || name.contains("projectile_speed")
                    || name.contains("durability") || name.contains("entity_interaction_range") || name.contains("experience")
                    || name.contains("critical_strike_chance") || name.contains("life_steal") || name.contains("armor_penetration")
                    || name.contains("venomous_strike") || name.contains("luck") || name.contains("item_magnet");
        }
        
        if (isRangedWeapon) {
            return name.contains("projectile_damage") || name.contains("projectile_speed") || name.contains("draw_speed") || name.contains("durability")
                    || name.contains("experience") || name.contains("venomous_strike") || name.contains("luck") || name.contains("item_magnet");
        }

        boolean isArmor = stack.is(Tags.Items.ROLLABLE_ARMOR) || stack.getItem() instanceof ArmorItem || stack.getItem() instanceof ShieldItem;
        boolean isAxe = stack.is(Tags.Items.ROLLABLE_AXES) || stack.getItem() instanceof AxeItem;
        boolean isWeapon = stack.is(Tags.Items.ROLLABLE_WEAPONS) || stack.getItem() instanceof SwordItem || stack.getItem() instanceof TridentItem;
        boolean isTool = stack.is(Tags.Items.ROLLABLE_TOOLS) || stack.getItem() instanceof DiggerItem;

        if (ForgeRegistries.ITEMS.getKey(stack.getItem()) != null) {
            String nameStr = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            if (ModConfig.EXTRA_ARMOR.get().contains(nameStr)) isArmor = true;
            if (ModConfig.EXTRA_AXES.get().contains(nameStr)) isAxe = true;
            if (ModConfig.EXTRA_WEAPONS.get().contains(nameStr)) isWeapon = true;
            if (ModConfig.EXTRA_TOOLS.get().contains(nameStr)) isTool = true;
        }

        if (isArmor) {
            boolean isShield = stack.getItem() instanceof ShieldItem;
            return name.contains("armor") || name.contains("health") || name.contains("movement_speed")
                    || name.contains("knockback") || name.contains("luck") || name.contains("experience")
                    || name.contains("water") || name.contains("oxygen") || name.contains("swim") || name.contains("magic_resistance")
                    || name.contains("healing_bonus") || name.contains("fire_suppression") || name.contains("trade_discount")
                    || name.contains("stealth") || name.contains("metabolism") || name.contains("item_magnet")
                    || name.contains("dodge") || (isShield && name.contains("cooldown"));
        }
        if (isAxe) {
            return name.contains("attack_damage") || name.contains("attack_speed")
                    || name.contains("mining_speed") || name.contains("durability")
                    || name.contains("luck") || name.contains("experience")
                    || name.contains("critical_strike_chance") || name.contains("life_steal") || name.contains("armor_penetration")
                    || name.contains("venomous_strike") || name.contains("auto_smelt_chance");
        }
        if (isWeapon) {
            return name.contains("attack_damage") || name.contains("attack_speed")
                    || name.contains("durability") || name.contains("experience")
                    || name.contains("critical_strike_chance") || name.contains("life_steal") || name.contains("armor_penetration")
                    || name.contains("venomous_strike") || name.contains("luck") || name.contains("item_magnet");
        }
        if (isTool) {
            return name.contains("mining_speed") || name.contains("durability")
                    || name.contains("luck") || name.contains("experience")
                    || name.contains("auto_smelt_chance") || name.contains("item_magnet");
        }
        return false;
    }

    private static int getWeight(Attribute attr, Item catalyst) {
        if (catalyst == Items.LAPIS_BLOCK) return 1;
        ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attr);
        if (key == null) return 1;
        String name = key.getPath().toLowerCase();

        if (catalyst == Items.MAGMA_CREAM) { if (name.contains("attack_damage") || name.contains("attack_speed") || name.contains("armor_penetration") || name.contains("fire_suppression")) return 30; }
        if (catalyst == Items.GHAST_TEAR) { if (name.contains("health") || name.contains("armor") || name.contains("knockback") || name.contains("healing_bonus") || name.contains("critical")) return 30; }
        if (catalyst == Items.PHANTOM_MEMBRANE) { if (name.contains("movement_speed") || name.contains("stealth") || name.contains("metabolism") || name.contains("dodge") || name.contains("cooldown")) return 30; }
        if (catalyst == Items.EMERALD) { if (name.contains("luck") || name.contains("trade_discount") || name.contains("item_magnet") || name.contains("experience") || name.contains("durability")) return 30; }
        if (catalyst == Items.AMETHYST_SHARD) { if (name.contains("projectile") || name.contains("magic_resistance") || name.contains("life_steal") || name.contains("venomous") || name.contains("draw_speed") || name.contains("cooldown")) return 30; }
        if (catalyst == Items.REDSTONE_BLOCK) { if (name.contains("mining_speed") || name.contains("auto_smelt")) return 30; }
        if (catalyst == Items.PRISMARINE_SHARD) { if (name.contains("water") || name.contains("oxygen") || name.contains("swim")) return 30; }
        return 1;
    }

    private static EquipmentSlot determineSlot(Item item) {
        if (item instanceof ArmorItem armorItem) return armorItem.getEquipmentSlot();
        if (item instanceof ShieldItem) return EquipmentSlot.OFFHAND;
        return EquipmentSlot.MAINHAND;
    }

    private static double randomAmountClamped(Random randomToUse, ModConfig.BalanceMode mode) {
        double customMax = ModConfig.CUSTOM_MAX_ATTRIBUTE.get();
        double max = customMax > 0 ? customMax : mode.maxAttribute;
        double raw = mode.minAttribute + randomToUse.nextDouble() * (Math.max(mode.minAttribute, max) - mode.minAttribute);
        double negChance = ModConfig.EXPERIMENTAL_REBALANCE.get() ? Math.min(0.5, mode.negativeChance * 1.2) : mode.negativeChance;
        if (randomToUse.nextDouble() < negChance) raw = -raw;
        return Math.round(raw * 10000.0) / 10000.0;
    }

    public static int getDefaultSlots(ItemStack stack) {
        int max = OcleItemData.getInt(stack, NBT_MAX_SLOTS);
        if (max > 0) return max;

        Item item = stack.getItem();
        if (item instanceof TieredItem tiered) {
            int level = estimateTierLevel(tiered.getTier());
            if (level <= 0) return 1; 
            if (level == 1) return 2; 
            if (level <= 3) return 3; 
            return 4; 
        } else if (item instanceof ArmorItem armor) {
            float toughness = armor.getMaterial().getToughness();
            if (toughness >= 3.0f) return 4; // Незерит и сильная модовая броня
            if (toughness > 0.0f) return 3; // Алмаз
            
            int maxDam = stack.getMaxDamage();
            if (maxDam > 0) {
                if (maxDam < 120) return 1; // Кожа, Золото
                if (maxDam < 300) return 2; // Кольчуга, Железо
                return 3;
            }
            return 2;
        } else if (item instanceof TridentItem) return 4;
        else if (item instanceof ProjectileWeaponItem) return stack.getMaxDamage() > 300 ? 4 : 3;
        else if (item instanceof ShieldItem) return stack.getMaxDamage() > 300 ? 3 : 2;
        
        net.minecraft.world.item.Rarity rarity = stack.getRarity();
        if (rarity == net.minecraft.world.item.Rarity.EPIC) return 4;
        else if (rarity == net.minecraft.world.item.Rarity.RARE) return 3;

        return 3; // Луки, Арбалеты, Щиты и нестандартное оружие
    }

    private static int estimateTierLevel(Tier tier) {
        if (tier == Tiers.WOOD || tier == Tiers.GOLD) return 0;
        if (tier == Tiers.STONE) return 1;
        if (tier == Tiers.IRON) return 2;
        if (tier == Tiers.DIAMOND) return 3;
        if (tier == Tiers.NETHERITE) return 4;

        if (net.minecraftforge.common.TierSortingRegistry.isTierSorted(tier)) {
            return net.minecraftforge.common.TierSortingRegistry.getTiersLowerThan(tier).size();
        }

        int uses = tier.getUses();
        if (uses <= Tiers.WOOD.getUses()) return 0;
        if (uses <= Tiers.STONE.getUses()) return 1;
        if (uses <= Tiers.IRON.getUses()) return 2;
        if (uses <= Tiers.DIAMOND.getUses()) return 3;
        return 4;
    }

    public static int getRequiredXp(ItemStack stack, int currentLevel) {
        int base = ModConfig.XP_PER_LEVEL.get();
        if (!ModConfig.EXPERIMENTAL_REBALANCE.get()) return base;
        
        int maxSlots = OcleItemData.getInt(stack, NBT_MAX_SLOTS);
        if (maxSlots == 0) maxSlots = getDefaultSlots(stack);
        double slotPenalty = 1.0 + Math.max(0, maxSlots - 1) * 0.15;
        
        double enchantPenalty = 1.0;
        java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack);
        if (!enchantments.isEmpty()) {
            int totalEnchantLevels = 0;
            boolean hasMending = false;
            for (java.util.Map.Entry<net.minecraft.world.item.enchantment.Enchantment, Integer> entry : enchantments.entrySet()) {
                totalEnchantLevels += entry.getValue();
                ResourceLocation enchRl = ForgeRegistries.ENCHANTMENTS.getKey(entry.getKey());
                if (enchRl != null && enchRl.getPath().equals("mending")) hasMending = true;
            }
            enchantPenalty += (totalEnchantLevels * 0.05); // +5% за уровень чар
            if (hasMending) enchantPenalty += 0.20; // +20% за Починку
        }
        return (int) (base * slotPenalty * enchantPenalty * Math.pow(1.15, currentLevel));
    }

    public static class RandomizeLootModifier extends net.minecraftforge.common.loot.LootModifier {
        public static final com.mojang.serialization.Codec<RandomizeLootModifier> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(inst ->
            codecStart(inst).apply(inst, RandomizeLootModifier::new)
        );
        public RandomizeLootModifier(net.minecraft.world.level.storage.loot.predicates.LootItemCondition[] conditionsIn) { super(conditionsIn); }
        @Override
        protected it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> doApply(it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> generatedLoot, net.minecraft.world.level.storage.loot.LootContext context) {
            if (context.hasParam(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN) && !context.hasParam(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE)) {
                ResourceLocation queriedLootTableId = context.getQueriedLootTableId();
                if (queriedLootTableId != null) {
                    String path = queriedLootTableId.getPath().toLowerCase();
                    if (path.startsWith("chests/") && !path.contains("village") && !path.contains("mineshaft") && !path.contains("end_city") && !path.contains("end_ship") && !path.contains("shipwreck") && !path.contains("underwater_ruin")) {
                        double chance = path.contains("ruined_portal") ? 0.015 : 0.01;
                        if (RANDOM.nextDouble() < chance) generatedLoot.add(new ItemStack(REFORGE_TEMPLATE.get()));
                    }
                }
            }
            if (!ModConfig.ENABLE_LOOT_GENERATION.get()) return generatedLoot;
            double chance = ModConfig.LOOT_CHANCE.get();
            int distanceLevel = 0;
            if (ModConfig.ENABLE_DISTANCE_SCALING.get()) {
                net.minecraft.world.phys.Vec3 origin = context.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
                if (origin != null) distanceLevel = (int) (Math.sqrt(origin.x * origin.x + origin.z * origin.z) / 2500.0);
            }
            for (ItemStack stack : generatedLoot) {
                if (isEligibleItem(stack) && !OcleItemData.getBoolean(stack, NBT_PROCESSED)) {
                    if (RANDOM.nextDouble() < chance) {
                        applyRandomAttributes(stack, Items.LAPIS_BLOCK, RANDOM);
                        if (distanceLevel > 0) setItemLevel(stack, Math.min(distanceLevel, ModConfig.MAX_ITEM_LEVEL.get()));
                    }
                }
            }
            return generatedLoot;
        }
        @Override
        public com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier> codec() { return CODEC; }
    }
}
