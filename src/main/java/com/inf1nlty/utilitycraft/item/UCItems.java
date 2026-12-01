package com.inf1nlty.utilitycraft.item;

import btw.item.BTWItems;
import com.inf1nlty.utilitycraft.item.rapier.*;
import com.inf1nlty.utilitycraft.item.saber.*;
import com.inf1nlty.utilitycraft.item.mace.ItemMace;
import com.inf1nlty.utilitycraft.item.nunchaku.ItemNunchaku;
import com.inf1nlty.utilitycraft.item.paxel.ItemPaxel;
import net.minecraft.src.*;

public class UCItems {

    public static Item soulforged_steel_sheet;
    public static Item colored_cement_bucket;
    public static Item obsidian_boat;

    public static Item golden_saber;
    public static Item iron_saber;
    public static Item diamond_saber;
    public static Item soulforged_steel_saber;

    public static Item golden_rapier;
    public static Item iron_rapier;
    public static Item diamond_rapier;
    public static Item soulforged_steel_rapier;

    public static Item golden_mace;
    public static Item iron_mace;
    public static Item diamond_mace;
    public static Item soulforged_steel_mace;

    public static Item golden_nunchaku;
    public static Item iron_nunchaku;
    public static Item diamond_nunchaku;
    public static Item soulforged_steel_nunchaku;

    public static Item golden_paxel;
    public static Item iron_paxel;
    public static Item diamond_paxel;
    public static Item soulforged_steel_paxel;

    public static void registerItems() {
        soulforged_steel_sheet = new UCItem(23334).setCreativeTab(CreativeTabs.tabMaterials).setTextureName("utilitycraft:soulforged_steel_sheet").setUnlocalizedName("soulforged_steel_sheet");

        colored_cement_bucket = new ItemColoredCementBucket(23335);

        obsidian_boat = new ItemObsidianBoat(23336);

        golden_saber = new GoldenSaber(23337);
        iron_saber = new IronSaber(23338);
        diamond_saber = new DiamondSaber(23339);
        soulforged_steel_saber = new SFSSaber(23340);

        golden_rapier = new GoldenRapier(23341);
        iron_rapier = new IronRapier(23342);
        diamond_rapier = new DiamondRapier(23343);
        soulforged_steel_rapier = new SFSRapier(23344);

        golden_mace = new ItemMace(23345, EnumToolMaterial.GOLD, "golden_mace");
        iron_mace = new ItemMace(23346, EnumToolMaterial.IRON, "iron_mace");
        diamond_mace = new ItemMace(23347, EnumToolMaterial.EMERALD, "diamond_mace");
        soulforged_steel_mace = new ItemMace(23348, EnumToolMaterial.SOULFORGED_STEEL, "soulforged_steel_mace");

        golden_nunchaku = new ItemNunchaku(23349, EnumToolMaterial.GOLD, "golden_nunchaku");
        iron_nunchaku = new ItemNunchaku(23350, EnumToolMaterial.IRON, "iron_nunchaku");
        diamond_nunchaku = new ItemNunchaku(23351, EnumToolMaterial.EMERALD, "diamond_nunchaku");
        soulforged_steel_nunchaku = new ItemNunchaku(23352, EnumToolMaterial.SOULFORGED_STEEL, "soulforged_steel_nunchaku");

        golden_paxel = new ItemPaxel(23353, EnumToolMaterial.GOLD, "golden_paxel", Item.pickaxeGold, Item.axeGold, Item.shovelGold);
        iron_paxel = new ItemPaxel(23354, EnumToolMaterial.IRON, "iron_paxel", Item.pickaxeIron, Item.axeIron, Item.shovelIron);
        diamond_paxel = new ItemPaxel(23355, EnumToolMaterial.EMERALD, "diamond_paxel", Item.pickaxeDiamond, Item.axeDiamond, Item.shovelDiamond);
        soulforged_steel_paxel = new ItemPaxel(23356, EnumToolMaterial.SOULFORGED_STEEL, "soulforged_steel_paxel", BTWItems.steelPickaxe, BTWItems.steelAxe, BTWItems.steelShovel);
    }
}
