package com.huanghuang.rsintegration.crafting.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.fluids.FluidStack;

@FunctionalInterface
public interface MonitorIcon {
    void draw(PoseStack graphics, int x, int y);

    @FunctionalInterface
    public interface FluidDrawer {
        void draw(PoseStack graphics, int x, int y, FluidStack fluid);
    }
}
