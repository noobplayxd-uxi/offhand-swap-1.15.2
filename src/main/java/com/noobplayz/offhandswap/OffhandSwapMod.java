package com.noobplayz.offhandswap;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OffhandSwapMod.MOD_ID)
public class OffhandSwapMod {

    /** Must match the modId in META-INF/mods.toml */
    public static final String MOD_ID = "offhandswap";

    public OffhandSwapMod() {
        // Register common setup
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);

        // Client-only event handlers (GUI events). DistExecutor ensures the
        // GuiEventHandler class is never loaded on a dedicated server.
        DistExecutor.runWhenOn(Dist.CLIENT, () -> () -> {
            MinecraftForge.EVENT_BUS.register(new GuiEventHandler());
        });
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Registers the SimpleChannel used by OffhandSwapPacket
        ModNetwork.register();
    }
}
