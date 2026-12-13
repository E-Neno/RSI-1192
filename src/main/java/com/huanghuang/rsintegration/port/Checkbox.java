package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;

public class Checkbox extends net.minecraft.client.gui.components.Checkbox {
    private Tooltip tooltip;
    public Checkbox(int left, int top, int width, int height, Component text, boolean selected) {
        super(left, top, width, height, text, selected);
    }
    public void setTooltip(Tooltip value) { tooltip = value; }
    @Override public void render(PoseStack pose, int left, int top, float partial) {
        super.render(pose, left, top, partial);
        if (tooltip != null && visible && isHoveredOrFocused()) tooltip.render(pose, left, top);
    }
}
