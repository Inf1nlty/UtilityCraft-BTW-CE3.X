package com.inf1nlty.utilitycraft.mixin.client;

import com.inf1nlty.utilitycraft.network.ColoredCementCtrlNet;
import com.inf1nlty.utilitycraft.item.nunchaku.INunchakuSpinState;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import com.inf1nlty.utilitycraft.network.NunchakuSpinPacket;
import emi.dev.emi.emi.network.EmiNetwork;
import net.minecraft.src.EntityBoat;
import net.minecraft.src.EntityClientPlayerMP;
import net.minecraft.src.EnumMovingObjectType;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Minecraft;
import net.minecraft.src.NBTTagCompound;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Inject into runTick (1.6.4 exists) to detect a RIGHT MOUSE BUTTON "rising edge"
 * while CTRL is held and current item is a colored cement bucket.
 * Rising edge = mouse was up previous tick, now down.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow private int leftClickCounter;
    @Shadow protected abstract void clickMouse(int button);
    @Unique private int utilitycraft$nunchakuAttackCooldown;
    @Unique private boolean utilitycraft$wasNunchakuAttackHeld;

    @Inject(method = "runTick", at = @At("TAIL"))
    private void autoNunchakuAttack(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) {
            utilitycraft$nunchakuAttackCooldown = 0;
            utilitycraft$wasNunchakuAttackHeld = false;
            return;
        }

        boolean spinning = utilitycraft$canSpinNunchaku(mc, player);
        INunchakuSpinState state = (INunchakuSpinState) player;
        if (state.utilitycraft$isNunchakuSpinning() != spinning) {
            state.utilitycraft$setNunchakuSpinning(spinning);
            EmiNetwork.sendToServer(new NunchakuSpinPacket(spinning));
        }
        if (spinning || utilitycraft$wasNunchakuAttackHeld) {
            player.isSwingInProgress = false;
            player.swingProgressInt = 0;
            player.swingProgress = 0.0F;
            player.prevSwingProgress = 0.0F;
        }
        if (!spinning) {
            utilitycraft$nunchakuAttackCooldown = 0;
            utilitycraft$wasNunchakuAttackHeld = false;
            return;
        }
        if (!utilitycraft$wasNunchakuAttackHeld) {
            utilitycraft$wasNunchakuAttackHeld = true;
            utilitycraft$nunchakuAttackCooldown = ItemNunchaku.AUTO_ATTACK_INTERVAL_TICKS;
            return;
        }
        if (utilitycraft$nunchakuAttackCooldown > 0) {
            --utilitycraft$nunchakuAttackCooldown;
        }
        if (utilitycraft$nunchakuAttackCooldown <= 0 && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == EnumMovingObjectType.ENTITY
                && mc.objectMouseOver.entityHit.canAttackWithItem()) {
            leftClickCounter = 0;
            clickMouse(0);
            utilitycraft$nunchakuAttackCooldown = ItemNunchaku.AUTO_ATTACK_INTERVAL_TICKS;
        }
    }

    @Unique
    private boolean utilitycraft$canSpinNunchaku(Minecraft mc, EntityClientPlayerMP player) {
        if (!mc.inGameHasFocus || mc.currentScreen != null || !player.isEntityAlive()
                || player.isUsingItem() || player.fishEntity != null || player.ridingEntity instanceof EntityBoat
                || !mc.gameSettings.keyBindAttack.pressed || mc.gameSettings.keyBindUseItem.pressed) {
            return false;
        }
        ItemStack held = player.getHeldItem();
        return held != null && held.getItem() instanceof ItemNunchaku;
    }

    @Unique
    private boolean utilitycraft_prevRightMouse = false;

    @Unique
    private boolean isRightMouseDown() {
        return Mouse.isButtonDown(1);
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void utilitycraft$sendCtrlIntent(CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) return;
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) return;
        boolean l = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL);
        boolean r = Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        if (!l && !r) return;
        boolean rightDown = isRightMouseDown();
        if (!utilitycraft_prevRightMouse && rightDown) {
            ItemStack held = player.inventory.getCurrentItem();
            if (held == null) return;
            Item item = held.getItem();
            if (item == null) return;
            String unloc = item.getUnlocalizedName();
            if (unloc == null) return;
            if (unloc.startsWith("item.colored_cement_bucket")) {
                ColoredCementCtrlNet.sendCtrlIntent();
                if (held.getTagCompound() == null) {
                    held.setTagCompound(new NBTTagCompound());
                }
                held.getTagCompound().setBoolean("UC_Ctrl", true);
            }
        }
        utilitycraft_prevRightMouse = rightDown;
    }
}
