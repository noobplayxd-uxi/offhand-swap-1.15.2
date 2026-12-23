package com.noobplayz.offhandswap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.inventory.container.ClickType;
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

    private static final int OFFHAND_SLOT_ID = 45;
    private static final boolean DEBUG_LOG = false;

    // 1. F key in inventory screen swaps hovered slot with offhand
    @SubscribeEvent
    public void onInventoryKey(GuiScreenEvent.KeyboardKeyPressedEvent event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        if (event.getKeyCode() != GLFW.GLFW_KEY_F) return;

        InventoryScreen screen = (InventoryScreen) event.getGui();
        double[] scaledMouse = getScaledMousePos();
        Slot slot = getSlotAt(screen, scaledMouse[0], scaledMouse[1]);
        if (!isValidSwapSlot(slot)) return;

        if (DEBUG_LOG) {
            System.out.println("[OffhandSwap] F swap slot=" + slot.slotNumber);
        }

        swapWithOffhand(screen, slot);
        event.setCanceled(true);
    }

    // 2. Shift + Left Click on Totem/Shield swaps it into the offhand
    @SubscribeEvent
    public void onInventoryMouseClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
        if (!Screen.hasShiftDown()) return;

        InventoryScreen screen = (InventoryScreen) event.getGui();
        double[] scaledMouse = getScaledMousePos();
        Slot slot = getSlotAt(screen, scaledMouse[0], scaledMouse[1]);
        if (!isValidSwapSlot(slot)) return;

        ItemStack stack = slot.getStack();
        if (stack.getItem() != Items.TOTEM_OF_UNDYING && stack.getItem() != Items.SHIELD) {
            return;
        }

        swapWithOffhand(screen, slot);
        event.setCanceled(true);
    }

    private static boolean isValidSwapSlot(Slot slot) {
        if (slot == null || !slot.getHasStack()) return false;
        // PlayerContainer slots: 9-35 main inventory, 36-44 hotbar
        return slot.slotNumber >= 9 && slot.slotNumber <= 44;
    }

    private static void swapWithOffhand(InventoryScreen screen, Slot slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.playerController == null) return;
        if (slot.slotNumber == OFFHAND_SLOT_ID) return;

        int windowId = screen.getContainer().windowId;
        int slotId = slot.slotNumber;
       
        mc.playerController.windowClick(windowId, slotId, 0, ClickType.PICKUP, mc.player);
        mc.playerController.windowClick(windowId, OFFHAND_SLOT_ID, 0, ClickType.PICKUP, mc.player);
        if (!mc.player.inventory.getItemStack().isEmpty()) {
            mc.playerController.windowClick(windowId, slotId, 0, ClickType.PICKUP, mc.player);
        }
        if (!mc.player.inventory.getItemStack().isEmpty()) {
            mc.playerController.windowClick(windowId, OFFHAND_SLOT_ID, 0, ClickType.PICKUP, mc.player);
        }
    }

    private static double[] getScaledMousePos() {
        Minecraft mc = Minecraft.getInstance();
        double scale = mc.getMainWindow().getGuiScaleFactor();
        double mouseX = mc.mouseHelper.getMouseX() / scale;
        double mouseY = mc.mouseHelper.getMouseY() / scale;
        return new double[]{mouseX, mouseY};
    }

    private static Slot getSlotAt(InventoryScreen screen, double mouseX, double mouseY) {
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
