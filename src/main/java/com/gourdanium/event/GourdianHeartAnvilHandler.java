package com.gourdanium.event;

import com.gourdanium.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

public class GourdianHeartAnvilHandler {
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || !right.is(ModItems.GOURDIAN_HEART.get())) return;
        if ((!left.isDamageableItem() && !left.has(DataComponents.MAX_DAMAGE)) || left.has(DataComponents.UNBREAKABLE)) return;

        ItemStack out = left.copy();
        out.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        out.setDamageValue(0);
        event.setOutput(out);
        event.setXpCost(15);
        event.setMaterialCost(1);
    }
}
