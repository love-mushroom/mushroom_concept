package com.mogumogumo.mushroom_concept.fox_sword.entity;

import com.mogumogumo.mushroom_concept.register.MushEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 旋转狐狸弹体：不受重力，沿射出时的视线方向匀速飞行，
 * 碰到实体时用发射者当前主手做一次完整攻击，然后穿过继续飞，5 秒后消失。
 */
public class SpinningFoxEntity extends Projectile {
    public static final int LIFETIME_TICKS = 100;          // 5 秒
    public static final double SPEED_PER_TICK = 10.0 / 20.0; // 3 方块/秒

    /**
     * LivingEntity.attackStrengthTicker，protected，用 SRG 名反射读写
     */
    private static final Field ATTACK_STRENGTH_TICKER =
            ObfuscationReflectionHelper.findField(LivingEntity.class, "f_20922_");

    private final Set<UUID> hitEntities = new HashSet<>();
    private int life;

    public SpinningFoxEntity(EntityType<? extends SpinningFoxEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public SpinningFoxEntity(Level level, LivingEntity shooter) {
        this(MushEntity.SPINNING_FOX.get(), level);
        this.setOwner(shooter);
        Vec3 look = shooter.getViewVector(1.0F).normalize();
        Vec3 eye = shooter.getEyePosition();
        // 从眼前稍往前一点生成，避免和自己的碰撞箱重叠
        this.setPos(eye.x + look.x * 0.6, eye.y + look.y * 0.6 - this.getBbHeight() * 0.5, eye.z + look.z * 0.6);
        this.setDeltaMovement(look.scale(SPEED_PER_TICK));
        this.setYRot(shooter.getYRot());
        this.setXRot(shooter.getXRot());
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    /**
     * 用发射者当前主手做一次“冷却已满”的原版攻击（攻击力、附魔、暴击、击退、耐久都走 Player.attack）。
     * Player.attack 开头会重置冷却，所以打完要把冷却进度写回去，免得狐狸命中打断玩家自己的冷却。
     */
    private static void attackWithMainHand(Player player, Entity target) {
        int oldTicker = getAttackTicker(player);
        setAttackTicker(player, Integer.MAX_VALUE / 4);
        target.invulnerableTime = 0;
        try {
            player.attack(target);
        } finally {
            setAttackTicker(player, oldTicker);
        }
    }

    private static int getAttackTicker(Player player) {
        try {
            return ATTACK_STRENGTH_TICKER.getInt(player);
        } catch (IllegalAccessException e) {
            return player.getAttackStrengthScale(0.5F) >= 1.0F ? Integer.MAX_VALUE / 4 : 0;
        }
    }

    private static void setAttackTicker(Player player, int value) {
        try {
            ATTACK_STRENGTH_TICKER.setInt(player, value);
        } catch (IllegalAccessException ignored) {
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        this.setNoGravity(true);

        // 保持射出时的速度和方向，不被阻力或重力改变
        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        this.updateRotation();

        if (this.level().isClientSide) {
            return;
        }

        if (++this.life >= LIFETIME_TICKS) {
            this.discard();
            return;
        }

        this.hitEntities();
    }

    private void hitEntities() {
        Entity owner = this.getOwner();
        AABB box = this.getBoundingBox().inflate(0.15);
        for (Entity target : this.level().getEntities(this, box, this::canAttack)) {
            if (!this.hitEntities.add(target.getUUID())) {
                continue; // 每个实体只结算一次，然后穿过
            }
            if (owner instanceof Player player) {
                attackWithMainHand(player, target);
            }
        }
    }

    private boolean canAttack(Entity target) {
        if (!target.isAlive() || target.isSpectator() || !target.isAttackable()) {
            return false;
        }
        if (target instanceof SpinningFoxEntity) {
            return false;
        }
        Entity owner = this.getOwner();
        return owner == null || (target != owner && !owner.isPassengerOfSameVehicle(target));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", this.life);
        ListTag hits = new ListTag();
        for (UUID id : this.hitEntities) {
            hits.add(NbtUtils.createUUID(id));
        }
        tag.put("Hits", hits);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.life = tag.getInt("Life");
        this.hitEntities.clear();
        for (Tag t : tag.getList("Hits", Tag.TAG_INT_ARRAY)) {
            this.hitEntities.add(NbtUtils.loadUUID(t));
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 64.0 * 64.0;
    }
}
