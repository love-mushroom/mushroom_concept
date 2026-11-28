package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.Mushroom_Concept;
import com.mogumogumo.mushroom_concept.fox_sword.item.FoxSwordItem;
import com.mogumogumo.mushroom_concept.tool.MushCrToolDefinitions;
import com.mogumogumo.mushroom_concept.tool.tinkertool.Maogun;
import com.mogumogumo.mushroom_concept.tool.tinkertool.Nineringlargesword;
import com.mogumogumo.mushroom_concept.tool.tinkertool.shroomite_zhua;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.stats.PlatingMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class Mushitems {
    public static final RegistryObject<Item> fox_sword = ITEM.register("fox_sword", () -> new FoxSwordItem(Tiers.DIAMOND, 3, -2.4F, new Item.Properties()));
    public static final ItemDeferredRegisterExtension OTHER_ITEM = new ItemDeferredRegisterExtension(MODID);
    public static final DeferredRegister<Item> ITEM = DeferredRegister.create(Registries.ITEM, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "mushroom_concept");
    public static final RegistryObject<Item> black_potato = ITEMS.register("black_potato", () -> new Item(new Item.Properties()));
    public static final RegistryObject<ModifiableItem> shuriken = ITEM.register("shuriken", () -> new ModifiableItem((new Item.Properties()).durability(-1).stacksTo(2), MushCrToolDefinitions.Feidao, 2));
    protected static final ItemDeferredRegisterExtension ModifiableItem = new ItemDeferredRegisterExtension(Mushroom_Concept.MODID);
    public static final Supplier<Item> dragon_steel = registerCommonMaterials(ITEM, "dragon_steel", () -> new Item(new Item.Properties()));
    private static final Item.Properties TOOL = (new Item.Properties()).stacksTo(1);
    public static final RegistryObject<ModifiableItem> shroomitezhua = ITEM.register("shroomitezhua", () -> new shroomite_zhua(TOOL, MushCrToolDefinitions.Shroom));
    public static final RegistryObject<ModifiableCrossbowItem> mao_gun = ITEM.register("mao_gun", () -> new Maogun(TOOL, MushCrToolDefinitions.MAOGANG));
    public static final RegistryObject<ModifiableItem> nine_ring_largesword = ITEM.register("nine_ring_largesword", () -> new Nineringlargesword(TOOL, MushCrToolDefinitions.NINERING));
    private static final Item.Properties PART = (new Item.Properties()).stacksTo(64);
    public static final ItemObject<ToolPartItem> shield_thing = OTHER_ITEM.register("shield_thing", () -> new ToolPartItem(PART, PlatingMaterialStats.SHIELD.getId()));
    public static final ItemObject<ToolPartItem> entity_box = OTHER_ITEM.register("entity_box", () -> new ToolPartItem(PART, StatlessMaterialStats.BINDING.getIdentifier()));
    private static final Item.Properties CASTS = (new Item.Properties()).stacksTo(64);
    public static final CastItemObject shield_thing_cast = OTHER_ITEM.registerCast(shield_thing, CASTS);
    public static final Supplier<Item> blood_ball = registerCommonMaterials(ITEM, "blood_ball", () -> new Item(new Item.Properties().food(MushFood.blood_ball)));
    public static final Supplier<Item> blood_steel = registerCommonMaterials(ITEM, "blood_steel", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> almighty = registerCommonMaterials(ITEM, "almighty", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> red_cow = registerCommonMaterials(ITEM, "red_cow", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> undead_dragon_bone = registerCommonMaterials(ITEM, "undead_dragon_bone", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> nether_monster = registerCommonMaterials(ITEM, "nether_monster", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> red_maple = registerCommonMaterials(ITEM, "red_maple", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> almighty_ban = registerCommonMaterials(ITEM, "almighty_ban", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> xuan_steel = registerCommonMaterials(ITEM, "xuan_steel", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> gaden = registerCommonMaterials(ITEM, "gaden", () -> new Item(new Item.Properties()));
    private static final Item.Properties TOOLS = (new Item.Properties()).stacksTo(2);
    public static final Supplier<Item> kira_knight_slime = registerCommonMaterials(ITEM, "kira_knight_slime", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> chariot_slime = registerCommonMaterials(ITEM, "chariot_slime", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> rat_reinforcement = registerCommonMaterials(ITEM, "rat_reinforcement", () -> new Item(new Item.Properties()));
    public static final Supplier<Item> chimera_beta = registerCommonMaterials(ITEM, "chimera_beta", () -> new Mushnewitem(new Item.Properties()));
    public static List<RegistryObject<Item>> commonItem = new ArrayList<>(List.of());

    public static List<RegistryObject<Item>> toolsAndParts = new ArrayList<>(List.of());

    public Mushitems() {
    }

    public static RegistryObject<Item> registerCommonMaterials(DeferredRegister<Item> register, String name, Supplier<? extends Item> sup) {
        RegistryObject<Item> object = register.register(name, sup);
        commonItem.add(object);
        return object;
    }

    public static void register(IEventBus bus) {
        ITEM.register(bus);
        OTHER_ITEM.register(bus);
        ModifiableItem.register(bus);
    }
}
