package com.gourdanium.block;

import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;

public class AttachedOreStemBlock extends VegetationBlock {
    public static final MapCodec<AttachedOreStemBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.xmap(name -> OreCropType.valueOf(name.toUpperCase()), OreCropType::getId)
                    .fieldOf("ore_type").forGetter(b -> b.oreType),
            propertiesCodec()
    ).apply(instance, AttachedOreStemBlock::new));

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.SOUTH, Block.box(6.0, 0.0, 6.0, 10.0, 10.0, 16.0),
            Direction.WEST, Block.box(0.0, 0.0, 6.0, 10.0, 10.0, 10.0),
            Direction.NORTH, Block.box(6.0, 0.0, 0.0, 10.0, 10.0, 10.0),
            Direction.EAST, Block.box(6.0, 0.0, 6.0, 16.0, 10.0, 10.0)
    );

    private final OreCropType oreType;

    public AttachedOreStemBlock(OreCropType oreType, BlockBehaviour.Properties properties) {
        super(properties);
        this.oreType = oreType;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() { return CODEC; }

    public OreCropType getOreType() { return oreType; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.getOrDefault(state.getValue(FACING), SHAPES.get(Direction.NORTH));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) { return state.is(Blocks.FARMLAND); }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!neighborState.is(oreType.getOreBlock()) && direction == state.getValue(FACING)) {
            return ModBlocks.ORE_STEMS.get(oreType).get().defaultBlockState().setValue(OreStemBlock.AGE, OreStemBlock.MAX_AGE);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
}
