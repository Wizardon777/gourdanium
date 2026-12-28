package com.gourdanium.blockentity;

import com.gourdanium.block.DnaSmasherBlock;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import com.gourdanium.recipe.DnaSmasherRecipes;
import com.gourdanium.registry.ModItems;
import com.gourdanium.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class DnaSmasherBlockEntity extends BlockEntity {
    public static final int SLOT_ORE = 0;
    public static final int SLOT_SEED = 1;
    public static final int SLOT_OUTPUT = 2;

    public static final TagKey<Fluid> EXPERIENCE_FLUID_TAG = FluidTags.create(Identifier.fromNamespaceAndPath("c", "experience"));
    public static final int MB_PER_XP_POINT = 20;
    public static final int MAX_XP_POINTS = 150;

    private int progress = 0;
    private int maxProgress = 100;
    private int storedXpPoints = 0;
    private boolean craftingTriggered = false;
    public boolean silenced = false;

    public final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) { setChanged(); }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case SLOT_ORE -> !resource.is(Items.PUMPKIN_SEEDS) && ModItems.ORE_PUMPKIN_SEEDS.values().stream().noneMatch(s -> resource.is(s.get()));
                case SLOT_SEED -> resource.is(Items.PUMPKIN_SEEDS) || ModItems.ORE_PUMPKIN_SEEDS.values().stream().anyMatch(s -> resource.is(s.get()));
                default -> false;
            };
        }
    };

    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(200_000, 2000, 2000) {
        @Override
        protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public final FluidStacksResourceHandler fluidHandler = new FluidStacksResourceHandler(2, 16_000) {
        @Override
        protected int getCapacity(int index, FluidResource resource) {
            return index == 0 ? 16_000 : MAX_XP_POINTS * MB_PER_XP_POINT;
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return index == 0 ? resource.is(Fluids.WATER) : resource.is(EXPERIENCE_FLUID_TAG);
        }

        @Override
        protected void onContentsChanged(int index, net.neoforged.neoforge.fluids.FluidStack previousContents) {
            if (index == 1) {
                int fluidXp = getAmountAsInt(1) / MB_PER_XP_POINT;
                if (fluidXp > 0) {
                    int added = Math.min(MAX_XP_POINTS - storedXpPoints, fluidXp);
                    if (added > 0) {
                        storedXpPoints += added;
                        set(1, FluidResource.EMPTY, 0);
                    }
                }
            }
            setChanged();
        }
    };

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energyStorage.getAmountAsInt();
                case 3 -> energyStorage.getCapacityAsInt();
                case 4 -> fluidHandler.getAmountAsInt(0);
                case 5 -> 16_000;
                case 6 -> storedXpPoints;
                case 7 -> MAX_XP_POINTS;
                case 8 -> silenced ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 6 -> storedXpPoints = value;
                case 8 -> silenced = (value == 1);
            }
        }

        @Override
        public int getCount() { return 9; }
    };

    public DnaSmasherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DNA_SMASHER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DnaSmasherBlockEntity be) {
        boolean wasLit = state.getValue(DnaSmasherBlock.LIT);
        boolean nowLit = be.craftingTriggered && be.progress > 0;
        if (wasLit != nowLit) level.setBlock(pos, state.setValue(DnaSmasherBlock.LIT, nowLit), 3);
        if (!be.craftingTriggered) {
            if (be.progress > 0) { be.progress = 0; be.setChanged(); }
            return;
        }

        ItemStack oreStack = be.itemHandler.getResource(SLOT_ORE).toStack(be.itemHandler.getAmountAsInt(SLOT_ORE));
        ItemStack seedStack = be.itemHandler.getResource(SLOT_SEED).toStack(be.itemHandler.getAmountAsInt(SLOT_SEED));
        var recipeOpt = DnaSmasherRecipes.findMatchingRecipe(oreStack, seedStack);
        if (recipeOpt.isEmpty()) {
            be.craftingTriggered = false;
            be.progress = 0;
            be.setChanged();
            return;
        }

        var recipe = recipeOpt.get();
        ItemResource outRes = be.itemHandler.getResource(SLOT_OUTPUT);
        int outCount = be.itemHandler.getAmountAsInt(SLOT_OUTPUT);
        ItemResource targetOutRes = ItemResource.of(recipe.output());
        boolean canOutput = outRes.isEmpty() || (outRes.equals(targetOutRes) && outCount + recipe.output().getCount() <= outRes.getMaxStackSize());
        int rfPerTick = Math.max(1, recipe.rfCost() / be.maxProgress);

        if (canOutput && be.fluidHandler.getAmountAsInt(0) >= recipe.waterMbCost() && be.storedXpPoints >= recipe.xpPointsCost() && be.energyStorage.getAmountAsInt() >= rfPerTick) {
            try (Transaction tx = Transaction.openRoot()) {
                be.energyStorage.extract(rfPerTick, tx);
                tx.commit();
            }
            double sx = pos.getX() + 0.5, sy = pos.getY() + 0.5, sz = pos.getZ() + 0.5;
            if (be.progress == 0 && !be.silenced) level.playSound(null, sx, sy, sz, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.85F, 0.8F);
            be.progress++;
            if (!be.silenced && be.progress < be.maxProgress && be.progress % 16 == 1) { float ratio = (float) be.progress / (float) be.maxProgress; level.playSound(null, sx, sy, sz, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.55F, 0.75F + ratio * 0.85F); level.playSound(null, sx, sy, sz, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.35F, 0.85F + ratio * 0.65F); }
            be.setChanged();

            if (be.progress >= be.maxProgress) {
                if (!be.silenced) level.playSound(null, sx, sy, sz, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.85F, 1.1F);
                if (!be.silenced) level.playSound(null, sx, sy, sz, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.75F, 0.8F);
                ItemResource consumedRes = be.itemHandler.getResource(SLOT_ORE);
                boolean returnBucket = consumedRes.is(Items.WATER_BUCKET) || consumedRes.is(Items.LAVA_BUCKET);
                try (Transaction tx = Transaction.openRoot()) {
                    be.itemHandler.extract(SLOT_ORE, consumedRes, recipe.inputCount(), tx);
                    if (returnBucket) be.itemHandler.insert(SLOT_ORE, ItemResource.of(Items.BUCKET), 1, tx);
                    be.itemHandler.extract(SLOT_SEED, be.itemHandler.getResource(SLOT_SEED), recipe.seedCount(), tx);
                    be.fluidHandler.extract(0, FluidResource.of(Fluids.WATER), recipe.waterMbCost(), tx);
                    tx.commit();
                }
                be.itemHandler.set(SLOT_OUTPUT, targetOutRes, outCount + recipe.output().getCount());
                be.storedXpPoints -= recipe.xpPointsCost();
                be.progress = 0;
                be.craftingTriggered = false;
                be.setChanged();
            }
        } else if (be.progress > 0 && (!canOutput || be.fluidHandler.getAmountAsInt(0) < recipe.waterMbCost() || be.storedXpPoints < recipe.xpPointsCost())) {
            be.progress = 0;
            be.craftingTriggered = false;
            be.setChanged();
        }
    }

    public boolean drainPlayerXp(Player player, int maxPointsToDrain) {
        int space = MAX_XP_POINTS - storedXpPoints;
        if (space <= 0 || player.totalExperience <= 0) return false;
        int drained = Math.min(space, Math.min(maxPointsToDrain, player.totalExperience));
        if (drained > 0) {
            player.giveExperiencePoints(-drained);
            storedXpPoints += drained;
            setChanged();
            return true;
        }
        return false;
    }

    public boolean triggerSmash(Player player) {
        if (craftingTriggered) return false;
        ItemStack oreStack = itemHandler.getResource(SLOT_ORE).toStack(itemHandler.getAmountAsInt(SLOT_ORE));
        ItemStack seedStack = itemHandler.getResource(SLOT_SEED).toStack(itemHandler.getAmountAsInt(SLOT_SEED));
        var recipeOpt = DnaSmasherRecipes.findMatchingRecipe(oreStack, seedStack);
        if (recipeOpt.isEmpty()) return false;

        var recipe = recipeOpt.get();
        ItemResource outRes = itemHandler.getResource(SLOT_OUTPUT);
        int outCount = itemHandler.getAmountAsInt(SLOT_OUTPUT);
        ItemResource targetOutRes = ItemResource.of(recipe.output());
        boolean canOutput = outRes.isEmpty() || (outRes.equals(targetOutRes) && outCount + recipe.output().getCount() <= outRes.getMaxStackSize());
        if (!canOutput || fluidHandler.getAmountAsInt(0) < recipe.waterMbCost()) return false;

        int missingXp = Math.max(0, recipe.xpPointsCost() - storedXpPoints);
        if (missingXp > 0) {
            if (player.totalExperience < missingXp) return false;
            player.giveExperiencePoints(-missingXp);
            storedXpPoints += missingXp;
        }
        craftingTriggered = true;
        setChanged();
        return true;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        drops();
        super.preRemoveSideEffects(pos, state);
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(itemHandler.size());
        for (int i = 0; i < itemHandler.size(); i++) {
            int amt = itemHandler.getAmountAsInt(i);
            if (amt > 0) inv.setItem(i, itemHandler.getResource(i).toStack(amt));
        }
        if (level != null) Containers.dropContents(level, worldPosition, inv);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemHandler.serialize(output.child("Inventory"));
        fluidHandler.serialize(output.child("Fluids"));
        energyStorage.serialize(output);
        output.putInt("Progress", progress);
        output.putInt("StoredXp", storedXpPoints);
        output.putBoolean("Triggered", craftingTriggered);
        output.putBoolean("Silenced", silenced);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("Inventory").ifPresent(itemHandler::deserialize);
        input.child("Fluids").ifPresent(fluidHandler::deserialize);
        energyStorage.deserialize(input);
        progress = input.getIntOr("Progress", 0);
        storedXpPoints = input.getIntOr("StoredXp", 0);
        craftingTriggered = input.getBooleanOr("Triggered", false);
        silenced = input.getBooleanOr("Silenced", false);
    }
}
