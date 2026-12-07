package com.haitham.symbiote.registry;

import com.haitham.symbiote.SymbioteMod;
import com.haitham.symbiote.entity.SymbioteEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SymbioteMod.MODID);

    public static final RegistryObject<EntityType<SymbioteEntity>> SYMBIOTE = ENTITIES.register("symbiote",
            () -> EntityType.Builder.of(SymbioteEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.1F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(SymbioteMod.MODID, "symbiote").toString()));

    private ModEntities() {
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(ModEntities::onEntityAttributes);
    }

    private static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(SYMBIOTE.get(), SymbioteEntity.createAttributes().build());
    }
}
