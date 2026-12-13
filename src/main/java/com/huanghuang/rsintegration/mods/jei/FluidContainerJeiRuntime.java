package com.huanghuang.rsintegration.mods.jei;

import com.huanghuang.rsintegration.client.recipe.FluidContainerClientCatalog;
import com.huanghuang.rsintegration.client.recipe.FluidContainerRecipeCategory;
import com.huanghuang.rsintegration.crafting.fluid.FluidContainerRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 通过 JEI 查询接口提供当前目录，避免隐藏后的旧配方留在 JEI 索引里。 */
public final class FluidContainerJeiRuntime implements IRecipeManagerPlugin {
    private static final int RECIPES_PER_TICK = 32;
    private static long completedRevision;

    private final IIngredientHelper<ItemStack> items;
    private final IIngredientHelper<FluidStack> fluids;
    private final Map<FocusKey, List<FluidContainerRecipe>> inputs = new HashMap<>();
    private final Map<FocusKey, List<FluidContainerRecipe>> outputs = new HashMap<>();
    @Nullable private IRecipeManager manager;
    @Nullable private List<FluidContainerRecipe> catalog;
    private int cursor;

    public FluidContainerJeiRuntime(IIngredientManager ingredients) {
        items = ingredients.getIngredientHelper(VanillaTypes.ITEM_STACK);
        fluids = ingredients.getIngredientHelper(ForgeTypes.FLUID_STACK);
    }

    public void start(IRecipeManager manager) {
        this.manager = manager;
    }

    public void stop() {
        update(null);
        manager = null;
    }

    public static long completedRevision() {
        return completedRevision;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            update(FluidContainerClientCatalog.requestRecipes(Minecraft.getInstance().level));
        }
    }

    public void update(@Nullable List<FluidContainerRecipe> ready) {
        var type = FluidContainerRecipeCategory.TYPE;
        if (catalog != ready) {
            if (manager != null) manager.hideRecipeCategory(type);
            if (cursor != 0) completedRevision++;
            inputs.clear();
            outputs.clear();
            catalog = ready;
            cursor = 0;
        }
        if (ready == null || cursor == ready.size()) return;

        int end = Math.min(cursor + RECIPES_PER_TICK, ready.size());
        for (; cursor < end; cursor++) {
            FluidContainerRecipe recipe = ready.get(cursor);
            var empty = itemKey(recipe.emptyContainer());
            var filled = itemKey(recipe.filledContainer());
            var fluid = fluidKey(recipe.fluid());
            if (recipe.filling()) {
                index(inputs, empty, recipe);
                index(inputs, fluid, recipe);
                index(inputs, itemKey(recipe.specs().get(1).ingredient().getItems()[0]), recipe);
                index(outputs, filled, recipe);
            } else {
                index(inputs, filled, recipe);
                index(outputs, fluid, recipe);
                index(outputs, empty, recipe);
                index(outputs, itemKey(com.huanghuang.rsintegration.port.Stacks.copy(recipe.output(), 1)), recipe);
            }
        }
        if (cursor == ready.size()) {
            if (manager != null) manager.unhideRecipeCategory(type);
            completedRevision++;
        }
    }

    public boolean isHandledInput(ITypedIngredient<?> ingredient) {
        return !getRecipesForInput(ingredient).isEmpty();
    }

    public boolean isHandledOutput(ITypedIngredient<?> ingredient) {
        return !getRecipesForOutput(ingredient).isEmpty();
    }

    public List<FluidContainerRecipe> getRecipesForInput(ITypedIngredient<?> ingredient) {
        return lookup(inputs, ingredient);
    }

    public List<FluidContainerRecipe> getRecipesForOutput(ITypedIngredient<?> ingredient) {
        return lookup(outputs, ingredient);
    }

    public List<FluidContainerRecipe> getAllRecipes() {
        return catalog != null && cursor == catalog.size() ? catalog : List.of();
    }

    private List<FluidContainerRecipe> lookup(Map<FocusKey, List<FluidContainerRecipe>> index,
                                              ITypedIngredient<?> ingredient) {
        if (getAllRecipes().isEmpty()) return List.of();
        return ingredient.getItemStack().map(this::itemKey)
                .or(() -> ingredient.getIngredient(ForgeTypes.FLUID_STACK).map(this::fluidKey))
                .map(key -> index.getOrDefault(key, List.of())).orElseGet(List::of);
    }

    private FocusKey itemKey(ItemStack stack) {
        return new FocusKey(false, items.getUniqueId(stack, UidContext.Recipe));
    }

    private FocusKey fluidKey(FluidStack stack) {
        return new FocusKey(true, fluids.getUniqueId(stack, UidContext.Recipe));
    }

    private static void index(Map<FocusKey, List<FluidContainerRecipe>> index,
                              FocusKey key, FluidContainerRecipe recipe) {
        var matches = index.computeIfAbsent(key, ignored -> new ArrayList<>());
        if (matches.isEmpty() || matches.get(matches.size() - 1) != recipe) matches.add(recipe);
    }

    private record FocusKey(boolean fluid, String uid) {}

        private List<FluidContainerRecipe> focused(IFocus<?> focus) {
            return switch (focus.getRole()) {
                case INPUT -> getRecipesForInput(focus.getTypedValue());
                case OUTPUT -> getRecipesForOutput(focus.getTypedValue());
                default -> List.of();
            };
        }
        public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
            return focused(focus).isEmpty() ? List.of() : List.of(FluidContainerRecipeCategory.TYPE);
        }
        public <T,V> List<T> getRecipes(IRecipeCategory<T> category, IFocus<V> focus) {
            return category.getRecipeType().equals(FluidContainerRecipeCategory.TYPE) ? (List<T>) focused(focus) : List.of();
        }
        public <T> List<T> getRecipes(IRecipeCategory<T> category) {
            return category.getRecipeType().equals(FluidContainerRecipeCategory.TYPE) ? (List<T>) getAllRecipes() : List.of();
        }
    }
    