package com.inf1nlty.utilitycraft.network;

import emi.dev.emi.emi.PacketReader;
import emi.dev.emi.emi.network.EmiNetwork;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.EntityPlayerMP;

public class NunchakuNetwork {

    public static void register() {
        PacketReader.registerServerPacketReader(NunchakuSpinPacket.ID, NunchakuSpinPacket::new);
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            PacketReader.registerClientPacketReader(NunchakuSpinSyncPacket.ID, NunchakuSpinSyncPacket::new);
        }
    }

    public static void broadcast(EntityPlayerMP player, boolean spinning) {
        NunchakuSpinSyncPacket packet = new NunchakuSpinSyncPacket(player.entityId, spinning);
        for (Object candidate : player.worldObj.playerEntities) {
            if (candidate instanceof EntityPlayerMP recipient) {
                EmiNetwork.sendToClient(recipient, packet);
            }
        }
    }
}
