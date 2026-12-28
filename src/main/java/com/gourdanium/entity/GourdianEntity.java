package com.gourdanium.entity;

import com.gourdanium.core.ElementType;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.UUID;

public class GourdianEntity extends IronGolem {
    public static final double ARENA_RADIUS = 18.0;
    private static final int OUT_MAX = 300;
    private static final ElementType[] BARRAGE = {ElementType.FIRE, ElementType.DARK, ElementType.DEATH, ElementType.CHAOS};
    private static final ElementType[] NON_CHAOS_MASKS = {
            ElementType.EARTH, ElementType.WATER, ElementType.FIRE, ElementType.AIR,
            ElementType.LIGHT, ElementType.DARK, ElementType.LIFE, ElementType.DEATH
    };

    private final ServerBossEvent bossEvent = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.gourdanium.gourdian"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_12);
    private BlockPos arenaCenter;
    private int phase = 1, pendingPhase = 0;
    private boolean phaseJump = false, leapSlamPending = false, empowered = false;
    private int phaseJumpTicks = 0, shieldTicks = 0, outTicks = 0, meleeCd = 15, rangedCd = 35, leapCd = 80, novaCd = 90, idx = 0;

    public GourdianEntity(EntityType<? extends IronGolem> type, Level level) { super(type, level); this.xpReward = 250; }
    public void setArenaCenter(BlockPos center) { this.arenaCenter = center.immutable(); }

    public static AttributeSupplier.Builder createGourdianAttributes() {
        return IronGolem.createAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.MOVEMENT_SPEED, 0.42)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90).add(Attributes.ATTACK_DAMAGE, 22.0)
                .add(Attributes.ARMOR, 12.0).add(Attributes.FOLLOW_RANGE, 36.0);
    }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.45, true));
        this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 1.35, 36.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean canBeAffected(MobEffectInstance effect) { return false; }
    @Override public boolean isAngry() { return true; }
    @Override public void stopBeingAngry() {}
    @Override public boolean canAttack(LivingEntity target) { return target != null && !target.entityTags().contains("gourdian_minion") && super.canAttack(target); }
    @Override public void setTarget(LivingEntity target) { if (target != null && target.entityTags().contains("gourdian_minion")) return; super.setTarget(target); }
    @Override public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource source) { return false; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (this.shieldTicks > 0 || this.phaseJump) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.1F, 0.75F);
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5, getZ(), 18, 0.9, 1.1, 0.9, 0.05);
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    private void beginPhaseJump(ServerLevel sl, int targetPhase) {
        this.phase = targetPhase;
        this.pendingPhase = targetPhase;
        this.phaseJump = true;
        this.phaseJumpTicks = 0;
        this.bossEvent.setColor(targetPhase == 3 ? BossEvent.BossBarColor.PINK : BossEvent.BossBarColor.RED);
        Vec3 c = Vec3.atCenterOf(this.arenaCenter);
        Vec3 toCenter = new Vec3(c.x - getX(), 0, c.z - getZ());
        double dist = toCenter.length();
        Vec3 vel = dist > 0.2 ? toCenter.normalize().scale(Math.min(1.4, dist * 0.14)) : Vec3.ZERO;
        this.setDeltaMovement(vel.x, 1.05, vel.z);
        this.hurtMarked = true;
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.4F, 0.65F);
        sl.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0, getZ(), 35, 0.8, 0.8, 0.8, 0.15);
    }

    private void activatePhaseShield(ServerLevel sl, List<ServerPlayer> players) {
        int p = this.pendingPhase;
        this.phaseJump = false;
        this.shieldTicks = 200;
        if (this.arenaCenter != null) {
            this.setPos(this.arenaCenter.getX() + 0.5, this.getY(), this.arenaCenter.getZ() + 0.5);
        }
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, p == 3 ? 0.65F : 0.85F);
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.2, getZ(), 2, 0.6, 0.4, 0.6, 0.0);
        if (p == 3) {
            players.forEach(sp -> sp.sendOverlayMessage(
                    Component.literal("PHASE III! Shielded for 10s! Baby Zombies & Witches join the horde!").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)));
            spawnMinionWave(sl, 6, true);
        } else {
            players.forEach(sp -> sp.sendOverlayMessage(
                    Component.literal("PHASE II! The Gourdian is shielded for 10s and summons Pumpkin Minions!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
            spawnMinionWave(sl, 8, false);
        }
    }

    private void spawnSingleMinion(ServerLevel sl, EntityType<? extends Monster> type, double angle, double r, boolean baby, boolean armed) {
        BlockPos center = this.arenaCenter != null ? this.arenaCenter : this.blockPosition();
        int sx = (int) Math.floor(center.getX() + 0.5 + Math.cos(angle) * r);
        int sz = (int) Math.floor(center.getZ() + 0.5 + Math.sin(angle) * r);
        int sy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (Math.abs(sy - center.getY()) > 6) sy = center.getY() + 1;

        Monster minion = type.create(sl, EntitySpawnReason.TRIGGERED);
        if (minion != null) {
            minion.snapTo(sx + 0.5, sy, sz + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
            if (baby && minion instanceof Zombie z) z.setBaby(true);
            ElementType maskEl = NON_CHAOS_MASKS[this.random.nextInt(NON_CHAOS_MASKS.length)];
            minion.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModBlocks.ELEMENTAL_MASKS.get(maskEl).get()));
            minion.setDropChance(EquipmentSlot.HEAD, 0.0F);
            if (armed) {
                minion.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(type == EntityType.SKELETON ? Items.BOW : Items.IRON_SWORD));
                minion.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            }
            minion.setPersistenceRequired();
            minion.addTag("gourdian_minion");
            minion.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0));
            if (this.getTarget() != null) minion.setTarget(this.getTarget());
            sl.addFreshEntity(minion);
            sl.sendParticles(ParticleTypes.PORTAL, sx + 0.5, sy + 1.0, sz + 0.5, 22, 0.4, 0.6, 0.4, 0.1);
        }
    }

    private void spawnMinionWave(ServerLevel sl, int baseCount, boolean includeElites) {
        for (int i = 0; i < baseCount; i++) {
            double angle = (Math.PI * 2.0 * i) / baseCount + this.random.nextDouble() * 0.35;
            double r = 5.0 + this.random.nextDouble() * 5.5;
            EntityType<? extends Monster> type = switch (this.random.nextInt(3)) {
                case 0 -> EntityType.ZOMBIE;
                case 1 -> EntityType.HUSK;
                default -> EntityType.SKELETON;
            };
            spawnSingleMinion(sl, type, angle, r, false, true);
        }
        if (includeElites) {
            for (int i = 0; i < 2; i++) {
                spawnSingleMinion(sl, EntityType.ZOMBIE, Math.PI * i + 0.4, 6.0, true, true);
spawnSingleMinion(sl, EntityType.WITCH, Math.PI * i + 1.9, 8.5, false, false);
}
}
}

    private void applyPhaseThreeEmpowerment(ServerLevel sl) {
        if (this.empowered) return;
        this.empowered = true;
        var atkAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) atkAttr.setBaseValue(33.0);
        sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.5F, 0.7F);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 60, 1.4, 1.2, 1.4, 0.12);
    }

    @Override public void aiStep() {
        if (!this.getActiveEffects().isEmpty()) this.removeAllEffects();
        super.aiStep();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (this.arenaCenter == null) this.arenaCenter = this.blockPosition();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        Vec3 c = Vec3.atCenterOf(this.arenaCenter);
        double dxA = getX() - c.x, dzA = getZ() - c.z, dist = Math.hypot(dxA, dzA);
        if (dist > ARENA_RADIUS - 0.8) {
            double sc = (ARENA_RADIUS - 1.2) / dist;
            this.setPos(c.x + dxA * sc, getY(), c.z + dzA * sc);
            this.setDeltaMovement(new Vec3(-dxA / dist * 0.35, getDeltaMovement().y, -dzA / dist * 0.35));
            this.hurtMarked = true;
        }
        if (this.tickCount % 8 == 0) {
            int ringColor = this.phase >= 3 ? 0xAA00FF : (this.phase == 2 ? 0xFF1744 : 0xD500F9);
            DustParticleOptions dust = new DustParticleOptions(ringColor, 1.3F);
            for (int i = 0; i < 36; i++) {
                double a = (Math.PI * 2.0 * i) / 36.0 + (this.tickCount * 0.02);
                sl.sendParticles(dust, c.x + Math.cos(a) * ARENA_RADIUS, arenaCenter.getY() + 0.35, c.z + Math.sin(a) * ARENA_RADIUS, 1, 0, 0.1, 0, 0);
            }
        }

        List<ServerPlayer> players = sl.getEntitiesOfClass(ServerPlayer.class, new AABB(arenaCenter).inflate(ARENA_RADIUS + 14.0), p -> p.isAlive() && !p.isSpectator());
        boolean inside = players.stream().anyMatch(sp -> Math.hypot(sp.getX() - c.x, sp.getZ() - c.z) <= ARENA_RADIUS);
        if (inside) {
            if (this.outTicks > 0) {
                this.outTicks = 0;
                players.forEach(sp -> sp.sendOverlayMessage(Component.literal("Returned to the Gourdian's Arena!").withStyle(ChatFormatting.GREEN)));
            }
        } else {
            this.outTicks++;
            int sec = Math.max(1, (OUT_MAX - this.outTicks + 19) / 20);
            if (this.outTicks % 20 == 1) players.forEach(sp -> sp.sendOverlayMessage(Component.literal("Out of Gourdian's Arena! Despawning in " + sec + "s...").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
            if (this.outTicks >= OUT_MAX) { sl.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.2, getZ(), 50, 0.8, 1.0, 0.8, 0.15); this.discard(); return; }
        }

        if (this.phase >= 2 && this.tickCount % 10 == 0) {
            Player pTarget = sl.getNearestPlayer(this, 32.0);
            for (Monster m : sl.getEntitiesOfClass(Monster.class, new AABB(arenaCenter).inflate(ARENA_RADIUS + 8.0), e -> e.entityTags().contains("gourdian_minion"))) {
                if (m.getTarget() instanceof GourdianEntity || (m.getTarget() != null && m.getTarget().entityTags().contains("gourdian_minion"))) {
                    m.setTarget(pTarget != null && !pTarget.isCreative() && !pTarget.isSpectator() ? pTarget : null);
                }
            }
        }

        if (this.phase == 1 && this.getHealth() <= 400.0F) beginPhaseJump(sl, 2);
        else if (this.phase == 2 && !this.phaseJump && this.shieldTicks <= 0 && this.getHealth() <= 200.0F) beginPhaseJump(sl, 3);

        if (this.phaseJump) {
            this.phaseJumpTicks++;
            if (this.phaseJumpTicks > 6 && this.onGround()) activatePhaseShield(sl, players);
        }

        if (this.shieldTicks > 0) {
            this.shieldTicks--;
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            if (this.arenaCenter != null) {
                this.setPos(this.arenaCenter.getX() + 0.5, this.getY(), this.arenaCenter.getZ() + 0.5);
            }
            if (this.shieldTicks == 100) spawnMinionWave(sl, 4, this.pendingPhase == 3);
            int shieldSec = (this.shieldTicks + 19) / 20;
            String label = this.pendingPhase == 3 ? "The Gourdian - Phase III [IMMUNE: " + shieldSec + "s]" : "The Gourdian - Phase II [IMMUNE: " + shieldSec + "s]";
            this.bossEvent.setName(Component.literal(label).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            if (this.tickCount % 4 == 0) {
                DustParticleOptions barrier = new DustParticleOptions(this.pendingPhase == 3 ? 0xE040FB : 0xFFD600, 1.5F);
                for (int i = 0; i < 16; i++) {
                    double a = (Math.PI * 2.0 * i) / 16.0 + (this.tickCount * 0.15);
                    sl.sendParticles(barrier, getX() + Math.cos(a) * 1.6, getY() + 1.3, getZ() + Math.sin(a) * 1.6, 1, 0, 0.2, 0, 0);
                }
            }
            if (this.shieldTicks == 0) {
                if (this.pendingPhase == 3) {
                    applyPhaseThreeEmpowerment(sl);
                    this.bossEvent.setName(Component.literal("The Gourdian - Phase III [ENRAGED 1.5x]").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
                } else {
                    this.bossEvent.setName(Component.literal("The Gourdian - Phase II").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
                }
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.2F, 0.8F);
            }
            return;
        }

        if (this.empowered && this.tickCount % 4 == 0) {
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.4, getZ(), 4, 0.6, 0.8, 0.6, 0.02);
        }

        if (this.leapSlamPending && this.onGround() && this.getDeltaMovement().y <= 0.05) {
            this.leapSlamPending = false;
            float slamDmg = this.empowered ? 27.0F : 18.0F;
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.3, getZ(), 2, 1.2, 0.2, 1.2, 0.0);
            sl.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.4, getZ(), 50, 3.2, 0.4, 3.2, 0.12);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.65F);
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(7.5), x -> x != this && !(x instanceof GourdianEntity) && !x.entityTags().contains("gourdian_minion"))) {
                e.hurtServer(sl, this.damageSources().mobAttack(this), slamDmg);
                Vec3 push = e.position().subtract(position()).normalize().scale(1.35).add(0, 0.65, 0);
                e.setDeltaMovement(e.getDeltaMovement().add(push));
                e.hurtMarked = true;
                e.igniteForSeconds(5);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            }
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            Player nearest = sl.getNearestPlayer(this, 32.0);
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                this.setTarget(nearest);
                target = nearest;
            }
        }
        if (target != null && target.isAlive() && !this.phaseJump) {
            this.lookAt(target, 35.0F, 35.0F);
            this.getLookControl().setLookAt(target, 35.0F, 35.0F);
            if (this.tickCount % 5 == 0) this.getNavigation().moveTo(target, this.empowered ? 1.55 : 1.35);
            double d2 = this.distanceToSqr(target);
            if (--this.meleeCd <= 0 && d2 <= 12.25) { this.meleeCd = this.empowered ? 15 : 18; this.doHurtTarget(sl, target); }
            if (this.phase >= 2 && this.onGround() && !this.leapSlamPending && --this.leapCd <= 0 && d2 > 16.0 && d2 < 324.0) {
                this.leapCd = this.empowered ? 85 : 110;
                this.leapSlamPending = true;
                Vec3 horiz = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ()).normalize().scale(1.15);
                this.setDeltaMovement(horiz.x, 0.95, horiz.z);
                this.hurtMarked = true;
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.3F, 0.7F);
                sl.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.2, getZ(), 25, 0.8, 0.2, 0.8, 0.15);
            }
            if (--this.rangedCd <= 0 && d2 > 14.0 && d2 < 625.0) {
                this.rangedCd = this.empowered ? 24 : (this.phase >= 2 ? 32 : 45);
                ElementType el = BARRAGE[this.idx++ % BARRAGE.length];
                ElementalArrowEntity arrow = new ElementalArrowEntity(sl, this, new ItemStack(ModItems.ELEMENTAL_ARROWS.get(el).get()), null, el);
                if (this.empowered) arrow.setBaseDamage(6.75);
                double dx = target.getX() - getX(), dy = target.getY(0.5) - arrow.getY(), dz = target.getZ() - getZ();
                arrow.shoot(dx, dy + Math.hypot(dx, dz) * 0.18, dz, 1.85F, 2.5F);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                sl.addFreshEntity(arrow);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 0.8F);
            }
            if (this.phase >= 2 && --this.novaCd <= 0) {
                this.novaCd = this.empowered ? 80 : 105;
                sl.sendParticles(ParticleTypes.WITCH, getX(), getY() + 1.0, getZ(), 45, 2.5, 0.8, 2.5, 0.15);
                sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(6.0), x -> x != this && !(x instanceof GourdianEntity) && !x.entityTags().contains("gourdian_minion"))) {
                    Vec3 push = e.position().subtract(position()).normalize().scale(1.1).add(0, 0.45, 0);
                    e.setDeltaMovement(e.getDeltaMovement().add(push));
                    e.hurtMarked = true;
                    e.igniteForSeconds(4);
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                }
            }
        }
    }

    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (arenaCenter != null) { out.putInt("ArenaX", arenaCenter.getX()); out.putInt("ArenaY", arenaCenter.getY()); out.putInt("ArenaZ", arenaCenter.getZ()); }
        out.putInt("Phase", this.phase);
        out.putInt("PendingPhase", this.pendingPhase);
        out.putInt("ShieldTicks", this.shieldTicks);
        out.putBoolean("Empowered", this.empowered);
    }
    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        int ax = in.getIntOr("ArenaX", Integer.MIN_VALUE);
        if (ax != Integer.MIN_VALUE) arenaCenter = new BlockPos(ax, in.getIntOr("ArenaY", 64), in.getIntOr("ArenaZ", 0));
        this.phase = in.getIntOr("Phase", 1);
        this.pendingPhase = in.getIntOr("PendingPhase", 0);
        this.shieldTicks = in.getIntOr("ShieldTicks", 0);
        if (in.getBooleanOr("Empowered", false) && this.level() instanceof ServerLevel sl) applyPhaseThreeEmpowerment(sl);
        if (this.phase >= 3) { this.bossEvent.setColor(BossEvent.BossBarColor.PINK); this.bossEvent.setName(Component.literal("The Gourdian - Phase III [ENRAGED 1.5x]").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD)); }
        else if (this.phase == 2) { this.bossEvent.setColor(BossEvent.BossBarColor.RED); this.bossEvent.setName(Component.literal("The Gourdian - Phase II").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)); }
    }
    @Override public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) { living.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0)); level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY() + 1.0, target.getZ(), 14, 0.4, 0.4, 0.4, 0.1); }
        return hit;
    }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossEvent.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossEvent.removePlayer(p); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
}
