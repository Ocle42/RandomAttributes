package com.ocle_42.randomattribute.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.jetbrains.annotations.NotNull;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@SuppressWarnings({"all", "null", "unchecked"})
@JeiPlugin
public class RandomAttributesJeiPlugin implements IModPlugin {
    
    @Override
    public ResourceLocation getPluginUid() {
        return location("randomattributes:jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(new ItemStack(RandomAttributeUtil.REFORGE_TEMPLATE.get()), VanillaTypes.ITEM_STACK, Component.translatable("item.randomattributes.reforge_template.desc"));
        registration.addIngredientInfo(new ItemStack(Items.LAPIS_BLOCK), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.lapis"));
        registration.addIngredientInfo(new ItemStack(Items.MAGMA_CREAM), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.magma"));
        registration.addIngredientInfo(new ItemStack(Items.GHAST_TEAR), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.ghast"));
        registration.addIngredientInfo(new ItemStack(Items.PHANTOM_MEMBRANE), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.phantom"));
        registration.addIngredientInfo(new ItemStack(Items.EMERALD), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.emerald"));
        registration.addIngredientInfo(new ItemStack(Items.AMETHYST_SHARD), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.amethyst"));
        registration.addIngredientInfo(new ItemStack(Items.REDSTONE_BLOCK), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.redstone"));
        registration.addIngredientInfo(new ItemStack(Items.PRISMARINE_SHARD), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.prismarine"));
        
        registration.addIngredientInfo(new ItemStack(Items.FERMENTED_SPIDER_EYE), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.spider_eye"));
        registration.addIngredientInfo(new ItemStack(Items.IRON_BLOCK), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.iron_block"));
        registration.addIngredientInfo(new ItemStack(Items.DRAGON_BREATH), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.dragon_breath"));
        registration.addIngredientInfo(new ItemStack(Items.ECHO_SHARD), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.echo_shard"));
        registration.addIngredientInfo(new ItemStack(Items.NETHER_STAR), VanillaTypes.ITEM_STACK, Component.translatable("jei.randomattributes.info.nether_star"));

        List<SmithingRecipe> recipes = new ArrayList<>();
        Ingredient template = Ingredient.of(RandomAttributeUtil.REFORGE_TEMPLATE.get());
        
        Ingredient allGear = Ingredient.of(Items.DIAMOND_SWORD, Items.IRON_CHESTPLATE, Items.GOLDEN_PICKAXE, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.SHIELD, Items.DIAMOND_AXE);
        Ingredient combatGear = Ingredient.of(Items.DIAMOND_SWORD, Items.TRIDENT, Items.NETHERITE_AXE);
        Ingredient armorGear = Ingredient.of(Items.IRON_CHESTPLATE, Items.DIAMOND_HELMET, Items.NETHERITE_BOOTS);
        Ingredient magicGear = Ingredient.of(Items.BOW, Items.CROSSBOW, Items.TRIDENT);
        Ingredient tools = Ingredient.of(Items.GOLDEN_PICKAXE, Items.IRON_SHOVEL, Items.DIAMOND_HOE);

        recipes.add(createRecipe("lapis", template, allGear, Items.LAPIS_BLOCK, Items.DIAMOND_SWORD, "jei.randomattributes.random_reforge", "jei.randomattributes.desc.random"));
        recipes.add(createRecipe("magma", template, combatGear, Items.MAGMA_CREAM, Items.NETHERITE_SWORD, "jei.randomattributes.combat_reforge", "jei.randomattributes.desc.combat"));
        recipes.add(createRecipe("ghast", template, armorGear, Items.GHAST_TEAR, Items.DIAMOND_CHESTPLATE, "jei.randomattributes.defense_reforge", "jei.randomattributes.desc.defense"));
        recipes.add(createRecipe("phantom", template, armorGear, Items.PHANTOM_MEMBRANE, Items.LEATHER_BOOTS, "jei.randomattributes.agility_reforge", "jei.randomattributes.desc.agility"));
        recipes.add(createRecipe("emerald", template, allGear, Items.EMERALD, Items.GOLDEN_HELMET, "jei.randomattributes.utility_reforge", "jei.randomattributes.desc.utility"));
        recipes.add(createRecipe("amethyst", template, magicGear, Items.AMETHYST_SHARD, Items.BOW, "jei.randomattributes.magic_reforge", "jei.randomattributes.desc.magic"));
        recipes.add(createRecipe("redstone", template, tools, Items.REDSTONE_BLOCK, Items.IRON_PICKAXE, "jei.randomattributes.mining_reforge", "jei.randomattributes.desc.mining"));
        recipes.add(createRecipe("prismarine", template, armorGear, Items.PRISMARINE_SHARD, Items.TURTLE_HELMET, "jei.randomattributes.aquatic_reforge", "jei.randomattributes.desc.aquatic"));
        
        recipes.add(createRecipe("spider_eye", template, allGear, Items.FERMENTED_SPIDER_EYE, Items.DIAMOND_SWORD, "jei.randomattributes.cursed_sacrifice", "jei.randomattributes.desc.cursed", true));
        recipes.add(createRecipe("iron_block", template, allGear, Items.IRON_BLOCK, Items.DIAMOND_SWORD, "jei.randomattributes.cleansed_item", "jei.randomattributes.desc.cleansed"));
        recipes.add(createRecipe("dragon_breath", template, allGear, Items.DRAGON_BREATH, Items.DIAMOND_PICKAXE, "jei.randomattributes.awakened_item", "jei.randomattributes.desc.awakened"));
        recipes.add(createRecipe("echo_shard", template, allGear, Items.ECHO_SHARD, Items.DIAMOND_SWORD, "jei.randomattributes.echo_forged", "jei.randomattributes.desc.echo"));
        recipes.add(createRecipe("nether_star", template, allGear, Items.NETHER_STAR, Items.NETHERITE_SWORD, "jei.randomattributes.reroll_values", "jei.randomattributes.desc.nether_star"));

        registration.addRecipes(RecipeTypes.SMITHING, recipes);
    }

    private SmithingRecipe createRecipe(String id, Ingredient template, Ingredient base, Item addition, Item outputItem, String nameKey, String descKey) {
        return createRecipe(id, template, base, addition, outputItem, nameKey, descKey, false);
    }

    private SmithingRecipe createRecipe(String id, Ingredient template, Ingredient base, Item addition, Item outputItem, String nameKey, String descKey, boolean isCursed) {
        ItemStack result = new ItemStack(outputItem);
        result.setHoverName(Component.translatable(nameKey).withStyle(net.minecraft.ChatFormatting.GOLD));
        
        CompoundTag tag = result.getOrCreateTag();
        tag.putBoolean("ProcessedAttributes", true);
        tag.putInt("RandomAttributes_XP_Cost", 5);
        if (isCursed) {
            tag.putBoolean("CursedItem", true);
            tag.putInt("RandomAttributes_XP_Cost", 30);
        }
        
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.translatable(descKey).withStyle(net.minecraft.ChatFormatting.GRAY))));
        
        CompoundTag display = new CompoundTag();
        display.put("Lore", lore);
        tag.put("display", display);
        
        return new SmithingTransformRecipe(
            location("randomattributes:jei_" + id),
            template,
            base,
            Ingredient.of(addition),
            result
        );
    }

    private static ResourceLocation location(String id) {
        return Objects.requireNonNull(ResourceLocation.tryParse(id));
    }
}
