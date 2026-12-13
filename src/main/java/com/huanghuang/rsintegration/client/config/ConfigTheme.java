package com.huanghuang.rsintegration.client.config;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.huanghuang.rsintegration.port.Button;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

final class ConfigTheme {
    static final int TEXT = 0xFF36323E;
    static final int MUTED = 0xFF79717F;
    static final int BORDER = 0xFFAAA2B3;
    static final int ACCENT = 0xFF8054FF;
    static final int PINK = 0xFFF7EDF3;
    static final int WHITE = 0xFFFFFEFF;
    static final int SURFACE = 0xFFF5F3F7;
    static final int SURFACE_HOVER = 0xFFFBF7FC;
    static final int EDITOR = 0xFF2D2938;
    static final int EDITOR_BORDER = 0xFF5C536B;
    static final int ERROR = 0xFFBA374E;

    private ConfigTheme() {}

    static void frame(PoseStack graphics, int x, int y, int width, int height, int fill) {
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x, y, x + width, y + height, BORDER);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 1, x + width - 1, y + height - 1, fill);
        com.huanghuang.rsintegration.port.Draw.horizontal(graphics, x + 1, x + width - 2, y + 1, 0xFFFFFFFF);
        com.huanghuang.rsintegration.port.Draw.vertical(graphics, x + 1, y + 1, y + height - 2, 0xFFFFFFFF);
    }

    static final class ConfigButton extends Button {
        ConfigButton(int x, int y, int width, int height, Component message, OnPress press) {
            super(x, y, width, height, message, press, DEFAULT_NARRATION);
        }

        @Override
        public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            frame(graphics, this.x, this.y, getWidth(), getHeight(), active && isHoveredOrFocused() ? PINK : WHITE);
            if (active && isHoveredOrFocused()) {
                com.huanghuang.rsintegration.port.Draw.horizontal(graphics, this.x + 1, this.x + getWidth() - 2, this.y + getHeight() - 2, ACCENT);
            }
            var font = Minecraft.getInstance().font;
            String label = font.plainSubstrByWidth(getMessage().getString(), getWidth() - 8);
            com.huanghuang.rsintegration.port.Draw.drawString(graphics, font, label,
                    this.x + (getWidth() - font.width(label)) / 2,
                    this.y + (getHeight() - 8) / 2,
                    active ? TEXT : MUTED, false);
        }
    }

    static final class ToggleButton extends Button {
        private final BooleanSupplier enabled;

        ToggleButton(int x, int y, int width, int height, Component message, BooleanSupplier enabled, OnPress press) {
            super(x, y, width, height, message, press, DEFAULT_NARRATION);
            this.enabled = enabled;
        }

        @Override
        public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            boolean on = enabled.getAsBoolean();
            int x = this.x + 5;
            int y = this.y + 4;
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x, y, x + 22, y + 10, active && on ? ACCENT : BORDER);
            int knob = x + (on ? 13 : 2);
            com.huanghuang.rsintegration.port.Draw.fill(graphics, knob, y + 2, knob + 7, y + 8, WHITE);
            com.huanghuang.rsintegration.port.Draw.drawString(graphics, Minecraft.getInstance().font, getMessage(), this.x + 34, this.y + 5,
                    active ? TEXT : MUTED, false);
            if (active && isHoveredOrFocused()) com.huanghuang.rsintegration.port.Draw.horizontal(graphics, this.x + 4, this.x + getWidth() - 5, this.y + 17, ACCENT);
        }
    }
}
