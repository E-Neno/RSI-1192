package com.huanghuang.rsintegration.client.gui.style;

import com.huanghuang.rsintegration.config.CraftingUiColors;
import com.huanghuang.rsintegration.config.CraftingUiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import com.huanghuang.rsintegration.port.Button;
import net.minecraft.network.chat.Component;

/** 计划页和原生监控器共用配色；使用 GUI 批处理绘制，避免直接提交三角形丢失底板。 */
public final class CraftingUiStyle {
    public static int panel() { return CraftingUiColors.PANEL.argb(); }
    public static int canvas() { return CraftingUiColors.CANVAS.argb(); }
    public static int border() { return CraftingUiColors.BORDER.argb(); }
    public static int text() { return CraftingUiColors.TEXT.argb(); }
    public static int muted() { return CraftingUiColors.MUTED.argb(); }
    public static int hint() { return CraftingUiColors.HINT.argb(); }
    public static int accent() { return CraftingUiColors.ACCENT.argb(); }
    public static int success() { return CraftingUiColors.SUCCESS.argb(); }
    public static int warning() { return CraftingUiColors.WARNING.argb(); }
    public static int danger() { return CraftingUiColors.DANGER.argb(); }
    public static int highlight() { return CraftingUiColors.HIGHLIGHT.argb(); }
    public static int gridLine() { return CraftingUiColors.GRID_LINE.argb(); }

    /** 玻璃质感公共高光与表面光泽：顶/左晶亮边缘 + 顶部柔光渐变，强化玻璃折射与通透层次。 */
    public static void glassSpecular(PoseStack g, int x, int y, int w, int h,
                                     boolean lightGlass, boolean pressed) {
        if (w <= 3 || h <= 3) return;
        int topHi = pressed
                ? (lightGlass ? 0x26000000 : 0x30000000)
                : (lightGlass ? 0x74FFFFFF : 0x38CBE7FF);
        int bottomRim = lightGlass ? 0x2AFFFFFF : 0x18FFFFFF;
        com.huanghuang.rsintegration.port.Draw.fill(g, x + 1, y + 1, x + w - 1, y + 2, topHi);
        com.huanghuang.rsintegration.port.Draw.fill(g, x + 1, y + 2, x + 2, y + h - 1, pressed ? bottomRim : topHi);
        if (!pressed && h >= 10) {
            int sheenTop = lightGlass ? 0x24FFFFFF : 0x14D8EEFF;
            int sheenHeight = Math.min(18, Math.max(4, h / 3));
            com.huanghuang.rsintegration.port.Draw.gradient(g, x + 1, y + 2, x + w - 1, y + 2 + sheenHeight, sheenTop, 0x00FFFFFF);
        }
        com.huanghuang.rsintegration.port.Draw.fill(g, x + 2, y + h - 2, x + w - 1, y + h - 1, bottomRim);
    }

    private CraftingUiStyle() {}

    public static void surface(PoseStack graphics, int x, int y, int width, int height,
                               int background, int border) {
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y, x + width - 1, y + 1, border);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + height - 1, x + width - 1, y + height, border);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x, y + 1, x + 1, y + height - 1, border);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + width - 1, y + 1, x + width, y + height - 1, border);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 1, x + width - 1, y + height - 1, background);
    }

    public static void panel(PoseStack graphics, int x, int y, int width, int height) {
        CraftingUiTheme theme = CraftingUiTheme.current();
        if (!theme.isGlass()) {
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 3, y + 4, x + width + 3, y + height + 4, CraftingUiColors.PANEL_SHADOW.argb());
        }
        surface(graphics, x, y, width, height, panel(), border());
        if (theme.isGlass()) {
            glassSpecular(graphics, x, y, width, height, theme.isLightGlass(), false);
        } else {
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 1, x + width - 1, y + 2, CraftingUiColors.PANEL_TOP_EDGE.argb());
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 2, x + 2, y + height - 1, CraftingUiColors.PANEL_LEFT_EDGE.argb());
        }
        CraftingThemeDecoration.frame(graphics, x, y, width, height, theme);
    }

    /** 监控器使用紧凑的像素边框，避免深色粗线与大阴影争抢内容。 */
    public static void raised(PoseStack graphics, int x, int y, int width, int height,
                              int background, int border) {
        CraftingUiTheme theme = CraftingUiTheme.current();
        if (theme.isGlass()) {
            surface(graphics, x, y, width, height, background, border);
            glassSpecular(graphics, x, y, width, height, theme.isLightGlass(), false);
            return;
        }
        raised(graphics, x, y, width, height, background, border, highlight(), CraftingUiColors.EDGE_SHADOW.argb());
    }

    public static void raised(PoseStack graphics, int x, int y, int width, int height,
                              int background, int border, int lightEdge, int darkEdge) {
        com.huanghuang.rsintegration.port.Draw.renderOutline(graphics, x, y, width, height, border);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 1, x + width - 1, y + height - 1, background);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 1, x + width - 1, y + 2, lightEdge);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 1, y + 2, x + 2, y + height - 1, lightEdge);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 2, y + height - 2, x + width - 1, y + height - 1, darkEdge);
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x + width - 2, y + 2, x + width - 1, y + height - 2, darkEdge);
    }

    public static void inset(PoseStack graphics, int x, int y, int width, int height) {
        com.huanghuang.rsintegration.port.Draw.renderOutline(graphics, x - 1, y - 1, width + 2, height + 2,
                CraftingUiTheme.current().isGlass() ? border() : highlight());
        com.huanghuang.rsintegration.port.Draw.fill(graphics, x, y, x + width, y + height, canvas());
    }

    public static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) return text;
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("…"))) + "…";
    }

    public static void planIcon(PoseStack graphics, int x, int y, int color) {
        surface(graphics, x, y, 14, 16, CraftingUiColors.ICON_PAPER.argb(), color);
        for (int row = 0; row < 3; row++) {
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 3, y + 4 + row * 4, x + 5, y + 6 + row * 4, color);
            com.huanghuang.rsintegration.port.Draw.fill(graphics, x + 7, y + 4 + row * 4, x + 11, y + 5 + row * 4, color);
        }
    }

    public static final class ActionButton extends Button {
        private final boolean primary;

        public ActionButton(int x, int y, int width, int height, Component label, boolean primary, OnPress press) {
            super(x, y, width, height, label, press, DEFAULT_NARRATION);
            this.primary = primary;
        }

        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            int fill = !active ? CraftingUiColors.BUTTON_DISABLED.argb()
                    : primary ? (isHoveredOrFocused() ? CraftingUiColors.BUTTON_PRIMARY_HOVER.argb() : CraftingUiColors.primaryButtonArgb())
                    : isHoveredOrFocused() ? CraftingUiColors.BUTTON_HOVER.argb() : CraftingUiColors.BUTTON.argb();
            raised(graphics, this.x, this.y, getWidth(), getHeight(), fill,
                    active && isHoveredOrFocused() ? accent() : border());
            var font = Minecraft.getInstance().font;
            String label = fit(font, getMessage().getString(), getWidth() - 10);
            com.huanghuang.rsintegration.port.Draw.drawString(graphics, font, label, this.x + (getWidth() - font.width(label)) / 2,
                    this.y + (getHeight() - font.lineHeight) / 2,
                    !active ? muted() : CraftingUiColors.BUTTON_TEXT.argb(), false);
        }
    }
}
