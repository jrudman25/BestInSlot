package com.bestinslot;

import com.bestinslot.client.ClientEvents;
import net.fabricmc.api.ClientModInitializer;

public class BestInSlotClient implements ClientModInitializer {
    public static final String MODID = "bestinslot";

    @Override
    public void onInitializeClient() {
        ClientEvents.register();
    }
}
