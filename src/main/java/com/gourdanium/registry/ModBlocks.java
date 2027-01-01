package com.gourdanium.registry;

import com.gourdanium.Gourdanium;
import com.gourdanium.block.AttachedOreStemBlock;
import com.gourdanium.block.BioGeneratorBlock;
import com.gourdanium.block.DnaSmasherBlock;
import com.gourdanium.block.GourdianTrophyBlock;
import com.gourdanium.block.GrowthAcceleratorBlock;
import com.gourdanium.block.ElementalPumpkinMaskBlock;
import com.gourdanium.block.OreStemBlock;
import com.gourdanium.block.PumpkinHarvesterBlock;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.EnumMap;
import java.util.Map;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Gourdanium.MOD_ID);
    public static final Map<ElementType, DeferredBlock<Block>> ELEMENTAL_ORES = new EnumMap<>(ElementType.class);
    public static final Map<ElementType, DeferredBlock<ElementalPumpkinMaskBlock>> ELEMENTAL_MASKS = new EnumMap<>(ElementType.class);
    public static final Map<OreCropType, DeferredBlock<OreStemBlock>> ORE_STEMS = new EnumMap<>(OreCropType.class);
    public static final Map<OreCropType, DeferredBlock<AttachedOreStemBlock>> ATTACHED_ORE_STEMS = new EnumMap<>(OreCropType.class);

    public static final DeferredBlock<Block> COLORFUL_ORE = BLOCKS.registerBlock("colorful_ore", props -> new DropExperienceBlock(UniformInt.of(2, 5), props), () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.STONE));
    public static final DeferredBlock<GourdianTrophyBlock> GOURDIAN_TROPHY = BLOCKS.registerBlock("gourdian_trophy", GourdianTrophyBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.5F, 1200.0F).sound(SoundType.AMETHYST).lightLevel(_ -> 7).noOcclusion());

    public static final DeferredBlock<DnaSmasherBlock> PUMPKIN_DNA_SMASHER = BLOCKS.registerBlock(
            "pumpkin_dna_smasher",
            DnaSmasherBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion()
    );

    public static final DeferredBlock<BioGeneratorBlock> PUMPKIN_BIO_GENERATOR = BLOCKS.registerBlock(
            "pumpkin_bio_generator",
            BioGeneratorBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.5F, 6.0F).sound(SoundType.METAL).noOcclusion()
    );

    public static final DeferredBlock<PumpkinHarvesterBlock> PUMPKIN_HARVESTER = BLOCKS.registerBlock(
            "pumpkin_harvester", PumpkinHarvesterBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion()
    );

    public static final DeferredBlock<Block> GROWTH_CATALYST = BLOCKS.registerBlock(
            "growth_catalyst", Block::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).requiresCorrectToolForDrops().strength(5.0F, 12.0F).sound(SoundType.AMETHYST).noOcclusion());
    public static final DeferredBlock<GrowthAcceleratorBlock> GROWTH_ACCELERATOR_T1 = BLOCKS.registerBlock(
            "growth_accelerator_t1", p -> new GrowthAcceleratorBlock(1, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<GrowthAcceleratorBlock> GROWTH_ACCELERATOR_T2 = BLOCKS.registerBlock(
            "growth_accelerator_t2", p -> new GrowthAcceleratorBlock(2, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).requiresCorrectToolForDrops().strength(5.0F, 8.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<GrowthAcceleratorBlock> GROWTH_ACCELERATOR_T3 = BLOCKS.registerBlock(
            "growth_accelerator_t3", p -> new GrowthAcceleratorBlock(3, p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(6.0F, 12.0F).sound(SoundType.AMETHYST).noOcclusion());

    static {
        for (ElementType element : ElementType.values()) {
            DeferredBlock<Block> oreBlock = BLOCKS.registerBlock(
                    element.getSerializedName() + "_ore",
                    props -> new DropExperienceBlock(UniformInt.of(2, 5), props),
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.STONE)
            );
            ELEMENTAL_ORES.put(element, oreBlock);

            DeferredBlock<ElementalPumpkinMaskBlock> maskBlock = BLOCKS.registerBlock(
                    element.getSerializedName() + "_pumpkin_mask",
                    props -> new ElementalPumpkinMaskBlock(element, props),
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
            );
            ELEMENTAL_MASKS.put(element, maskBlock);
        }

        for (OreCropType crop : OreCropType.values()) {
            DeferredBlock<OreStemBlock> stem = BLOCKS.registerBlock(
                    crop.getId() + "_pumpkin_stem",
                    props -> new OreStemBlock(crop, props),
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.HARD_CROP).pushReaction(PushReaction.DESTROY)
            );
            ORE_STEMS.put(crop, stem);

            DeferredBlock<AttachedOreStemBlock> attachedStem = BLOCKS.registerBlock(
                    "attached_" + crop.getId() + "_pumpkin_stem",
                    props -> new AttachedOreStemBlock(crop, props),
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)
            );
            ATTACHED_ORE_STEMS.put(crop, attachedStem);
        }
    }

    public static void register(IEventBus eventBus) { BLOCKS.register(eventBus); }
}
