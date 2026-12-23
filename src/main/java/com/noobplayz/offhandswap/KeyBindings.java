package com.noobplayz.offhandswap;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
    modid = OffhandSwap.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
)
public class KeyBindings {

    /** The key that swaps the hovered inventory slot with the offhand. */
    public static final KeyBinding SWAP_INVENTORY = new KeyBinding(
        "key.offhandswap.swap_inventory",          // translation key
        InputMappings.Type.KEYSYM,                // input type
        GLFW.GLFW_KEY_H,                          // default key (H)
        "key.categories.offhandswap"              // category shown in Controls
    );

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Registers the keybind so it appears in the Controls menu.
        ClientRegistry.registerKeyBinding(SWAP_INVENTORY);
    }
}
