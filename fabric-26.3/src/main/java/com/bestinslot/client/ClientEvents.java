package com.bestinslot.client;

import com.bestinslot.BestInSlotClient;
import com.bestinslot.client.gui.BestInSlotScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class ClientEvents {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BestInSlotClient.MODID, "bestinslot")
    );

    public static final KeyMapping OPEN_SCREEN_KEY = new KeyMapping(
            "key.bestinslot.open",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_B,
            CATEGORY
    );

    private ClientEvents() {
    }

    public static void register() {
        KeyMappingHelper.registerKeyMapping(OPEN_SCREEN_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(ClientEvents::onClientTick);
    }

    private static void onClientTick(Minecraft minecraft) {
        while (OPEN_SCREEN_KEY.consumeClick()) {
            if (minecraft.gui.screen() == null) {
                minecraft.gui.setScreen(new BestInSlotScreen());
            }
        }
    }
}
