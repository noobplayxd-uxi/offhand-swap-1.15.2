package com.noobplayz.offhandswap;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OffhandSwapMod.MOD_ID)
public class OffhandSwapMod {
    public static final String MOD_ID = "offhandswap";

    public OffhandSwapMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        MinecraftForge.EVENT_BUS.register(new GuiEventHandler());
    }

    private void setup(final FMLCommonSetupEvent event) {
        ModNetwork.register();
    }
}