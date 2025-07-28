package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.modifiers.Mc.frost_burst;
import com.mogumogumo.mushroom_concept.modifiers.Mc.rainbow;
import com.mogumogumo.mushroom_concept.modifiers.Mc.star_light;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class MushMCModifier {
    public static ModifierDeferredRegister MCMODIFIER = ModifierDeferredRegister.create(MODID);

    public static final StaticModifier<frost_burst> frost_burst = MCMODIFIER.register("frost_burst", frost_burst::new);
    public static final StaticModifier<star_light> star_light = MCMODIFIER.register("star_light", star_light::new);
    public static final StaticModifier<rainbow> rainbow = MCMODIFIER.register("rainbow", rainbow::new);
}
