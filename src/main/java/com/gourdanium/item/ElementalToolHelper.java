package com.gourdanium.item;

import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ElementType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class ElementalToolHelper {
    private static final ThreadLocal<Boolean> BREAKING_AREA = ThreadLocal.withInitial(() -> false);

    private ElementalToolHelper() {}

    public static ToolMaterial materialFor(ElementType el) {
        boolean isChaos = el == ElementType.CHAOS;
        boolean isHigh = el == ElementType.LIGHT || el == ElementType.DARK || el == ElementType.LIFE || el == ElementType.DEATH;
        TagKey<Block> incorrect = isChaos
                ? BlockTags.INCORRECT_FOR_NETHERITE_TOOL
                : (isHigh ? BlockTags.INCORRECT_FOR_DIAMOND_TOOL : BlockTags.INCORRECT_FOR_IRON_TOOL);
        int durability = isChaos ? 4096 : (isHigh ? 1561 : 350);
        float speed = isChaos ? 13.5f : (isHigh ? 8.5f : 6.5f);
        float dmgBonus = isChaos ? 5.0f : (isHigh ? 3.5f : 2.5f);
        int enchant = isChaos ? 22 : (isHigh ? 16 : 14);
        TagKey<Item> repair = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("gourdanium", el.getSerializedName() + "_repair"));
        return new ToolMaterial(incorrect, durability, speed, dmgBonus, enchant, repair);
    }

    public static Item.Properties applyProps(ElementType el, Item.Properties props, TagKey<Block> mineable, float attackDamage, float attackSpeed) {
        Item.Properties p = materialFor(el).applyToolProperties(props, mineable, attackDamage, attackSpeed, 0.0f);
        return el == ElementType.CHAOS ? p.fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE) : p;
    }

    public static void onInventoryTick(ElementType el, Level level, Entity entity, EquipmentSlot slot) {
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) return;
        if (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) return;
        if (level.getGameTime() % 20 != 0) return;

        switch (el) {
            case EARTH -> living.addEffect(new MobEffectInstance(MobEffects.HASTE, 45, 0, true, false));
            case WATER -> {
                if (living.isInWaterOrRain()) living.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 45, 0, true, false));
            }
            case FIRE -> living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 45, 0, true, false));
            case AIR -> {
                living.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 0, true, false));
                living.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 45, 0, true, false));
            }
            case LIGHT -> living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
            case DARK -> {
                if (living.isCrouching()) living.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 1, true, false));
            }
            case CHAOS -> {
                Player p = living instanceof Player pl ? pl : null;
                if (p == null || ChaosGearEffect.isToolEnabled(p, ChaosGearEffect.ToolEffect.HASTE)) living.addEffect(new MobEffectInstance(MobEffects.HASTE, 45, 1, true, false));
                if (p == null || ChaosGearEffect.isToolEnabled(p, ChaosGearEffect.ToolEffect.FIRE_RESISTANCE)) living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 45, 0, true, false));
                if (p == null || ChaosGearEffect.isToolEnabled(p, ChaosGearEffect.ToolEffect.NIGHT_VISION)) living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
                if (p == null || ChaosGearEffect.isToolEnabled(p, ChaosGearEffect.ToolEffect.SPEED)) living.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 0, true, false));
            }
            default -> {}
        }
    }

    public static void onBlockMined(ElementType el, ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner, boolean isHoe) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) return;

        if ((el == ElementType.LIFE || (el == ElementType.CHAOS && miner instanceof Player pF && ChaosGearEffect.isToolEnabled(pF, ChaosGearEffect.ToolEffect.FEED_REPLANT))) && miner instanceof Player player) {
            player.getFoodData().eat(1, 0.2f);
            if (isHoe && state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
                level.setBlock(pos, crop.getStateForAge(0), 3);
            }
        }

        if ((el == ElementType.DARK || el == ElementType.DEATH || (el == ElementType.CHAOS && (!(miner instanceof Player pX) || ChaosGearEffect.isToolEnabled(pX, ChaosGearEffect.ToolEffect.XP_BOTTLES)))) && state.getDestroySpeed(level, pos) >= 1.5f && level.getRandom().nextFloat() < 0.25f) {
            Block.popResource(level, pos, new ItemStack(Items.EXPERIENCE_BOTTLE));
        }

        if (!BREAKING_AREA.get() && (el == ElementType.DEATH || (el == ElementType.CHAOS && miner instanceof Player pA && ChaosGearEffect.isToolEnabled(pA, ChaosGearEffect.ToolEffect.AREA_MINING))) && miner instanceof Player player && player.isCrouching()) {
            BREAKING_AREA.set(true);
            try {
                Direction face;
                if (player.pick(player.blockInteractionRange(), 0.0f, false) instanceof net.minecraft.world.phys.BlockHitResult bhr
                        && bhr.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    face = bhr.getDirection();
                } else {
                    net.minecraft.world.phys.Vec3 diff = player.getEyePosition().subtract(net.minecraft.world.phys.Vec3.atCenterOf(pos));
                    face = Direction.getApproximateNearest(diff.x, diff.y, diff.z);
                }
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if (dx == 0 && dy == 0 && dz == 0) continue;
                            if (face.getAxis() == Direction.Axis.Y && dy != 0) continue;
                            if (face.getAxis() == Direction.Axis.X && dx != 0) continue;
                            if (face.getAxis() == Direction.Axis.Z && dz != 0) continue;
                            BlockPos target = pos.offset(dx, dy, dz);
                            BlockState targetState = level.getBlockState(target);
                            if (!targetState.isAir() && targetState.getDestroySpeed(level, target) >= 0 && stack.isCorrectToolForDrops(targetState)) {
                                List<ItemStack> drops = Block.getDrops(targetState, serverLevel, target, level.getBlockEntity(target), player, stack);
                                level.destroyBlock(target, false, player);
                                for (ItemStack drop : drops) {
                                    ItemStack out = (el == ElementType.FIRE || (el == ElementType.CHAOS && ChaosGearEffect.isToolEnabled(player, ChaosGearEffect.ToolEffect.AUTO_SMELT))) ? trySmelt(serverLevel, drop) : drop;
                                    if (!((el == ElementType.AIR || (el == ElementType.CHAOS && ChaosGearEffect.isToolEnabled(player, ChaosGearEffect.ToolEffect.MAGNET_DROPS))) && player.getInventory().add(out))) {
                                        Block.popResource(level, target, out);
                                    }
                                }
                            }
                        }
                    }
                }
            } finally {
                BREAKING_AREA.set(false);
            }
        }
    }

    public static ItemStack trySmelt(ServerLevel level, ItemStack input) {
        return level.recipeAccess()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level)
                .map(holder -> {
                    ItemStack res = holder.value().assemble(new SingleRecipeInput(input));
                    if (!res.isEmpty()) {
                        res.setCount(input.getCount() * res.getCount());
                        return res;
                    }
                    return input;
                })
                .orElse(input);
    }

    public static void collectNearbyDrops(Level level, BlockPos pos, Player player) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        for (ItemEntity ie : serverLevel.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.5))) {
            if (player.getInventory().add(ie.getItem())) ie.discard();
        }
    }
}
