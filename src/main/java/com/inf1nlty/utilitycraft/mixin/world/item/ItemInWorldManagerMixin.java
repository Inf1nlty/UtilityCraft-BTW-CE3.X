package com.inf1nlty.utilitycraft.mixin.world.item;

import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import net.minecraft.src.ItemInWorldManager;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInWorldManager.class)
public class ItemInWorldManagerMixin {

    @Inject(method = "tryHarvestBlock(IIII)Z", at = @At("HEAD"), cancellable = true)
    private void preventCreativeNunchakuBlockBreaking(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        ItemInWorldManager manager = (ItemInWorldManager) (Object) this;
        ItemStack held = manager.thisPlayerMP.getHeldItem();
        if (manager.isCreative() && held != null && held.getItem() instanceof ItemNunchaku) {
            cir.setReturnValue(false);
        }
    }
}
