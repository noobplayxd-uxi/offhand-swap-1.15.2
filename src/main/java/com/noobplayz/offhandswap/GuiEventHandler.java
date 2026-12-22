package com.noobplayz.offhandswap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class GuiEventHandler {

    // 1. F key in inventory screen swaps hovered slot with offhand
    @SubscribeEvent
    public void onInventoryKey(GuiScreenEvent.KeyboardKeyPressedEvent event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        if (event.getKeyCode() != GLFW.GLFW_KEY_F) return;

        InventoryScreen screen = (InventoryScreen) event.getGui();
        Slot slot = getSlotUnderMouse(screen);
        if (slot == null || !slot.getHasStack()) return;

        int slotIndex = slot.getSlotIndex();
        if (slotIndex < 0 || slotIndex > 35) return;

        ModNetwork.INSTANCE.sendToServer(new OffhandSwapPacket(slotIndex));
        event.setCanceled(true); // Prevent any extra vanilla F behavior
    }

    // 2. Shift + Left Click on Totem/Shield swaps it into the offhand
    @SubscribeEvent
    public void onInventoryMouseClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
        if (!Screen.hasShiftDown()) return;

        InventoryScreen screen = (InventoryScreen) event.getGui();
        Slot slot = getSlotUnderMouse(screen);
        if (slot == null || !slot.getHasStack()) return;

        ItemStack stack = slot.getStack();
        if (stack.getItem() != Items.TOTEM_OF_UNDYING && stack.getItem() != Items.SHIELD) {
            return;
        }

        int slotIndex = slot.getSlotIndex();
        if (slotIndex < 0 || slotIndex > 35) return;

        ModNetwork.INSTANCE.sendToServer(new OffhandSwapPacket(slotIndex));
        event.setCanceled(true); // Prevent vanilla Shift+Left click from moving item to hotbar
    }

    // Helper: get the slot under the mouse
    private static Slot getSlotUnderMouse(InventoryScreen screen) {
        double mouseX = Minecraft.getInstance().mouseHelper.getMouseX();
        double mouseY = Minecraft.getInstance().mouseHelper.getMouseY();
        // InventoryScreen extends ContainerScreen, so getSlotUnderMouse could be used,
        // but in 1.15.2 it is protected, so iterate slots manually instead
        for (Slot slot : screen.getContainer().inventorySlots) {
            if (isMouseOverSlot(slot, mouseX, mouseY, screen)) {
                return slot;
            }
        }
        return null;
    }

    private static boolean isMouseOverSlot(Slot slot, double mouseX, double mouseY, InventoryScreen screen) {
        int guiLeft = (screen.width - screen.getXSize()) / 2;
        int guiTop = (screen.height - screen.getYSize()) / 2;
        double slotX = mouseX - guiLeft;
        double slotY = mouseY - guiTop;
        return slotX >= slot.xPos && slotX < slot.xPos + 16
                && slotY >= slot.yPos && slotY < slot.yPos + 16;
    }
}
