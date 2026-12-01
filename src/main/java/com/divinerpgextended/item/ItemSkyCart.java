package com.divinerpgextended.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.divinerpgextended.core.Trace;
import com.divinerpgextended.entity.EntitySkyCart;
import com.divinerpgextended.registry.ModBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Apalachia Cart: placed on an Apalachia rail (right click on it). */
public class ItemSkyCart extends Item {

    public ItemSkyCart() {
        setMaxStackSize(1);
        setUnlocalizedName("dre.skyCart");
        setTextureName("divinerpgextended:sky_cart");
        setCreativeTab(com.divinerpgextended.DreTab.TAB);
    }

    @Override
    public boolean onItemUse(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
        if (!com.divinerpgextended.block.BlockSkyRail.track(w.getBlock(x, y, z))) return false;
        if (!w.isRemote) {
            w.spawnEntityInWorld(new EntitySkyCart(w, x, y, z, p.rotationYaw));
            if (Trace.on(p)) Trace.note(p, "Apalachia Cart placed at " + x + " " + y + " " + z);
            if (!p.capabilities.isCreativeMode) s.stackSize--;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("dre.tooltip.sky_cart"));
    }
}
