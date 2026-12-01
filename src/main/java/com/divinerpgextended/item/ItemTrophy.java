package com.divinerpgextended.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A simple boss trophy with a tooltip (Frozen Heart, Throne Shard, Shell of the Deep). */
public class ItemTrophy extends Item {

    private final String tooltip;
    private final boolean glow;
    private final EnumChatFormatting color;

    public ItemTrophy(String name, String texture, String tooltip, boolean glow) {
        this(name, texture, tooltip, glow, EnumChatFormatting.AQUA);
    }

    /** A trophy whose tooltip line has its own color. */
    public ItemTrophy(String name, String texture, String tooltip, boolean glow, EnumChatFormatting color) {
        this.tooltip = tooltip;
        this.glow = glow;
        this.color = color;
        setUnlocalizedName(name);
        setTextureName(texture);
        setCreativeTab(com.divinerpgextended.DreTab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return glow;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv) {
        list.add(color + StatCollector.translateToLocal(tooltip));
    }
}
