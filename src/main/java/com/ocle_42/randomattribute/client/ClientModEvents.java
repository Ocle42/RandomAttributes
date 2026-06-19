package com.ocle_42.randomattribute.client;

import com.ocle_42.randomattribute.compat.RandomAttributesGuideIntegration;
import com.ocle_42.randomattribute.compat.RandomAttributesJerIntegration;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

public final class ClientModEvents {
    private ClientModEvents() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientModEvents::registerItemDecorations);
        modEventBus.addListener(ClientModEvents::onClientSetup);
    }

    private static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            event.register(item, ExclusiveRainbowItemDecorator.INSTANCE);
        }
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
