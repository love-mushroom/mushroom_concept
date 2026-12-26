package com.mogumogumo.mushroom_concept.fox_sword.item;

import com.mogumogumo.mushroom_concept.fox_sword.entity.SpinningFoxEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/**
 * 攻击冷却转好后左键会沿视线射出一只高速直线冲击的小狐狸。
 * 右键召唤一只快速旋转的大狐狸，命中后原地停留 3 秒并向四周发射锁定小狐狸。
 * 近战伤害由狐狸命中时结算，所以左键打到生物时取消原版近战，避免同一挥击打两次。
 */
public class FoxSwordItem extends SwordItem {
    /** 右键强化效果的冷却时间：3 秒，和原地停留时间一致。 */
    public static final int BIG_FOX_COOLDOWN_TICKS = 60;

    public FoxSwordItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    public static void fire(Player player) {
        fire(player, false);
    }

    public static void fireBig(Player player) {
        fire(player, true);
    }

    private static void fire(Player player, boolean bigFox) {
        Level level = player.level();
        if (level.isClientSide) {
            return;
        }
        SpinningFoxEntity fox = new SpinningFoxEntity(level, player, bigFox);
        level.addFreshEntity(fox);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            fireBig(player);
            player.getCooldowns().addCooldown(this, BIG_FOX_COOLDOWN_TICKS);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
            // 右键释放大狐狸后客户端也会挥手，冷却期间不再额外出小狐狸。
            if (player.getCooldowns().isOnCooldown(this)) {
                return false;
            }
            // onEntitySwing 时 swingingArm 还没更新，用物品实例判断是不是主手
            if (player.getMainHandItem() != stack) {
                return false;
            }
            // 1.0 表示冷却已完全转好
            if (player.getAttackStrengthScale(0.5F) >= 1.0F) {
                fire(player);
                player.resetAttackStrengthTicker();
            }
        }
        return false;
    }

    /**
     * 取消原版近战，改由狐狸去造成那一次主手攻击
     */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        // 玩家自己左键近战时取消原版伤害，交给狐狸结算；狐狸调用 Player.attack 时放行。
        return !SpinningFoxEntity.isFoxAttackInProgress();
    }
}
