package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.blockentity.BioGeneratorBlockEntity;
import com.gourdanium.blockentity.DnaSmasherBlockEntity;
import com.gourdanium.blockentity.GrowthAcceleratorBlockEntity;
import com.gourdanium.blockentity.PumpkinHarvesterBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Gourdanium.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DnaSmasherBlockEntity>> DNA_SMASHER =
            BLOCK_ENTITIES.register("dna_smasher", () -> new BlockEntityType<>(DnaSmasherBlockEntity::new, ModBlocks.PUMPKIN_DNA_SMASHER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BioGeneratorBlockEntity>> BIO_GENERATOR =
            BLOCK_ENTITIES.register("bio_generator", () -> new BlockEntityType<>(BioGeneratorBlockEntity::new, ModBlocks.PUMPKIN_BIO_GENERATOR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpkinHarvesterBlockEntity>> PUMPKIN_HARVESTER =
            BLOCK_ENTITIES.register("pumpkin_harvester", () -> new BlockEntityType<>(PumpkinHarvesterBlockEntity::new, ModBlocks.PUMPKIN_HARVESTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrowthAcceleratorBlockEntity>> GROWTH_ACCELERATOR =
            BLOCK_ENTITIES.register("growth_accelerator", () -> new BlockEntityType<>(GrowthAcceleratorBlockEntity::new,
                    ModBlocks.GROWTH_ACCELERATOR_T1.get(), ModBlocks.GROWTH_ACCELERATOR_T2.get(), ModBlocks.GROWTH_ACCELERATOR_T3.get()));

    public static void register(IEventBus eventBus) { BLOCK_ENTITIES.register(eventBus); }
}
