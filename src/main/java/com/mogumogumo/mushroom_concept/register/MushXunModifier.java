package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.modifiers.AAAxunzhang.Ecological;
import com.mogumogumo.mushroom_concept.modifiers.AAAxunzhang.bloody_mary_c;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class MushXunModifier {
    public static ModifierDeferredRegister XunModifier = ModifierDeferredRegister.create(MODID);

    public static final StaticModifier<Ecological> pBodyStaticModifier = XunModifier.register("ecological", Ecological::new);
    public static final StaticModifier<red_heart_c> red_heart_c = XunModifier.register("red_heart_c", red_heart_c::new);
    public static final StaticModifier<etherite_c> etherite_c = XunModifier.register("etherite_c", etherite_c::new);
    public static final StaticModifier<fire_c> fire_c = XunModifier.register("fire_c", fire_c::new);
    public static final StaticModifier<soul_forge_c> soul_forge_c = XunModifier.register("soul_forge_c", soul_forge_c::new);
    public static final StaticModifier<without_restraint_c> without_restraint_c = XunModifier.register("without_restraint_c", without_restraint_c::new);
    public static final StaticModifier<dragon_angry_c> dragon_angry_c = XunModifier.register("dragon_angry_c", dragon_angry_c::new);
    public static final StaticModifier<bloody_mary_c> bloodyMaryCStaticModifier = XunModifier.register("bloody_mary_c", bloody_mary_c::new);
}
