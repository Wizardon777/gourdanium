package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.entity.GourdianAcolyteEntity;
import com.gourdanium.entity.GourdianEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Gourdanium.MOD_ID);

    public static final ResourceKey<EntityType<?>> GOURDIAN_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "gourdian"));

    public static final DeferredHolder<EntityType<?>, EntityType<GourdianEntity>> GOURDIAN =
            ENTITY_TYPES.register("gourdian", () -> EntityType.Builder.of(GourdianEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 2.7F)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build(GOURDIAN_KEY));

    public static final ResourceKey<EntityType<?>> GOURDIAN_ACOLYTE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "gourdian_acolyte"));

    public static final DeferredHolder<EntityType<?>, EntityType<GourdianAcolyteEntity>> GOURDIAN_ACOLYTE =
            ENTITY_TYPES.register("gourdian_acolyte", () -> EntityType.Builder.of(GourdianAcolyteEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(GOURDIAN_ACOLYTE_KEY));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
