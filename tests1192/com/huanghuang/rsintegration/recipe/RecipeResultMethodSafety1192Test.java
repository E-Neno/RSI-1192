package com.huanghuang.rsintegration.recipe;

import com.huanghuang.rsintegration.testutil.BootstrapTest;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeResultMethodSafety1192Test extends BootstrapTest {
    private static final ResourceLocation ID = new ResourceLocation("rsi_test", "dedicated_result");

    // Unlike a development class with a field named "result", production SRG
    // won't accidentally return the right answer via the structural fallback.
    private interface SrgRecipe {
        ItemStack m_8042_();
        ItemStack m_8043_();
    }

    private interface WrongShape {
        ItemStack getToastSymbol();
        ItemStack getResultItem(RegistryAccess access);
        default ItemStack m_8043_() { return ItemStack.EMPTY; }
    }

    private static final class UnsafeRecipe extends ShapedRecipe {
        UnsafeRecipe() {
            super(ID, "", 1, 1, input(), new ItemStack(Items.STICK));
        }

        @Override public ItemStack getResultItem() { return clientResult(); }

        private ItemStack clientResult() {
            throw new AssertionError(net.minecraft.client.Minecraft.class);
        }
    }

    private static final class SafeRecipe extends ShapedRecipe {
        SafeRecipe() {
            super(ID, "", 1, 1, input(), new ItemStack(Items.STICK));
        }

        @Override public ItemStack getToastSymbol() {
            throw new AssertionError(net.minecraft.client.Minecraft.class);
        }
    }

    private static NonNullList<Ingredient> input() {
        return NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.OAK_PLANKS));
    }

    @AfterEach void resetSafetyCache() {
        RecipeResultMethodSafety.clear();
    }

    @Test void exactlyMatchesBothGetterNamesButNotOtherItemStackMethods() throws Exception {
        assertEquals(Recipe.class.getDeclaredMethod("getResultItem"),
                RecipeResultMethodSafety.findRecipeContractMethod(Recipe.class));
        assertEquals(SrgRecipe.class.getDeclaredMethod("m_8043_"),
                RecipeResultMethodSafety.findRecipeContractMethod(SrgRecipe.class));
        assertNull(RecipeResultMethodSafety.findRecipeContractMethod(WrongShape.class));
    }

    @Test void realShapedGetterIsAllowedAndReturnsACopyOnDedicatedServer() {
        var recipe = new ShapedRecipe(ID, "", 1, 1, input(), new ItemStack(Items.STICK, 4));
        assertTrue(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(recipe.getClass()));
        var output = ModRecipeHandlers.tryGetCraftingResultItem(recipe, RegistryAccess.BUILTIN.get(), true);
        assertTrue(output.is(Items.STICK));
        assertEquals(4, output.getCount());
        assertNotSame(recipe.getResultItem(), output);
    }

    @Test void realShapelessGetterIsAllowedOnDedicatedServer() {
        var recipe = new ShapelessRecipe(ID, "", new ItemStack(Items.CRAFTING_TABLE), input());
        assertTrue(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(recipe.getClass()));
        var output = ModRecipeHandlers.tryGetCraftingResultItem(recipe, RegistryAccess.BUILTIN.get(), true);
        assertTrue(output.is(Items.CRAFTING_TABLE));
    }

    @Test void inheritedGetterIsAllowedDespiteUnrelatedClientOnlyToast() {
        assertTrue(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(SafeRecipe.class));
    }

    @Test void rejectsClientOnlyDependencyInAResultHelper() {
        assertFalse(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(UnsafeRecipe.class));
        assertDoesNotThrow(() -> ModRecipeHandlers.tryGetCraftingResultItem(
                new UnsafeRecipe(), RegistryAccess.BUILTIN.get(), true));
    }

    @Test void aRuntimeFailureStillBlocksTheClassUntilCacheClear() {
        assertTrue(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(ShapedRecipe.class));
        RecipeResultMethodSafety.markUnsafe(ShapedRecipe.class);
        assertFalse(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(ShapedRecipe.class));
        RecipeResultMethodSafety.clear();
        assertTrue(RecipeResultMethodSafety.mayInvokeOnDedicatedServer(ShapedRecipe.class));
    }
}
