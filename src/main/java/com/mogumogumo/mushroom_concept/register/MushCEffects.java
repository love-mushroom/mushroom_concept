package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.Effects.immortal;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.mogumogumo.mushroom_concept.Mushroom_Concept.MODID;

public class MushCEffects {
    public static final DeferredRegister<MobEffect> EFFECT = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MODID);
    public static final RegistryObject<MobEffect> immortal = EFFECT.register("immortal", immortal::new);
}
