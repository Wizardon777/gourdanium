package com.gourdanium.event;

import com.gourdanium.Gourdanium;
import com.gourdanium.GourdaniumConfig;
import com.gourdanium.block.ElementalPumpkinMaskBlock;
import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ChaosSetEffect;
import com.gourdanium.core.ElementType;
import com.gourdanium.network.ChaosTogglePayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.gourdanium.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Gourdanium.MOD_ID)
public class ElementalMaskEvents {

    private static final Identifier CHAOS_SET_HEALTH_ID = Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_set_bonus_health");

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living)) return;
        if (living.level().isClientSide()) return;

        if (living.tickCount % 2 == 0) {
            float hue = ((living.tickCount % 200) / 200.0F);
            int rgb = Mth.hsvToRgb(hue, 0.85F, 1.0F) & 0xFFFFFF;
            DyedItemColor dyed = new DyedItemColor(rgb);
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack armor = living.getItemBySlot(slot);
                if (armor.is(ModItems.CHAOS_CHESTPLATE.get()) || armor.is(ModItems.CHAOS_LEGGINGS.get()) || armor.is(ModItems.CHAOS_BOOTS.get())) {
                    armor.set(DataComponents.DYED_COLOR, dyed);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        if (player.tickCount % 20 != 0) return;

        if (!player.isSpectator() && player.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            net.minecraft.core.BlockPos center = player.blockPosition();
            for (net.minecraft.core.BlockPos bp : net.minecraft.core.BlockPos.betweenClosed(center.offset(-18, -6, -18), center.offset(18, 6, 18))) {
                net.minecraft.world.level.block.state.BlockState bs = sl.getBlockState(bp);
if (bs.is(com.gourdanium.registry.ModBlocks.ELEMENTAL_MASKS.get(ElementType.CHAOS).get()) && bs.getValue(ElementalPumpkinMaskBlock.GUARDED)) {
ElementalPumpkinMaskBlock.triggerSanctumAmbush(sl, bp.immutable(), bs);
break;
}
}
}

        ItemStack headStack = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean fullChaosSet = headStack.is(ModItems.ELEMENTAL_MASK_ITEMS.get(ElementType.CHAOS).get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.CHAOS_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.CHAOS_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.CHAOS_BOOTS.get());

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            if (fullChaosSet && !maxHealth.hasModifier(CHAOS_SET_HEALTH_ID)) {
                maxHealth.addPermanentModifier(new AttributeModifier(CHAOS_SET_HEALTH_ID, GourdaniumConfig.CHAOS_SET_BONUS_HEALTH.get(), AttributeModifier.Operation.ADD_VALUE));
            } else if (!fullChaosSet && maxHealth.hasModifier(CHAOS_SET_HEALTH_ID)) {
                maxHealth.removeModifier(CHAOS_SET_HEALTH_ID);
                if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
            }
        }

        if (!GourdaniumConfig.ENABLE_MASK_EFFECTS.get()) return;
        if (!(headStack.getItem() instanceof BlockItem blockItem)) return;
        if (!(blockItem.getBlock() instanceof ElementalPumpkinMaskBlock mask)) return;

        switch (mask.getElement()) {
            case EARTH -> {
                giveBuff(player, MobEffects.RESISTANCE, 0);
                giveBuff(player, MobEffects.HASTE, 0);
            }
            case WATER -> {
                giveBuff(player, MobEffects.WATER_BREATHING, 0);
                giveBuff(player, MobEffects.DOLPHINS_GRACE, 0);
            }
            case FIRE -> giveBuff(player, MobEffects.FIRE_RESISTANCE, 0);
            case AIR -> {
                giveBuff(player, MobEffects.SLOW_FALLING, 0);
                giveBuff(player, MobEffects.JUMP_BOOST, 1);
            }
            case LIGHT -> {
                giveBuff(player, MobEffects.NIGHT_VISION, 0);
                giveBuff(player, MobEffects.GLOWING, 0);
            }
            case DARK -> {
                giveBuff(player, MobEffects.INVISIBILITY, 0);
                giveBuff(player, MobEffects.SPEED, 0);
            }
            case LIFE -> {
                giveBuff(player, MobEffects.REGENERATION, 0);
                giveBuff(player, MobEffects.SATURATION, 0);
            }
            case DEATH -> {
                giveBuff(player, MobEffects.STRENGTH, 0);
                player.removeEffect(MobEffects.WITHER);
            }
            case CHAOS -> {
                int effMask = ChaosSetEffect.getMask(player);
                for (ChaosSetEffect eff : ChaosSetEffect.values()) {
                    if (ChaosSetEffect.isEnabled(effMask, eff)) {
                        if (eff == ChaosSetEffect.WITHER_IMMUNITY) player.removeEffect(MobEffects.WITHER);
                        else if (eff.getEffect() != null) giveBuff(player, eff.getEffect(), eff.getAmplifier());
                    } else if (eff.getEffect() != null && player.hasEffect(eff.getEffect())) {
                        player.removeEffect(eff.getEffect());
                    }
                }
            }
        }
    }

    private static void giveBuff(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int amplifier) {
        // Night Vision uses 260 ticks (13s) so the vanilla low-duration flicker never triggers
        int duration = effect == MobEffects.NIGHT_VISION ? 260 : 60;
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new ChaosTogglePayload(ChaosSetEffect.getMask(sp), ChaosGearEffect.getToolMask(sp), ChaosGearEffect.getSwordMask(sp)));
    }
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        ChaosSetEffect.setMask(event.getEntity(), ChaosSetEffect.getMask(event.getOriginal()));
        ChaosGearEffect.setToolMask(event.getEntity(), ChaosGearEffect.getToolMask(event.getOriginal()));
        ChaosGearEffect.setSwordMask(event.getEntity(), ChaosGearEffect.getSwordMask(event.getOriginal()));
        if (event.getEntity() instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new ChaosTogglePayload(ChaosSetEffect.getMask(sp), ChaosGearEffect.getToolMask(sp), ChaosGearEffect.getSwordMask(sp)));
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGH)
    public static void onSanctumChestOpened(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        if (sl.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        if (!(sl.getBlockEntity(event.getPos()) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container)) return;
        var lt = container.getLootTable();
        if (lt == null || !lt.identifier().equals(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chests/gourdian_sanctum"))) return;

        net.minecraft.core.BlockPos pos = event.getPos();
        sl.playSound(null, pos, net.minecraft.sounds.SoundEvents.RAID_HORN.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.3F, 0.85F);
        int[][] offsets = {{3, 0}, {-3, 0}, {0, 3}, {0, -3}};
        int spawned = 0;
        for (int[] off : offsets) {
            if (spawned >= 3) break;
            net.minecraft.core.BlockPos raw = pos.offset(off[0], 0, off[1]);
            int topY = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, raw.getX(), raw.getZ());
            net.minecraft.core.BlockPos spawnPos = Math.abs(topY - pos.getY()) <= 4 ? new net.minecraft.core.BlockPos(raw.getX(), topY, raw.getZ()) : raw;
            if (spawnPos.equals(pos)) continue;
            com.gourdanium.entity.GourdianAcolyteEntity acolyte = com.gourdanium.registry.ModEntities.GOURDIAN_ACOLYTE.get().create(sl, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
            if (acolyte != null) {
                acolyte.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                acolyte.equipSanctumGear(sl.getRandom());
                sl.addFreshEntity(acolyte);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5, 25, 0.4, 0.6, 0.4, 0.08);
                spawned++;
            }
        }
        event.getEntity().sendOverlayMessage(net.minecraft.network.chat.Component.literal("Sanctum Acolytes rise to defend the Sanctum's treasure!").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
    }
}
