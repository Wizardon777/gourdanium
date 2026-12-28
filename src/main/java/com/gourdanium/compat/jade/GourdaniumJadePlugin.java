package com.gourdanium.compat.jade;

import com.gourdanium.Gourdanium;
import com.gourdanium.block.AttachedOreStemBlock;
import com.gourdanium.block.BioGeneratorBlock;
import com.gourdanium.block.OreStemBlock;
import com.gourdanium.block.DnaSmasherBlock;
import com.gourdanium.block.GrowthAcceleratorBlock;
import com.gourdanium.block.PumpkinHarvesterBlock;
import com.gourdanium.blockentity.BioGeneratorBlockEntity;
import com.gourdanium.blockentity.DnaSmasherBlockEntity;
import com.gourdanium.blockentity.GrowthAcceleratorBlockEntity;
import com.gourdanium.blockentity.PumpkinHarvesterBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class GourdaniumJadePlugin implements IWailaPlugin {

    public static final Identifier MACHINE_OVERLAY_UID =
            Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "machine_overlay");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, BioGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, DnaSmasherBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, PumpkinHarvesterBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, GrowthAcceleratorBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, BioGeneratorBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, DnaSmasherBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, PumpkinHarvesterBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, GrowthAcceleratorBlock.class);
        registration.registerBlockComponent(CropJadeProvider.INSTANCE, OreStemBlock.class);
        registration.registerBlockComponent(CropJadeProvider.INSTANCE, AttachedOreStemBlock.class);
    }

    public enum MachineDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() { return MACHINE_OVERLAY_UID; }

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            BlockEntity be = accessor.getBlockEntity();
            if (be instanceof BioGeneratorBlockEntity gen) {
                tag.putInt("g_type", 1);
                tag.putInt("burn", gen.dataAccess.get(0));
                tag.putInt("maxBurn", gen.dataAccess.get(1));
                tag.putInt("fe", gen.dataAccess.get(2));
                tag.putInt("maxFe", gen.dataAccess.get(3));
                tag.putInt("rate", gen.dataAccess.get(4));
            } else if (be instanceof DnaSmasherBlockEntity smasher) {
                tag.putInt("g_type", 2);
                tag.putInt("prog", smasher.data.get(0));
                tag.putInt("maxProg", smasher.data.get(1));
                tag.putInt("fe", smasher.data.get(2));
                tag.putInt("maxFe", smasher.data.get(3));
                tag.putInt("water", smasher.data.get(4));
                tag.putInt("maxWater", smasher.data.get(5));
                tag.putInt("xp", smasher.data.get(6));
                tag.putInt("maxXp", smasher.data.get(7));
            } else if (be instanceof PumpkinHarvesterBlockEntity harv) {
                tag.putInt("g_type", 3);
                tag.putInt("fe", harv.data.get(0));
                tag.putInt("maxFe", harv.data.get(1));
                tag.putInt("hasPick", harv.data.get(2));
                tag.putInt("rsMode", harv.data.get(4));
            } else if (be instanceof GrowthAcceleratorBlockEntity accel) {
                tag.putInt("g_type", 4);
                tag.putInt("fe", accel.energyStorage.getAmountAsInt());
                tag.putInt("maxFe", accel.energyStorage.getCapacityAsInt());
                tag.putInt("rate", accel.getFePerTick());
                if (accessor.getBlock() instanceof GrowthAcceleratorBlock gab) {
                    tag.putInt("tier", gab.getTier());
                }
            }
        }
    }

    public enum MachineComponentProvider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public Identifier getUid() { return MACHINE_OVERLAY_UID; }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            int type = tag.getIntOr("g_type", 0);
            if (type == 0) return;

            int fe = tag.getIntOr("fe", 0);
            int maxFe = tag.getIntOr("maxFe", 0);
            if (maxFe > 0) {
                tooltip.add(Component.literal(String.format("Energy: %,d / %,d FE", fe, maxFe))
                        .withStyle(ChatFormatting.GOLD));
            }

            switch (type) {
                case 1 -> {
                    int burn = tag.getIntOr("burn", 0);
                    int maxBurn = tag.getIntOr("maxBurn", 0);
                    int rate = tag.getIntOr("rate", 0);
                    if (burn > 0 && maxBurn > 0) {
                        int pct = (burn * 100) / maxBurn;
                        tooltip.add(Component.literal(String.format("Generating: +%d FE/t (%d%%)", rate, pct))
                                .withStyle(ChatFormatting.GREEN));
                    } else {
                        tooltip.add(Component.literal("Status: Idle (No Fuel)").withStyle(ChatFormatting.GRAY));
                    }
                }
                case 2 -> {
                    int water = tag.getIntOr("water", 0);
                    int maxWater = tag.getIntOr("maxWater", 16000);
                    int xp = tag.getIntOr("xp", 0);
                    int maxXp = tag.getIntOr("maxXp", 150);
                    int prog = tag.getIntOr("prog", 0);
                    int maxProg = tag.getIntOr("maxProg", 100);
                    tooltip.add(Component.literal(String.format("Water: %,d / %,d mB", water, maxWater))
                            .withStyle(ChatFormatting.AQUA));
                    tooltip.add(Component.literal(String.format("XP Buffer: %d / %d pts", xp, maxXp))
                            .withStyle(ChatFormatting.GREEN));
                    if (prog > 0 && maxProg > 0) {
                        int pct = (prog * 100) / maxProg;
                        tooltip.add(Component.literal(String.format("Splicing: %d%%", pct))
                                .withStyle(ChatFormatting.YELLOW));
                    }
                }
                case 3 -> {
                    boolean hasPick = tag.getIntOr("hasPick", 0) == 1;
                    int rsMode = tag.getIntOr("rsMode", 0);
                    String rsLabel = switch (rsMode) {
                        case 1 -> "On with Signal";
                        case 2 -> "Off with Signal";
                        default -> "Ignored";
                    };
                    tooltip.add(Component.literal("Tool: " + (hasPick ? "Pickaxe Ready" : "Missing Pickaxe!"))
                            .withStyle(hasPick ? ChatFormatting.GREEN : ChatFormatting.RED));
                    tooltip.add(Component.literal("Redstone: " + rsLabel)
                            .withStyle(ChatFormatting.GRAY));
                }
                case 4 -> {
                    int rate = tag.getIntOr("rate", 0);
                    int tier = tag.getIntOr("tier", 1);
                    String area = switch (tier) { case 2 -> "5x3x5"; case 3 -> "7x5x7"; default -> "3x3x3"; };
                    boolean active = fe >= rate;
                    tooltip.add(Component.literal(String.format("Draw: %d FE/t | Area: %s (%s)", rate, area, active ? "Active" : "No Power"))
                            .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED));
                }
            }
        }
    }
}
