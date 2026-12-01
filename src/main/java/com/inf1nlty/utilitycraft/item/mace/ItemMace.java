package com.inf1nlty.utilitycraft.item.mace;

import api.item.items.ToolItem;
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
import net.minecraft.src.ItemStack;
import net.minecraft.src.StatCollector;

import java.util.List;

public class ItemMace extends ToolItem {

    public ItemMace(int id, EnumToolMaterial material, String name) {
        super(id, 5, material);
        setMaxDamage(material.getMaxUses() * 7);
        setUnlocalizedName(name);
        setTextureName("utilitycraft:mace/" + name);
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

    @Override
    public boolean isToolTypeEfficientVsBlockType(Block block) {
        return false;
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
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        info.add(StatCollector.translateToLocal("item.utilitycraft.mace.desc"));
    }
}
