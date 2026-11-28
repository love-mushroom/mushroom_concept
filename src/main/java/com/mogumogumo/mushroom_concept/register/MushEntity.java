package com.mogumogumo.mushroom_concept.register;

import com.mogumogumo.mushroom_concept.fox_sword.entity.SpinningFoxEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MushEntity {
    public static final String MODID = "mushroom_concept";
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    /**
     * 和钻石剑同属性，需要别的材质就改 Tiers 和后面两个数字
     */
    public static final RegistryObject<EntityType<SpinningFoxEntity>> SPINNING_FOX = ENTITY_TYPES.register("spinning_fox",
            () -> EntityType.Builder.<SpinningFoxEntity>of(SpinningFoxEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.7F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("spinning_fox"));


    /**
     * 在模组主类构造函数里调用：FoxSwordRegister.register(FMLJavaModLoadingContext.get().getModEventBus());
     */
    public static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
    }
}
