package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.Mushroom_Concept;
import com.mogumogumo.mushroom_concept.tool.MushCrToolDefinitions;
import com.mogumogumo.mushroom_concept.tool.tinkertool.GunToolItem;
import com.mogumogumo.mushroom_concept.tool.tinkertool.bullet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableBowItem;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class ModItemGun {
    public static final DeferredRegister<Item> ITEM = DeferredRegister.create(Registries.ITEM, MODID);
    protected static final ItemDeferredRegisterExtension ModifiableItem = new ItemDeferredRegisterExtension(Mushroom_Concept.MODID);
    private static final Item.Properties TOOL = (new Item.Properties()).stacksTo(1);
    public static final RegistryObject<ModifiableBowItem> GunToolItem = ITEM.register("gun", () -> new GunToolItem(TOOL, MushCrToolDefinitions.Gun));
    private static final Item.Properties TOOLS = (new Item.Properties()).stacksTo(64);
    public static final RegistryObject<ModifiableItem> Bullet = ITEM.register("bullet", () -> new bullet(TOOLS, MushCrToolDefinitions.Bullet));


    public static void register(IEventBus bus) {
        ITEM.register(bus);
        ModifiableItem.register(bus);
    }
}
