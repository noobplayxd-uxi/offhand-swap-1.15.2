package com.noobplayz.offhandswap;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class OffhandSwapPacket {
    private final int slotIndex;

    public OffhandSwapPacket(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public static void encode(OffhandSwapPacket msg, PacketBuffer buf) {
        buf.writeInt(msg.slotIndex);
    }

    public static OffhandSwapPacket decode(PacketBuffer buf) {
        return new OffhandSwapPacket(buf.readInt());
    }

    public static void handle(OffhandSwapPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player == null) return;

            PlayerInventory inv = player.inventory;
            int targetSlot = msg.slotIndex;

            // Valid slots in 1.15.2 player inventory: 0–35 for main inventory/hotbar, 40 for offhand
            if (targetSlot < 0 || targetSlot > 35) return;

            ItemStack targetStack = inv.getStackInSlot(targetSlot);
            ItemStack offhandStack = inv.getStackInSlot(40);

            inv.setInventorySlotContents(40, targetStack);
            inv.setInventorySlotContents(targetSlot, offhandStack);

            // In 1.15.2, use sendSlotContents to sync to the client
            player.connection.sendSlotContents(player.container, 40, inv.getStackInSlot(40));
            player.connection.sendSlotContents(player.container, targetSlot, inv.getStackInSlot(targetSlot));
        });
        ctx.get().setPacketHandled(true);
    }
}