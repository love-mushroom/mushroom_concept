package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.modifiers.LeModifier.gravedigger;
import com.mogumogumo.mushroom_concept.modifiers.LeModifier.gravekeeper;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class MushCEModifier {
    public static ModifierDeferredRegister CEMODIFIER = ModifierDeferredRegister.create(MODID);

    public static final StaticModifier<gravekeeper> pBodyStaticModifier = CEMODIFIER.register("gravekeeper", gravekeeper::new);
    public static final StaticModifier<gravedigger> bloodyMaryCStaticModifier = CEMODIFIER.register("gravedigger", gravedigger::new);
}
