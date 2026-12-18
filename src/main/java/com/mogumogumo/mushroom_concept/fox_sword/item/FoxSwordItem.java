package com.mogumogumo.mushroom_concept.fox_sword.item;

import com.mogumogumo.mushroom_concept.fox_sword.entity.SpinningFoxEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/**
 * 攻击冷却转好后左键会沿视线射出一只旋转、变色的狐狸。
 * 近战伤害由狐狸命中时结算，所以左键打到生物时取消原版近战，避免同一挥击打两次。
 */
public class FoxSwordItem extends SwordItem {
    public FoxSwordItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    public static void fire(Player player) {
        Level level = player.level();
        if (level.isClientSide) {
            return;
        }
        SpinningFoxEntity fox = new SpinningFoxEntity(level, player);
        level.addFreshEntity(fox);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (!entity.level().isClientSide && entity instanceof Player player) {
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
        return true;
    }
}
