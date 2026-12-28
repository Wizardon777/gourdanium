package com.gourdanium.item;

import com.gourdanium.core.ElementType;
import com.gourdanium.entity.ElementalArrowEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ElementalArrowItem extends ArrowItem {
    private final ElementType element;

    public ElementalArrowItem(ElementType element, Properties props) {
        super(props);
        this.element = element;
    }

    public ElementType getElement() { return element; }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        return new ElementalArrowEntity(level, shooter, ammo.copyWithCount(1), weapon, element);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        ElementalArrowEntity arrow = new ElementalArrowEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null, element);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
}
