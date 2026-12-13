package com.huanghuang.rsintegration.port;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class Draw extends GuiComponent {
    public record Point(int x, int y) {}
    public static Point position(int width, int height, int left, int top, int wide, int high) {
        int start = left + 12 + wide > width ? left - 16 - wide : left + 12;
        return new Point(start, Math.min(top - 12, height - high - 6));
    }
    public static void gradient(PoseStack pose, int left, int top, int right, int bottom, int depth, int from, int to) {
        fillGradient(pose, left, top, right, bottom, from, to, depth);
    }
    public static void drawWordWrap(PoseStack pose, Font font, Component text, int left, int top, int width, int color) {
        for (var line : font.split(text, width)) {
            font.draw(pose, line, left, top, color);
            top += font.lineHeight;
        }
    }
    public static void renderTooltip(PoseStack pose, Font font, List<Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> extra, int left, int top) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderTooltip(pose, lines, extra, left, top, font);
    }
    public static int drawString(PoseStack pose, Font font, Object text, float left, float top, int color, boolean shadow) {
        if (text instanceof Component component)
            return shadow ? font.drawShadow(pose, component, left, top, color) : font.draw(pose, component, left, top, color);
        if (text instanceof FormattedCharSequence sequence)
            return shadow ? font.drawShadow(pose, sequence, left, top, color) : font.draw(pose, sequence, left, top, color);
        return shadow ? font.drawShadow(pose, String.valueOf(text), left, top, color) : font.draw(pose, String.valueOf(text), left, top, color);
    }

    public static void renderOutline(PoseStack pose, int left, int top, int width, int height, int color) {
        fill(pose, left, top, left + width, top + 1, color);
        fill(pose, left, top + height - 1, left + width, top + height, color);
        fill(pose, left, top + 1, left + 1, top + height - 1, color);
        fill(pose, left + width - 1, top + 1, left + width, top + height - 1, color);
    }

    public static void horizontal(PoseStack pose, int start, int end, int top, int color) {
        fill(pose, Math.min(start, end), top, Math.max(start, end) + 1, top + 1, color);
    }

    public static void vertical(PoseStack pose, int left, int start, int end, int color) {
        fill(pose, left, Math.min(start, end) + 1, left + 1, Math.max(start, end), color);
    }

    public static void gradient(PoseStack pose, int left, int top, int right, int bottom, int from, int to) {
        fillGradient(pose, left, top, right, bottom, from, to, 0);
    }

    public static void blit(PoseStack pose, ResourceLocation texture, int left, int top, int width, int height, float sourceX, float sourceY, int sourceWidth, int sourceHeight, int textureWidth, int textureHeight) {
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(pose, left, top, width, height, sourceX, sourceY, sourceWidth, sourceHeight, textureWidth, textureHeight);
    }

    public static void blit(PoseStack pose, ResourceLocation texture, int left, int top, float sourceX, float sourceY, int width, int height, int textureWidth, int textureHeight) {
        blit(pose, texture, left, top, width, height, sourceX, sourceY, width, height, textureWidth, textureHeight);
    }

    public static void blit(PoseStack pose, ResourceLocation texture, int left, int top, int sourceX, int sourceY, int width, int height) {
        blit(pose, texture, left, top, sourceX, sourceY, width, height, 256, 256);
    }

    public static void drawManaged(PoseStack pose, Runnable action) {
        flush(pose);
        try { action.run(); } finally { flush(pose); }
    }

    public static MultiBufferSource.BufferSource bufferSource(PoseStack pose) {
        return Minecraft.getInstance().renderBuffers().bufferSource();
    }

    public static void flush(PoseStack pose) {
        bufferSource(pose).endBatch();
    }

    public static void setColor(PoseStack pose, float red, float green, float blue, float alpha) {
        RenderSystem.setShaderColor(red, green, blue, alpha);
    }

    private static final java.util.Deque<java.awt.Rectangle> clips = new java.util.ArrayDeque<>();

    public static void enableScissor(PoseStack pose, int left, int top, int right, int bottom) {
        var rect = new java.awt.Rectangle(left, top, Math.max(0, right - left), Math.max(0, bottom - top));
        if (!clips.isEmpty()) rect = clips.peek().intersection(rect);
        clips.push(rect);
        GuiComponent.enableScissor(rect.x, rect.y, rect.x + Math.max(0, rect.width), rect.y + Math.max(0, rect.height));
    }

    public static void disableScissor(PoseStack pose) {
        clips.poll();
        var rect = clips.peek();
        if (rect == null) GuiComponent.disableScissor();
        else GuiComponent.enableScissor(rect.x, rect.y, rect.x + Math.max(0, rect.width), rect.y + Math.max(0, rect.height));
    }

    private static void withPose(PoseStack pose, Runnable action) {
        var model = RenderSystem.getModelViewStack();
        model.pushPose();
        try {
            model.mulPoseMatrix(pose.last().pose());
            RenderSystem.applyModelViewMatrix();
            action.run();
        } finally {
            model.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    public static void renderItem(PoseStack pose, ItemStack stack, int left, int top) {
        withPose(pose, () -> Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(stack, left, top));
    }

    public static void renderFakeItem(PoseStack pose, ItemStack stack, int left, int top) {
        withPose(pose, () -> Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(stack, left, top));
    }

    public static void renderItemDecorations(PoseStack pose, Font font, ItemStack stack, int left, int top, String label) {
        withPose(pose, () -> Minecraft.getInstance().getItemRenderer().renderGuiItemDecorations(font, stack, left, top, label));
    }

    public static void renderItemDecorations(PoseStack pose, Font font, ItemStack stack, int left, int top) {
        renderItemDecorations(pose, font, stack, left, top, null);
    }

    public static void renderComponentTooltip(PoseStack pose, Font font, List<? extends Component> lines, int left, int top) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderComponentTooltip(pose, lines, left, top, font);
    }

    public static void renderTooltip(PoseStack pose, Font font, List<? extends FormattedCharSequence> lines, int left, int top) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderTooltip(pose, lines, left, top, font);
    }

    public static void renderTooltip(PoseStack pose, Font font, Component text, int left, int top) {
        renderComponentTooltip(pose, font, List.of(text), left, top);
    }

    public static void renderTooltip(PoseStack pose, Font font, ItemStack stack, int left, int top) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderTooltip(pose, screen.getTooltipFromItem(stack), stack.getTooltipImage(), left, top, font, stack);
    }
}
