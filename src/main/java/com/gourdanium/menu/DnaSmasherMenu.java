package com.gourdanium.menu;

import com.gourdanium.blockentity.DnaSmasherBlockEntity;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class DnaSmasherMenu extends AbstractContainerMenu {
    public final DnaSmasherBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public DnaSmasherMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(9));
    }

    public DnaSmasherMenu(int containerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenus.DNA_SMASHER_MENU.get(), containerId);
        this.blockEntity = (DnaSmasherBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, DnaSmasherBlockEntity.SLOT_ORE, 38, 26));
        this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, DnaSmasherBlockEntity.SLOT_SEED, 38, 48));
        this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, DnaSmasherBlockEntity.SLOT_OUTPUT, 108, 37) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });

        addDataSlots(data);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 1 && !level.isClientSide()) {
            blockEntity.silenced = !blockEntity.silenced;
            blockEntity.setChanged();
            level.playSound(null, blockEntity.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, blockEntity.silenced ? 0.8F : 1.2F);
            return true;
        }
        if (id == 0 && !level.isClientSide()) {
            if (blockEntity.triggerSmash(player)) {
                level.playSound(null, blockEntity.getBlockPos(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    public int getProgress() { return data.get(0); }
    public int getMaxProgress() { return data.get(1); }
    public int getEnergy() { return data.get(2); }
    public int getMaxEnergy() { return data.get(3); }
    public int getWater() { return data.get(4); }
    public int getMaxWater() { return data.get(5); }
    public int getXp() { return data.get(6); }
    public int getMaxXp() { return data.get(7); }
    public boolean isSilenced() { return data.get(8) == 1; }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (pIndex < 36) {
            if (!moveItemStackTo(sourceStack, 36, 38, false)) {
                return ItemStack.EMPTY;
            }
        } else if (pIndex < 39) {
            if (!moveItemStackTo(sourceStack, 0, 36, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PUMPKIN_DNA_SMASHER.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
