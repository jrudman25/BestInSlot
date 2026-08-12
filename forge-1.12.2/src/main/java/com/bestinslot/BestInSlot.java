package com.bestinslot;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

/** Entry point for the Forge 1.12.2 distribution. */
@Mod(modid = BestInSlot.MODID, name = BestInSlot.NAME, version = BestInSlot.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", clientSideOnly = true)
public final class BestInSlot {
    public static final String MODID = "bestinslot";
    public static final String NAME = "Best In Slot";
    public static final String VERSION = BuildVersion.VERSION;

    @SidedProxy(
            clientSide = "com.bestinslot.client.ClientProxy",
            serverSide = "com.bestinslot.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
