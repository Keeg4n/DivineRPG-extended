package com.divinerpgextended.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.world.twilight.TwilightWorld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Time gear of a twilight dimension: drops from the dimension guardian, upgrades the Wanderer's Clock and is needed in the recipe of the next dimension's armor.
 * It is not consumed in the crafting table - it stays in the grid, like a dimension key.
 */
public class ItemTimeGear extends Item {

    private IIcon[] icons;

    public ItemTimeGear() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(1); // one at a time: it is not consumed, and with two in a cell the extra one would fall out of the grid
        setUnlocalizedName("dre.timeGear");
        setCreativeTab(DreTab.TAB);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.dre.timeGear." + TwilightWorld.grove(stack.getItemDamage())
            .key();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister reg) {
        icons = new IIcon[TwilightWorld.GROVES.length];
        for (TwilightWorld w : TwilightWorld.GROVES) icons[w.meta] = reg.registerIcon("divinerpgextended:time_gear_" + w.key());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icons[TwilightWorld.grove(meta)
            .meta];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (TwilightWorld w : TwilightWorld.GROVES) list.add(new ItemStack(item, 1, w.meta));
    }

    /** After crafting the gear returns to its own cell. */
    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        ItemStack back = stack.copy();
        back.stackSize = 1;
        return back;
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    private static final String[] WORLDS = { "eden", "wildwood", "apalachia", "skythern", "mortum" };

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.tooltip.time_gear",
            stack.getItemDamage() + 1, stack.getItemDamage() + 2));
        int next = Math.max(0, stack.getItemDamage()) + 1;
        if (next < WORLDS.length) list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.tooltip.time_gear_armor",
            StatCollector.translateToLocal("dre.world." + WORLDS[next])));
        list.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocal("dre.tooltip.time_gear_keep"));
    }
}
