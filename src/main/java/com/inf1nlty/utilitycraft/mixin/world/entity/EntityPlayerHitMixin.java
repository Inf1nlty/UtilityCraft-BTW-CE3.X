package com.inf1nlty.utilitycraft.mixin.world.entity;

import com.inf1nlty.utilitycraft.item.rapier.IRapier;
import com.inf1nlty.utilitycraft.item.saber.ISaber;
import btw.community.utilitycraft.UtilityCraftAddon;
import com.inf1nlty.utilitycraft.item.mace.ItemMace;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import net.minecraft.src.DamageSource;
import net.minecraft.src.EnchantmentHelper;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EntitySkeleton;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public class EntityPlayerHitMixin {

    @Unique private int utilitycraft$lastNunchakuAttackTick = -ItemNunchaku.AUTO_ATTACK_INTERVAL_TICKS;

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("HEAD"), cancellable = true)
    private void limitNunchakuAttackRate(Entity target, CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        ItemStack stack = player.getHeldItem();
        if (stack != null && stack.getItem() instanceof ItemNunchaku) {
            if (player.ticksExisted - utilitycraft$lastNunchakuAttackTick < ItemNunchaku.AUTO_ATTACK_INTERVAL_TICKS) {
                ci.cancel();
            } else {
                utilitycraft$lastNunchakuAttackTick = player.ticksExisted;
            }
        }
    }

    @Redirect(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;attackEntityFrom(Lnet/minecraft/src/DamageSource;F)Z"))
    private boolean applyWeaponDamage(Entity target, DamageSource source, float damage) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        ItemStack stack = player.getHeldItem();
        if (stack != null && stack.getItem() instanceof ItemMace && target instanceof EntitySkeleton skeleton) {
            float enchantmentDamage = EnchantmentHelper.getEnchantmentModifierLiving(player, skeleton);
            // The incoming damage already includes enchantments; double only its base melee component.
            damage += Math.max(0.0F, damage - enchantmentDamage);
        }
        boolean nunchaku = stack != null && stack.getItem() instanceof ItemNunchaku;
        boolean hit = target.attackEntityFrom(source, nunchaku ? damage * ItemNunchaku.getComboDamageMultiplier(stack) : damage);
        if (hit && nunchaku && !player.worldObj.isRemote && target instanceof EntityLivingBase) {
            ItemNunchaku.recordHit(stack);
            player.worldObj.playSoundAtEntity(player, UtilityCraftAddon.NUNCHAKU_ATTACK_SOUND.sound(), 1.0F, 1.0F);
        }
        return hit;
    }

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/ItemStack;hitEntity(Lnet/minecraft/src/EntityLivingBase;Lnet/minecraft/src/EntityPlayer;)V", shift = At.Shift.AFTER))
    private void playWeaponHitEffects(Entity targetEntity, CallbackInfo ci) {

        EntityPlayer player = (EntityPlayer)(Object)this;
        ItemStack stack = player.getHeldItem();

        if (stack != null && targetEntity instanceof EntityLivingBase living && living.hurtTime == living.maxHurtTime) {

            if (stack.getItem() instanceof IRapier rapier) {
                rapier.playAttackSound(player, living);
            }

            else if (stack.getItem() instanceof ISaber saber) {
                saber.playAttackSound(player, living);

                if (!player.worldObj.isRemote) {
                    float yaw = player.rotationYaw;
                    double x = player.posX - Math.sin(Math.toRadians(yaw)) * 0.5D;
                    double y = player.posY + player.getEyeHeight() - 0.4D;
                    double z = player.posZ + Math.cos(Math.toRadians(yaw)) * 0.5D;
                    player.worldObj.playAuxSFX(99999, (int)x, (int)y, (int)z, 9999);
                }
            }
        }
    }
}
