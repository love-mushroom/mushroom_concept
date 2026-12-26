package com.mogumogumo.mushroom_concept.client;

import com.mogumogumo.mushroom_concept.Mushroom_Concept;
import com.mogumogumo.mushroom_concept.register.Mushitems;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Mushroom_Concept.MODID, value = Dist.CLIENT)
public final class GadenTooltip {
    private static final int[] COLORS = {0xFEEAF3, 0xFFAAFF, 0x55C4FF};
    private static final long PERIOD_MS = 3600L;

    private GadenTooltip() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> lines = event.getToolTip();
        if (lines.isEmpty() || !stack.is(Mushitems.gaden.get())) {
            return;
        }

        format(lines, stack.hasCustomHoverName(), Screen.hasShiftDown(), Util.getMillis());
    }

    static void format(List<Component> lines, boolean customName, boolean expanded, long now) {
        if (!customName) {
            lines.set(0, flowingName(lines.get(0).getString(), now));
        }
        lines.add(1, Component.translatable("mushroom_concept.item.tooltip.gaden")
                .withStyle(Style.EMPTY.withColor(0xD9BFFF)));
        if (expanded) {
            lines.add(2, Component.translatable("mushroom_concept.item.tooltip.gaden.shift")
                    .withStyle(Style.EMPTY.withColor(0xA7DCFF)));
        }
    }

    private static Component flowingName(String name, long now) {
        MutableComponent result = Component.empty();
        // Move the palette to the right and interpolate from the last color back to the first.
        float phase = COLORS.length * (1f - Math.floorMod(now, PERIOD_MS) / (float) PERIOD_MS);
        float spacing = (COLORS.length - 1f) / Math.max(1, name.codePointCount(0, name.length()) - 1);
        for (int offset = 0, index = 0; offset < name.length(); index++) {
            int end = offset + Character.charCount(name.codePointAt(offset));
            float pos = (phase + index * spacing) % COLORS.length;
            int left = (int) pos;
            int rgb = FastColor.ARGB32.lerp(pos - left, COLORS[left], COLORS[(left + 1) % COLORS.length]);
            result.append(Component.literal(name.substring(offset, end)).withStyle(Style.EMPTY.withColor(rgb)));
            offset = end;
        }
        return result;
    }

}
