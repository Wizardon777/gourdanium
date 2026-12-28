package com.gourdanium.item;

import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ElementType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ElementalPickaxeItem extends Item {
    private final ElementType element;

    public ElementalPickaxeItem(ElementType element, Properties props) {
        super(ElementalToolHelper.applyProps(element, props, BlockTags.MINEABLE_WITH_PICKAXE, 1.0f, -2.8f));
        this.element = element;
    }

    public ElementType getElement() { return element; }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        ElementalToolHelper.onInventoryTick(element, level, entity, slot);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean res = super.mineBlock(stack, level, state, pos, miner);
        ElementalToolHelper.onBlockMined(element, stack, level, state, pos, miner, false);
        if ((element == ElementType.AIR || (element == ElementType.CHAOS && miner instanceof Player pM && ChaosGearEffect.isToolEnabled(pM, ChaosGearEffect.ToolEffect.MAGNET_DROPS))) && miner instanceof Player player) {
            ElementalToolHelper.collectNearbyDrops(level, pos, player);
        }
        return res;
    }
}
