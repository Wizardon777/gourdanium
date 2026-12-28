package com.gourdanium.blockentity;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.block.BioGeneratorBlock;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.menu.BioGeneratorMenu;
import com.gourdanium.registry.ModBlockEntities;
import com.gourdanium.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class BioGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_FUEL = 0;

    private int burnTime = 0;
    private int maxBurnTime = 0;
    private int fePerTick = 0;
    private boolean silenced = false;

    public boolean isSilenced() { return silenced; }
    public void toggleSilenced() { this.silenced = !this.silenced; setChanged(); }

    public final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(1) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) { setChanged(); }
        @Override
        public boolean isValid(int index, ItemResource resource) { return getFuelSpec(resource.getItem()) != null; }
    };

    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(200_000, 0, 2500) {
        @Override
        protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> maxBurnTime;
                case 2 -> energyStorage.getAmountAsInt();
                case 3 -> energyStorage.getCapacityAsInt();
                case 4 -> fePerTick;
                case 5 -> silenced ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> maxBurnTime = value;
                case 4 -> fePerTick = value;
                case 5 -> silenced = value != 0;
            }
        }

        @Override
        public int getCount() { return 6; }
    };

    public record FuelSpec(int ticks, int fePerTick) {}

    @Nullable
    public static FuelSpec getFuelSpec(Item item) {
        if (item == ModItems.ELEMENTS.get(ElementType.CHAOS).get()) return new FuelSpec(320, 500);
        if (item == ModItems.ELEMENTS.get(ElementType.FIRE).get()) return new FuelSpec(160, 200);
        if (item == ModItems.ELEMENTS.get(ElementType.LIGHT).get()
                || item == ModItems.ELEMENTS.get(ElementType.DARK).get()
                || item == ModItems.ELEMENTS.get(ElementType.LIFE).get()
                || item == ModItems.ELEMENTS.get(ElementType.DEATH).get()) {
            return new FuelSpec(160, 250);
        }
        for (ElementType el : ElementType.values()) {
            if (item == ModItems.ELEMENTS.get(el).get()) return new FuelSpec(160, 100);
        }
        if (item == Items.JACK_O_LANTERN) return new FuelSpec(150, 80);
        if (item == Items.PUMPKIN_PIE) return new FuelSpec(100, 80);
        if (item == Items.PUMPKIN || item == Items.CARVED_PUMPKIN) return new FuelSpec(100, 60);
        if (item == Items.PUMPKIN_SEEDS) return new FuelSpec(30, 50);
        for (OreCropType crop : OreCropType.values()) {
            if (item == ModItems.ORE_PUMPKIN_SEEDS.get(crop).get()) return new FuelSpec(30, 50);
        }
        return null;
    }

    public BioGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIO_GENERATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BioGeneratorBlockEntity be) {
        boolean wasLit = state.getValue(BioGeneratorBlock.LIT);
        boolean dirty = false;

        if (be.burnTime > 0) {
            be.burnTime--;
            int space = be.energyStorage.getCapacityAsInt() - be.energyStorage.getAmountAsInt();
            if (space > 0) {
                be.energyStorage.set(be.energyStorage.getAmountAsInt() + Math.min(be.fePerTick, space));
            }
            if (!be.silenced && level.getGameTime() % 20 == 0) {
                double sx = pos.getX() + 0.5, sy = pos.getY() + 0.5, sz = pos.getZ() + 0.5;
                level.playSound(null, sx, sy, sz, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.9F, 0.9F + level.getRandom().nextFloat() * 0.2F);
                level.playSound(null, sx, sy, sz, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.45F, 0.65F);
            }
            dirty = true;
        }

        if (be.burnTime <= 0 && be.energyStorage.getAmountAsInt() < be.energyStorage.getCapacityAsInt()) {
            ItemResource fuelRes = be.itemHandler.getResource(SLOT_FUEL);
            FuelSpec spec = fuelRes.isEmpty() ? null : getFuelSpec(fuelRes.getItem());
            if (spec != null) {
                try (Transaction tx = Transaction.openRoot()) {
                    if (be.itemHandler.extract(SLOT_FUEL, fuelRes, 1, tx) == 1) {
                        tx.commit();
                        be.burnTime = Math.max(1, (int) Math.round(spec.ticks() * GourdaniumConfig.BIO_GEN_BURN_TIME_MULTIPLIER.get()));
                        be.maxBurnTime = be.burnTime;
                        be.fePerTick = Math.max(1, (int) Math.round(spec.fePerTick() * GourdaniumConfig.BIO_GEN_OUTPUT_MULTIPLIER.get()));
                        dirty = true;
                    }
                }
            }
        }

        if (be.energyStorage.getAmountAsInt() > 0) {
            for (Direction dir : Direction.values()) {
                int available = Math.min(2500, be.energyStorage.getAmountAsInt());
                if (available <= 0) break;
                EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
                if (target != null) {
                    try (Transaction tx = Transaction.openRoot()) {
                        int accepted = target.insert(available, tx);
                        if (accepted > 0) {
                            tx.commit();
                            be.energyStorage.set(be.energyStorage.getAmountAsInt() - accepted);
                            dirty = true;
                        }
                    }
                }
            }
        }

        boolean isLit = be.burnTime > 0;
        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(BioGeneratorBlock.LIT, isLit), 3);
            dirty = true;
        }
        if (dirty) be.setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        drops();
        super.preRemoveSideEffects(pos, state);
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(itemHandler.size());
        for (int i = 0; i < itemHandler.size(); i++) {
            ItemResource res = itemHandler.getResource(i);
            int amt = itemHandler.getAmountAsInt(i);
            if (!res.isEmpty() && amt > 0) {
                inv.setItem(i, res.toStack(amt));
            }
        }
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, inv);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("burnTime", burnTime);
        output.putInt("maxBurnTime", maxBurnTime);
        output.putInt("fePerTick", fePerTick);
        output.putBoolean("silenced", silenced);
        itemHandler.serialize(output.child("items"));
        energyStorage.serialize(output.child("energy"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime = input.getIntOr("burnTime", 0);
        maxBurnTime = input.getIntOr("maxBurnTime", 0);
        fePerTick = input.getIntOr("fePerTick", 0);
        silenced = input.getBooleanOr("silenced", false);
        input.child("items").ifPresent(itemHandler::deserialize);
        input.child("energy").ifPresent(energyStorage::deserialize);
    }

    @Override
    public Component getDisplayName() { return Component.translatable("block.gourdanium.pumpkin_bio_generator"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BioGeneratorMenu(containerId, playerInventory, this, dataAccess);
    }
}
