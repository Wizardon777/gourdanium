package com.gourdanium.block;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OreStemBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<OreStemBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.xmap(name -> OreCropType.valueOf(name.toUpperCase()), OreCropType::getId)
                    .fieldOf("ore_type").forGetter(b -> b.oreType),
            propertiesCodec()
    ).apply(instance, OreStemBlock::new));

    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(7.0, 0.0, 7.0, 9.0, 2.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 4.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 6.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 8.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 10.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 14.0, 9.0),
            Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
    };

    private final OreCropType oreType;

    public OreStemBlock(OreCropType oreType, BlockBehaviour.Properties properties) {
        super(properties);
        this.oreType = oreType;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() { return CODEC; }

    public OreCropType getOreType() { return oreType; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[state.getValue(AGE)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }

    public boolean hasGrowthCatalyst(LevelReader level, BlockPos pos) {
        return !GourdaniumConfig.REQUIRE_GROWTH_CATALYST.get() || !oreType.requiresGrowthCatalyst() || level.getBlockState(pos.below(2)).is(ModBlocks.GROWTH_CATALYST.get());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && hasGrowthCatalyst(level, pos)) {
            int age = state.getValue(AGE);
            if (age < MAX_AGE) {
                if (random.nextInt(GourdaniumConfig.STEM_GROWTH_DENOMINATOR.get()) == 0) {
                    level.setBlock(pos, state.setValue(AGE, age + 1), 2);
                }
            } else if (random.nextInt(GourdaniumConfig.ORE_SPAWN_DENOMINATOR.get()) == 0) {
                Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos targetPos = pos.relative(dir);
                BlockState belowTarget = level.getBlockState(targetPos.below());
                if (level.isEmptyBlock(targetPos) && belowTarget.isFaceSturdy(level, targetPos.below(), Direction.UP)) {
                    level.setBlockAndUpdate(targetPos, oreType.getOreBlock().defaultBlockState());
                    Block attachedStem = ModBlocks.ATTACHED_ORE_STEMS.get(oreType).get();
                    level.setBlockAndUpdate(pos, attachedStem.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir));
                }
            }
        }
    }

        public boolean trySpawnOre(ServerLevel level, BlockPos pos) {
        if (!hasGrowthCatalyst(level, pos)) return false;
        java.util.List<Direction> dirs = new java.util.ArrayList<>(java.util.List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        java.util.Collections.shuffle(dirs);
        for (Direction dir : dirs) {
            BlockPos targetPos = pos.relative(dir);
            BlockState belowTarget = level.getBlockState(targetPos.below());
            if (level.isEmptyBlock(targetPos) && belowTarget.isFaceSturdy(level, targetPos.below(), Direction.UP)) {
                level.setBlockAndUpdate(targetPos, oreType.getOreBlock().defaultBlockState());
                Block attachedStem = ModBlocks.ATTACHED_ORE_STEMS.get(oreType).get();
                level.setBlockAndUpdate(pos, attachedStem.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, dir));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) { return state.getValue(AGE) < MAX_AGE && hasGrowthCatalyst(level, pos); }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) { return true; }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int nextAge = Math.min(MAX_AGE, state.getValue(AGE) + Mth.nextInt(level.getRandom(), 2, 5));
        level.setBlock(pos, state.setValue(AGE, nextAge), 2);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(AGE); }
}
