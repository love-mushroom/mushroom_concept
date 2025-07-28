package com.mogumogumo.mushroom_concept.modifiers;

import com.mogumogumo.mushroom_concept.extend.superclass.BattleModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

public class dragon_fire extends BattleModifier implements ProjectileHitModifierHook {
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        if (attacker instanceof Player player) {
            int count = 0;
            while (count < 3 * level) {
                if (player.onGround()) {
                    livingTarget.hurt(player.damageSources().magic(), 1);
                } else {
                    livingTarget.hurt(player.damageSources().magic(), 2);
                }
                livingTarget.invulnerableTime = 0;
                count++;
            }
            return damage;
        }
        return damage;
    }

    @Override
    protected void registerHooks(ModuleHookMap.@NotNull Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @javax.annotation.Nullable LivingEntity attacker, @javax.annotation.Nullable LivingEntity target, boolean notBlocked) {
        if (attacker instanceof Player player && target != null) {
            int count = 0;
            while (count < 3 * modifier.getLevel()) {
                if (player.onGround()) {
                    target.hurt(player.damageSources().magic(), 1);
                } else {
                    target.hurt(player.damageSources().magic(), 2);
                }
                target.invulnerableTime = 0;
                count++;
            }
            return false;
        }
        return false;
    }
}
