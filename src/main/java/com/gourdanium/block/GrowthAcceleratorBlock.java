package com.gourdanium.block;

import com.gourdanium.blockentity.GrowthAcceleratorBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class GrowthAcceleratorBlock extends BaseEntityBlock {
    public static final MapCodec<GrowthAcceleratorBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("tier").forGetter(b -> b.tier),
            propertiesCodec()
    ).apply(inst, GrowthAcceleratorBlock::new));

    private final int tier;

    public GrowthAcceleratorBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowthAcceleratorBlockEntity(pos, state, tier);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : (lvl, p, st, be) -> {
            if (be instanceof GrowthAcceleratorBlockEntity accel) {
                GrowthAcceleratorBlockEntity.serverTick(lvl, p, st, accel);
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof GrowthAcceleratorBlockEntity accel) {
            sp.sendSystemMessage(Component.literal(
                    "Growth Accelerator T" + tier + " | FE: " + accel.energyStorage.getAmountAsInt() + " / " + accel.energyStorage.getCapacityAsInt()
                            + " (" + accel.getFePerTick() + " FE/t)"
            ), true);
        }
        return InteractionResult.SUCCESS;
    }
}
