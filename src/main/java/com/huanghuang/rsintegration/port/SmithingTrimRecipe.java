package com.huanghuang.rsintegration.port;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public interface SmithingTrimRecipe extends Recipe<Container> {
    boolean isBaseIngredient(ItemStack stack);
    boolean isTemplateIngredient(ItemStack stack);
    boolean isAdditionIngredient(ItemStack stack);
}
