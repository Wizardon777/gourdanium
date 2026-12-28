package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.entity.GourdianEntity;
import com.gourdanium.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.List;

@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class GourdianBossMusicHandler {
    private static BossMusicInstance activeTrack = null;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            activeTrack = null;
            return;
        }
        List<GourdianEntity> bosses = mc.level.getEntitiesOfClass(
                GourdianEntity.class,
                new AABB(mc.player.blockPosition()).inflate(28.0),
                GourdianEntity::isAlive
        );
        if (!bosses.isEmpty()) {
            mc.getMusicManager().stopPlaying();
            if (activeTrack == null || activeTrack.isStopped() || !mc.getSoundManager().isActive(activeTrack)) {
                activeTrack = new BossMusicInstance(bosses.getFirst());
                mc.getSoundManager().play(activeTrack);
            }
        } else if (activeTrack != null) {
            activeTrack.stopTrack();
            activeTrack = null;
        }
    }

    private static class BossMusicInstance extends AbstractTickableSoundInstance {
        private final GourdianEntity boss;

        protected BossMusicInstance(GourdianEntity boss) {
            super(ModSounds.GOURDIAN_BOSS_THEME.get(), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            this.boss = boss;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.85F;
            this.attenuation = Attenuation.NONE;
            this.relative = true;
        }

        public void stopTrack() {
            this.stop();
        }

        @Override
        public void tick() {
            if (this.boss == null || !this.boss.isAlive() || this.boss.isRemoved()) {
                this.stop();
            }
        }
    }
}
