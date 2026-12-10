package com.divinerpgextended.bestiary;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.divinerpgextended.registry.DreTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bestiary: right click - open the book (progress comes from the server). Sold by the Livestock Merchant. */
public class ItemBestiary extends Item {

    public ItemBestiary() {
        setUnlocalizedName("dre.bestiary");
        setTextureName("divinerpgextended:bestiary");
        setMaxStackSize(1);
        setCreativeTab(DreTab.TAB);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
        if (!w.isRemote) Bestiary.open(p);
        return s;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("dre.bestiary.desc"));
    }
}
