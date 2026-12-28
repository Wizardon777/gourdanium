package com.gourdanium.menu;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import com.gourdanium.blockentity.PumpkinHarvesterBlockEntity;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class PumpkinHarvesterMenu extends AbstractContainerMenu {
    public final PumpkinHarvesterBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public PumpkinHarvesterMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(6));
    }

    public PumpkinHarvesterMenu(int id, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenus.PUMPKIN_HARVESTER_MENU.get(), id);
        this.blockEntity = (PumpkinHarvesterBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++)
            this.addSlot(new Slot(inv, c, 8 + c * 18, 142));

        this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, 0, 23, 29));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                this.addSlot(new ResourceHandlerSlot(blockEntity.itemHandler, blockEntity.itemHandler::set, 1 + r * 3 + c, 61 + c * 18, 17 + r * 18) {
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                });
        addDataSlots(data);
    }

    public int getEnergy() { return data.get(0); }
    public int getMaxEnergy() { return data.get(1); }
    public boolean hasPickaxe() { return data.get(2) == 1; }
    public boolean isShowArea() { return data.get(3) == 1; }
    public int getRedstoneMode() { return data.get(4); }
    public boolean isSilenced() { return data.get(5) == 1; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            blockEntity.showArea = !blockEntity.showArea;
            blockEntity.setChanged();
            return true;
        } else if (id == 1) {
            blockEntity.redstoneMode = (blockEntity.redstoneMode + 1) % 3;
            blockEntity.setChanged();
            return true;
        } else if (id == 2) {
            blockEntity.silenced = !blockEntity.silenced;
            blockEntity.setChanged();
            if (!level.isClientSide()) {
                level.playSound(null, blockEntity.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, blockEntity.silenced ? 0.8F : 1.2F);
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 36) {
            if (stack.is(ItemTags.PICKAXES)) {
                if (!moveItemStackTo(stack, 36, 37, false)) return ItemStack.EMPTY;
            } else return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 36, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PUMPKIN_HARVESTER.get());
    }
}
