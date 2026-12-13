package com.huanghuang.rsintegration.mods.rs.monitor;

import com.huanghuang.rsintegration.client.gui.style.CraftingUiStyle;
import com.huanghuang.rsintegration.config.CraftingUiColors;
import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.refinedmods.refinedstorage.screen.widget.sidebutton.SideButton;
import com.mojang.blaze3d.vertex.PoseStack;

/** 保留 RS 侧栏布局及交互，只统一底板；图标严格限制在内部 16×16 区域。 */
abstract class MonitorSideButton extends SideButton {
    protected MonitorSideButton(BaseScreen<?> screen) { super(screen); }

    @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
        isHovered = mouseX >= this.x && mouseX < this.x + width && mouseY >= this.y && mouseY < this.y + height;
        CraftingUiStyle.raised(graphics, this.x, this.y, width, height,
                isHoveredOrFocused() ? CraftingUiColors.SIDE_BUTTON_HOVER.argb() : CraftingUiStyle.panel(), CraftingUiStyle.border());
        renderButtonIcon(graphics, this.x + 1, this.y + 1);
        if (isHovered) screen.renderTooltip(graphics, mouseX, mouseY, getTooltip());
    }
}
