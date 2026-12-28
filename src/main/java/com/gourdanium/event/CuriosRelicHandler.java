package com.gourdanium.event;

import com.gourdanium.Gourdanium;
import com.gourdanium.registry.ModItems;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.Optional;

public class CuriosRelicHandler {
    private static final Identifier AMULET_HP_ID = Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "gourdian_amulet_health");
    private static final Identifier RING_FLIGHT_ID = Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "chaos_ring_flight");
    private static boolean curiosChecked = false;
    private static Method getCuriosInvMethod = null;
    private static Method findFirstCurioMethod = null;

    private static boolean hasCurioEquipped(Player player, Item item) {
        if (!curiosChecked) {
            curiosChecked = true;
            try {
                Class<?> apiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                getCuriosInvMethod = apiClass.getMethod("getCuriosInventory", net.minecraft.world.entity.LivingEntity.class);
            } catch (Throwable ignored) {}
        }
        if (getCuriosInvMethod == null) return false;
        try {
            Object opt = getCuriosInvMethod.invoke(null, player);
            if (opt instanceof Optional<?> optional && optional.isPresent()) {
                Object handler = optional.get();
                if (findFirstCurioMethod == null) {
                    findFirstCurioMethod = handler.getClass().getMethod("findFirstCurio", Item.class);
                }
                Object found = findFirstCurioMethod.invoke(handler, item);
                return found instanceof Optional<?> fOpt && fOpt.isPresent();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean hasInInventory(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) return true;
        }
        return false;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        // 1. Gourdian Amulet: +10 extra hearts (+20.0 Max Health) in inventory OR Necklace Curio slot
        boolean hasAmulet = hasInInventory(player, ModItems.GOURDIAN_AMULET.get())
                || hasCurioEquipped(player, ModItems.GOURDIAN_AMULET.get());
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            boolean active = maxHp.hasModifier(AMULET_HP_ID);
            if (hasAmulet && !active) {
                maxHp.addPermanentModifier(new AttributeModifier(AMULET_HP_ID, 20.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (!hasAmulet && active) {
                maxHp.removeModifier(AMULET_HP_ID);
                if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
            }
        }

        // 2. Chaos Ring: Creative Flight while equipped in a Ring Curio slot
        boolean hasRing = hasInInventory(player, ModItems.CHAOS_RING.get())
                || hasCurioEquipped(player, ModItems.CHAOS_RING.get());
        AttributeInstance flightAttr = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flightAttr != null) {
            boolean active = flightAttr.hasModifier(RING_FLIGHT_ID);
            if (hasRing && !active) {
                flightAttr.addPermanentModifier(new AttributeModifier(RING_FLIGHT_ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (!hasRing && active) {
                flightAttr.removeModifier(RING_FLIGHT_ID);
                if (!player.isCreative() && !player.isSpectator()) {
                    player.getAbilities().flying = false;
                    player.fallDistance = 0.0F;
                    player.onUpdateAbilities();
                }
            }
        }
    }
}
