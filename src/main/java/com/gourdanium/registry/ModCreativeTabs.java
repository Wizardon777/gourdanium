package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Gourdanium.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GOURDANIUM_TAB = CREATIVE_TABS.register("gourdanium_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gourdanium"))
            .icon(() -> new ItemStack(ModItems.PUMPKIN_DNA_SMASHER_ITEM.get()))
            .displayItems((_, output) -> {
                output.accept(ModItems.PUMPKIN_DNA_SMASHER_ITEM.get());
                output.accept(ModItems.GROWTH_CATALYST_ITEM.get());
                output.accept(ModItems.GROWTH_ACCELERATOR_T1_ITEM.get());
                output.accept(ModItems.GROWTH_ACCELERATOR_T2_ITEM.get());
                output.accept(ModItems.GROWTH_ACCELERATOR_T3_ITEM.get());
                output.accept(ModItems.CHAOS_CHESTPLATE.get());
                output.accept(ModItems.CHAOS_LEGGINGS.get());
                output.accept(ModItems.CHAOS_BOOTS.get());
                output.accept(ModItems.GOURDIAN_HEART.get());
                output.accept(ModItems.GOURDIAN_TROPHY.get());
                output.accept(ModItems.GOURDIAN_ACOLYTE_SPAWN_EGG.get());
                output.accept(ModItems.GOURDIAN_AMULET.get());
                output.accept(ModItems.CHAOS_RING.get());
                output.accept(ModItems.SANCTUM_COMPASS.get());
                output.accept(ModItems.CHAOS_BOW.get());
                output.accept(ModItems.GOURDIAN_STAFF.get());
                output.accept(ModItems.COLORFUL_ORE_ITEM.get());
                output.accept(ModItems.COLORFUL_ELEMENT.get());
                output.accept(ModItems.PUMPKIN_BIO_GENERATOR_ITEM.get());
                output.accept(ModItems.PUMPKIN_HARVESTER_ITEM.get());
                for (ElementType element : ElementType.values()) {
                    output.accept(ModItems.ELEMENTAL_ORE_ITEMS.get(element).get());
                    output.accept(ModItems.ELEMENTS.get(element).get());
                    output.accept(ModItems.ELEMENTAL_MASK_ITEMS.get(element).get());
                    output.accept(ModItems.ELEMENTAL_SWORDS.get(element).get());
                    output.accept(ModItems.ELEMENTAL_PICKAXES.get(element).get());
                    output.accept(ModItems.ELEMENTAL_AXES.get(element).get());
                    output.accept(ModItems.ELEMENTAL_SHOVELS.get(element).get());
                    output.accept(ModItems.ELEMENTAL_HOES.get(element).get());
                    output.accept(ModItems.ELEMENTAL_ARROWS.get(element).get());
                }
                for (OreCropType crop : OreCropType.values()) {
                    if (!crop.isEnabled()) continue;
                    output.accept(ModItems.ORE_PUMPKIN_SEEDS.get(crop).get());
                }
            })
            .build());

    public static void register(IEventBus eventBus) { CREATIVE_TABS.register(eventBus); }
}
