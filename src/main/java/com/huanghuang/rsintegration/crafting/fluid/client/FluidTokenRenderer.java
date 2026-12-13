package com.huanghuang.rsintegration.crafting.fluid.client;

import com.huanghuang.rsintegration.crafting.fluid.token.FluidTokenItem;
import com.huanghuang.rsintegration.crafting.quantity.CompactQuantityFormat;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;

/** 配方树与材料清单使用流体贴图和颜色。 */
@OnlyIn(Dist.CLIENT)
public final class FluidTokenRenderer {
    private FluidTokenRenderer() {}
    @FunctionalInterface
    private interface IconRenderer {
        void render(PoseStack graphics, ItemStack stack, int x, int y);
    }

    private static IconRenderer fluidIcon = (graphics, stack, x, y) -> {};

    public static void bindForgeIcons() {
        fluidIcon = FluidTokenRenderer::renderForgeIcon;
    }

    public static void render(PoseStack graphics, ItemStack stack, int x, int y) {
        if (FluidTokenItem.isToken(stack)) {
            fluidIcon.render(graphics, stack, x, y);
        } else {
            com.huanghuang.rsintegration.port.Draw.renderItem(graphics, stack, x, y);
        }
    }

    private static void renderForgeIcon(PoseStack graphics, ItemStack stack, int x, int y) {
        var fluid = FluidTokenItem.fluid(stack);
        if (fluid.isEmpty()) return;
        var extension = IClientFluidTypeExtensions.of(fluid.getFluid());
        var texture = extension.getStillTexture(fluid);
        if (texture == null) return;
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        int color = extension.getTintColor(fluid);
        com.huanghuang.rsintegration.port.Draw.setColor(graphics, ((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f,
                (color & 255) / 255f, ((color >> 24) & 255) / 255f);
        com.huanghuang.rsintegration.port.Draw.blit(graphics, x, y, 0, 16, 16, sprite);
        com.huanghuang.rsintegration.port.Draw.setColor(graphics, 1, 1, 1, 1);
    }
    public static String quantity(ItemStack stack, int amount) {
        return FluidTokenItem.isToken(stack) ? amount + " mB" : "×" + amount;
    }

    public static String compactQuantity(ItemStack stack, long amount) {
        return FluidTokenItem.isToken(stack)
                ? CompactQuantityFormat.format(amount) + " mB" : "×" + CompactQuantityFormat.format(amount);
    }
}
