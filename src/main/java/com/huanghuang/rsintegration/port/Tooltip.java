package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;

public record Tooltip(Component text) {
    public static Tooltip create(Component text) { return new Tooltip(text); }
    public void render(PoseStack pose, int left, int top) {
        var client = Minecraft.getInstance();
        if (client.screen != null)
            client.screen.renderTooltip(pose, client.font.split(text, Math.max(80, client.screen.width / 2)), left, top);
    }
}
