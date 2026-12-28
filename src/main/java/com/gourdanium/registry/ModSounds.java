package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, Gourdanium.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GOURDIAN_BOSS_THEME =
            SOUNDS.register("music.gourdian_boss_theme",
                    () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "music.gourdian_boss_theme")));

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
