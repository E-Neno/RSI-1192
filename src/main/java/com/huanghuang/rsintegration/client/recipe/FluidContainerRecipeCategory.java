package com.huanghuang.rsintegration.client.recipe;

import com.huanghuang.rsintegration.registry.ModType;
import com.huanghuang.rsintegration.crafting.fluid.FluidContainerRecipe;
import com.huanghuang.rsintegration.util.SharedText;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FluidContainerRecipeCategory implements IRecipeCategory<FluidContainerRecipe> {
    public static final RecipeType<FluidContainerRecipe> TYPE = RecipeType.create(
            "rs_integration", "fluid_container", FluidContainerRecipe.class);
    private final IDrawable icon, background, slot;
        @Override public IDrawable getBackground() { return background; }

    public FluidContainerRecipeCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(getWidth(),getHeight()); slot = helper.getSlotDrawable(); icon = helper.createDrawableItemStack(new ItemStack(Items.BUCKET));
    }

    @Override public RecipeType<FluidContainerRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() {
        return Component.translatable(SharedText.machineTypeKey(ModType.FLUID_CONTAINER.id()));
    }
    @Override public int getWidth() { return 150; }
    @Override public int getHeight() { return 40; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public ResourceLocation getRegistryName(FluidContainerRecipe recipe) { return recipe.getId(); }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, FluidContainerRecipe recipe, IFocusGroup focuses) {
        int amount = recipe.fluid().getAmount();
        if (recipe.filling()) {
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 8, 10).setBackground(this.slot,-1,-1).addItemStack(recipe.emptyContainer());
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 36, 10).setBackground(this.slot,-1,-1)
                    .addIngredient(ForgeTypes.FLUID_STACK, recipe.fluid()).setFluidRenderer(amount, false, 16, 16);
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, 118, 10).setBackground(this.slot,-1,-1).addItemStack(recipe.filledContainer());
        } else {
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, 8, 10).setBackground(this.slot,-1,-1).addItemStack(recipe.filledContainer());
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, 90, 10).setBackground(this.slot,-1,-1)
                    .addIngredient(ForgeTypes.FLUID_STACK, recipe.fluid()).setFluidRenderer(amount, false, 16, 16);
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, 118, 10).setBackground(this.slot,-1,-1).addItemStack(recipe.emptyContainer());
        }
        // 内部匹配仍使用流体凭据，界面只显示 JEI 的真实流体。
        RecipeIngredientRole role = recipe.filling() ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT;
        ItemStack token = recipe.filling() ? recipe.specs().get(1).ingredient().getItems()[0] : recipe.output();
        builder.addInvisibleIngredients(role).addItemStack(com.huanghuang.rsintegration.port.Stacks.copy(token, 1));
    }

    @Override public void draw(FluidContainerRecipe recipe, IRecipeSlotsView slots, PoseStack graphics,
                               double mouseX, double mouseY) {
        com.huanghuang.rsintegration.port.Draw.drawString(graphics, Minecraft.getInstance().font, "->", 65, 14, 0x404040, false);
    }
}
