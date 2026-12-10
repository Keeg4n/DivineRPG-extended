package com.divinerpgextended.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.world.twilight.TwilightWorld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Guardian Heart (meta - {@link TwilightWorld#GROVES}): a trophy of the Great Cadillion, gate stones are assembled from it. */
public class ItemGuardianHeart extends Item {

    private IIcon[] icons;

    public ItemGuardianHeart() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(16);
        setUnlocalizedName("dre.guardianHeart");
        setCreativeTab(DreTab.TAB);
    }

    @Override
    public String getUnlocalizedName(ItemStack s) {
        return "item.dre.guardianHeart." + TwilightWorld.grove(s.getItemDamage()).key();
    }

    @Override
    public EnumRarity getRarity(ItemStack s) {
        return EnumRarity.rare;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister reg) {
        icons = new IIcon[TwilightWorld.GROVES.length];
        for (TwilightWorld w : TwilightWorld.GROVES) icons[w.meta] = reg.registerIcon("divinerpgextended:guardian_heart_" + w.key());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icons[TwilightWorld.grove(meta).meta];
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (TwilightWorld w : TwilightWorld.GROVES) list.add(new ItemStack(item, 1, w.meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        int next = Math.min(s.getItemDamage() + 1, 4);
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.tooltip.guardian_heart",
            StatCollector.translateToLocal("dre.world." + TwilightWorld.byMeta(next).key())));
    }
}
