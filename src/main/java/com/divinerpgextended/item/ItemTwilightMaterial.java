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
import com.divinerpgextended.world.twilight.TwilightMaterial;
import com.divinerpgextended.world.twilight.TwilightWorld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Materials of twilight dimension mobs (meta - {@link TwilightMaterial}) and the sanctum seal (a separate item, meta -
 * {@link TwilightWorld#GROVES}): the seal lies in the island dungeons and is needed for the Cadillion Call.
 */
public class ItemTwilightMaterial extends Item {

    private final boolean seal;
    private IIcon[] icons;

    public ItemTwilightMaterial(boolean seal) {
        this.seal = seal;
        setHasSubtypes(true);
        setMaxDamage(0);
        setMaxStackSize(seal ? 16 : 64);
        setUnlocalizedName(seal ? "dre.sanctumSeal" : "dre.twilightMaterial");
        setCreativeTab(DreTab.TAB);
    }

    private int count() {
        return seal ? TwilightWorld.GROVES.length : TwilightMaterial.values().length;
    }

    private String key(int meta) {
        return seal ? TwilightWorld.grove(meta).key() : TwilightMaterial.byMeta(meta).key();
    }

    @Override
    public String getUnlocalizedName(ItemStack s) {
        return (seal ? "item.dre.sanctumSeal." : "item.dre.twilightMaterial.") + key(s.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister reg) {
        icons = new IIcon[count()];
        for (int i = 0; i < icons.length; i++) {
            icons[i] = reg.registerIcon("divinerpgextended:" + (seal ? "sanctum_seal_" : "twilight_mat_") + key(i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return icons[Math.max(0, Math.min(meta, icons.length - 1))];
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < count(); i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(seal ? "dre.tooltip.sanctum_seal" : "dre.tooltip.twilight_material"));
    }
}
