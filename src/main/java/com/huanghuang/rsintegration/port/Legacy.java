package com.huanghuang.rsintegration.port;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.locale.Language;

public final class Legacy {
    public static boolean base(Object recipe, net.minecraft.world.item.ItemStack stack) {
        if (recipe instanceof SmithingTrimRecipe trim) return trim.isBaseIngredient(stack);
        return recipe instanceof com.huanghuang.rsintegration.api.ISmithingRecipeAccessor accessor
                && accessor.rsi$getBase().test(stack);
    }
    public static int mix(float fraction, int from, int to) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            result |= Math.round(net.minecraft.util.Mth.lerp(fraction, (from >>> shift) & 255, (to >>> shift) & 255)) << shift;
        }
        return result;
    }
    public static MutableComponent translate(String key, String fallback) {
        return Language.getInstance().has(key) ? Component.translatable(key) : Component.literal(fallback);
    }
}
