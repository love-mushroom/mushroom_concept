package com.mogumogumo.mushroom_concept.modifiers;

import com.mogumogumo.mushroom_concept.extend.superclass.ArmorModifier;
import com.mogumogumo.mushroom_concept.register.MushCEffects;
import com.mogumogumo.mushroom_concept.utils.ModifierLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class immortal extends ArmorModifier {
    public immortal() {
        MinecraftForge.EVENT_BUS.addListener(this::onTargetChange);
    }

    public void LivingHurtEvent(LivingHurtEvent event) {
        if (event.getEntity() != null) {
            LivingEntity entity = event.getEntity();
            if (entity instanceof Player player) {
                if (ModifierLevel.getTotalArmorModifierlevel(entity, this.getId()) > 0) {
                    if (event.getAmount() > player.getHealth() && !player.hasEffect(MushCEffects.immortal.get())) {
                        player.addEffect(new MobEffectInstance(MushCEffects.immortal.get(), 800, 0));
                        event.setAmount(0);
                    }
                }
            }
            if (entity.hasEffect(MushCEffects.immortal.get()) || (event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player player1 && player1.hasEffect(MushCEffects.immortal.get()))) {
                event.setAmount(0);
            }
        }
    }

    private void onTargetChange(LivingChangeTargetEvent event) {
        if (event.getEntity() != null) {
            LivingEntity holder = event.getNewTarget();
            if (holder != null && holder.hasEffect(MushCEffects.immortal.get()) || event.getEntity().hasEffect(MushCEffects.immortal.get())) {
                event.setCanceled(true);
            }
        }
    }
}
