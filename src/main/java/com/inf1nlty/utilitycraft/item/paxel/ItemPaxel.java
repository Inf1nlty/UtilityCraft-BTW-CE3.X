package com.inf1nlty.utilitycraft.item.paxel;

import api.item.items.ToolItem;
import btw.item.BTWItems;
import net.minecraft.src.Block;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;

public class ItemPaxel extends ToolItem {

    private final Item pickaxe;
    private final Item axe;
    private final Item shovel;

    public ItemPaxel(int id, EnumToolMaterial material, String name, Item pickaxe, Item axe, Item shovel) {
        super(id, 2, material);
        this.pickaxe = pickaxe;
        this.axe = axe;
        this.shovel = shovel;
        setMaxDamage(material.getMaxUses() * 7 / 3);
        setUnlocalizedName(name);
        setTextureName("utilitycraft:paxel/" + name);
    }

    @Override
    public String getModId() {
        return "utilitycraft";
    }

    @Override
    public boolean canHarvestBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        return pickaxe.canHarvestBlock(stack, world, block, x, y, z)
                || axe.canHarvestBlock(stack, world, block, x, y, z)
                || shovel.canHarvestBlock(stack, world, block, x, y, z);
    }

    @Override
    public boolean isEfficientVsBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        return pickaxe.isEfficientVsBlock(stack, world, block, x, y, z)
                || axe.isEfficientVsBlock(stack, world, block, x, y, z)
                || shovel.isEfficientVsBlock(stack, world, block, x, y, z);
    }

    @Override
    public float getStrVsBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        return Math.max(pickaxe.getStrVsBlock(stack, world, block, x, y, z),
                Math.max(axe.getStrVsBlock(stack, world, block, x, y, z),
                        shovel.getStrVsBlock(stack, world, block, x, y, z)));
    }

    @Override
    public boolean isToolTypeEfficientVsBlockType(Block block) {
        return ((ToolItem) pickaxe).isToolTypeEfficientVsBlockType(block)
                || ((ToolItem) axe).isToolTypeEfficientVsBlockType(block)
                || ((ToolItem) shovel).isToolTypeEfficientVsBlockType(block);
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
}
