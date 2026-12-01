package com.inf1nlty.utilitycraft.network;

import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import emi.dev.emi.emi.network.EmiPacket;
import emi.shims.java.net.minecraft.network.PacketByteBuf;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ResourceLocation;

public class NunchakuSpinSyncPacket implements EmiPacket {

    public static final ResourceLocation ID = new ResourceLocation("utilitycraft", "ns");
    private final int entityId;
    private final boolean spinning;

    public NunchakuSpinSyncPacket(int entityId, boolean spinning) {
        this.entityId = entityId;
        this.spinning = spinning;
    }

    public NunchakuSpinSyncPacket(PacketByteBuf buffer) {
        this(buffer.readInt(), buffer.readBoolean());
    }

    @Override
    public void write(PacketByteBuf buffer) {
        buffer.writeInt(entityId);
        buffer.writeBoolean(spinning);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (!player.worldObj.isRemote) {
            return;
        }
        Entity entity = player.entityId == entityId ? player : player.worldObj.getEntityByID(entityId);
        if (entity instanceof INunchakuSpinState state) {
            state.utilitycraft$setNunchakuSpinning(spinning);
        }
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}
