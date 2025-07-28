package com.mogumogumo.mushroom_concept.modifiers.AAAxunzhang;

import com.xiaoyue.tinkers_ingenuity.content.generic.SimpleModifier;
import com.xiaoyue.tinkers_ingenuity.content.shared.holder.CurioStackView;
import com.xiaoyue.tinkers_ingenuity.content.shared.hooks.specail.TinkersCurioModifierHook;
import com.xiaoyue.tinkers_ingenuity.register.TIHooks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.module.ModuleHookMap;

public class fire_c extends SimpleModifier implements TinkersCurioModifierHook {

    public void onDamageTargetPre(CurioStackView curio, int level, LivingEntity attacker, LivingEntity target, LivingHurtEvent event) {
        if (level > 0 && target instanceof LivingEntity) {
            AttributeInstance attribute = target.getAttributes().getInstance(Attributes.ARMOR);
            if (attribute != null && !(target instanceof Player)) {
                attribute.setBaseValue(0);
            }
        }
    }

    public void addHooks(ModuleHookMap.Builder builder) {
        builder.addHook(this, TIHooks.TINKERS_CURIO);
    }
}
