package com.inf1nlty.utilitycraft.mixin.client.render;

import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.Icon;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public class EntityLivingBaseMixin {

    @Inject(method = "getItemIcon", at = @At("HEAD"), cancellable = true)
    private void useNunchakuSpinningIcon(ItemStack stack, int renderPass, CallbackInfoReturnable<Icon> cir) {
        if (((INunchakuSpinState) this).utilitycraft$isNunchakuSpinning()
                && stack.getItem() instanceof ItemNunchaku nunchaku) {
            cir.setReturnValue(nunchaku.getSpinningIcon());
        }
    }
}
