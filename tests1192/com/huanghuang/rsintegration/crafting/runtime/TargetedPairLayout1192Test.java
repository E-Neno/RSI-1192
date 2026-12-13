package com.huanghuang.rsintegration.crafting.runtime;

import com.huanghuang.rsintegration.crafting.consumption.IngredientSpec;
import com.huanghuang.rsintegration.testutil.BootstrapTest;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TargetedPairLayout1192Test extends BootstrapTest {
    private static final ResourceLocation ID = new ResourceLocation("quark", "tweaks/crafting/slab_to_block");

    @Test
    void occupiedHorizontalPairUsesVerticalSlotsAndMapsItsRemainders() {
        var inventory = List.of(new ItemStack(Items.OAK_SLAB, 2));
        var prepared = prepare(inventory, 3, new ItemStack(Items.OAK_PLANKS), true);
        assertNotNull(prepared);
        assertEquals(2, inventory.get(0).getCount());
        assertEquals(2, prepared.remainders().size());
        assertTrue(prepared.remainders().get(0).isEmpty());
        assertTrue(prepared.remainders().get(1).is(Items.STICK));
        assertTrue(prepared.output().is(Items.OAK_PLANKS));
        prepared.debit(inventory);
        assertTrue(inventory.get(0).isEmpty());
    }

    @Test
    void canUseDiagonalWhenBothAdjacentLayoutsAreTaken() {
        var inventory = List.of(new ItemStack(Items.OAK_SLAB), new ItemStack(Items.OAK_SLAB));
        var prepared = prepare(inventory, 4, new ItemStack(Items.OAK_PLANKS), true);
        assertNotNull(prepared);
        assertTrue(prepared.remainders().get(1).is(Items.STICK));
        prepared.debit(inventory);
        assertTrue(inventory.stream().allMatch(ItemStack::isEmpty));
    }

    @Test
    void allConflictsWrongOutputAndNonOptInFailWithoutDebit() {
        var inventory = List.of(new ItemStack(Items.OAK_SLAB, 2));
        assertNull(prepare(inventory, -1, new ItemStack(Items.OAK_PLANKS), true));
        assertNull(prepare(inventory, 3, new ItemStack(Items.OAK_LOG), true));
        assertNull(prepare(inventory, 3, ItemStack.EMPTY, true));
        assertNull(prepare(inventory, 3, new ItemStack(Items.OAK_PLANKS), false));
        assertEquals(2, inventory.get(0).getCount());
    }

    private TargetedCraftExecution.Prepared prepare(List<ItemStack> inventory, int allowed,
                                                    ItemStack output, boolean reposition) {
        var level = mock(ServerLevel.class);
        var player = mock(ServerPlayer.class);
        when(player.getLevel()).thenReturn(level);
        var recipe = mock(CraftingRecipe.class);
        when(recipe.matches(any(CraftingContainer.class), eq(level))).thenAnswer(call -> {
            CraftingContainer grid = call.getArgument(0);
            return allowed > 0 && grid.getItem(0).is(Items.OAK_SLAB)
                    && grid.getItem(allowed).is(Items.OAK_SLAB)
                    && grid.getItem(1).isEmpty();
        });
        when(recipe.assemble(any(CraftingContainer.class))).thenReturn(output);
        when(recipe.getRemainingItems(any(CraftingContainer.class))).thenAnswer(call -> {
            CraftingContainer grid = call.getArgument(0);
            var remainders = NonNullList.withSize(9, ItemStack.EMPTY);
            if (allowed > 0 && grid.getItem(allowed).is(Items.OAK_SLAB)) {
                remainders.set(allowed, new ItemStack(Items.STICK));
            }
            return remainders;
        });
        var spec = new IngredientSpec(Ingredient.of(Items.OAK_SLAB), 1);
        return TargetedCraftExecution.prepare(recipe, List.of(spec, spec), ID, inventory,
                player, new ItemStack(Items.OAK_PLANKS), reposition, ignored -> fail("missing input"));
    }
}
