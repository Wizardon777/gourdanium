package com.gourdanium.blockentity;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.block.GrowthAcceleratorBlock;
import com.gourdanium.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public class GrowthAcceleratorBlockEntity extends BlockEntity {
    private int tier;
    public SimpleEnergyHandler energyStorage;

    public GrowthAcceleratorBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof GrowthAcceleratorBlock gab ? gab.getTier() : 1);
    }

    public GrowthAcceleratorBlockEntity(BlockPos pos, BlockState state, int tier) {
        super(ModBlockEntities.GROWTH_ACCELERATOR.get(), pos, state);
        this.tier = Math.max(1, Math.min(3, tier));
        this.energyStorage = createEnergyHandler(this.tier);
    }

    private SimpleEnergyHandler createEnergyHandler(int t) {
        int rate;
        try {
            rate = switch (t) {
                case 2 -> GourdaniumConfig.ACCELERATOR_T2_FE_PER_TICK.get();
                case 3 -> GourdaniumConfig.ACCELERATOR_T3_FE_PER_TICK.get();
                default -> GourdaniumConfig.ACCELERATOR_T1_FE_PER_TICK.get();
            };
        } catch (IllegalStateException e) {
            rate = switch (t) { case 2 -> 640; case 3 -> 2560; default -> 160; };
        }
        int cap = Math.max(1_000, rate * 20);
        int maxIn = Math.max(500, rate * 4);
        return new SimpleEnergyHandler(cap, maxIn, 0) {
            @Override
            protected void onEnergyChanged(int previousAmount) {
                setChanged();
            }
        };
    }

    public int getFePerTick() {
        return switch (tier) {
            case 2 -> GourdaniumConfig.ACCELERATOR_T2_FE_PER_TICK.get();
            case 3 -> GourdaniumConfig.ACCELERATOR_T3_FE_PER_TICK.get();
            default -> GourdaniumConfig.ACCELERATOR_T1_FE_PER_TICK.get();
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrowthAcceleratorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int cost = be.getFePerTick();
        int current = be.energyStorage.getAmountAsInt();
        if (current < cost) return;

        be.energyStorage.set(current - cost);

        if (serverLevel.getGameTime() % 4 == 0) {
            spawnLightningArcs(serverLevel, pos, be.tier);
        }

        int interval = switch (be.tier) {
            case 2 -> 6;
            case 3 -> 3;
            default -> 10;
        };
        if (serverLevel.getGameTime() % interval != 0) return;

        int hRadius = be.tier;
        int vRadius = be.tier == 3 ? 2 : 1;
        int bonusTicks = switch (be.tier) {
            case 2 -> GourdaniumConfig.ACCELERATOR_T2_BONUS_TICKS.get();
            case 3 -> GourdaniumConfig.ACCELERATOR_T3_BONUS_TICKS.get();
            default -> GourdaniumConfig.ACCELERATOR_T1_BONUS_TICKS.get();
        };

        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-hRadius, -vRadius, -hRadius), pos.offset(hRadius, vRadius, hRadius))) {
            if (target.equals(pos)) continue;
            BlockState targetState = serverLevel.getBlockState(target);
            if (!isAcceleratable(targetState)) continue;

            for (int i = 0; i < bonusTicks; i++) {
                BlockState fresh = serverLevel.getBlockState(target);
                if (fresh.isRandomlyTicking()) {
                    fresh.randomTick(serverLevel, target, serverLevel.getRandom());
                }
            }
        }
    }

    private static void spawnLightningArcs(ServerLevel level, BlockPos pos, int tier) {
        RandomSource random = level.getRandom();
        int boltCount = tier;
        for (int b = 0; b < boltCount; b++) {
            int color = switch (tier) {
                case 2 -> 0x38F2FF;
                case 3 -> Mth.hsvToRgb(((level.getGameTime() + b * 15L) % 60L) / 60.0F, 0.85F, 1.0F) & 0xFFFFFF;
                default -> 0x3DF57A;
            };
            DustParticleOptions boltDust = new DustParticleOptions(color, 0.85F);

            double sx = pos.getX() + (random.nextBoolean() ? -0.05 : 1.05);
            double sy = pos.getY() + random.nextDouble();
            double sz = pos.getZ() + random.nextDouble();

            double ex = pos.getX() + random.nextDouble();
            double ey = pos.getY() + (random.nextBoolean() ? -0.05 : 1.05);
            double ez = pos.getZ() + (random.nextBoolean() ? -0.05 : 1.05);

            int segments = 6;
            for (int i = 0; i <= segments; i++) {
                double t = i / (double) segments;
                double jitter = (i == 0 || i == segments) ? 0.0 : 0.14;
                double px = Mth.lerp(t, sx, ex) + (random.nextDouble() - 0.5) * jitter;
                double py = Mth.lerp(t, sy, ey) + (random.nextDouble() - 0.5) * jitter;
                double pz = Mth.lerp(t, sz, ez) + (random.nextDouble() - 0.5) * jitter;
                level.sendParticles(boltDust, px, py, pz, 1, 0.0, 0.0, 0.0, 0.0);
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, ex, ey, ez, 2, 0.04, 0.04, 0.04, 0.02);
        }
    }

    private static boolean isAcceleratable(BlockState state) {
        Block b = state.getBlock();
        return state.isRandomlyTicking() && (
                b instanceof BonemealableBlock
                || b instanceof BuddingAmethystBlock
                || b instanceof SugarCaneBlock
                || b instanceof CactusBlock
                || b instanceof NetherWartBlock
        );
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("tier", tier);
        energyStorage.serialize(output.child("energy"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int loadedTier = input.getIntOr("tier", tier);
        if (loadedTier != tier) {
            tier = loadedTier;
            energyStorage = createEnergyHandler(tier);
        }
        input.child("energy").ifPresent(energyStorage::deserialize);
    }
}
