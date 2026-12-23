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

@OnlyIn(Dist.CLIENT)
public class GuiEventHandler {

    private static final int OFFHAND_SLOT_ID = 45;
    private static final boolean DEBUG_LOG = false;

    @SubscribeEvent
    public void onInventoryKey(GuiScreenEvent.KeyboardKeyPressedEvent.Pre event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;

        Minecraft mc = Minecraft.getInstance();

        // Custom keybind (shown in Controls -> Key Binds -> OffhandSwap)
        int swapKeyCode = KeyBindings.SWAP_INVENTORY.getKey().getKeyCode();
        if (event.getKeyCode() != swapKeyCode) return;

        InventoryScreen screen = (InventoryScreen) event.getGui();
        double[] scaledMouse = getScaledMousePos(mc);
        Slot slot = getSlotAt(screen, scaledMouse[0], scaledMouse[1]);
        if (!isValidSwapSlot(slot)) return;

        if (DEBUG_LOG) {
            System.out.println("[OffhandSwap] Key swap slot=" + slot.slotNumber);
        }

        if (swapWithOffhand(mc, screen, slot)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onInventoryMouseClick(GuiScreenEvent.MouseClickedEvent.Pre event) {
        if (!(event.getGui() instanceof InventoryScreen)) return;
        if (event.getButton() != 0) return;          // Left click only
        if (!Screen.hasShiftDown()) return;          // Must hold Shift

        Minecraft mc = Minecraft.getInstance();
        InventoryScreen screen = (InventoryScreen) event.getGui();
        double[] scaledMouse = getScaledMousePos(mc);
        Slot slot = getSlotAt(screen, scaledMouse[0], scaledMouse[1]);
        if (!isValidSwapSlot(slot)) return;

        ItemStack stack = slot.getStack();
        if (stack.getItem() != Items.TOTEM_OF_UNDYING && stack.getItem() != Items.SHIELD) {
            return;
        }

        if (swapWithOffhand(mc, screen, slot)) {
            event.setCanceled(true);
        }
    }

    private static boolean isValidSwapSlot(Slot slot) {
        if (slot == null || !slot.getHasStack()) return false;
        return slot.slotNumber >= 9 && slot.slotNumber <= 44;
    }

    private static boolean swapWithOffhand(Minecraft mc, InventoryScreen screen, Slot slot) {
        if (mc.player == null || mc.playerController == null) return false;
        if (slot.slotNumber == OFFHAND_SLOT_ID) return false;

        // Avoid mixing stacks if the player is already dragging an item on the cursor
        if (!mc.player.inventory.getItemStack().isEmpty()) return false;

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
        return true;
    }

    private static double[] getScaledMousePos(Minecraft mc) {
        double scale = mc.getMainWindow().getGuiScaleFactor();
        return new double[]{
                mc.mouseHelper.getMouseX() / scale,
                mc.mouseHelper.getMouseY() / scale
        };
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
        double slotX = mouseX - screen.getGuiLeft();
        double slotY = mouseY - screen.getGuiTop();
        return slotX >= slot.xPos && slotX < slot.xPos + 16
                && slotY >= slot.yPos && slotY < slot.yPos + 16;
    }
}
