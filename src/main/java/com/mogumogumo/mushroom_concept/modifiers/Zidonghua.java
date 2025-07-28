package com.mogumogumo.mushroom_concept.modifiers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.item.ModifiableArrowItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;

public class Zidonghua extends Modifier implements InventoryTickModifierHook {
    private static ItemStack tryVanillaFindAmmo(Player player, ItemStack crossbow) {
        ItemStack offhand = player.getOffhandItem();
        if (isArrow(offhand)) {
            return offhand;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand != crossbow && isArrow(mainHand)) {
            return mainHand;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (isArrow(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isArrow(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem || stack.getItem() instanceof ModifiableArrowItem;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull Level world, @Nonnull LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!world.isClientSide) {
            if (holder instanceof Player player && isSelected && player.isUsingItem()) {
                ItemStack ammo = tryVanillaFindAmmo(player, stack).copyWithCount(1);
                CompoundTag ammoNBT = ammo.save(new CompoundTag());
                if (tool.getStats().getInt(ToolStats.DRAW_SPEED) < 20 && holder.tickCount % (20 / tool.getStats().getInt(ToolStats.DRAW_SPEED)) == 0) {
                    ModifiableCrossbowItem.fireCrossbow(tool, player, player.getUsedItemHand(), ammoNBT);
                }
                if (tool.getStats().getInt(ToolStats.DRAW_SPEED) >= 20) {
                    ModifiableCrossbowItem.fireCrossbow(tool, player, player.getUsedItemHand(), ammoNBT);
                }
            }
        }
    }

}

