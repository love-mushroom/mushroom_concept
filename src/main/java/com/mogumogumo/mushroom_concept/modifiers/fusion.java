package com.mogumogumo.mushroom_concept.modifiers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;

public class fusion extends Modifier implements ToolStatsModifierHook, ProjectileHitModifierHook {

    @Override
    public void addToolStats(@NotNull IToolContext context, ModifierEntry modifier, @NotNull ModifierStatsBuilder builder) {
        ToolStats.PROJECTILE_DAMAGE.multiply(builder, 5f * modifier.getLevel());
    }

    @Override
    protected void registerHooks(ModuleHookMap.@NotNull Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @javax.annotation.Nullable LivingEntity attacker, @javax.annotation.Nullable LivingEntity target, boolean notBlocked) {
        if (target == null) return false;
        BlockPos pos = target.getOnPos();
        Level world = target.getCommandSenderWorld();
        float temp = world.getBiome(pos).value().getBaseTemperature();
        if (target.isOnFire()) temp += 0.3F; // new flavor

        if (temp < 0.15) return false;
        final float damage = temp * 0.5f;
        int level = modifier.getLevel() + 10;
        List<Mob> list = world.getEntitiesOfClass(Mob.class, new AABB(target.getX() - 5 * level, target.getY() - 5 * level, target.getZ() - 5 * level, target.getX() + 5 * level, target.getX() + 5 * level, target.getX() + 5 * level));
        if (!world.isClientSide && attacker != null) // server - deal damage
        {
            for (Mob en : list) {
                if (en == attacker) continue;
                if (projectile instanceof AbstractArrow arrow) {
                    en.invulnerableTime = 0;
                    en.hurt(attacker.damageSources().magic(), (float) (arrow.getBaseDamage() * arrow.getDeltaMovement().length()));
                }
            }
        }
        return false;
    }
}
