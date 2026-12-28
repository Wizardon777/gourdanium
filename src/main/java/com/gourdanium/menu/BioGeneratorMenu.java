package com.gourdanium.menu;

import com.gourdanium.blockentity.BioGeneratorBlockEntity;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class BioGeneratorMenu extends AbstractContainerMenu {
    public final BioGeneratorBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public BioGeneratorMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(6));
    }

    public BioGeneratorMenu(int containerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenus.BIO_GENERATOR_MENU.get(), containerId);
        this.blockEntity = (BioGeneratorBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }

        this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, BioGeneratorBlockEntity.SLOT_FUEL, 80, 35));
        addDataSlots(data);
    }

    public int getBurnTime() { return data.get(0); }
    public int getMaxBurnTime() { return data.get(1); }
    public int getEnergy() { return data.get(2); }
    public int getMaxEnergy() { return data.get(3); }
    public int getFePerTick() { return data.get(4); }
    public boolean isSilenced() { return data.get(5) != 0; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            blockEntity.toggleSilenced();
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();
        if (index < 36) {
            if (!moveItemStackTo(sourceStack, 36, 37, false)) return ItemStack.EMPTY;
        } else if (index == 36) {
            if (!moveItemStackTo(sourceStack, 0, 36, false)) return ItemStack.EMPTY;
        }
        if (sourceStack.isEmpty()) sourceSlot.set(ItemStack.EMPTY);
        else sourceSlot.setChanged();
        sourceSlot.onTake(player, sourceStack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PUMPKIN_BIO_GENERATOR.get());
    }
}
