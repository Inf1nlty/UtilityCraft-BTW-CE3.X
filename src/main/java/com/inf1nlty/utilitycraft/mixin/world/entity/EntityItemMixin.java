package com.inf1nlty.utilitycraft.mixin.world.entity;

import net.minecraft.src.Block;
import net.minecraft.src.EntityItem;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public class EntityItemMixin {

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void washWoolInWater(CallbackInfo ci) {
        EntityItem entity = (EntityItem) (Object) this;
        if (!entity.worldObj.isRemote && entity.worldObj.isAABBInMaterial(entity.boundingBox, Material.water)) {
            ItemStack stack = entity.getEntityItem();
            if (stack.itemID == Block.cloth.blockID && stack.getItemDamage() != 0) {
                stack.setItemDamage(0);
            }
        }
    }
}
