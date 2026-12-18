package com.mogumogumo.mushroom_concept.fox_sword.client;

import com.mogumogumo.mushroom_concept.register.MushEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MushEntity.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FoxSwordClient {
    private FoxSwordClient() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MushEntity.SPINNING_FOX.get(), SpinningFoxRenderer::new);
    }
}
