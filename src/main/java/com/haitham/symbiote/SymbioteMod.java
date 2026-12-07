package com.haitham.symbiote;

import com.haitham.symbiote.network.ModNetwork;
import com.haitham.symbiote.registry.ModEntities;
import com.haitham.symbiote.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SymbioteMod.MODID)
public class SymbioteMod {

    public static final String MODID = "symbiote";
    public static final Logger LOGGER = LoggerFactory.getLogger("Symbiote");

    public SymbioteMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModEntities.register(modBus);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
