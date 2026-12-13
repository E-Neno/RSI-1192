package com.huanghuang.rsintegration.port;

import com.huanghuang.rsintegration.feature.doll.DollBlockItem;
import com.huanghuang.rsintegration.feature.doll.DollCurioItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class CurioDolls {
    public static Item create(Block block, boolean original) {
        return original ? new Original(block) : new Second(block);
    }
    private static class Original extends DollBlockItem implements Wearable {
        Original(Block block) { super(block, new Item.Properties()); }
    }
    private static class Second extends BlockItem implements Wearable {
        Second(Block block) { super(block, new Item.Properties()); }
    }
    private interface Wearable extends ICurioItem {
        DollCurioItem behavior = new DollCurioItem();
        default void onEquip(SlotContext slot, ItemStack old, ItemStack stack) { behavior.onEquip(slot, old, stack); }
        default void onUnequip(SlotContext slot, ItemStack next, ItemStack stack) { behavior.onUnequip(slot, next, stack); }
        default boolean canEquip(SlotContext slot, ItemStack stack) { return behavior.canEquip(slot, stack); }
        default void curioTick(SlotContext slot, ItemStack stack) { behavior.curioTick(slot, stack); }
        default com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getAttributeModifiers(SlotContext slot, java.util.UUID id, ItemStack stack) {
            return behavior.getAttributeModifiers(slot, id, stack);
        }
    }
}
