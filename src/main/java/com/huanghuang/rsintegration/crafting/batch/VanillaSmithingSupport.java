package com.huanghuang.rsintegration.crafting.batch;

import com.huanghuang.rsintegration.api.ISmithingRecipeAccessor;
import com.huanghuang.rsintegration.core.RsiCore;
import com.huanghuang.rsintegration.crafting.matcher.IngredientMatcher;
import com.huanghuang.rsintegration.crafting.MaterialLocks;
import com.huanghuang.rsintegration.crafting.ScaledIngredientSpec;
import com.huanghuang.rsintegration.crafting.consumption.IngredientSpec;
import com.huanghuang.rsintegration.crafting.model.StackKey;
import com.huanghuang.rsintegration.crafting.planning.DynamicTargetRecipeProvider;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.UpgradeRecipe;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.StrictNBTIngredient;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** 原版锻造台升级配方的底材选择、槽位收窄与组装辅助。 */
public final class VanillaSmithingSupport {
    private VanillaSmithingSupport() {}

    @Nullable
    public static List<IngredientSpec> extractIngredients(Recipe<?> recipe) {
        if (recipe instanceof ISmithingRecipeAccessor accessor) {
            return List.of(
                    new IngredientSpec(accessor.rsi$getBase(), 1),
                    new IngredientSpec(accessor.rsi$getAddition(), 1));
        }
        List<Ingredient> ingredients = new ArrayList<>();
        Class<?> clazz = recipe.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                if (f.getType() == Ingredient.class) {
                    f.setAccessible(true);
                    try {
                        Ingredient ing = (Ingredient) f.get(recipe);
                        if (ing != null && !ing.isEmpty()) ingredients.add(ing);
                    } catch (Exception e) {
                        RsiCore.LOGGER.debug("[RSI-Smithing] field access failed", e);
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
        if (ingredients.isEmpty()) return null;
        List<IngredientSpec> specs = new ArrayList<>(ingredients.size());
        for (Ingredient ing : ingredients) {
            specs.add(new IngredientSpec(ing, 1));
        }
        return specs;
    }

    @Nullable
    public static DynamicTargetRecipeProvider.Target freezeTransformInputs(
            UpgradeRecipe recipe, ItemStack base, @Nullable ItemStack requested,
            Map<String, ItemStack> locks, RegistryAccess registries) {
        if (recipe.getClass() != UpgradeRecipe.class || base.isEmpty()) return null;
        var original = extractIngredients(recipe);
        if (original == null || original.size() != 2) return null;
        var inputs = MaterialLocks.narrowSpecs(recipe.getId(), original, locks);
        if (!IngredientMatcher.test(inputs.get(0).ingredient(), base)) {
            throw new IllegalArgumentException("锻造底材与槽位或材料锁冲突");
        }
        inputs = requireExactBase(recipe, inputs, base);
        var output = assembleTransform(recipe, List.of(first(inputs.get(0).ingredient()), com.huanghuang.rsintegration.port.Stacks.copy(base, 1),
                first(inputs.get(1).ingredient())), registries);
        if (output.isEmpty() || requested != null && !requested.isEmpty()
                && (requested.getItem() != output.getItem() || requested.hasTag() && !isDefaultDamageOnly(requested)
                && !ItemStack.isSameItemSameTags(requested, output))) {
            throw new IllegalArgumentException("锻造底材不满足指定成品");
        }
        return new DynamicTargetRecipeProvider.Target(output, inputs, List.of());
    }

    public static ItemStack selectAvailableBase(UpgradeRecipe recipe,
                                                Map<StackKey, ? extends Number> available,
                                                int needed) {
        return available.entrySet().stream()
                .filter(entry -> entry.getValue().longValue() >= needed)
                .map(entry -> entry.getKey().toStack())
                .filter(candidateStack -> com.huanghuang.rsintegration.port.Legacy.base(recipe, candidateStack))
                .sorted(Comparator
                        .comparing((ItemStack stack) -> stack.hasTag())
                        .thenComparing(stack -> String.valueOf(stack.getTag())))
                .findFirst().map(ItemStack::copy).orElse(ItemStack.EMPTY);
    }

    public static ItemStack assembleTransform(UpgradeRecipe recipe,
                                              List<ItemStack> extracted,
                                              RegistryAccess access) {
        List<ItemStack> pool = extracted.stream().map(ItemStack::copy)
                .collect(Collectors.toCollection(ArrayList::new));
        
        ItemStack base = takeMatching(pool, candidateStack -> com.huanghuang.rsintegration.port.Legacy.base(recipe, candidateStack));
        ItemStack addition = takeMatching(pool, recipe::isAdditionIngredient);
        if (base.isEmpty() || addition.isEmpty()) return ItemStack.EMPTY;
        return recipe.assemble(new SimpleContainer(base, addition));
    }

    public static ItemStack assembleWithBase(UpgradeRecipe recipe,
                                             ItemStack base, RegistryAccess access) {
        List<IngredientSpec> specs = extractIngredients(recipe);
        if (specs == null || specs.size() < 2 || base.isEmpty()) return ItemStack.EMPTY;
        List<ItemStack> inputs = new ArrayList<>(3);
        
        inputs.add(com.huanghuang.rsintegration.port.Stacks.copy(base, 1));
        inputs.add(first(specs.get(1).ingredient()));
        return assembleTransform(recipe, inputs, access);
    }

    public static List<IngredientSpec> requireExactBase(UpgradeRecipe recipe,
                                                        List<IngredientSpec> specs,
                                                        @Nullable ItemStack base) {
        if (base == null || base.isEmpty() || !com.huanghuang.rsintegration.port.Legacy.base(recipe, base)
                || specs.size() < 2) return specs;
        List<IngredientSpec> exact = new ArrayList<>(specs);
        IngredientSpec original = exact.get(0);
        exact.set(0, new IngredientSpec(StrictNBTIngredient.of(com.huanghuang.rsintegration.port.Stacks.copy(base, 1)),
                original.count(), original.consumption()));
        return List.copyOf(exact);
    }

    @Nullable
    public static List<IngredientSpec> requireExecutionBase(
            UpgradeRecipe recipe, List<IngredientSpec> specs,
            @Nullable ItemStack base, @Nullable ItemStack output) {
        if (specs.size() < 2) return null;
        var slot = specs.get(0).ingredient();
        boolean taggedOutput = output != null && !output.isEmpty() && output.hasTag() && !isDefaultDamageOnly(output);
        if (base != null && !base.isEmpty()) {
            if (!com.huanghuang.rsintegration.port.Legacy.base(recipe, base) || !IngredientMatcher.test(slot, base) || taggedOutput
                    && !Objects.equals(base.getTag(), output.getTag())) return null;
            return requireExactBase(recipe, specs, base);
        }
        if (!taggedOutput) return specs;
        var variants = new ArrayList<Ingredient>();
        for (var candidate : slot.getItems()) {
            var exact = com.huanghuang.rsintegration.port.Stacks.copy(candidate, 1);
            exact.setTag(output.getTag().copy());
            if (com.huanghuang.rsintegration.port.Legacy.base(recipe, exact) && IngredientMatcher.test(slot, exact)) {
                variants.add(StrictNBTIngredient.of(exact));
            }
        }
        if (variants.isEmpty()) return null;
        var narrowed = new ArrayList<>(specs);
        var original = specs.get(0);
        narrowed.set(0, new IngredientSpec(variants.size() == 1 ? variants.get(0)
                : CompoundIngredient.of(variants.toArray(Ingredient[]::new)), original.count(), original.consumption()));
        return List.copyOf(narrowed);
    }

    public static List<ScaledIngredientSpec> requireExactScaledBase(
            UpgradeRecipe recipe, List<ScaledIngredientSpec> specs,
            @Nullable ItemStack base) {
        if (base == null || base.isEmpty() || !com.huanghuang.rsintegration.port.Legacy.base(recipe, base)
                || specs.size() < 2) return specs;
        List<ScaledIngredientSpec> exact = new ArrayList<>(specs);
        ScaledIngredientSpec original = exact.get(0);
        exact.set(0, new ScaledIngredientSpec(
                StrictNBTIngredient.of(com.huanghuang.rsintegration.port.Stacks.copy(base, 1)),
                original.count(), original.consumption()));
        return List.copyOf(exact);
    }

    public static List<IngredientSpec> requireDemandedOutputTag(
            UpgradeRecipe recipe, List<IngredientSpec> specs,
            @Nullable ItemStack demandedOutput) {
        if (demandedOutput == null || demandedOutput.isEmpty()
                || !demandedOutput.hasTag() || isDefaultDamageOnly(demandedOutput)
                || specs == null || specs.size() < 2) {
            return specs;
        }
        IngredientSpec original = specs.get(0);
        if (original == null || original.isEmpty()) return specs;
        ItemStack[] bases = original.ingredient().getItems();
        for (ItemStack base : bases) {
            if (base == null || base.isEmpty()) continue;
            ItemStack taggedBase = com.huanghuang.rsintegration.port.Stacks.copy(base, 1);
            taggedBase.setTag(demandedOutput.getTag().copy());
            return requireExactBase(recipe, specs, taggedBase);
        }
        return specs;
    }

    private static boolean isDefaultDamageOnly(ItemStack stack) {
        if (stack.getMaxDamage() <= 0) return false;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.size() == 1
                && tag.get("Damage") instanceof NumericTag damage
                && damage.getAsDouble() == 0.0d;
    }

    private static ItemStack first(Ingredient ingredient) {
        for (ItemStack stack : ingredient.getItems()) {
            if (!stack.isEmpty()) return com.huanghuang.rsintegration.port.Stacks.copy(stack, 1);
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack takeMatching(List<ItemStack> pool, Predicate<ItemStack> predicate) {
        for (ItemStack stack : pool) {
            if (!stack.isEmpty() && predicate.test(stack)) return stack.split(1);
        }
        return ItemStack.EMPTY;
    }
}
