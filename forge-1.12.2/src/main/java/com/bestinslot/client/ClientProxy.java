package com.bestinslot.client;

import com.bestinslot.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;

/** Registers client-only input and tick handling for Forge 1.12.2. */
public final class ClientProxy extends CommonProxy {
    @Override
    public void init() {
        ClientRegistry.registerKeyBinding(ClientEvents.OPEN_SCREEN_KEY);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }
}
