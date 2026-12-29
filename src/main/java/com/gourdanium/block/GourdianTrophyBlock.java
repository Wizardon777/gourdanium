package com.gourdanium.block;

import com.gourdanium.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GourdianTrophyBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<GourdianTrophyBlock> CODEC = simpleCodec(GourdianTrophyBlock::new);
    public static final BooleanProperty EMPOWERED = BooleanProperty.create("empowered");
    private static final VoxelShape SHAPE = Block.box(2.5, 0.0, 2.5, 13.5, 16.0, 13.5);

    public GourdianTrophyBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EMPOWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EMPOWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(EMPOWERED, false);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide()) level.scheduleTick(pos, this, 40);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        double radius = state.getValue(EMPOWERED) ? 32.0 : 16.0;
        AABB aura = new AABB(pos).inflate(radius);
        for (Player player : level.getEntitiesOfClass(Player.class, aura)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 110, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.HASTE, 110, 0, true, false, true));
        }
        level.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 4, 0.35, 0.25, 0.35, 0.02);
        if (state.getValue(EMPOWERED)) {
            level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.02);
        }
        level.scheduleTick(pos, this, 80);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
            double y = pos.getY() + 0.5 + random.nextDouble() * 0.6;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
            level.addParticle(state.getValue(EMPOWERED) ? ParticleTypes.END_ROD : ParticleTypes.PORTAL, x, y, z, 0.0, 0.04, 0.0);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModItems.GOURDIAN_HEART.get())) {
            if (state.getValue(EMPOWERED)) {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.literal("This Gourdian Trophy is already empowered (32-block range)!").withStyle(ChatFormatting.GOLD));
                }
                return InteractionResult.SUCCESS;
            }
            if (!level.isClientSide() && level instanceof ServerLevel sl) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                sl.setBlock(pos, state.setValue(EMPOWERED, true), 3);
                sl.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.2F, 1.1F);
                sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.3F, 0.9F);
                sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 35, 0.45, 0.55, 0.45, 0.15);
                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    var adv = sl.getServer().getAdvancements().get(net.minecraft.resources.Identifier.fromNamespaceAndPath("gourdanium", "empower_gourdian_trophy"));
                    if (adv != null) {
                        sp.getAdvancements().award(adv, "empower_trophy");
                    }
                }
                player.sendOverlayMessage(Component.literal("Gourdian Trophy empowered! Sanctum Blessing range doubled to 32 blocks!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            boolean emp = state.getValue(EMPOWERED);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.1F, emp ? 0.95F : 0.75F);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.0F, emp ? 0.8F : 0.6F);
            String rangeLabel = emp ? "Empowered Sanctum Blessing (32-block range)" : "Sanctum Blessing (16-block range — right-click with a Gourdian Heart to double!)";
            player.sendOverlayMessage(Component.literal(rangeLabel).withStyle(emp ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
        }
        return InteractionResult.SUCCESS;
    }
}
