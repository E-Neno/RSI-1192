package com.huanghuang.rsintegration.crafting.runtime;
import com.huanghuang.rsintegration.crafting.matcher.IngredientMatcher;

import com.huanghuang.rsintegration.core.RsiCore;
import com.huanghuang.rsintegration.crafting.consumption.IngredientSpec;
import com.huanghuang.rsintegration.crafting.consumption.RecipeConsumption;
import com.huanghuang.rsintegration.crafting.recipe.CraftingGridLayout;
import com.huanghuang.rsintegration.crafting.recipe.ops.CraftingGridOperations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 目标产物决定材料的逻辑配方执行辅助。
 *
 * <p>Quark 台阶转方块这类共享 {@code CustomRecipe} 在规划图里有明确目标产物，
 * 但执行时从 recipe ID 重新解析配方会丢失目标。这里先分配一轮材料，验证
 * 同一份材料能够组装目标后才扣料。</p>
 */
public final class TargetedCraftExecution {
    private TargetedCraftExecution() {}

    private static final int[] ALTERNATE_SECOND_SLOTS = {3, 4, 2, 6, 5, 7, 8};

    public record Prepared(ItemStack[] consumed, ItemStack output, List<ItemStack> remainders,
                    Map<Integer, Integer> debits) {
        public void debit(List<ItemStack> inventory) {
            debits.forEach((slot, count) -> inventory.get(slot).shrink(count));
        }
    }

    @Nullable
    public static Prepared prepare(
            CraftingRecipe recipe, List<IngredientSpec> specs, ResourceLocation stepId,
            List<ItemStack> inventory, ServerPlayer player, ItemStack expectedOutput,
            Consumer<Ingredient> onMissing) {
        return prepare(recipe, specs, stepId, inventory, player, expectedOutput, false, onMissing);
    }

    @Nullable
    static Prepared prepare(
            CraftingRecipe recipe, List<IngredientSpec> specs, ResourceLocation stepId,
            List<ItemStack> inventory, ServerPlayer player, ItemStack expectedOutput,
            boolean repositionPair, Consumer<Ingredient> onMissing) {
        if (specs.size() > 9 || !CraftingGridOperations.isCraftingRecipeAvailable(recipe, player)) {
            return null;
        }
        ItemStack[] consumed = new ItemStack[specs.size()];
        Map<Integer, Integer> debits = new LinkedHashMap<>();
        for (int slot = 0; slot < specs.size(); slot++) {
            IngredientSpec spec = specs.get(slot);
            if (spec.isEmpty()) continue;
            Ingredient ingredient = spec.ingredient();
            int needed = RecipeConsumption.requiredCount(spec, 1);
            for (int index = 0; index < inventory.size() && needed > 0; index++) {
                ItemStack stack = inventory.get(index);
                int used = debits.getOrDefault(index, 0);
                int available = stack.getCount() - used;
                if (available <= 0 || stack.isEmpty()) continue;
                ItemStack remaining = used == 0 ? stack : com.huanghuang.rsintegration.port.Stacks.copy(stack, available);
                if (!IngredientMatcher.test(ingredient, remaining)) continue;
                if (consumed[slot] == null) consumed[slot] = com.huanghuang.rsintegration.port.Stacks.copy(stack, 1);
                int take = Math.min(needed, available);
                debits.put(index, used + take);
                needed -= take;
            }
            if (needed > 0) {
                onMissing.accept(ingredient);
                return null;
            }
        }
        try {
            ItemStack result = CraftingGridOperations.assembleMatchingCraftingOutput(
                    recipe, consumed, player.getLevel());
            if (result.isEmpty() && repositionPair && consumed.length == 2
                    && consumed[0] != null && consumed[1] != null) {
                return tryAlternatePair(recipe, consumed, player, expectedOutput, debits);
            }
            if (result.isEmpty() || !ItemStack.isSameItemSameTags(result, expectedOutput)) return null;
            List<ItemStack> remainders = CraftingGridOperations.getRecipeRemaindersBySpec(
                    recipe, consumed, specs);
            return new Prepared(consumed, result.copy(), remainders, debits);
        } catch (RuntimeException | LinkageError failure) {
            RsiCore.LOGGER.debug(
                    "[RSI-exec] Targeted recipe validation failed recipe={}",
                    stepId, failure);
            return null;
        }
    }

    /** 复用原来的预留；每次都让原配方检查冲突、组装并按成功的格子取余物。 */
    @Nullable
    private static Prepared tryAlternatePair(CraftingRecipe recipe, ItemStack[] consumed,
            ServerPlayer player, ItemStack expectedOutput, Map<Integer, Integer> debits) {
        var level = player.getLevel();
        for (int second : ALTERNATE_SECOND_SLOTS) {
            var grid = new CraftingContainer(CraftingGridLayout.dummyMenu(), 3, 3);
            grid.setItem(0, consumed[0].copy());
            grid.setItem(second, consumed[1].copy());
            if (!recipe.matches(grid, level)) continue;
            ItemStack result = recipe.assemble(grid);
            if (result.isEmpty() || !ItemStack.isSameItemSameTags(result, expectedOutput)) return null;
            var remainder = recipe.getRemainingItems(grid);
            return new Prepared(consumed, result.copy(),
                    List.of(remainder.get(0).copy(), remainder.get(second).copy()), debits);
        }
        return null;
    }
}
