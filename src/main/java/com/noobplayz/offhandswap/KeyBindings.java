package com.noobplayz.offhandswap;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = OffhandSwapMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class KeyBindings {

    public static final KeyBinding SWAP_INVENTORY = new KeyBinding(
            "key.offhandswap.swap_inventory",
            KeyConflictContext.GUI,             // only active inside GUIs
            InputMappings.Type.KEYSYM,
            GLFW.GLFW_KEY_F,                    // default = F
            "key.categories.offhandswap"
    );

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(SWAP_INVENTORY);
    }
}
