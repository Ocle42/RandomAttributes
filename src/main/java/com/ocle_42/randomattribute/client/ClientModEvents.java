package com.ocle_42.randomattribute.client;

import com.ocle_42.randomattribute.compat.RandomAttributesGuideIntegration;
import com.ocle_42.randomattribute.compat.RandomAttributesJerIntegration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientModEvents {
    private ClientModEvents() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientModEvents::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("jeresources")) {
            event.enqueueWork(RandomAttributesJerIntegration::register);
        }
        if (ModList.get().isLoaded("guideme")) {
            event.enqueueWork(RandomAttributesGuideIntegration::register);
        }
    }
}
