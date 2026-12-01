package com.inf1nlty.utilitycraft.mixin.world.entity;

import com.inf1nlty.utilitycraft.entity.EntityObsidianBoat;
import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import com.inf1nlty.utilitycraft.network.NunchakuSpinSyncPacket;
import emi.dev.emi.emi.network.EmiNetwork;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.EntityTrackerEntry;
import net.minecraft.src.Entity;
import net.minecraft.src.Packet;
import net.minecraft.src.Packet23VehicleSpawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTrackerEntry.class)
public class EntityTrackerEntryMixin {

    @Inject(method = "tryStartWachingThis", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/NetServerHandler;sendPacketToPlayer(Lnet/minecraft/src/Packet;)V", ordinal = 0, shift = At.Shift.AFTER))
    private void syncNunchakuToNewTracker(EntityPlayerMP player, CallbackInfo ci) {
        Entity entity = ((EntityTrackerEntry) (Object) this).myEntity;
        if (entity instanceof INunchakuSpinState state && state.utilitycraft$isNunchakuSpinning()) {
            EmiNetwork.sendToClient(player, new NunchakuSpinSyncPacket(entity.entityId, true));
        }
    }

    @Inject(method = "getPacketForThisEntity", at = @At("HEAD"), cancellable = true)
    private void utilitycraft$customObsidianBoatPacket(CallbackInfoReturnable<Packet> cir) {
        Entity self = ((EntityTrackerEntry)(Object)this).myEntity;
        if (self instanceof EntityObsidianBoat) {
            cir.setReturnValue(new Packet23VehicleSpawn(self, 110));
        }
    }

}
