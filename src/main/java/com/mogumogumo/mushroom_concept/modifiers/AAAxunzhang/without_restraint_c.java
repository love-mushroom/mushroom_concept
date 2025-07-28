package com.mogumogumo.mushroom_concept.modifiers.AAAxunzhang;

import com.xiaoyue.tinkers_ingenuity.content.generic.SimpleModifier;
import com.xiaoyue.tinkers_ingenuity.content.shared.holder.CurioStackView;
import com.xiaoyue.tinkers_ingenuity.content.shared.hooks.specail.TinkersCurioModifierHook;
import com.xiaoyue.tinkers_ingenuity.register.TIHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.module.ModuleHookMap;

public class without_restraint_c extends SimpleModifier implements TinkersCurioModifierHook {

    public boolean canImmuneAttack(CurioStackView curio, int level, LivingEntity entity, DamageSource source, float damage) {
        return source.getEntity() == null;
    }

    public void addHooks(ModuleHookMap.Builder builder) {
        builder.addHook(this, TIHooks.TINKERS_CURIO);
    }
}
