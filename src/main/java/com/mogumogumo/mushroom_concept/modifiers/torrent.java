package com.mogumogumo.mushroom_concept.modifiers;

import com.mogumogumo.mushroom_concept.extend.superclass.ArmorModifier;
import com.mogumogumo.mushroom_concept.register.MushCEffects;
import com.mogumogumo.mushroom_concept.register.MushCmodifiers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class torrent extends ArmorModifier {
    public void LivingHurtEvent(LivingHurtEvent event) {
        if (event.getEntity() != null) {
            LivingEntity entity = event.getEntity();
            if (entity instanceof Player player) {
                if (event.getAmount() > player.getHealth() && !player.hasEffect(MushCEffects.immortal.get())) {
                    ItemStack item = player.getInventory().getItem(0);
                    ToolStack tool = ToolStack.from(item);
                    if (!item.isEmpty() && tool.getModifier(MushCmodifiers.torrent.get()).getLevel() > 0) {
                        event.setAmount(event.getAmount() + 3);
                    }
                }
            }
        }
    }
}
