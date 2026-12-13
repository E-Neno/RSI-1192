package com.huanghuang.rsintegration.api;

import javax.annotation.Nonnull;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.ApiStatus;

/**
 * Accessor interface for UpgradeRecipe / SmithingTrimRecipe that exposes
 * template, base, and addition fields directly.
 * <p>
 * Lives OUTSIDE the mixin package so non-mixin code can safely {@code instanceof}-check
 * against it without triggering Mixin's illegal-reference guard.
 */
@ApiStatus.Internal
public interface ISmithingRecipeAccessor {
    @Nonnull
    default Ingredient rsi$getTemplate() { return Ingredient.EMPTY; }
    @Nonnull
    Ingredient rsi$getBase();
    @Nonnull
    Ingredient rsi$getAddition();
}
