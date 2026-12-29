package com.gourdanium;

import com.gourdanium.entity.GourdianAcolyteEntity;
import com.gourdanium.entity.GourdianEntity;
import com.gourdanium.event.CuriosRelicHandler;
import com.gourdanium.event.GourdianHeartAnvilHandler;
import com.gourdanium.network.ChaosTogglePayload;
import com.gourdanium.registry.*;
import com.mojang.logging.LogUtils;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(Gourdanium.MOD_ID)
public class Gourdanium {
    public static final String MOD_ID = "gourdanium";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Gourdanium(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModSounds.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, GourdaniumConfig.SPEC);

        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(GourdianHeartAnvilHandler::onAnvilUpdate);
        NeoForge.EVENT_BUS.addListener(CuriosRelicHandler::onPlayerTick);
        LOGGER.info("Gourdanium initialized!");
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GOURDIAN.get(), GourdianEntity.createGourdianAttributes().build());
        event.put(ModEntities.GOURDIAN_ACOLYTE.get(), GourdianAcolyteEntity.createAcolyteAttributes().build());
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                ModEntities.GOURDIAN_ACOLYTE.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) ->
                        level.getDifficulty() != Difficulty.PEACEFUL && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DNA_SMASHER.get(), (be, _) -> be.itemHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.DNA_SMASHER.get(), (be, _) -> be.energyStorage);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.DNA_SMASHER.get(), (be, _) -> be.fluidHandler);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BIO_GENERATOR.get(), (be, _) -> be.itemHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BIO_GENERATOR.get(), (be, _) -> be.energyStorage);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.GROWTH_ACCELERATOR.get(), (be, _) -> be.energyStorage);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.PUMPKIN_HARVESTER.get(), (be, _) -> be.itemHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PUMPKIN_HARVESTER.get(), (be, _) -> be.energyStorage);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(MOD_ID).playBidirectional(ChaosTogglePayload.TYPE, ChaosTogglePayload.STREAM_CODEC,
                ChaosTogglePayload::handleServer);
    }
}
