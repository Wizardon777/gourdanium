package com.gourdanium.item;

import com.gourdanium.core.ElementType;
import com.gourdanium.entity.ElementalArrowEntity;
import com.gourdanium.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public class ChaosBowItem extends BowItem {
    private static final int FULL_DRAW_TICKS = 7;

    public ChaosBowItem(Properties props) {
        super(props
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .fireResistant()
                .enchantable(22)
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(entity instanceof Player player)) return;
        int usedTicks = this.getUseDuration(stack, entity) - remainingUseDuration;
        if (usedTicks >= FULL_DRAW_TICKS) {
            InteractionHand hand = player.getUsedItemHand();
            fireShot(stack, level, player, FULL_DRAW_TICKS);
            player.stopUsingItem();
            player.startUsingItem(hand);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;
        int usedTicks = this.getUseDuration(stack, entity) - timeLeft;
        return fireShot(stack, level, player, usedTicks);
    }

    private boolean fireShot(ItemStack stack, Level level, Player player, int usedTicks) {
        float power = getPowerForTime(usedTicks * 3);
        if (power < 0.1F) return false;

        ItemStack projectile = player.getProjectile(stack);
        if (projectile.isEmpty() || projectile.is(Items.ARROW)) {
            projectile = new ItemStack(ModItems.ELEMENTAL_ARROWS.get(ElementType.CHAOS).get());
        }

        if (level instanceof ServerLevel sl) {
            ElementType el = (projectile.getItem() instanceof ElementalArrowItem eai) ? eai.getElement() : ElementType.CHAOS;
            ElementalArrowEntity arrow = new ElementalArrowEntity(sl, player, projectile.copyWithCount(1), stack, el);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 4.5F, 0.25F);

            var enchLookup = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            int powerLvl = EnchantmentHelper.getItemEnchantmentLevel(enchLookup.getOrThrow(Enchantments.POWER), stack);
            int flameLvl = EnchantmentHelper.getItemEnchantmentLevel(enchLookup.getOrThrow(Enchantments.FLAME), stack);

            double dmg = 19.5 + (powerLvl > 0 ? (powerLvl + 1) * 1.5 : 0.0);
            arrow.setBaseDamage(dmg);
            if (flameLvl > 0) arrow.igniteForSeconds(100);
            if (power >= 1.0F) arrow.setCritArrow(true);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            sl.addFreshEntity(arrow);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }
}
