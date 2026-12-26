package com.mogumogumo.mushroom_concept.fox_sword.entity;

import com.mogumogumo.mushroom_concept.register.MushEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 旋转狐狸弹体。
 * <p>
 * 小狐狸：直线高速冲击，命中点周围水平 1×1 格的范围伤害。
 * 大狐狸（右键狐说八刀召唤）：直线飞行，命中目标后停在原地 3 秒，
 * 期间持续向四周发射会锁定最近怪物的直线小狐狸。
 */
public class SpinningFoxEntity extends Projectile {
    public static final int LIFETIME_TICKS = 100;                 // 飞行阶段最长 5 秒
    public static final double SMALL_FOX_SPEED = 1.25;            // 25 方块/秒，原来的 2.5 倍
    public static final double BIG_FOX_SPEED = 1.0;               // 大狐狸 20 方块/秒

    /** 小狐狸命中后的 AOE：以命中点为中心，水平 X/Z 各 ±0.5 格，即 1×1 格。 */
    public static final double SMALL_AOE_HALF_SIZE = 0.5;
    /** 垂直方向在命中目标碰撞箱上下各放宽 1 格。 */
    public static final double AOE_VERTICAL_TOLERANCE = 1.0;
    /** 小狐狸进入目标 3 格内时停止旋转，锁定方向直线撞击。 */
    public static final double SMALL_FOX_LOCK_RADIUS = 3.0;

    /** 大狐狸命中后停在原地的时间：3 秒 = 60 tick。 */
    public static final int BIG_FOX_ANCHOR_TICKS = 60;
    /** 大狐狸定点期间每隔 2 tick 沿着当前头部朝向发射一只小狐狸（3 秒共约 30 只）。 */
    public static final int BIG_FOX_EMIT_INTERVAL = 2;
    /** 小狐狸从大狐狸身体中心沿头部方向向外偏移多少格出生。 */
    public static final double BIG_FOX_HEAD_SPAWN_OFFSET = 0.9;
    /** 自动锁定范围：以停下的大狐狸为中心的 5×5 格水平方形区域。 */
    public static final double BIG_FOX_LOCK_RANGE_HALF_SIZE = 2.5;
    /** 锁定角度：目标方向与该只小狐狸发射方向的水平夹角不超过 25°。 */
    public static final double BIG_FOX_LOCK_ANGLE_DEGREES = 25.0;

    private static final double SWEEP_INFLATE = 0.15;

    private static final EntityDataAccessor<Boolean> DATA_BIG_FOX =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ANCHORED =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ROTATION_LOCKED =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_LOCK_AIM_X =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LOCK_AIM_Y =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_LOCK_AIM_Z =
            SynchedEntityData.defineId(SpinningFoxEntity.class, EntityDataSerializers.FLOAT);

    /**
     * LivingEntity.attackStrengthTicker，protected，用 SRG 名反射读写
     */
    private static final Field ATTACK_STRENGTH_TICKER =
            ObfuscationReflectionHelper.findField(LivingEntity.class, "f_20922_");

    private final Set<UUID> hitEntities = new HashSet<>();
    private int life;
    private int anchoredTicks;
    /** 仅服务端保存：这只小狐狸已经锁定（或由大狐狸预锁定）的目标。 */
    private Entity lockedTarget;

    /**
     * 狐狸调用 Player.attack 时置为 true，让狐说八刀自己的 onLeftClickEntity 放行这次攻击。
     * 只在服务端线程的同步调用期间使用，并在 finally 中恢复。
     */
    private static boolean foxAttackInProgress;

    public static boolean isFoxAttackInProgress() {
        return foxAttackInProgress;
    }

    public SpinningFoxEntity(EntityType<? extends SpinningFoxEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** 左键发射的普通小狐狸。 */
    public SpinningFoxEntity(Level level, LivingEntity shooter) {
        this(level, shooter, false);
    }

    /** 右键召唤的大狐狸（bigFox = true）或普通小狐狸（false）。 */
    public SpinningFoxEntity(Level level, LivingEntity shooter, boolean bigFox) {
        this(MushEntity.SPINNING_FOX.get(), level);
        this.setOwner(shooter);
        this.entityData.set(DATA_BIG_FOX, bigFox);
        Vec3 look = shooter.getViewVector(1.0F).normalize();
        Vec3 eye = shooter.getEyePosition();
        // 从眼前稍往前一点生成，避免和自己的碰撞箱重叠
        this.setPos(eye.x + look.x * 0.6, eye.y + look.y * 0.6 - this.getBbHeight() * 0.5, eye.z + look.z * 0.6);
        this.setDeltaMovement(look.scale(this.getFlightSpeed()));
        this.setYRot(shooter.getYRot());
        this.setXRot(shooter.getXRot());
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    private double getFlightSpeed() {
        return this.isBigFox() ? BIG_FOX_SPEED : SMALL_FOX_SPEED;
    }

    public boolean isBigFox() {
        return this.entityData.get(DATA_BIG_FOX);
    }

    public boolean isAnchored() {
        return this.entityData.get(DATA_ANCHORED);
    }

    /** 是否已经进入三格锁定状态：客户端渲染据此停止旋转。 */
    public boolean isRotationLocked() {
        // 只有小狐狸会锁定目标；大狐狸无论飞行还是停在原地都只持续旋转，永不进入锁定状态。
        return !this.isBigFox() && this.entityData.get(DATA_ROTATION_LOCKED);
    }

    /**
     * 每个实体独立随机的相位，取值 [0, 2π)。用无理数比例把相邻实体打散，服务端与客户端结果一致。
     */
    private static double spinPhase(int entityId, double salt, double seed) {
        double value = (entityId + 1) * salt + seed;
        return (value - Math.floor(value)) * (Math.PI * 2.0);
    }

    /**
     * 大狐狸的瞬时角速度：始终为负值（渲染坐标下负角度 = 顺时针），
     * 大小在 48°~84°/tick 之间缓慢起伏，平均约 66°/tick（约 3.3 圈/秒）。
     */
    private static double bigFoxAngularVelocity(int tick, double speedPhase) {
        return -(66.0 + 18.0 * Math.sin(tick * 0.21 + speedPhase));
    }

    /**
     * 大狐狸专用旋转：只按顺时针方向持续快速旋转，角速度大小随时间和实体相位起伏但永不为 0，
     * 因此不会减速停顿，也不会反向。
     */
    private float getBigFoxSpinDegrees(float partialTick) {
        int id = this.getId();
        double speedPhase = spinPhase(id, 0.7548776662466927, 0.13);
        int ticks = this.tickCount;
        double angle = 0.0;
        for (int tick = 0; tick < ticks; ++tick) {
            angle += bigFoxAngularVelocity(tick, speedPhase);
        }
        // 当前 tick 还没走完，用 partialTick 线性插值到渲染帧。
        angle += partialTick * bigFoxAngularVelocity(ticks, speedPhase);
        return (float) angle;
    }

    /**
     * 旋转角度（单位：度，累计值，可正可负）。
     * 大狐狸固定顺时针快速旋转；小狐狸使用多频率正弦叠加，角速度会持续变速并周期性反向。
     * 服务端发射小狐狸和客户端渲染共用同一个函数，保证小狐狸跟着画面里的狐狸头方向喷出。
     */
    public float getSpinDegrees(float partialTick) {
        int id = this.getId();
        double p1 = spinPhase(id, 0.7548776662466927, 0.13);
        double p2 = spinPhase(id, 0.5698402909980532, 0.41);
        double p3 = spinPhase(id, 0.4384471871911697, 0.77);
        double t = this.tickCount + partialTick;
        if (this.isBigFox()) {
            // 大狐狸：只顺时针快速旋转，变速但不换向、不停顿。
            return this.getBigFoxSpinDegrees(partialTick);
        }
        // 小狐狸平均约 18°/tick（0.9 圈/秒），同样会变速和换向。
        return (float) (t * 18.0
                + 55.0 * Math.sin(t * 0.27 + p1)
                + 30.0 * Math.sin(t * 0.59 + p2)
                + 12.0 * Math.sin(t * 1.03 + p3));
    }

    /**
     * 当前头部朝向对应的水平单位向量。
     * 渲染器绕 Y 轴旋转的角度是 (180 - yRot + spin)，所以狐狸鼻尖朝向的世界 yaw 为 (yRot - spin)。
     */
    public Vec3 getHeadDirection() {
        double worldYaw = Math.toRadians(this.getYRot() - this.getSpinDegrees(0.0F));
        return new Vec3(-Math.sin(worldYaw), 0.0, Math.cos(worldYaw));
    }

    /**
     * 大狐狸发射出去的直线小狐狸：出生在指定中心点，沿给定速度方向直线冲击。
     */
    private static SpinningFoxEntity createEmittedFox(Level level, LivingEntity owner, Vec3 center, Vec3 motion, Entity lockedTarget) {
        SpinningFoxEntity fox = new SpinningFoxEntity(MushEntity.SPINNING_FOX.get(), level);
        fox.setOwner(owner);
        fox.entityData.set(DATA_BIG_FOX, false);
        fox.lockedTarget = lockedTarget;
        fox.setPos(center.x, center.y - fox.getBbHeight() * 0.5, center.z);
        fox.setDeltaMovement(motion);
        if (motion.horizontalDistanceSqr() > 1.0E-7) {
            fox.setYRot((float) (Mth.atan2(-motion.x, motion.z) * (180.0 / Math.PI)));
            fox.setXRot((float) (Mth.atan2(motion.y, motion.horizontalDistance()) * (-180.0 / Math.PI)));
        } else {
            fox.setYRot(0.0F);
            fox.setXRot(0.0F);
        }
        fox.yRotO = fox.getYRot();
        fox.xRotO = fox.getXRot();
        return fox;
    }

    /**
     * 用发射者当前主手做一次“冷却已满”的原版攻击（攻击力、附魔、暴击、击退、耐久都走 Player.attack）。
     * Player.attack 开头会重置冷却，所以打完要把冷却进度写回去，免得狐狸命中打断玩家自己的冷却。
     */
    private static void attackWithMainHand(Player player, Entity target) {
        int oldTicker = getAttackTicker(player);
        setAttackTicker(player, Integer.MAX_VALUE / 4);
        target.invulnerableTime = 0;
        boolean previous = foxAttackInProgress;
        foxAttackInProgress = true;
        try {
            player.attack(target);
        } finally {
            foxAttackInProgress = previous;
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
        this.entityData.define(DATA_BIG_FOX, false);
        this.entityData.define(DATA_ANCHORED, false);
        this.entityData.define(DATA_ROTATION_LOCKED, false);
        this.entityData.define(DATA_LOCK_AIM_X, 0.0F);
        this.entityData.define(DATA_LOCK_AIM_Y, 0.0F);
        this.entityData.define(DATA_LOCK_AIM_Z, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        this.setNoGravity(true);

        // 大狐狸已经钉在命中点：不再移动，只在服务端处理定点爆发。
        if (this.isAnchored()) {
            this.setDeltaMovement(Vec3.ZERO);
            if (!this.level().isClientSide) {
                this.tickAnchored();
            }
            return;
        }

        // 小狐狸：三格内锁定目标，之后不再旋转、不再转向，沿锁定的直线方向撞击。
        if (!this.isBigFox()) {
            if (!this.level().isClientSide) {
                this.updateSmallFoxLock();
            }
            if (this.isRotationLocked()) {
                Vec3 aim = new Vec3(
                        this.entityData.get(DATA_LOCK_AIM_X),
                        this.entityData.get(DATA_LOCK_AIM_Y),
                        this.entityData.get(DATA_LOCK_AIM_Z)
                );
                if (aim.lengthSqr() > 1.0E-7) {
                    this.setDeltaMovement(aim.normalize().scale(SMALL_FOX_SPEED));
                }
            }
        }

        // 保持射出时的速度和方向，不被阻力或重力改变（直线冲击）。
        Vec3 previousPos = this.position();
        AABB previousBox = this.getBoundingBox().inflate(SWEEP_INFLATE);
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

        // 速度较快，用整段飞行路径的扫描盒防止穿模漏判。
        AABB currentBox = this.getBoundingBox().inflate(SWEEP_INFLATE);
        AABB swept = new AABB(
                Math.min(previousBox.minX, currentBox.minX),
                Math.min(previousBox.minY, currentBox.minY),
                Math.min(previousBox.minZ, currentBox.minZ),
                Math.max(previousBox.maxX, currentBox.maxX),
                Math.max(previousBox.maxY, currentBox.maxY),
                Math.max(previousBox.maxZ, currentBox.maxZ)
        );
        this.hitEntities(previousPos, swept);
    }

    private void hitEntities(Vec3 previousPos, AABB searchBox) {
        Entity owner = this.getOwner();
        if (!(owner instanceof Player player)) {
            return;
        }
        List<Entity> candidates = new ArrayList<>(this.level().getEntities(this, searchBox, this::canAttack));
        // 沿路径先碰到更近的目标；大狐狸尤其需要选最先撞上的那个。
        candidates.sort(Comparator.comparingDouble(entity -> entity.position().distanceToSqr(previousPos)));
        for (Entity target : candidates) {
            if (this.hitEntities.contains(target.getUUID())) {
                continue;
            }
            if (this.isBigFox()) {
                if (this.hitEntities.add(target.getUUID())) {
                    attackWithMainHand(player, target);
                    this.anchorAtImpact();
                }
                return;
            }
            attackSmallArea(player, target);
        }
    }

    /**
     * 小狐狸：对命中主目标以及命中点周围水平 1×1 格内的可攻击实体各结算一次主手攻击。
     */
    private void attackSmallArea(Player player, Entity primaryTarget) {
        AABB area = new AABB(
                primaryTarget.getX() - SMALL_AOE_HALF_SIZE,
                primaryTarget.getY() - AOE_VERTICAL_TOLERANCE,
                primaryTarget.getZ() - SMALL_AOE_HALF_SIZE,
                primaryTarget.getX() + SMALL_AOE_HALF_SIZE,
                primaryTarget.getY() + primaryTarget.getBbHeight() + AOE_VERTICAL_TOLERANCE,
                primaryTarget.getZ() + SMALL_AOE_HALF_SIZE
        );
        // 先收集命中前还活着的目标，再统一结算，避免主目标先死亡影响范围判定。
        List<Entity> targets = this.level().getEntities(this, area, this::canAttack);
        if (this.hitEntities.add(primaryTarget.getUUID())) {
            attackWithMainHand(player, primaryTarget);
        }
        for (Entity target : targets) {
            if (!this.hitEntities.add(target.getUUID())) {
                continue; // 主目标上面已经打过，或者本只狐狸已经打过
            }
            attackWithMainHand(player, target);
        }
    }

    /** 大狐狸命中：立刻停在当前原地，进入 3 秒定点爆发。 */
    private void anchorAtImpact() {
        this.setDeltaMovement(Vec3.ZERO);
        this.entityData.set(DATA_ANCHORED, true);
        this.anchoredTicks = 0;
    }

    /** 仅服务端调用：原地停留 60 tick，每 2 tick 顺着此刻旋转到的头部朝向喷出一只小狐狸。 */
    private void tickAnchored() {
        if (this.anchoredTicks % BIG_FOX_EMIT_INTERVAL == 0) {
            this.emitFoxFromHead();
        }
        ++this.anchoredTicks;
        if (this.anchoredTicks >= BIG_FOX_ANCHOR_TICKS) {
            this.discard();
        }
    }

    private void emitFoxFromHead() {
        Entity owner = this.getOwner();
        if (!(owner instanceof Player player)) {
            return;
        }
        Vec3 origin = new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ());
        // 小狐狸的发射方向 = 大狐狸此刻画面里头部的朝向，随着它不规则的旋转绕圈扫射。
        Vec3 headDirection = this.getHeadDirection();
        Vec3 aim = headDirection;
        Entity locked = this.findLockTarget(player, origin, headDirection);
        if (locked != null) {
            Vec3 targetCenter = new Vec3(locked.getX(), locked.getY() + locked.getBbHeight() * 0.5, locked.getZ());
            Vec3 toTarget = targetCenter.subtract(origin);
            if (toTarget.lengthSqr() > 1.0E-7) {
                aim = toTarget.normalize();
            }
        }
        // 从大狐狸身体中心沿头部方向向外偏移出生，视觉上小狐狸是从狐狸头前方喷出的。
        Vec3 spawnCenter = origin.add(headDirection.scale(BIG_FOX_HEAD_SPAWN_OFFSET));
        Vec3 motion = aim.scale(SMALL_FOX_SPEED);
        SpinningFoxEntity smallFox = createEmittedFox(this.level(), player, spawnCenter, motion, locked);
        this.level().addFreshEntity(smallFox);
    }

    /**
     * 在停下的大狐狸周围 5×5 格内，找离当前头部朝向最近、且方向夹角在 25° 以内的敌对怪物。
     * 大狐狸转圈扫射时，哪个方向扫到怪物，那一发小狐狸就会锁定最近的那只怪物。
     */
    private Entity findLockTarget(Player player, Vec3 origin, Vec3 direction) {
        double range = BIG_FOX_LOCK_RANGE_HALF_SIZE;
        AABB search = new AABB(
                origin.x - range, origin.y - range, origin.z - range,
                origin.x + range, origin.y + range, origin.z + range
        );
        List<Entity> candidates = this.level().getEntities(this, search,
                entity -> entity instanceof Enemy && this.canAttack(entity));
        Entity nearest = null;
        double nearestDistSqr = Double.MAX_VALUE;
        double directionHorizontal = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
        if (directionHorizontal < 1.0E-7) {
            return null;
        }
        for (Entity candidate : candidates) {
            double dx = candidate.getX() - origin.x;
            double dz = candidate.getZ() - origin.z;
            // 严格限制在水平 5×5 格内（中心到中心）。
            if (Math.abs(dx) > range || Math.abs(dz) > range) {
                continue;
            }
            double distanceHorizontal = Math.sqrt(dx * dx + dz * dz);
            if (distanceHorizontal < 1.0E-6) {
                continue;
            }
            double cosine = (dx * direction.x + dz * direction.z) / (distanceHorizontal * directionHorizontal);
            cosine = Math.max(-1.0, Math.min(1.0, cosine));
            double angleDegrees = Math.toDegrees(Math.acos(cosine));
            if (angleDegrees > BIG_FOX_LOCK_ANGLE_DEGREES) {
                continue;
            }
            double dy = candidate.getY() + candidate.getBbHeight() * 0.5 - origin.y;
            double distSqr = dx * dx + dy * dy + dz * dz;
            if (distSqr < nearestDistSqr) {
                nearestDistSqr = distSqr;
                nearest = candidate;
            }
        }
        return nearest;
    }

    /**
     * 仅服务端调用：维护小狐狸的三格锁定。
     * 大狐狸喷出的带锁定目标的小狐狸会沿预瞄直线飞行，直到距离目标 ≤ 3 格时冻结旋转并锁死撞击方向；
     * 左键直接射出的小狐狸没有预先目标，会在飞行途中自动寻找进入 3 格内的最近敌对怪物并立刻锁定。
     */
    private void updateSmallFoxLock() {
        if (this.lockedTarget != null
                && (this.lockedTarget.isRemoved() || this.lockedTarget.level() != this.level() || !this.canAttack(this.lockedTarget))) {
            this.lockedTarget = null;
        }
        if (this.lockedTarget == null) {
            this.lockedTarget = this.findNearestEnemyWithinLockRadius();
        }
        if (this.lockedTarget == null) {
            if (this.isRotationLocked()) {
                this.entityData.set(DATA_ROTATION_LOCKED, false);
            }
            return;
        }
        if (this.isRotationLocked()) {
            return; // 已经锁定：保持直线，不再重新转向。
        }
        Vec3 selfCenter = this.projectileCenter();
        Vec3 targetCenter = targetCenter(this.lockedTarget);
        double maxDist = SMALL_FOX_LOCK_RADIUS * SMALL_FOX_LOCK_RADIUS;
        if (selfCenter.distanceToSqr(targetCenter) <= maxDist) {
            this.lockOnto(this.lockedTarget);
        }
    }

    private Entity findNearestEnemyWithinLockRadius() {
        Vec3 selfCenter = this.projectileCenter();
        double radius = SMALL_FOX_LOCK_RADIUS;
        AABB search = new AABB(
                selfCenter.x - radius, selfCenter.y - radius, selfCenter.z - radius,
                selfCenter.x + radius, selfCenter.y + radius, selfCenter.z + radius
        );
        List<Entity> candidates = this.level().getEntities(this, search,
                entity -> entity instanceof Enemy && this.canAttack(entity));
        Entity nearest = null;
        double nearestDistSqr = radius * radius + 1.0E-6;
        for (Entity candidate : candidates) {
            double distSqr = selfCenter.distanceToSqr(targetCenter(candidate));
            if (distSqr <= radius * radius && distSqr < nearestDistSqr) {
                nearestDistSqr = distSqr;
                nearest = candidate;
            }
        }
        return nearest;
    }

    /** 冻结旋转，把朝目标中心的单位方向写进同步数据并让服务端/客户端都沿这条直线冲过去。 */
    private void lockOnto(Entity target) {
        Vec3 toTarget = targetCenter(target).subtract(this.projectileCenter());
        if (toTarget.lengthSqr() < 1.0E-7) {
            this.entityData.set(DATA_ROTATION_LOCKED, true);
            return;
        }
        Vec3 aim = toTarget.normalize();
        this.entityData.set(DATA_LOCK_AIM_X, (float) aim.x);
        this.entityData.set(DATA_LOCK_AIM_Y, (float) aim.y);
        this.entityData.set(DATA_LOCK_AIM_Z, (float) aim.z);
        this.entityData.set(DATA_ROTATION_LOCKED, true);
        this.setDeltaMovement(aim.scale(SMALL_FOX_SPEED));
    }

    private Vec3 projectileCenter() {
        return new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ());
    }

    private static Vec3 targetCenter(Entity target) {
        return new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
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
        tag.putBoolean("BigFox", this.isBigFox());
        tag.putBoolean("Anchored", this.isAnchored());
        tag.putInt("AnchoredTicks", this.anchoredTicks);
        tag.putBoolean("RotationLocked", this.isRotationLocked());
        tag.putFloat("LockAimX", this.entityData.get(DATA_LOCK_AIM_X));
        tag.putFloat("LockAimY", this.entityData.get(DATA_LOCK_AIM_Y));
        tag.putFloat("LockAimZ", this.entityData.get(DATA_LOCK_AIM_Z));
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
        this.entityData.set(DATA_BIG_FOX, tag.getBoolean("BigFox"));
        this.entityData.set(DATA_ANCHORED, tag.getBoolean("Anchored"));
        this.anchoredTicks = tag.getInt("AnchoredTicks");
        this.entityData.set(DATA_ROTATION_LOCKED, tag.getBoolean("RotationLocked"));
        this.entityData.set(DATA_LOCK_AIM_X, tag.getFloat("LockAimX"));
        this.entityData.set(DATA_LOCK_AIM_Y, tag.getFloat("LockAimY"));
        this.entityData.set(DATA_LOCK_AIM_Z, tag.getFloat("LockAimZ"));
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
