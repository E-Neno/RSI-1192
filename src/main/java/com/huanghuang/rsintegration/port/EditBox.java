package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;

public class EditBox extends net.minecraft.client.gui.components.EditBox {
    private final Font font;
    private Component hint;
    private boolean bordered = true;
    @Override public void setBordered(boolean enabled) { super.setBordered(enabled); bordered = enabled; }
    public EditBox(Font font, int left, int top, int width, int height, Component title) {
        super(font, left, top, width, height, title);
        this.font = font;
    }
    public void setHint(Component value) { hint = value; }
    @Override public void renderButton(PoseStack pose, int left, int top, float partial) {
        super.renderButton(pose, left, top, partial);
        if (visible && hint != null && !isFocused() && getValue().isEmpty())
            font.draw(pose, hint, this.x + (bordered ? 4 : 0), this.y + (height - 8) / 2, 0x808080);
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
