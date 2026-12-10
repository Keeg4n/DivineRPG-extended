package com.divinerpgextended.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.world.twilight.MortumArenas;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Mortum Arena Altar: the boss crystal works only on a click on it ({@link com.divinerpgextended.boss.LairSummons}),
 * the Divine crystal itself summons the boss above the altar. With an empty hand - a hint whose altar this is; in creative mode an empty hand
 * itself summons the arena boss (no crystal needed). Unbreakable in survival; if a special tool still broke it - it drops nothing.
 */
public class BlockArenaAltar extends Block {

    public BlockArenaAltar() {
        super(Material.rock);
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setLightLevel(0.8F);
        setBlockName("dre.arenaAltar");
        setBlockTextureName("minecraft:redstone_block");
        setCreativeTab(DreTab.TAB);
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private IIcon top;

    /** Side and top: obsidian with redstone cracks (tools/concepts/acc_export.py). */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("divinerpgextended:altar/arena_side");
        top = reg.registerIcon("divinerpgextended:altar/arena_top");
    }

    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public IIcon getIcon(int s, int meta) {
        return s <= 1 ? top : blockIcon;
    }

    /** Crimson sparks rise above the altar. */
    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        for (int i = 0; i < 2; i++)
            world.spawnParticle("reddust", x + rand.nextDouble(), y + 1.0 + rand.nextDouble() * 0.8, z + rand.nextDouble(), 0.6, 0.02, 0.05);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        if (player.getHeldItem() != null) return false; // the Divine crystal will summon the boss itself
        if (!world.isRemote) {
            int[] c = MortumArenas.nearest(world, x, z);
            MortumArenas.Type t = c == null ? null : MortumArenas.typeAt(world, c);
            if (t != null && player.capabilities.isCreativeMode) summon(world, x, y, z, player, t, c);
            else if (t != null) player.addChatMessage(new ChatComponentTranslation("dre.chat.altar_arena_" + t.key()));
        }
        return true;
    }

    /** Summon without a crystal (creative mode): the arena crystal is applied by itself - to the same place where a player would put it. true - summoned. */
    public static boolean summon(World world, int x, int y, int z, EntityPlayer player, MortumArenas.Type t, int[] c) {
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(c[0] - 48, y - 24, c[2] - 48, c[0] + 48, y + 32, c[2] + 48);
        for (Object o : Boss.within(world, area))
            if (((Entity) o).isEntityAlive()) {
                player.addChatMessage(new ChatComponentTranslation("dre.chat.altar_busy"));
                return false;
            }
        Item crystal = MortumArenas.crystal(t);
        int[] s = MortumArenas.summonBlock(world, t, c);
        if (s == null) s = new int[] { x, y, z };
        return crystal.onItemUse(new ItemStack(crystal), player, world, s[0], s[1], s[2], 1, 0.5F, 1.0F, 0.5F);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
        return false;
    }
}
