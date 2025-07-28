package com.mogumogumo.mushroom_concept.modifiers.Mc;

import com.mogumogumo.mushroom_concept.extend.superclass.BattleModifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nonnull;
import java.util.List;

public class meat_grinder extends BattleModifier implements InventoryTickModifierHook {
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        return damage * 0.1F;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull Level world, @Nonnull LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!world.isClientSide && holder instanceof Player player) {
            if (player.isUsingItem() && tool.getItem() == player.getUseItem().getItem()) {
                Level level = player.level();
                Vec3 eyePos = player.getEyePosition(1.0F);
                Vec3 lookVec = player.getLookAngle();
                AABB searchBox = player.getBoundingBox().inflate(3, 3, 3);
                List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                        entity -> entity != player && entity.isAlive());
                for (LivingEntity target : nearbyEntities) {
                    Vec3 toTarget = target.position().subtract(eyePos).normalize();
                    double angle = Math.acos(lookVec.dot(toTarget)) * (180.0 / Math.PI);

                    if (angle <= 30) {
                        if (!hasLineOfSight((ServerPlayer) player, target)) {
                            continue;
                        }
                        ToolAttackUtil.attackEntity(tool, player, target);
                        target.invulnerableTime = 0;
                    }
                }
            }
        }
    }

    @Override
    public Component getDisplayName(int level) {
        return super.getDisplayName();
    }

    private boolean hasLineOfSight(ServerPlayer player, LivingEntity target) {
        Level level = player.level();
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 targetPos = target.getBoundingBox().getCenter();
        ClipContext context = new ClipContext(eyePos, targetPos,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        return level.clip(context).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
