package com.huanghuang.rsintegration.crafting.service;

import com.huanghuang.rsintegration.crafting.ScaledIngredientSpec;
import com.huanghuang.rsintegration.crafting.consumption.InputConsumption;
import com.huanghuang.rsintegration.crafting.model.StackKey;
import com.huanghuang.rsintegration.crafting.planning.model.ImmutableRecipeGraph.IngredientRef;
import com.huanghuang.rsintegration.crafting.planning.model.ImmutableRecipeGraph.MaterialRef;
import com.huanghuang.rsintegration.testutil.BootstrapTest;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookingStock1192Test extends BootstrapTest {
    private final MaterialRef sand = new MaterialRef(new ResourceLocation("minecraft:sand"), "");
    private final IngredientRef input = new IngredientRef(List.of(sand), 1);
    private final ScaledIngredientSpec batch = new ScaledIngredientSpec(
            Ingredient.of(Items.SAND), 8L, InputConsumption.consumed());

    @Test void sufficientExactStock() {
        assertTrue(RequestRootCapture.hasCookingStock(batch, input, Map.of(StackKey.plain(Items.SAND), 8L)));
    }

    @Test void missingStockKeepsRecursiveSearch() {
        assertFalse(RequestRootCapture.hasCookingStock(batch, input, Map.of()));
        assertFalse(RequestRootCapture.hasCookingStock(batch, input, Map.of(StackKey.plain(Items.SAND), 7L)));
    }

    @Test void noMixingSimilarIngredients() {
        var red = new MaterialRef(new ResourceLocation("minecraft:red_sand"), "");
        var variant = new IngredientRef(List.of(red), 1);
        assertFalse(RequestRootCapture.hasCookingStock(batch, variant, Map.of(StackKey.plain(Items.RED_SAND), 20L)));
    }

    @Test void noSubstitutionForTaggedStock() {
        var tagged = new IngredientRef(List.of(new MaterialRef(sand.resourceId(), "{grade:1}")), 1);
        assertFalse(RequestRootCapture.hasCookingStock(batch, tagged, Map.of(StackKey.plain(Items.SAND), 20L)));
    }

    @Test void projectedCountMustAlsoBeMet() {
        var larger = new IngredientRef(List.of(sand), 10);
        assertFalse(RequestRootCapture.hasCookingStock(batch, larger, Map.of(StackKey.plain(Items.SAND), 9L)));
    }
}
