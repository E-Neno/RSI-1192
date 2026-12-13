package com.huanghuang.rsintegration.network.binding;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record AltarBinding(
        ResourceLocation type,
        Component displayName,
        CompoundTag data
) {
    public static final ResourceLocation RS_NETWORK = new ResourceLocation("rs_integration", "rs_network");
    public static final ResourceLocation BD_NETWORK = new ResourceLocation("rs_integration", "beyonddimensions_network");
}
