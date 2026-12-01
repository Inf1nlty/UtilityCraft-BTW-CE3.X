package com.inf1nlty.utilitycraft.item.nunchaku;

import api.item.items.ToolItem;
import btw.block.BTWBlocks;
import btw.item.BTWItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Block;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.Enchantment;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.EnumEnchantmentType;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;
import net.minecraft.src.ItemStack;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.StatCollector;
import net.minecraft.src.World;

import java.util.List;

public class ItemNunchaku extends ToolItem {

    public static final int AUTO_ATTACK_INTERVAL_TICKS = 6;
    private static final String TAG_COMBO_POWER = "utilitycraftNunchakuComboPower";
    private static final String TAG_COMBO_TIME = "utilitycraftNunchakuComboTime";
    private final String name;
    @Environment(EnvType.CLIENT)
    private Icon spinningIcon;

    public ItemNunchaku(int id, EnumToolMaterial material, String name) {
        super(id, 1, material);
        this.damageVsEntity = 1.5F + material.getDamageVsEntity() * 0.5F;
        this.name = name;
        setUnlocalizedName(name);
        setTextureName("utilitycraft:nunchaku/" + name);
        setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public String getModId() {
        return "utilitycraft";
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }

    public static void recordHit(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        tag.setFloat(TAG_COMBO_POWER, Math.min(1.0F, tag.getFloat(TAG_COMBO_POWER) + 0.1F));
        tag.setInteger(TAG_COMBO_TIME, 30);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, EntityPlayer player, int slot, boolean held) {
        super.onUpdate(stack, world, player, slot, held);
        if (world.isRemote || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        int time = tag.getInteger(TAG_COMBO_TIME);
        if (!held || time <= 1) {
            tag.removeTag(TAG_COMBO_POWER);
            tag.removeTag(TAG_COMBO_TIME);
        } else {
            tag.setInteger(TAG_COMBO_TIME, time - 1);
        }
    }

    public static float getComboDamageMultiplier(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            return 1.0F;
        }
        return 1.0F + Math.min(1.0F, Math.max(0.0F, stack.getTagCompound().getFloat(TAG_COMBO_POWER)));
    }

    @Override
    public boolean isToolTypeEfficientVsBlockType(Block block) {
        return block == Block.web || block == BTWBlocks.web;
    }

    @Override
    public boolean canHarvestBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        return isToolTypeEfficientVsBlockType(block);
    }

    @Override
    public boolean getCanBePlacedAsBlock() {
        return false;
    }

    @Override
    public boolean isEnchantmentApplicable(Enchantment enchantment) {
        return enchantment.type == EnumEnchantmentType.weapon || enchantment.type == EnumEnchantmentType.all;
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack ingredient) {
        if (toolMaterial == EnumToolMaterial.EMERALD) {
            return ingredient.itemID == BTWItems.diamondIngot.itemID;
        }
        if (toolMaterial == EnumToolMaterial.SOULFORGED_STEEL) {
            return ingredient.itemID == BTWItems.soulforgedSteelIngot.itemID;
        }
        return ingredient.itemID == toolMaterial.getToolCraftingMaterial();
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        spinningIcon = register.registerIcon("utilitycraft:nunchaku/" + name + "_spinning");
    }

    @Environment(EnvType.CLIENT)
    public Icon getSpinningIcon() {
        return spinningIcon;
    }

    @Override
    @Environment(EnvType.CLIENT)
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        info.add(StatCollector.translateToLocal("item.utilitycraft.nunchaku.desc"));
    }
}
