package com.mogumogumo.mushroom_concept.modifiers;

import com.mogumogumo.mushroom_concept.extend.superclass.ArmorModifier;
import com.mogumogumo.mushroom_concept.register.MushCmodifiers;
import com.mogumogumo.mushroom_concept.utils.Clour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.List;

public class data_show extends ArmorModifier {
    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> list, TooltipKey key, TooltipFlag tooltipFlag) {
        if (player != null) {
            int level = tool.getModifierLevel(MushCmodifiers.save.getId());
            list.add(applyStyle(Component.literal(Clour.GetColor("有")).append(Clour.GetColor(level * 20 + "%概率节约弹药"))));
        }
    }
}
