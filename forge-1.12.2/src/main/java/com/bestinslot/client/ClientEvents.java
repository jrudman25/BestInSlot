package com.bestinslot.client;

import com.bestinslot.client.gui.BestInSlotScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/** Opens the comparison screen from the configurable B key. */
public final class ClientEvents {
    public static final KeyBinding OPEN_SCREEN_KEY = new KeyBinding(
            "key.bestinslot.open", Keyboard.KEY_B, "key.categories.bestinslot");

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        while (OPEN_SCREEN_KEY.isPressed()) {
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft.currentScreen == null) {
                minecraft.displayGuiScreen(new BestInSlotScreen());
            }
        }
    }
}
