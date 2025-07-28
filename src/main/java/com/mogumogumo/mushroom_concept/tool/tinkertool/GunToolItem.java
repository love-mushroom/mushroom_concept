package com.mogumogumo.mushroom_concept.tool.tinkertool;

import com.mogumogumo.mushroom_concept.register.MushCmodifiers;
import lykrast.gunswithoutroses.entity.BulletEntity;
import lykrast.gunswithoutroses.item.IBullet;
import lykrast.gunswithoutroses.registry.GWRItems;
import lykrast.gunswithoutroses.registry.GWRSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableBowItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class GunToolItem extends ModifiableBowItem {
    public static final Predicate<ItemStack> BULLETS =
            stack -> stack.getItem() instanceof IBullet bullet && bullet.hasAmmo(stack);
    public static boolean gun = ModList.get().isLoaded("gunswithoutroses");
    /**
     * 基础额外伤害（在倍率之前加）
     */
    protected double bonusDamage = 1;
    /**
     * 基础伤害倍率，最终还会乘上工具的弹速
     */
    protected double damageMultiplier = 1;
    /**
     * 基础散布，0 = 完全精准
     */
    protected double inaccuracy = 0;
    /**
     * 爆头倍率，>1 才能爆头
     */
    protected double headshotMult = 1;
    /**
     * 每发基础弹丸数，霰弹枪设成 >1
     */
    protected int projectiles = 1;
    /**
     * 拉弓速度为 1.0 时的射击间隔（tick）
     */
    protected int fireDelay = 20;
    protected Supplier<SoundEvent> fireSound = GWRSounds.gun::get;

    public GunToolItem(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    public static Vec3 addSpread(double x, double y, double z, double spread, RandomSource random) {
        return new Vec3(x, y, z).normalize().add(
                random.triangle(0, 0.0172275 * spread),
                random.triangle(0, 0.0172275 * spread),
                random.triangle(0, 0.0172275 * spread));
    }

    // ---------------- 开火 ----------------
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        ToolStack tool = ToolStack.from(gun);

        // 工具坏了不能开枪
        if (ToolDamageUtil.isBroken(tool.createStack())) return InteractionResultHolder.fail(gun);

        if (findAmmoAndPlayerShoot(gun, tool, player, world, hand)) {
            player.getCooldowns().addCooldown(this, getFireDelay(tool));
            return InteractionResultHolder.consume(gun);
        }
        return InteractionResultHolder.fail(gun);
    }

    protected boolean findAmmoAndPlayerShoot(ItemStack gun, ToolStack tool, Player player, Level world, InteractionHand hand) {
        ItemStack ammo = player.getProjectile(gun);
        if (ammo.isEmpty() && !player.getAbilities().instabuild) return false;

        if (!world.isClientSide) {
            if (ammo.isEmpty()) ammo = new ItemStack(GWRItems.ironBullet.get());

            IBullet parentBullet = (IBullet) (ammo.getItem() instanceof IBullet ? ammo.getItem() : GWRItems.ironBullet.get());
            ItemStack firedAmmo = ammo;
            IBullet firedBullet = parentBullet;
            if (parentBullet.hasDelegate(ammo, player)) {
                firedAmmo = parentBullet.getDelegate(ammo, player);
                firedBullet = (IBullet) (firedAmmo.getItem() instanceof IBullet ? firedAmmo.getItem() : GWRItems.ironBullet.get());
            }
            if (!(firedAmmo.getItem() instanceof IBullet)) firedAmmo = new ItemStack(GWRItems.ironBullet.get());

            boolean bulletFree = player.getAbilities().instabuild || !shouldConsumeAmmo(tool, player);
            shoot(world, player, gun, tool, firedAmmo, firedBullet, bulletFree);

            // 用开枪的那只手广播损坏
            gun.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            if (!bulletFree) parentBullet.consume(ammo, player);
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(), getFireSound(),
                SoundSource.PLAYERS, 1.0F, world.getRandom().nextFloat() * 0.4F + 0.8F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    protected void shoot(Level world, Player player, ItemStack gun, ToolStack tool, ItemStack ammo, IBullet bulletItem, boolean bulletFree) {
        ItemStack override = overrideFiredStack(player, gun, ammo, bulletItem, bulletFree);
        if (override != ammo) {
            ammo = override;
            bulletItem = (IBullet) override.getItem();
        }
        float speed = (float) getProjectileSpeed(tool);
        float spread = (float) getInaccuracy(tool);
        int shots = getProjectilesPerShot(tool);
        for (int i = 0; i < shots; i++) {
            BulletEntity shot = bulletItem.createProjectile(world, ammo, player);
            shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, speed, spread);
            applyStats(shot, tool, player);
            affectBulletEntity(player, gun, shot, bulletFree);
            world.addFreshEntity(shot);
        }
    }

    /**
     * 给生物用：瞄准目标眼睛
     */
    public void shootAt(LivingEntity shooter, LivingEntity target, ItemStack gun, ItemStack ammo, IBullet bulletItem, double mobSpread, boolean bulletFree) {
        shootAt(shooter, target.getX(), target.getEyeY(), target.getZ(), gun, ammo, bulletItem, mobSpread, bulletFree);
    }

    /**
     * 给生物用：瞄准指定坐标
     */
    public void shootAt(LivingEntity shooter, double x, double y, double z, ItemStack gun, ItemStack ammo, IBullet bulletItem, double mobSpread, boolean bulletFree) {
        ToolStack tool = ToolStack.from(gun);
        ItemStack override = overrideFiredStack(shooter, gun, ammo, bulletItem, bulletFree);
        if (override != ammo) {
            ammo = override;
            bulletItem = (IBullet) override.getItem();
        }
        Vec3 dir = addSpread(x - shooter.getX(), y - shooter.getEyeY(), z - shooter.getZ(), mobSpread, shooter.getRandom());
        float speed = (float) getProjectileSpeed(tool);
        float spread = (float) getInaccuracy(tool);
        int shots = getProjectilesPerShot(tool);
        for (int i = 0; i < shots; i++) {
            BulletEntity shot = bulletItem.createProjectile(shooter.level(), ammo, shooter);
            shot.shoot(dir.x, dir.y, dir.z, speed, spread);
            applyStats(shot, tool, shooter);
            affectBulletEntity(shooter, gun, shot, bulletFree);
            shooter.level().addFreshEntity(shot);
        }
    }

    /**
     * 统一设置子弹的伤害、击退、爆头倍率，玩家和生物走同一套
     */
    protected void applyStats(BulletEntity shot, ToolStack tool, LivingEntity shooter) {
        shot.setDamage(Math.max(0, shot.getDamage() + getBonusDamage(tool)) * getDamageMultiplier(tool));
        shot.setKnockbackStrength(shot.getKnockbackStrength() + getKnockbackBonus(tool));
        shot.setHeadshotMultiplier(getHeadshotMultiplier(tool));
    }

    public SoundEvent getFireSound() {
        return fireSound.get();
    }

    /**
     * 替换实际射出的子弹（原弹药仍照常消耗）
     */
    protected ItemStack overrideFiredStack(LivingEntity shooter, ItemStack gun, ItemStack ammo, IBullet bulletItem, boolean bulletFree) {
        return ammo;
    }

    // ---------------- 属性计算 ----------------

    /**
     * 给子类对子弹实体做额外处理
     */
    protected void affectBulletEntity(LivingEntity shooter, ItemStack gun, BulletEntity bullet, boolean bulletFree) {
    }

    /**
     * 省弹：每级 20% 概率不耗弹，5 级必定不耗
     */
    public boolean shouldConsumeAmmo(ToolStack tool, LivingEntity shooter) {
        int level = tool.getModifier(MushCmodifiers.save.getId()).getLevel();
        if (level <= 0) return true;
        double freeChance = Math.min(1.0, 0.2 * level);
        return shooter.getRandom().nextDouble() >= freeChance;
    }

    /**
     * 额外伤害 = 基础 + 匠魂投射物伤害（在倍率之前加）
     */
    public double getBonusDamage(ToolStack tool) {
        return bonusDamage + tool.getStats().get(ToolStats.PROJECTILE_DAMAGE);
    }

    /**
     * 伤害倍率 = 基础倍率 × 弹速（只乘一次）
     */
    public double getDamageMultiplier(ToolStack tool) {
        return damageMultiplier * tool.getStats().get(ToolStats.VELOCITY);
    }

    /**
     * 射击间隔：拉弓速度越高越快
     */
    public int getFireDelay(ToolStack tool) {
        float drawSpeed = Math.max(0.01F, tool.getStats().get(ToolStats.DRAW_SPEED));
        return Math.max(1, Math.round(fireDelay / drawSpeed));
    }

    public boolean hasPerfectAccuracy() {
        return inaccuracy <= 0;
    }

    /**
     * 散布 = 基础散布 + 匠魂精准度换算（与匠魂弓相同的公式）
     */
    public double getInaccuracy(ToolStack tool) {
        float accuracy = Math.max(0.01F, tool.getStats().get(ToolStats.ACCURACY));
        return Math.max(0, inaccuracy + 3 * (1 / accuracy - 1));
    }

    public double getProjectileSpeed(ToolStack tool) {
        return Math.max(0.1, tool.getStats().get(ToolStats.VELOCITY));
    }

    public boolean canHeadshot() {
        return headshotMult > 1;
    }

    public double getHeadshotMultiplier(ToolStack tool) {
        return canHeadshot() ? headshotMult : 1;
    }

    public boolean hasMultipleProjectiles() {
        return projectiles > 1;
    }

    /**
     * 弹丸数 = 基础弹丸数 + 多重射击等级（叠加，单发枪也生效）
     */
    public int getProjectilesPerShot(ToolStack tool) {
        int multishot = tool.getModifier(TinkerModifiers.multishot.getId()).getLevel();
        return Math.max(1, projectiles + multishot);
    }

    // ---------------- 其他 ----------------

    /**
     * 击退 = 击退强化等级（没有强化就不加）
     */
    public double getKnockbackBonus(ToolStack tool) {
        return tool.getModifier(TinkerModifiers.knockback.getId()).getLevel();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return BULLETS;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 40;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
