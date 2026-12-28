package com.gourdanium.item;

import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ElementType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ElementalHoeItem extends HoeItem {
    private final ElementType element;

    public ElementalHoeItem(ElementType element, Properties props) {
        super(ElementalToolHelper.materialFor(element), -3.0f, 0.0f,
                element == ElementType.CHAOS ? props.fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE) : props);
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
        ElementalToolHelper.onBlockMined(element, stack, level, state, pos, miner, true);
        if ((element == ElementType.AIR || (element == ElementType.CHAOS && miner instanceof Player pM && ChaosGearEffect.isToolEnabled(pM, ChaosGearEffect.ToolEffect.MAGNET_DROPS))) && miner instanceof Player player) {
            ElementalToolHelper.collectNearbyDrops(level, pos, player);
        }
        return res;
    }
}
