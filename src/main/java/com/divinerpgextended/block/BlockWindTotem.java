package com.divinerpgextended.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.divinerpgextended.entity.EntityWindLord;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Wind Totem of the Wind Lord arena (meta 0 - extinguished, 1 - charged). Right click starts charging: the Wind Lord
 * nearby remembers who is charging. It does not break, drops nothing; it is placed and removed by the Wind Lord himself.
 */
public class BlockWindTotem extends Block {

    private IIcon off, on;

    public BlockWindTotem() {
        super(Material.rock);
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setStepSound(soundTypeStone);
        setBlockName("dre.windTotem");
        setTickRandomly(true);
    }

    /**
     * A totem without its Wind Lord (removed by a command or a lag cleaner, not killed - then he does not take the totems away) disappears by
     * itself: otherwise an unbreakable block stayed in the world forever.
     */
    @Override
    public void updateTick(World w, int x, int y, int z, Random r) {
        if (w.isRemote) return;
        if (w.getEntitiesWithinAABB(EntityWindLord.class, AxisAlignedBB.getBoundingBox(x - 48, y - 32, z - 48, x + 48, y + 32, z + 48)).isEmpty())
            w.setBlockToAir(x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        off = reg.registerIcon("divinerpgextended:wind_totem_off");
        on = reg.registerIcon("divinerpgextended:wind_totem_on");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return meta == 1 ? on : off;
    }

    @Override
    public int getLightValue(IBlockAccess w, int x, int y, int z) {
        return w.getBlockMetadata(x, y, z) == 1 ? 15 : 6;
    }

    @Override
    public Item getItemDropped(int meta, Random r, int fortune) {
        return null;
    }

    @Override
    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float hx, float hy, float hz) {
        if (w.isRemote) return true;
        if (w.getBlockMetadata(x, y, z) == 1) return true;
        for (Object o : w.getEntitiesWithinAABB(EntityWindLord.class, AxisAlignedBB.getBoundingBox(x - 48, y - 32, z - 48, x + 48, y + 32, z + 48))) {
            ((EntityWindLord) o).startCharge(x, y, z, p);
            return true;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int x, int y, int z, Random r) {
        if (w.getBlockMetadata(x, y, z) != 1) return;
        for (int i = 0; i < 3; i++) w.spawnParticle("magicCrit", x + r.nextDouble(), y + 1.1, z + r.nextDouble(), 0, 0.2, 0);
    }
}
