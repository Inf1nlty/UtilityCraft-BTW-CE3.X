package com.inf1nlty.utilitycraft.mixin.world.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.inf1nlty.utilitycraft.item.rapier.IRapier;
import com.inf1nlty.utilitycraft.item.mace.ItemMace;
import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import com.inf1nlty.utilitycraft.network.NunchakuNetwork;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.DamageSource;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EntitySkeleton;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin implements INunchakuSpinState {

    @Unique private boolean utilitycraft$nunchakuSpinning;
    @Unique private int utilitycraft$weaponKnockbackCooldown;

    @Inject(method = "onEntityUpdate", at = @At("HEAD"))
    private void tickWeaponKnockbackCooldown(CallbackInfo ci) {
        if (utilitycraft$weaponKnockbackCooldown > 0) {
            --utilitycraft$weaponKnockbackCooldown;
        }
    }

    @WrapOperation(method = "attackEntityFrom(Lnet/minecraft/src/DamageSource;F)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;knockBack(Lnet/minecraft/src/Entity;FDD)V"))
    private void limitWeaponKnockback(EntityLivingBase target, Entity attacker, float damage, double x, double z, Operation<Void> original, DamageSource source, float amount) {
        if (source.getSourceOfDamage() == attacker && ("player".equals(source.damageType) || "mob".equals(source.damageType))
                && attacker instanceof EntityLivingBase livingAttacker) {
            ItemStack held = livingAttacker.getHeldItem();
            if (held != null && (held.getItem() instanceof ItemNunchaku || held.getItem() instanceof IRapier)) {
                if (utilitycraft$weaponKnockbackCooldown > 0) {
                    return;
                }
                utilitycraft$weaponKnockbackCooldown = 10;
            }
        }
        original.call(target, attacker, damage, x, z);
    }

    @Override
    public boolean utilitycraft$isNunchakuSpinning() {
        return utilitycraft$nunchakuSpinning;
    }

    @Override
    public void utilitycraft$setNunchakuSpinning(boolean spinning) {
        utilitycraft$nunchakuSpinning = spinning;
    }

    @Inject(method = "swingItem", at = @At("HEAD"), cancellable = true)
    private void suppressSwingWhileSpinning(CallbackInfo ci) {
        if (utilitycraft$nunchakuSpinning) {
            ci.cancel();
        }
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void clearInactiveNunchaku(CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        ItemStack held = self.getHeldItem();
        if (utilitycraft$nunchakuSpinning && (!self.isEntityAlive() || self instanceof EntityPlayerMP player && player.isUsingItem()
                || held == null || !(held.getItem() instanceof ItemNunchaku))) {
            utilitycraft$nunchakuSpinning = false;
            if (self instanceof EntityPlayerMP player) {
                NunchakuNetwork.broadcast(player, false);
            }
        }
    }

    @Unique private static final ThreadLocal<DamageSource> utilitycraft$currentArmorCalcSource = new ThreadLocal<>();
    @Unique private float utilitycraft$damageBeforeArmor;

    @Inject(method = "applyArmorCalculations", at = @At("HEAD"))
    private void utilitycraft$storeCurrentArmorCalcSource(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        utilitycraft$currentArmorCalcSource.set(source);
        utilitycraft$damageBeforeArmor = amount;
    }

    @Inject(method = "applyArmorCalculations", at = @At("RETURN"))
    private void utilitycraft$clearCurrentArmorCalcSource(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        utilitycraft$currentArmorCalcSource.remove();
    }

    @Inject(method = "applyArmorCalculations", at = @At("RETURN"), cancellable = true)
    private void applyMaceSkeletonArmorPenetration(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof EntitySkeleton) || source.isUnblockable()
                || !("player".equals(source.damageType) || "mob".equals(source.damageType))
                || !(source.getEntity() instanceof EntityLivingBase attacker)
                || source.getSourceOfDamage() != attacker) {
            return;
        }
        ItemStack held = attacker.getHeldItem();
        if (held != null && held.getItem() instanceof ItemMace) {
            // Halve armor's damage reduction without rounding odd armor values.
            cir.setReturnValue((utilitycraft$damageBeforeArmor + cir.getReturnValue()) * 0.5F);
        }
    }

    @Redirect(method = "applyArmorCalculations", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;getTotalArmorValue()I"))
    private int utilitycraft$rapierHalveArmor(EntityLivingBase self) {

        DamageSource src = utilitycraft$currentArmorCalcSource.get();
        int orig = self.getTotalArmorValue();

        if (src != null && src.getEntity() instanceof EntityLivingBase attacker) {
            ItemStack held = attacker.getHeldItem();
            if (held != null && held.getItem() instanceof IRapier) {
                return Math.max(0, orig / 2);
            }
        }
        return orig;
    }

    @Inject(method = "attackEntityFrom", at = @At("RETURN"))
    private void adjustRapierInvulnerabilityFrames(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;

        EntityLivingBase self = (EntityLivingBase)(Object)this;

        if (source != null && source.getEntity() instanceof EntityLivingBase attacker) {

            ItemStack held = attacker.getHeldItem();

            if (held != null && held.getItem() instanceof IRapier) {

                if (self.hurtResistantTime == self.maxHurtResistantTime) {

                    self.hurtResistantTime = 18;

                    self.maxHurtResistantTime = 20;
                }
            } else if (held != null && held.getItem() instanceof ItemNunchaku
                    && self.hurtResistantTime == self.maxHurtResistantTime) {
                // BTW ignores equal damage only while resistance is above half its maximum.
                self.hurtResistantTime = self.maxHurtResistantTime / 2 + ItemNunchaku.AUTO_ATTACK_INTERVAL_TICKS;
            }
        }
    }
}
