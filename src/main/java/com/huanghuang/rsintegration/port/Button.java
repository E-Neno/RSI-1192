package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;

public class Button extends net.minecraft.client.gui.components.Button {
    protected static final OnTooltip DEFAULT_NARRATION = NO_TOOLTIP;
    public Button(int left, int top, int width, int height, Component title, OnPress press, OnTooltip tip) {
        super(left, top, width, height, title, press, tip);
    }
    public void setX(int left) { this.x = left; }
    public void setFocus(boolean value) { setFocused(value); }
    public static Builder builder(Component text, OnPress action) { return new Builder(text, action); }
    public static final class Builder {
        private final Component text;
        private final OnPress action;
        private int left, top, width = 150, height = 20;
        Builder(Component label, OnPress press) { text = label; action = press; }
        public Builder pos(int start, int upper) { left = start; top = upper; return this; }
        public Builder size(int wide, int high) { width = wide; height = high; return this; }
        public Builder bounds(int start, int upper, int wide, int high) { return pos(start,upper).size(wide,high); }
        public Button build() { return new Button(left, top, width, height, text, action, NO_TOOLTIP); }
    }
    private Tooltip tooltip;
    public void setTooltip(Tooltip value) { tooltip = value; }
    public void setPosition(int left, int top) { this.x = left; this.y = top; }
    public void setY(int top) { this.y = top; }
    public void setHeight(int size) { this.height = size; }
    @Override public void renderToolTip(PoseStack pose, int left, int top) {
        if (tooltip != null) tooltip.render(pose, left, top);
    }
    @Override public void render(PoseStack pose, int left, int top, float partial) {
        super.render(pose, left, top, partial);
        if (visible && isHoveredOrFocused()) renderToolTip(pose, left, top);
    }
}
