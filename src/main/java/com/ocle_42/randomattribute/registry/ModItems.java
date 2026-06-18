package com.ocle_42.randomattribute.registry;

import com.ocle_42.randomattribute.RandomAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@SuppressWarnings({"all", "null"})
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RandomAttributes.MODID);

    public static final RegistryObject<Item> REFORGE_TEMPLATE = ITEMS.register("reforge_template", () ->
            new SmithingTemplateItem(
                    Component.translatable("item.randomattributes.reforge_template.applies_to").withStyle(ChatFormatting.BLUE),
                    Component.translatable("item.randomattributes.reforge_template.ingredients").withStyle(ChatFormatting.BLUE),
                    Component.translatable("item.randomattributes.reforge_template.title").withStyle(ChatFormatting.GRAY),
                    Component.translatable("item.randomattributes.reforge_template.base_slot_description"),
                    Component.translatable("item.randomattributes.reforge_template.additions_slot_description"),
                    createBaseIcons(),
                    createAddIcons()
            )
    );

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private static List<ResourceLocation> createBaseIcons() {
        return Arrays.asList(
                location("item/empty_armor_slot_helmet"),
                location("item/empty_armor_slot_chestplate"),
                location("item/empty_armor_slot_leggings"),
                location("item/empty_armor_slot_boots"),
                location("item/empty_slot_sword"),
                location("item/empty_slot_pickaxe"),
                location("item/empty_slot_axe"),
                location("item/empty_slot_hoe"),
                location("item/empty_slot_shovel")
        );
    }

    private static List<ResourceLocation> createAddIcons() {
        return Arrays.asList(
                location("item/empty_slot_lapis_lazuli"),
                location("item/empty_slot_amethyst_shard"),
                location("item/empty_slot_emerald")
        );
    }

    private static ResourceLocation location(String id) {
        return Objects.requireNonNull(ResourceLocation.tryParse(id));
    }
}
