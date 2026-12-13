package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;

public abstract class AbstractButton extends net.minecraft.client.gui.components.AbstractButton {
    private Tooltip tooltip;
    public AbstractButton(int left, int top, int width, int height, Component text) {
        super(left, top, width, height, text);
    }
    public void setTooltip(Tooltip value) { tooltip = value; }
    @Override public void render(PoseStack pose, int left, int top, float partial) {
        super.render(pose, left, top, partial);
        if (tooltip != null && visible && isHoveredOrFocused()) tooltip.render(pose, left, top);
    }
}
