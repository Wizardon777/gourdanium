package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.menu.BioGeneratorMenu;
import com.gourdanium.menu.DnaSmasherMenu;
import com.gourdanium.menu.PumpkinHarvesterMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Gourdanium.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<DnaSmasherMenu>> DNA_SMASHER_MENU =
            MENUS.register("dna_smasher_menu", () -> IMenuTypeExtension.create(DnaSmasherMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PumpkinHarvesterMenu>> PUMPKIN_HARVESTER_MENU =
            MENUS.register("pumpkin_harvester_menu", () -> IMenuTypeExtension.create(PumpkinHarvesterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BioGeneratorMenu>> BIO_GENERATOR_MENU =
            MENUS.register("bio_generator_menu", () -> IMenuTypeExtension.create(BioGeneratorMenu::new));

    public static void register(IEventBus eventBus) { MENUS.register(eventBus); }
}
