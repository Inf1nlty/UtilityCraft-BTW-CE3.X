package com.inf1nlty.utilitycraft.mixin.client;

import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import net.minecraft.src.EnumGameType;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Minecraft;
import net.minecraft.src.PlayerControllerMP;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {

    @Shadow @Final private Minecraft mc;
    @Shadow private EnumGameType currentGameType;

    @Inject(method = "onPlayerDestroyBlock(IIII)Z", at = @At("HEAD"), cancellable = true)
    private void preventCreativeNunchakuBlockBreaking(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = mc.thePlayer.getHeldItem();
        if (currentGameType.isCreative() && held != null && held.getItem() instanceof ItemNunchaku) {
            cir.setReturnValue(false);
        }
    }
}
