package com.huanghuang.rsintegration.feature.autoeat;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;

import java.util.Set;

public final class FoodEffectBlacklist {

    private FoodEffectBlacklist() {}

    static boolean matches(FoodProperties properties, Set<ResourceLocation> blacklist) {
        if (properties == null || blacklist.isEmpty()) return false;
        for (var entry : properties.getEffects()) {
            ResourceLocation key = net.minecraft.core.Registry.MOB_EFFECT.getKey(entry.getFirst().getEffect());
            if (key != null && blacklist.contains(key)) return true;
        }
        return false;
    }
}
