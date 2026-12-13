package com.huanghuang.rsintegration;

import com.huanghuang.rsintegration.core.RsiBlocks;
import com.huanghuang.rsintegration.core.RsiCore;
import com.huanghuang.rsintegration.core.RsiItems;
import com.huanghuang.rsintegration.feature.doll.DollBlockItem;
import com.huanghuang.rsintegration.feature.doll.DollRegistry;
import com.huanghuang.rsintegration.feature.foodorder.FoodOrderTerminalItem;
import com.huanghuang.rsintegration.feature.experience.ResonantExperienceWandItem;
import com.huanghuang.rsintegration.storage.disk.UnifiedDiskVisibility;
import com.huanghuang.rsintegration.crafting.recovery.FluidRefundItem;
import com.huanghuang.rsintegration.crafting.fluid.token.FluidTokenItem;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.huanghuang.rsintegration.feature.resonance.backpack.ResonanceBackpackContainer;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public final class ModItems {

    

    /** Optional RS-owned entries are registered only by RSOptionalBootstrap. */
    public static RegistryObject<Item> RESONANCE_STORAGE_DISK;
    public static RegistryObject<Item> DIMENSIONAL_RESONANCE_DISK;
    public static RegistryObject<Item> RS_VOID_UPGRADE;
    public static RegistryObject<Item> UNIFIED_STORAGE_DISK;
    public static RegistryObject<Item> RESONANT_MANA_POOL;
    public static RegistryObject<Item> RESONANT_SOURCE_TANK;
    public static final RegistryObject<Item> ALCHEMIST_INK_FLUID = RsiItems.ALCHEMIST_INK_FLUID;
    public static final RegistryObject<Item> FLUID_REFUND = RsiItems.FLUID_REFUND;
    public static final RegistryObject<Item> ORDER_TERMINAL = RsiItems.ORDER_TERMINAL;
    public static final RegistryObject<Item> RESONANT_EXPERIENCE_WAND = RsiItems.RESONANT_EXPERIENCE_WAND;
    public static final RegistryObject<Item> INFINITY_WATER_DISK = RsiItems.INFINITY_WATER_DISK;
    public static final RegistryObject<Item> INFINITY_LAVA_DISK = RsiItems.INFINITY_LAVA_DISK;
    public static final RegistryObject<Item> HUANG_LOVE_DOLL = RsiItems.HUANG_LOVE_DOLL;
    public static final RegistryObject<Item> KK_DOLL = RsiItems.KK_DOLL;
    public static final RegistryObject<MenuType<?>> RESONANCE_BACKPACK = RsiItems.RESONANCE_BACKPACK;

    public static final CreativeModeTab RSI_TAB = new CreativeModeTab("rs_integration.main") {
            @Override public ItemStack makeIcon() {
                return new ItemStack(RESONANCE_STORAGE_DISK == null ? Items.CHEST : RESONANCE_STORAGE_DISK.get());
            }
            @Override public void fillItemList(net.minecraft.core.NonNullList<ItemStack> list) {
                java.util.function.Consumer<Item> output = item -> list.add(new ItemStack(item));
                        output.accept(ORDER_TERMINAL.get());
                        output.accept(RESONANT_EXPERIENCE_WAND.get());
                        output.accept(KK_DOLL.get());
                        if (RESONANCE_STORAGE_DISK != null) {
                            output.accept(RESONANCE_STORAGE_DISK.get());
                        }
                        if (DIMENSIONAL_RESONANCE_DISK != null) {
                            output.accept(DIMENSIONAL_RESONANCE_DISK.get());
                        }
                        if (RESONANT_MANA_POOL != null) {
                            output.accept(RESONANT_MANA_POOL.get());
                        }
                        if (RESONANT_SOURCE_TANK != null) {
                            output.accept(RESONANT_SOURCE_TANK.get());
                        }
                        if (UnifiedDiskVisibility.visible()) output.accept(UNIFIED_STORAGE_DISK.get());
                        output.accept(INFINITY_WATER_DISK.get());
                        output.accept(INFINITY_LAVA_DISK.get());
                        // Backpack upgrades are only registered when Sophisticated
                        // Backpacks is present. Look them up by registry name so we
                        // never link SophisticatedBackpacksItems (which would throw
                        // NoClassDefFoundError when SB is absent).
                        acceptIfPresent(output, "rs_pickup_upgrade");
                        acceptIfPresent(output, "rs_magnet_upgrade");
                        acceptIfPresent(output, "rs_refill_upgrade");
                        acceptIfPresent(output, "rs_feeding_upgrade");
                        acceptIfPresent(output, "rs_void_upgrade");
                    }
    };

    private ModItems() {}
        private static Item dollItem(net.minecraft.world.level.block.Block block, boolean original) {
            if (net.minecraftforge.fml.ModList.get().isLoaded("curios")) return com.huanghuang.rsintegration.port.CurioDolls.create(block, original);
            return original ? new DollBlockItem(block, new Item.Properties()) : new BlockItem(block, new Item.Properties());
        }

    private static void acceptIfPresent(java.util.function.Consumer<Item> output, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation(RsiCore.MOD_ID, path));
        if (item != null && item != Items.AIR) {
            output.accept(item);
        }
    }

    private static volatile Supplier<Item> infiniteWaterDiskFactory =
            () -> new Item(new Item.Properties().stacksTo(1));
    private static volatile Supplier<Item> infiniteLavaDiskFactory =
            () -> new Item(new Item.Properties().stacksTo(1));

    public static void setInfiniteDiskFactories(Supplier<Item> waterFactory, Supplier<Item> lavaFactory) {
        infiniteWaterDiskFactory = waterFactory;
        infiniteLavaDiskFactory = lavaFactory;
    }

    public static void init(IEventBus modBus) {
        RsiItems.bindCoreFactories(
                () -> new FluidTokenItem(tag -> FluidRefundItem.create(tag, null)),
                FluidRefundItem::new,
                FoodOrderTerminalItem::new,
                ResonantExperienceWandItem::new,
                () -> infiniteWaterDiskFactory.get(),
                () -> infiniteLavaDiskFactory.get(),
                () -> dollItem(DollRegistry.HUANG_LOVE_DOLL.get(), true),
                () -> dollItem(DollRegistry.KK_DOLL.get(), false),
                () -> IForgeMenuType.create(ResonanceBackpackContainer::new),
                RSI_TAB
        );
        RsiItems.init(modBus);
        
    }

    public static void registerOptionalResonance(IEventBus modBus,
                                                  Supplier<? extends Item> diskSupplier) {
        RESONANCE_STORAGE_DISK = RsiItems.registerOptionalItem("resonance_storage_disk", diskSupplier);
        RsiItems.RESONANCE_STORAGE_DISK = RESONANCE_STORAGE_DISK;
    }

    public static void registerOptionalVoidUpgrade(IEventBus modBus,
                                                    Supplier<? extends Item> supplier) {
        RS_VOID_UPGRADE = RsiItems.registerOptionalItem("rs_void_upgrade", supplier);
        RsiItems.RS_VOID_UPGRADE = RS_VOID_UPGRADE;
    }

    public static void registerOptionalUnifiedDisk(Supplier<? extends Item> supplier) {
        UNIFIED_STORAGE_DISK = RsiItems.registerOptionalItem("unified_storage_disk", supplier);
        RsiItems.UNIFIED_STORAGE_DISK = UNIFIED_STORAGE_DISK;
    }

    public static void registerOptionalBeyondDimensions(IEventBus modBus,
                                                         Supplier<? extends Item> diskSupplier) {
        DIMENSIONAL_RESONANCE_DISK = RsiItems.registerOptionalItem("resonance_network_generator", diskSupplier);
        RsiItems.DIMENSIONAL_RESONANCE_DISK = DIMENSIONAL_RESONANCE_DISK;
    }

    public static void registerOptionalMagicBlocks() {
        RESONANT_MANA_POOL = RsiItems.registerOptionalItem("resonant_mana_pool",
                () -> new BlockItem(RsiBlocks.RESONANT_MANA_POOL.get(), new Item.Properties()));
        RsiItems.RESONANT_MANA_POOL = RESONANT_MANA_POOL;
        RESONANT_SOURCE_TANK = RsiItems.registerOptionalItem("resonant_source_tank",
                () -> new BlockItem(RsiBlocks.RESONANT_SOURCE_TANK.get(), new Item.Properties()));
        RsiItems.RESONANT_SOURCE_TANK = RESONANT_SOURCE_TANK;
    }
}
