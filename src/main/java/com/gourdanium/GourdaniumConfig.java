package com.gourdanium;

import net.neoforged.neoforge.common.ModConfigSpec;

public class GourdaniumConfig {
    public static final ModConfigSpec SPEC;

    // DNA Smasher
    public static final ModConfigSpec.DoubleValue DNA_SMASHER_XP_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue DNA_SMASHER_ENERGY_MULTIPLIER;
    public static final ModConfigSpec.IntValue DNA_SMASHER_WATER_COST;

    // Growth Accelerators
    public static final ModConfigSpec.IntValue ACCELERATOR_T1_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ACCELERATOR_T2_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ACCELERATOR_T3_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ACCELERATOR_T1_BONUS_TICKS;
    public static final ModConfigSpec.IntValue ACCELERATOR_T2_BONUS_TICKS;
    public static final ModConfigSpec.IntValue ACCELERATOR_T3_BONUS_TICKS;

    // Bio Generator
    public static final ModConfigSpec.DoubleValue BIO_GEN_OUTPUT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue BIO_GEN_BURN_TIME_MULTIPLIER;

    // Pumpkin Harvester
    public static final ModConfigSpec.IntValue HARVESTER_FE_PER_HARVEST;

    // Ore Crops
    public static final ModConfigSpec.IntValue STEM_GROWTH_DENOMINATOR;
    public static final ModConfigSpec.IntValue ORE_SPAWN_DENOMINATOR;
    public static final ModConfigSpec.BooleanValue REQUIRE_GROWTH_CATALYST;

    // Elemental Gear
    public static final ModConfigSpec.BooleanValue ENABLE_SWORD_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_MASK_EFFECTS;
    public static final ModConfigSpec.DoubleValue CHAOS_SET_BONUS_HEALTH;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Pumpkin DNA Smasher Settings").push("dna_smasher");
        DNA_SMASHER_XP_MULTIPLIER = b.comment("Multiplier for XP level requirements").defineInRange("xpCostMultiplier", 1.0, 0.0, 10.0);
        DNA_SMASHER_ENERGY_MULTIPLIER = b.comment("Multiplier for FE power costs").defineInRange("energyCostMultiplier", 1.0, 0.0, 100.0);
        DNA_SMASHER_WATER_COST = b.comment("Water consumed (mB) per craft").defineInRange("waterCostMb", 1000, 0, 10000);
        b.pop();

        b.comment("Growth Accelerator Settings").push("growth_accelerator");
        ACCELERATOR_T1_FE_PER_TICK = b.comment("Tier 1 FE/t consumption").defineInRange("tier1FePerTick", 160, 0, 100000);
        ACCELERATOR_T2_FE_PER_TICK = b.comment("Tier 2 FE/t consumption").defineInRange("tier2FePerTick", 640, 0, 100000);
        ACCELERATOR_T3_FE_PER_TICK = b.comment("Tier 3 FE/t consumption").defineInRange("tier3FePerTick", 2560, 0, 100000);
        ACCELERATOR_T1_BONUS_TICKS = b.comment("Tier 1 bonus ticks per cycle").defineInRange("tier1BonusTicks", 1, 1, 32);
        ACCELERATOR_T2_BONUS_TICKS = b.comment("Tier 2 bonus ticks per cycle").defineInRange("tier2BonusTicks", 2, 1, 32);
        ACCELERATOR_T3_BONUS_TICKS = b.comment("Tier 3 bonus ticks per cycle").defineInRange("tier3BonusTicks", 4, 1, 32);
        b.pop();

        b.comment("Pumpkin Bio Generator Settings").push("bio_generator");
        BIO_GEN_OUTPUT_MULTIPLIER = b.comment("Multiplier for FE/t generation").defineInRange("outputMultiplier", 1.0, 0.1, 100.0);
        BIO_GEN_BURN_TIME_MULTIPLIER = b.comment("Multiplier for fuel burn time").defineInRange("burnTimeMultiplier", 1.0, 0.1, 100.0);
        b.pop();

        b.comment("Pumpkin Harvester Settings").push("pumpkin_harvester");
        HARVESTER_FE_PER_HARVEST = b.comment("FE consumed per ore block harvested").defineInRange("fePerHarvest", 1600, 0, 100000);
        b.pop();

        b.comment("Ore Crop Settings").push("ore_crops");
        STEM_GROWTH_DENOMINATOR = b.comment("1-in-N chance for an ore stem to grow on a random tick (lower = faster, default: 10)").defineInRange("stemGrowthDenominator", 10, 1, 100);
        ORE_SPAWN_DENOMINATOR = b.comment("1-in-N chance for a mature stem to spawn an ore block on a random tick (lower = faster, default: 5)").defineInRange("oreSpawnDenominator", 5, 1, 100);
        REQUIRE_GROWTH_CATALYST = b.comment("Whether high-tier ore crops require a Growth Catalyst beneath the farmland (default: true)").define("requireGrowthCatalyst", true);
        b.pop();

        b.comment("Elemental Gear Settings").push("elemental_gear");
        ENABLE_SWORD_EFFECTS = b.comment("Enable elemental on-hit effects for Elemental & Chaos Swords (default: true)").define("enableSwordEffects", true);
        ENABLE_MASK_EFFECTS = b.comment("Enable passive potion buffs from Elemental & Chaos Pumpkin Masks (default: true)").define("enableMaskEffects", true);
        CHAOS_SET_BONUS_HEALTH = b.comment("Bonus max health (in half-hearts; 20.0 = 10 hearts) when wearing the full Chaos Armor set (default: 20.0)").defineInRange("chaosSetBonusHealth", 20.0, 0.0, 100.0);
        b.pop();

        SPEC = b.build();
    }
}
