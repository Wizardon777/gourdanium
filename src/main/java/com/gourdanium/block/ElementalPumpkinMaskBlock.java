package com.gourdanium.block;

import com.gourdanium.client.RitualGhostRenderer;
import com.gourdanium.core.ElementType;
import com.gourdanium.entity.GourdianAcolyteEntity;
import com.gourdanium.entity.GourdianEntity;
import com.gourdanium.registry.ModEntities;
import com.gourdanium.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class ElementalPumpkinMaskBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty GUARDED = BooleanProperty.create("guarded");
    public static final MapCodec<ElementalPumpkinMaskBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.xmap(name -> ElementType.valueOf(name.toUpperCase()), ElementType::getId)
                    .fieldOf("element").forGetter(b -> b.element),
            propertiesCodec()
    ).apply(instance, ElementalPumpkinMaskBlock::new));

    public static final List<BlockPos> RING_OFFSETS = List.of(
            new BlockPos(3, 0, 0), new BlockPos(-3, 0, 0),
            new BlockPos(0, 0, 3), new BlockPos(0, 0, -3),
            new BlockPos(2, 0, 2), new BlockPos(2, 0, -2),
            new BlockPos(-2, 0, 2), new BlockPos(-2, 0, -2)
    );

    private static final List<BlockPos> ACOLYTE_OFFSETS = List.of(
            new BlockPos(5, 0, 0), new BlockPos(-5, 0, 0), new BlockPos(0, 0, 5)
    );

    private final ElementType element;

    public ElementalPumpkinMaskBlock(ElementType element, BlockBehaviour.Properties properties) {
        super(properties);
        this.element = element;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(GUARDED, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    public ElementType getElement() {
        return element;
    }

    public static void triggerSanctumAmbush(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ElementalPumpkinMaskBlock mask) || mask.getElement() != ElementType.CHAOS) return;
        if (!state.getValue(GUARDED)) return;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;

        level.setBlock(pos, state.setValue(GUARDED, false), 2);
        level.playSound(null, pos, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1.3F, 0.85F);

        for (BlockPos off : ACOLYTE_OFFSETS) {
            BlockPos rawPos = pos.offset(off);
            int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rawPos.getX(), rawPos.getZ());
            BlockPos spawnPos = Math.abs(topY - pos.getY()) <= 5 ? new BlockPos(rawPos.getX(), topY, rawPos.getZ()) : rawPos;
            GourdianAcolyteEntity acolyte = ModEntities.GOURDIAN_ACOLYTE.get().create(level, EntitySpawnReason.STRUCTURE);
            if (acolyte != null) {
                acolyte.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                acolyte.equipSanctumGear(level.getRandom());
                level.addFreshEntity(acolyte);
                level.sendParticles(ParticleTypes.WITCH, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5, 25, 0.4, 0.6, 0.4, 0.08);
            }
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(24.0), pl -> !pl.isSpectator())) {
            p.sendOverlayMessage(Component.literal("Sanctum Acolytes rise to defend the Gourdian Sanctum!").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (this.element == ElementType.CHAOS && stack.is(ModItems.ELEMENTS.get(ElementType.CHAOS).get())) {
            Set<ElementType> found = EnumSet.noneOf(ElementType.class);
            List<BlockPos> missingPositions = new ArrayList<>();
            for (BlockPos offset : RING_OFFSETS) {
                BlockPos ringPos = pos.offset(offset);
                BlockState ringState = level.getBlockState(ringPos);
                if (ringState.getBlock() instanceof ElementalPumpkinMaskBlock mask && mask.getElement() != ElementType.CHAOS) {
                    found.add(mask.getElement());
                } else {
                    missingPositions.add(ringPos);
                }
            }

            if (found.size() < 8) {
                if (level.isClientSide()) {
                    RitualGhostRenderer.showMissingGhosts(pos, missingPositions, 300);
                } else if (level instanceof ServerLevel serverLevel) {
                    DustParticleOptions ghostOrange = new DustParticleOptions(0xFF8C00, 1.4F);
                    for (BlockPos mp : missingPositions) {
                        serverLevel.sendParticles(ghostOrange, mp.getX() + 0.5, mp.getY() + 0.5, mp.getZ() + 0.5, 18, 0.35, 0.35, 0.35, 0.01);
                    }
                    player.sendOverlayMessage(Component.literal("Ritual incomplete (" + found.size() + "/8 unique Elemental Masks) — Ghost Pumpkins show missing spots!").withStyle(ChatFormatting.GOLD));
                }
                return InteractionResult.SUCCESS;
            }

            if (!(level instanceof ServerLevel serverLevel)) {
                RitualGhostRenderer.clearGhosts();
                return InteractionResult.SUCCESS;
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            for (BlockPos offset : RING_OFFSETS) {
                BlockPos ringPos = pos.offset(offset);
                serverLevel.sendParticles(ParticleTypes.PORTAL, ringPos.getX() + 0.5, ringPos.getY() + 0.5, ringPos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.1);
                serverLevel.removeBlock(ringPos, false);
            }
            serverLevel.removeBlock(pos, false);

            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                bolt.setVisualOnly(true);
                serverLevel.addFreshEntity(bolt);
            }

            GourdianEntity boss = ModEntities.GOURDIAN.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (boss != null) {
                boss.setPos(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5);
                boss.setArenaCenter(pos);
                serverLevel.addFreshEntity(boss);
                serverLevel.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.85F);
                player.sendOverlayMessage(Component.literal("The Gourdian has awakened! Stay inside the 18-block arena!").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(GUARDED, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, GUARDED);
    }
}
