package com.mogumogumo.mushroom_concept.modifiers.Mc;

import com.mogumogumo.mushroom_concept.extend.superclass.BattleModifier;
import com.starmeow.smc.init.PotionEffectRegistry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;

public class star_light extends BattleModifier {
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        if (attacker instanceof Player player && context != null) {
            attacker.addEffect(new MobEffectInstance(PotionEffectRegistry.STAR_LIGHT.get(), 90 * level, level - 1));
            return damage;
        }
        return damage;
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (target != null) {
            AbstractArrow arrow = (AbstractArrow) projectile;
            int level = modifier.getLevel();
            attacker.addEffect(new MobEffectInstance(PotionEffectRegistry.STAR_LIGHT.get(), 90 * level, level - 1));
            return false;
        }
        return false;
    }
}
