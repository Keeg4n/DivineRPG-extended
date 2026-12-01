package com.divinerpgextended.item;

import java.util.List;

import net.divinerpg.utils.blocks.TwilightBlocks;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Wanderer's Clock I-V: light the portals of the twilight dimensions, like Divine's twilight clock, but only up to their own level.
 * I - Eden, II - Wildwood, III - Apalachia, IV - Skythern, V - Mortum. The level grows with time gears.
 */
public class ItemWandererClock extends Item {

    public static final int MAX_TIER = 5;
    private static final String[] TARGET = { "eden", "wildwood", "apalachia", "skythern", "mortum" };

    public ItemWandererClock() {
        setMaxStackSize(1);
        setUnlocalizedName("dre.wandererClock");
        setTextureName("divinerpgextended:wanderer_clock_1");
        setCreativeTab(com.divinerpgextended.DreTab.TAB);
    }

    /** Icon by level: a pocket watch, the case metal and the dimension stones change with the level. */
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private net.minecraft.util.IIcon[] icons;

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void registerIcons(net.minecraft.client.renderer.texture.IIconRegister reg) {
        icons = new net.minecraft.util.IIcon[MAX_TIER];
        for (int t = 1; t <= MAX_TIER; t++) icons[t - 1] = reg.registerIcon("divinerpgextended:wanderer_clock_" + t);
        itemIcon = icons[0];
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private net.minecraft.util.IIcon iconFor(ItemStack s) {
        return icons == null ? itemIcon : icons[Math.max(1, Math.min(MAX_TIER, tier(s))) - 1];
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.IIcon getIconIndex(ItemStack s) {
        return iconFor(s);
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.IIcon getIcon(ItemStack s, int pass) {
        return iconFor(s);
    }

    public static int tier(ItemStack stack) {
        return stack.getTagCompound() == null ? 1 : Math.max(1, stack.getTagCompound()
            .getInteger("tier"));
    }

    public static ItemStack withTier(Item item, int tier) {
        ItemStack s = new ItemStack(item);
        s.setTagCompound(new NBTTagCompound());
        s.getTagCompound()
            .setInteger("tier", tier);
        return s;
    }

    /** Which clock level is needed to light a portal from this block (0 - not a portal block). */
    private static int requiredTier(Block block) {
        if (block == VanillaBlocks.divineRock) return 1;
        if (com.divinerpgextended.Config.gateStones) {
            for (int i = 0; i < 4; i++) if (block == com.divinerpgextended.registry.ModBlocks.gateStone[i]) return i + 2;
            return 0;
        }
        if (block == TwilightBlocks.edenBlock) return 2;
        if (block == TwilightBlocks.wildwoodBlock) return 3;
        if (block == TwilightBlocks.apalachiaBlock) return 4;
        if (block == TwilightBlocks.skythernBlock) return 5;
        return 0;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz) {
        if (side != 1 || !player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack))
            return false;
        int need = requiredTier(world.getBlock(x, y, z));
        if (need == 0 || !world.isAirBlock(x, y + 1, z)) return false;
        if (tier(stack) < need) {
            if (!world.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("dre.chat.clock_too_weak", need,
                    new ChatComponentTranslation("dre.world." + TARGET[need - 1])));
            }
            return true;
        }
        net.divinerpg.blocks.base.portal.BlockModPortal portal = com.divinerpgextended.Config.gateStones
            ? com.divinerpgextended.world.twilight.TwilightCrafts.portalOf(world.getBlock(x, y, z)) : null;
        if (portal == null) {
            world.setBlock(x, y + 1, z, TwilightBlocks.blueFire);
            return true;
        }
        // Divine does not know the gate stones' blue fire - we light the portal ourselves
        if (!world.isRemote) {
            if (portal.tryCreatePortal(world, x, y + 1, z)) world.playSoundEffect(x + 0.5, y + 1.5, z + 0.5, "portal.trigger", 0.6F, 1.2F);
            else player.addChatMessage(new ChatComponentTranslation("dre.chat.gate_incomplete"));
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int t = 1; t <= MAX_TIER; t++) list.add(withTier(item, t));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv) {
        int t = tier(stack);
        list.add(EnumChatFormatting.GOLD + StatCollector.translateToLocalFormatted("dre.tooltip.clock_tier", t,
            StatCollector.translateToLocal("dre.world." + TARGET[t - 1])));
        if (t < MAX_TIER) {
            list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("dre.tooltip.clock_next",
                StatCollector.translateToLocal("item.dre.timeGear." + TARGET[t - 1] + ".name")));
        }
    }
}
