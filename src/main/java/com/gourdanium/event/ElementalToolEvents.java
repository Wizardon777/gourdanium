package com.gourdanium.event;

import com.gourdanium.Gourdanium;
import com.gourdanium.core.ElementType;
import com.gourdanium.item.ElementalAxeItem;
import com.gourdanium.item.ElementalHoeItem;
import com.gourdanium.item.ElementalPickaxeItem;
import com.gourdanium.item.ElementalShovelItem;
import com.gourdanium.item.ElementalToolHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = Gourdanium.MOD_ID)
public class ElementalToolEvents {
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Item tool = event.getTool().getItem();
        ElementType el = null;
        if (tool instanceof ElementalPickaxeItem p) el = p.getElement();
        else if (tool instanceof ElementalAxeItem a) el = a.getElement();
        else if (tool instanceof ElementalShovelItem s) el = s.getElement();
        else if (tool instanceof ElementalHoeItem h) el = h.getElement();

        if (el == ElementType.FIRE || el == ElementType.CHAOS) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack smelted = ElementalToolHelper.trySmelt(level, drop.getItem());
                if (smelted != drop.getItem()) {
                    drop.setItem(smelted);
                }
            }
        }
    }
}
