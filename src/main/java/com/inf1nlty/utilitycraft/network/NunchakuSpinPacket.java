package com.inf1nlty.utilitycraft.network;

import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import emi.dev.emi.emi.network.EmiPacket;
import emi.shims.java.net.minecraft.network.PacketByteBuf;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ResourceLocation;

public class NunchakuSpinPacket implements EmiPacket {

    public static final ResourceLocation ID = new ResourceLocation("utilitycraft", "nc");
    private final boolean spinning;

    public NunchakuSpinPacket(boolean spinning) {
        this.spinning = spinning;
    }

    public NunchakuSpinPacket(PacketByteBuf buffer) {
        this(buffer.readBoolean());
    }

    @Override
    public void write(PacketByteBuf buffer) {
        buffer.writeBoolean(spinning);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP serverPlayer)) {
            return;
        }
        ItemStack held = player.getHeldItem();
        boolean active = spinning && player.isEntityAlive() && !player.isUsingItem()
                && held != null && held.getItem() instanceof ItemNunchaku;
        INunchakuSpinState state = (INunchakuSpinState) player;
        if (state.utilitycraft$isNunchakuSpinning() != active) {
            state.utilitycraft$setNunchakuSpinning(active);
            NunchakuNetwork.broadcast(serverPlayer, active);
        }
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }
}
