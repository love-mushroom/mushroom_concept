package com.mogumogumo.mushroom_concept.modifiers.LeModifier;

import com.mogumogumo.mushroom_concept.extend.superclass.ArmorModifier;
import com.mogumogumo.mushroom_concept.utils.slotUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class gravekeeper extends ArmorModifier {
    public gravekeeper() {
        MinecraftForge.EVENT_BUS.addListener(this::onTargetChange);
    }

    private void onTargetChange(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            var resourceID = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
            if (resourceID != null && event.getNewTarget() != null && resourceID.getNamespace().equals("cataclysm") && (resourceID.getPath().equals("wadjet") || resourceID.getPath().equals("kobolediator") || resourceID.getPath().equals("koboleton"))) {
                LivingEntity holder = event.getNewTarget();
                int modifierLv = 0;
                for (EquipmentSlot slot : slotUtil.ARMOR) {
                    ItemStack stack = holder.getItemBySlot(slot);
                    if (stack.getItem() instanceof IModifiable) {
                        ToolStack tool = ToolStack.from(stack);
                        if (tool.getModifierLevel(this) > 0) {
                            modifierLv += tool.getModifierLevel(this);
                        }
                    }
                }
                if (modifierLv >= 1 && event.getNewTarget() != event.getEntity().getLastHurtByMob()) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @Override
    public Component getDisplayName(int level) {
        return super.getDisplayName();
    }

    public float TrueDamageamount(IToolStackView armor, int level, EquipmentContext context, EquipmentSlot slot, DamageSource source, float amount, boolean isDirectDamage, LivingEntity entity, LivingEntity enemy) {
        LivingEntity target = entity;
        Level world = target.getCommandSenderWorld();
        List<Mob> list = world.getEntitiesOfClass(Mob.class, new AABB(target.getX() - level * 20, target.getY() - level * 20, target.getZ() - level * 20, target.getX() + level * 20, target.getY() + level * 20, target.getZ() + level * 20));
        for (Mob en : list) {
            var resourceID = ForgeRegistries.ENTITY_TYPES.getKey(en.getType());
            if (resourceID != null && en != enemy && resourceID.getNamespace().equals("cataclysm") && (resourceID.getPath().equals("wadjet") || resourceID.getPath().equals("kobolediator") || resourceID.getPath().equals("koboleton"))) {
                en.setTarget(enemy);
            }
        }
        return amount;
    }
}
