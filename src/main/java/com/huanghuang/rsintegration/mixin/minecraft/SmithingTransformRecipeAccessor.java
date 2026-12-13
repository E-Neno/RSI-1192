package com.huanghuang.rsintegration.mixin.minecraft;

import com.huanghuang.rsintegration.api.ISmithingRecipeAccessor;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.world.item.crafting.UpgradeRecipe;

@Mixin(UpgradeRecipe.class)
interface SmithingTransformRecipeAccessor extends ISmithingRecipeAccessor {
    
    @Accessor("base")     @Override Ingredient rsi$getBase();
    @Accessor("addition") @Override Ingredient rsi$getAddition();
}
