package com.ocle_42.randomattribute.recipe;

import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import javax.annotation.Nonnull;

@SuppressWarnings({"all", "null", "unchecked"})
public class ReforgeSmithingRecipe implements SmithingRecipe {
    private final ResourceLocation id;

    public ReforgeSmithingRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public boolean isTemplateIngredient(@Nonnull ItemStack pStack) {
        return pStack.getItem() == RandomAttributeUtil.REFORGE_TEMPLATE.get();
    }

    @Override
    public boolean isBaseIngredient(@Nonnull ItemStack pStack) {
        return RandomAttributeUtil.isEligibleItem(pStack);
    }

    @Override
    public boolean isAdditionIngredient(@Nonnull ItemStack pStack) {
        return RandomAttributeUtil.isCatalyst(pStack);
    }

    @Override
    public boolean matches(@Nonnull Container pContainer, @Nonnull Level pLevel) {
        return isTemplateIngredient(pContainer.getItem(0)) && !RandomAttributeUtil.processSmithingReforge(pContainer.getItem(1), pContainer.getItem(2)).isEmpty();
    }

    @Override
    public @Nonnull ItemStack assemble(@Nonnull Container pContainer, @Nonnull RegistryAccess pRegistryAccess) {
        ItemStack base = pContainer.getItem(1);
        ItemStack catalyst = pContainer.getItem(2);
        return RandomAttributeUtil.processSmithingReforge(base, catalyst);
    }

    @Override
    public @Nonnull ItemStack getResultItem(@Nonnull RegistryAccess pRegistryAccess) {
        return new ItemStack(RandomAttributeUtil.REFORGE_TEMPLATE.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @Nonnull net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> getIngredients() {
        net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> list = net.minecraft.core.NonNullList.create();
        list.add(net.minecraft.world.item.crafting.Ingredient.of(RandomAttributeUtil.REFORGE_TEMPLATE.get()));
        return list;
    }

    @Override
    public @Nonnull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @Nonnull RecipeSerializer<?> getSerializer() {
        return RandomAttributeUtil.REFORGE_SERIALIZER.get();
    }

    @Override
    public @Nonnull RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }
}
