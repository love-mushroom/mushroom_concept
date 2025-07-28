package com.mogumogumo.mushroom_concept.tool;

import com.mogumogumo.mushroom_concept.register.ModItemGun;
import com.mogumogumo.mushroom_concept.register.Mushitems;
import net.minecraftforge.fml.ModList;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;

public class MushCrToolDefinitions {
    public static final ToolDefinition Feidao = ToolDefinition.create(Mushitems.shuriken);
    public static final ToolDefinition Shroom = ToolDefinition.create(Mushitems.shroomitezhua);
    public static final ToolDefinition NINERING = ToolDefinition.create(Mushitems.nine_ring_largesword);
    public static final ToolDefinition MAOGANG = ToolDefinition.create(Mushitems.mao_gun);
    public static final ToolDefinition Gun = ToolDefinition.create(ModItemGun.GunToolItem);
    public static final ToolDefinition Bullet = ToolDefinition.create(ModItemGun.Bullet);
    public static boolean gunswithoutroses = ModList.get().isLoaded("gunswithoutroses");


    public MushCrToolDefinitions() {
    }
}
