package com.huanghuang.rsintegration.client.recipe.screen;
import com.huanghuang.rsintegration.client.recipe.JeiNetworkItemCache;

import com.huanghuang.rsintegration.config.ClientSyncedConfig;
import com.huanghuang.rsintegration.config.RSIntegrationConfig;
import com.huanghuang.rsintegration.crafting.quantity.CompactQuantityFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;

import java.math.BigInteger;

/** Version-independent content and placement rules for JEI item overlays. */
public final class JeiNetworkOverlayRenderer {
    private JeiNetworkOverlayRenderer() {}

    public static boolean shouldRender() {
        return inventoryEnabled() || shortageEnabled();
    }

    public static void render(PoseStack graphics, ItemStack stack, int x, int y) {
        Font font = Minecraft.getInstance().font;
        if (inventoryEnabled() && JeiNetworkItemCache.INSTANCE.isConnected()) {
            var amount = JeiNetworkItemCache.INSTANCE.amountForDisplayExact(stack);
            if (amount.signum() > 0) drawRightBottom(graphics, font, format(amount), x, y);
        }
        if (shortageEnabled()) {
            var demand = JeiCraftingPlanContext.INSTANCE.demand(stack, JeiNetworkItemCache.INSTANCE);
            if (demand != null) {
                long currentAmount = demand.exactNbt()
                        ? JeiNetworkItemCache.INSTANCE.amount(stack)
                        : JeiNetworkItemCache.INSTANCE.amount(stack.getItem());
                long remaining = demand.remainingMissing(currentAmount);
                if (remaining > 0) {
                    drawLeftTop(graphics, font, "-" + format(remaining), x, y);
                }
            }
        }
    }

    private static boolean inventoryEnabled() {
        return ClientSyncedConfig.isSynced()
                ? ClientSyncedConfig.ENABLE_JEI_NETWORK_OVERLAY
                : RSIntegrationConfig.ENABLE_JEI_NETWORK_OVERLAY.get();
    }

    private static boolean shortageEnabled() {
        return ClientSyncedConfig.isSynced()
                ? ClientSyncedConfig.ENABLE_JEI_CRAFTING_SHORTAGE_OVERLAY
                : RSIntegrationConfig.ENABLE_JEI_CRAFTING_SHORTAGE_OVERLAY.get();
    }

    private static String format(long amount) {
        return CompactQuantityFormat.format(amount);
    }

    private static String format(BigInteger amount) {
        return CompactQuantityFormat.format(amount);
    }

    private static void drawRightBottom(PoseStack graphics, Font font, String text, int x, int y) {
        graphics.pushPose();
        graphics.translate(x + 17, y + 16, 300);
        float scale = RSIntegrationConfig.JEI_NETWORK_OVERLAY_SCALE.get().floatValue();
        graphics.scale(scale, scale, 1F);
        com.huanghuang.rsintegration.port.Draw.drawString(graphics, font, text, -font.width(text), -7, 0xFFFFFFFF, true);
        graphics.popPose();
    }

    private static void drawLeftTop(PoseStack graphics, Font font, String text, int x, int y) {
        graphics.pushPose();
        graphics.translate(x + 1, y + 1, 301);
        float configured = RSIntegrationConfig.JEI_CRAFTING_SHORTAGE_OVERLAY_SCALE.get().floatValue();
        float scale = Math.min(configured, 16F / Math.max(1, font.width(text)));
        graphics.scale(scale, scale, 1F);
        com.huanghuang.rsintegration.port.Draw.drawString(graphics, font, text, 0, 0, 0xFFFF5555, true);
        graphics.popPose();
    }
}
