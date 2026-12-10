package com.divinerpgextended.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.halite.HaliteTools;
import com.divinerpgextended.registry.ModItems;


/**
 * Jungle Ore: only in the jungle, deep underground. Only a Halite Pickaxe or Multitool takes it - with others
 * it cannot be mined at all. Gives Jungle Gems (for the Ancient Dramcryx Totem).
 */
public class BlockJungleOre extends Block {

    /** Experience of a broken ore (IBlockAccess has no random of its own). */
    private static final Random XP = new Random();

    public BlockJungleOre() {
        super(Material.rock);
        setHardness(6.0F);
        setResistance(20.0F);
        setStepSound(soundTypeStone);
        setBlockName("dre.jungleOre");
        setBlockTextureName("divinerpgextended:jungleOre");
        setCreativeTab(DreTab.TAB);
    }

    @Override
    public Item getItemDropped(int meta, Random r, int fortune) {
        return ModItems.jungleGem;
    }

    @Override
    public int quantityDroppedWithBonus(int fortune, Random r) {
        return 1 + (fortune > 0 ? r.nextInt(fortune + 1) : 0);
    }

    @Override
    public int getExpDrop(IBlockAccess w, int meta, int fortune) {
        return 4 + XP.nextInt(5);
    }

    /** Only the Halite Pickaxe and Multitool dig it; other tools do not even scratch it. */
    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        return HaliteTools.minesJungle(player.getHeldItem()) ? super.getPlayerRelativeBlockHardness(player, world, x, y, z) : 0;
    }

    /** ...and only they get the gem out of it. */
    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return HaliteTools.minesJungle(player.getHeldItem());
    }
}
