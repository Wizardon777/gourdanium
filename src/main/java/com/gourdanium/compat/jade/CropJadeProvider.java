package com.gourdanium.compat.jade;

import com.gourdanium.Gourdanium;
import com.gourdanium.GourdaniumConfig;
import com.gourdanium.block.AttachedOreStemBlock;
import com.gourdanium.block.OreStemBlock;
import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum CropJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final Identifier UID = Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "crop_overlay");

    @Override
    public Identifier getUid() { return UID; }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var state = accessor.getBlockState();
        var block = state.getBlock();
        OreCropType crop = block instanceof OreStemBlock s ? s.getOreType()
                : block instanceof AttachedOreStemBlock a ? a.getOreType() : null;
        if (crop == null) return;

        if (block instanceof OreStemBlock) {
            int age = state.getValue(OreStemBlock.AGE);
            tooltip.add(Component.literal(age < 7 ? String.format("Growth: %d%% (Stage %d/7)", (age * 100) / 7, age) : "Growth: Mature (Spawning Ore)")
                    .withStyle(age < 7 ? ChatFormatting.YELLOW : ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("Status: Attached to Ore Block").withStyle(ChatFormatting.GREEN));
        }

        tooltip.add(Component.literal("Produces: " + crop.getDisplayName() + " Ore").withStyle(ChatFormatting.AQUA));
        boolean hasCat = accessor.getLevel().getBlockState(accessor.getPosition().below(2)).is(ModBlocks.GROWTH_CATALYST.get());
        boolean reqCat = GourdaniumConfig.REQUIRE_GROWTH_CATALYST.get() && crop.requiresGrowthCatalyst();
        tooltip.add(Component.literal(hasCat ? "Growth Catalyst: Active (Boosted)" : reqCat ? "Growth Catalyst: Required Below Farmland!" : "Growth Catalyst: None (Optional)")
                .withStyle(hasCat ? ChatFormatting.LIGHT_PURPLE : reqCat ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
