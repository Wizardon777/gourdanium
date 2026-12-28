package com.gourdanium.blockentity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import com.gourdanium.GourdaniumConfig;
import com.gourdanium.block.PumpkinHarvesterBlock;
import com.gourdanium.core.OreCropType;
import com.gourdanium.menu.PumpkinHarvesterMenu;
import com.gourdanium.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.*;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public class PumpkinHarvesterBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_PICKAXE = 0;
    public static final int OUTPUT_START = 1;
    public static final int SLOT_COUNT = 10;
    public static final int RF_PER_HARVEST = 1600;

    public int redstoneMode = 0;
    public boolean showArea = false;

    private static Set<Block> harvestableOres = null;

    private static Set<Block> getHarvestableOres() {
        if (harvestableOres == null) {
            Set<Block> set = new HashSet<>();
            for (OreCropType crop : OreCropType.values()) {
                if (!crop.isEnabled()) continue;
                Block b = crop.getOreBlock();
                if (b != null) set.add(b);
            }
            set.add(Blocks.DEEPSLATE_COAL_ORE);
            set.add(Blocks.DEEPSLATE_COPPER_ORE);
            set.add(Blocks.DEEPSLATE_IRON_ORE);
            set.add(Blocks.DEEPSLATE_GOLD_ORE);
            set.add(Blocks.DEEPSLATE_REDSTONE_ORE);
            set.add(Blocks.DEEPSLATE_LAPIS_ORE);
            set.add(Blocks.DEEPSLATE_DIAMOND_ORE);
            set.add(Blocks.DEEPSLATE_EMERALD_ORE);
            harvestableOres = set;
        }
        return harvestableOres;
    }

    private int scanIndex = 0;
    private int cooldown = 0;
    public boolean silenced = false;

    public final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(SLOT_COUNT) {
        @Override protected void onContentsChanged(int index, ItemStack prev) { setChanged(); }
        @Override public boolean isValid(int index, ItemResource res) {
            return index != SLOT_PICKAXE || res.toStack().is(ItemTags.PICKAXES);
        }
    };

    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(50_000, 2000, 2000) {
        @Override protected void onEnergyChanged(int prev) { setChanged(); }
    };

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> energyStorage.getAmountAsInt();
                case 1 -> energyStorage.getCapacityAsInt();
                case 2 -> hasPickaxe() ? 1 : 0;
                case 3 -> showArea ? 1 : 0;
                case 4 -> redstoneMode;
                case 5 -> silenced ? 1 : 0;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 6; }
    };

    public PumpkinHarvesterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMPKIN_HARVESTER.get(), pos, state);
    }

    public boolean hasPickaxe() {
        ItemResource r = itemHandler.getResource(SLOT_PICKAXE);
        return !r.isEmpty() && r.toStack().is(ItemTags.PICKAXES);
    }

    public boolean isRedstoneEnabled(Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        return switch (redstoneMode) {
            case 1 -> powered;
            case 2 -> !powered;
            default -> true;
        };
    }

    private static void renderBlockBox(ServerLevel sl, BlockPos p, int color) {
        DustParticleOptions dust = new DustParticleOptions(color, 1.0F);
        double x0 = p.getX(), x1 = p.getX() + 1.0;
        double y0 = p.getY(), y1 = p.getY() + 1.0;
        double z0 = p.getZ(), z1 = p.getZ() + 1.0;
        for (double y : new double[]{y0, y1}) {
            sl.sendParticles(dust, x0, y, z0, 1, 0, 0, 0, 0);
            sl.sendParticles(dust, x1, y, z0, 1, 0, 0, 0, 0);
            sl.sendParticles(dust, x0, y, z1, 1, 0, 0, 0, 0);
            sl.sendParticles(dust, x1, y, z1, 1, 0, 0, 0, 0);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PumpkinHarvesterBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if (sl.getGameTime() % 10 == 0) be.pushOutputsAbove(sl, pos);
        boolean active = be.isRedstoneEnabled(sl, pos) && be.hasPickaxe() && be.energyStorage.getAmountAsInt() > 0;
        if (state.getValue(PumpkinHarvesterBlock.LIT) != active) sl.setBlock(pos, state.setValue(PumpkinHarvesterBlock.LIT, active), 3);
        Direction facing = state.getValue(PumpkinHarvesterBlock.FACING);
        BlockPos center = pos.relative(facing, 4);

        if (be.showArea && sl.getGameTime() % 10 == 0) {
            DustParticleOptions cyan = new DustParticleOptions(0x4AEDD9, 1.0F);
            double minX = center.getX() - 3.0, maxX = center.getX() + 4.0;
            double minZ = center.getZ() - 3.0, maxZ = center.getZ() + 4.0;
            for (double y : new double[]{center.getY(), center.getY() + 1.0}) {
                for (int i = 0; i <= 7; i++) {
                    sl.sendParticles(cyan, minX + i, y, minZ, 1, 0, 0, 0, 0);
                    sl.sendParticles(cyan, minX + i, y, maxZ, 1, 0, 0, 0, 0);
                    sl.sendParticles(cyan, minX, y, minZ + i, 1, 0, 0, 0, 0);
                    sl.sendParticles(cyan, maxX, y, minZ + i, 1, 0, 0, 0, 0);
                }
            }
        }

        if (!be.isRedstoneEnabled(sl, pos)) return;
        if (be.cooldown > 0) { be.cooldown--; return; }

        ItemResource pickRes = be.itemHandler.getResource(SLOT_PICKAXE);
        if (pickRes.isEmpty()) return;
        ItemStack pickaxe = pickRes.toStack(1);
        if (!pickaxe.is(ItemTags.PICKAXES)) return;

        Set<Block> ores = getHarvestableOres();
        for (int step = 0; step < 1; step++) {
            int idx = be.scanIndex;
            be.scanIndex = (be.scanIndex + 1) % 49;
            int dx = (idx / 7) - 3;
            int dz = (idx % 7) - 3;

            BlockPos target = center.offset(dx, 0, dz);
            BlockState targetState = sl.getBlockState(target);
            if (!ores.contains(targetState.getBlock())) continue;
            boolean canBreak = !targetState.requiresCorrectToolForDrops() || pickaxe.isCorrectToolForDrops(targetState);

            if (be.showArea) {
                renderBlockBox(sl, target, (canBreak && be.energyStorage.getAmountAsInt() >= GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get()) ? 0xFFA500 : 0xFF3333);
            }

            if (!canBreak || be.energyStorage.getAmountAsInt() < GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get()) return;

            List<ItemStack> drops = Block.getDrops(targetState, sl, target, sl.getBlockEntity(target), null, pickaxe);
            if (drops.isEmpty()) {
                drops = List.of(new ItemStack(targetState.getBlock().asItem()));
            }
            if (!be.canInsertAll(drops)) { be.cooldown = 10; return; }

            try (Transaction tx = Transaction.openRoot()) {
                if (be.energyStorage.extract(GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get(), tx) < GourdaniumConfig.HARVESTER_FE_PER_HARVEST.get()) return;
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) be.insertOutput(drop, tx);
                }
                tx.commit();
                if (!be.silenced) {
                    sl.playSound(null, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.6F, 1.15F);
                }
            }

            sl.destroyBlock(target, false);
            if (pickaxe.isDamageableItem()) {
                int dmg = pickaxe.getDamageValue() + 1;
                if (dmg >= pickaxe.getMaxDamage()) {
                    be.itemHandler.set(SLOT_PICKAXE, ItemResource.EMPTY, 0);
                } else {
                    pickaxe.setDamageValue(dmg);
                    be.itemHandler.set(SLOT_PICKAXE, ItemResource.of(pickaxe), 1);
                }
            }
            be.cooldown = 5;
            be.setChanged();
            return;
        }
    }

    private boolean canInsertAll(List<ItemStack> stacks) {
        ItemStack[] sim = new ItemStack[SLOT_COUNT];
        for (int i = OUTPUT_START; i < SLOT_COUNT; i++) {
            ItemResource r = itemHandler.getResource(i);
            sim[i] = r.isEmpty() ? ItemStack.EMPTY : r.toStack(itemHandler.getAmountAsInt(i));
        }
        for (ItemStack s : stacks) {
            int rem = s.getCount();
            for (int i = OUTPUT_START; i < SLOT_COUNT && rem > 0; i++) {
                if (sim[i].isEmpty()) {
                    int add = Math.min(rem, s.getMaxStackSize());
                    sim[i] = s.copyWithCount(add);
                    rem -= add;
                } else if (ItemStack.isSameItemSameComponents(sim[i], s) && sim[i].getCount() < sim[i].getMaxStackSize()) {
                    int add = Math.min(rem, sim[i].getMaxStackSize() - sim[i].getCount());
                    sim[i].grow(add);
                    rem -= add;
                }
            }
            if (rem > 0) return false;
        }
        return true;
    }

    private void pushOutputsAbove(ServerLevel sl, BlockPos pos) { ResourceHandler<ItemResource> t = sl.getCapability(Capabilities.Item.BLOCK, pos.above(), Direction.DOWN); if (t == null) return; for (int i = OUTPUT_START; i < SLOT_COUNT; i++) { ItemResource r = itemHandler.getResource(i); int a = itemHandler.getAmountAsInt(i); if (r.isEmpty() || a <= 0) continue; try (Transaction tx = Transaction.openRoot()) { int in = t.insert(r, a, tx); if (in > 0 && itemHandler.extract(i, r, in, tx) == in) { tx.commit(); setChanged(); } } } }

    private void insertOutput(ItemStack stack, Transaction tx) {
        int rem = stack.getCount();
        ItemResource res = ItemResource.of(stack);
        for (int i = OUTPUT_START; i < SLOT_COUNT && rem > 0; i++) {
            ItemResource cur = itemHandler.getResource(i);
            int curAmt = itemHandler.getAmountAsInt(i);
            int max = stack.getMaxStackSize();
            if (cur.isEmpty()) {
                int add = Math.min(rem, max);
                itemHandler.insert(i, res, add, tx);
                rem -= add;
            } else if (cur.equals(res) && curAmt < max) {
                int add = Math.min(rem, max - curAmt);
                itemHandler.insert(i, res, add, tx);
                rem -= add;
            }
        }
    }

    @Override
public void preRemoveSideEffects(BlockPos pos, BlockState state) {
SimpleContainer inv = new SimpleContainer(itemHandler.size());
for (int i = 0; i < itemHandler.size(); i++) {
ItemResource r = itemHandler.getResource(i);
int amt = itemHandler.getAmountAsInt(i);
if (!r.isEmpty() && amt > 0) inv.setItem(i, r.toStack(amt));
}
if (this.level != null) Containers.dropContents(this.level, this.worldPosition, inv);
super.preRemoveSideEffects(pos, state);
}
@Override protected void saveAdditional(ValueOutput out) {
super.saveAdditional(out);
itemHandler.serialize(out.child("items"));
energyStorage.serialize(out.child("energy"));
out.putBoolean("showArea", showArea);
out.putInt("redstoneMode", redstoneMode);
        out.putBoolean("silenced", silenced);
}
@Override protected void loadAdditional(ValueInput in) {
super.loadAdditional(in);
in.child("items").ifPresent(itemHandler::deserialize);
in.child("energy").ifPresent(energyStorage::deserialize);
showArea = in.getBooleanOr("showArea", false);
redstoneMode = in.getIntOr("redstoneMode", 0);
        silenced = in.getBooleanOr("silenced", false);
}
@Override public Component getDisplayName() { return Component.translatable("block.gourdanium.pumpkin_harvester"); }
@Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
return new PumpkinHarvesterMenu(id, inv, this, data);
}
}
