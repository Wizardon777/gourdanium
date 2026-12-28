package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.blockentity.BioGeneratorBlockEntity;
import com.gourdanium.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Locale;

@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class BioFuelTooltips {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModItems.GROWTH_CATALYST_ITEM.get())) {
            event.getToolTip().add(Component.literal("Place directly beneath Farmland to grow high-tier seeds").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        BioGeneratorBlockEntity.FuelSpec spec = BioGeneratorBlockEntity.getFuelSpec(event.getItemStack().getItem());
        if (spec != null) {
            long totalFe = (long) spec.ticks() * spec.fePerTick();
            String seconds = String.format(Locale.ROOT, "%.1f", spec.ticks() / 20.0);
            event.getToolTip().add(Component.literal("Bio-Generator: ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(String.format(Locale.ROOT, "%,d FE", totalFe)).withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" (" + spec.fePerTick() + " FE/t, " + seconds + "s)").withStyle(ChatFormatting.GRAY)));
        }
    }
}
