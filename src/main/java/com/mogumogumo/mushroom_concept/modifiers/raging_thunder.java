package com.mogumogumo.mushroom_concept.modifiers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;
import java.util.List;

public class raging_thunder extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        LivingEntity holder = context.getAttacker();
        if (target == null) return;
        BlockPos pos = target.getOnPos();
        Level world = target.getCommandSenderWorld();
        float temp = world.getBiome(pos).value().getBaseTemperature();
        if (target.isOnFire()) temp += 0.3f;
        if (temp < 0.15) return;
        int level = 2;
        List<Mob> list = world.getEntitiesOfClass(Mob.class, new AABB(target.getX() - level, target.getY() - level, target.getZ() - level, target.getX() + level, target.getY() + level, target.getZ() + level));
        if (!world.isClientSide && holder instanceof Player player) {
            for (Mob en : list) {
                if (en.equals(target)) {
                    continue;
                }
                en.invulnerableTime = 0;
                if (en.isInWater()) {
                    en.hurt(player.damageSources().lightningBolt(), damageDealt * 0.35F);
                } else {
                    en.hurt(player.damageSources().lightningBolt(), damageDealt * 0.2F);
                }
            }
        }
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.PROJECTILE_HIT, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (target != null) {
            AbstractArrow arrow = (AbstractArrow) projectile;
            LivingEntity holder = attacker;
            BlockPos pos = target.getOnPos();
            Level world = target.getCommandSenderWorld();
            int level = 2;
            List<Mob> list = world.getEntitiesOfClass(Mob.class, new AABB(target.getX() - level, target.getY() - level, target.getZ() - level, target.getX() + level, target.getY() + level, target.getZ() + level));
            if (!world.isClientSide && holder instanceof Player player) {
                for (Mob en : list) {
                    if (en.equals(target)) {
                        continue;
                    }
                    en.invulnerableTime = 0;
                    if (en.isInWater()) {
                        en.hurt(player.damageSources().lightningBolt(), (float) (arrow.getBaseDamage() * 0.35F));
                    } else {
                        en.hurt(player.damageSources().lightningBolt(), (float) (arrow.getBaseDamage() * 0.2F));
                    }
                }
            }
            return false;
        }
        return false;
    }
}
