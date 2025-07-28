package com.mogumogumo.mushroom_concept.modifiers;

import com.mogumogumo.mushroom_concept.extend.superclass.BattleModifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.TinkerTools;

public class i_am_legend_fu extends BattleModifier {

    @Override
    public Component getDisplayName(int level) {
        return super.getDisplayName();
    }

    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        if (attacker.getOffhandItem().is(TinkerTools.plateShield.asItem())) {
            return damage * 1.5F;
        }
        return damage;
    }

}
