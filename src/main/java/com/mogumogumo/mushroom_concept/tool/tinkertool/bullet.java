package com.mogumogumo.mushroom_concept.tool.tinkertool;

import lykrast.gunswithoutroses.entity.BulletEntity;
import lykrast.gunswithoutroses.item.IBullet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;

/**
 * 匠魂子弹：耐久就是弹药量，每发消耗 1 点耐久，耐久耗尽后（损坏）无法再射出，修复后可继续使用。
 * 命中时会用子弹自身的匠魂属性和强化对目标额外进行一次近战结算。
 */
public class bullet extends ModifiableItem implements IBullet {
    public static boolean gun = ModList.get().isLoaded("gunswithoutroses");

    public bullet(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    /**
     * 损坏的子弹不能当弹药
     */
    @Override
    public boolean hasAmmo(ItemStack stack) {
        return !ToolDamageUtil.isBroken(ToolStack.from(stack).createStack());
    }

    /**
     * 每发消耗 1 点耐久（原来写成了 repair，变成越打越满）
     */
    @Override
    public void consume(ItemStack stack, Player player) {
        ToolDamageUtil.damage(ToolStack.from(stack), 1, player, stack);
    }

    @Override
    public BulletEntity createProjectile(Level world, ItemStack stack, LivingEntity shooter) {
        if (gun) {
            BulletEntity entity = new BulletEntity(world, shooter);
            entity.setItem(stack.copyWithCount(1));
            entity.setDamage(1);
            // 自己存一份，命中时用
            entity.getPersistentData().put("mush_ammo", stack.copyWithCount(1).save(new CompoundTag()));
            return entity;
        }
        return null;
    }

    @Override
    public double modifyDamage(double damage, BulletEntity projectile, Entity target, @Nullable Entity shooter, Level level, boolean headshot) {
        if (!level.isClientSide && shooter instanceof Player player && target.isAlive()) {
            CompoundTag tag = projectile.getPersistentData().getCompound("mush_ammo");
            ItemStack ammo = ItemStack.of(tag);
            if (ammo.getItem() instanceof bullet) {
                target.invulnerableTime = 0;
                ToolAttackUtil.attackEntity(ammo, player, target);
                target.invulnerableTime = 0;
            }
        }
        return damage;
    }
}
