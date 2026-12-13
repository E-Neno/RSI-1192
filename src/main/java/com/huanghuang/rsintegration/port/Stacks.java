package com.huanghuang.rsintegration.port;

import net.minecraft.world.item.ItemStack;

public final class Stacks {
    public static ItemStack copy(ItemStack stack, int count) {
        if (stack.isEmpty() || count <= 0) return ItemStack.EMPTY;
        ItemStack result = stack.copy();
        result.setCount(count);
        return result;
    }
}
