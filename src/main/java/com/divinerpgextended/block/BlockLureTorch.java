package com.divinerpgextended.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.divinerpg.utils.items.ArcanaItems;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.divinerpgextended.DreTab;
import com.divinerpgextended.claims.Protection;
import com.divinerpgextended.client.render.TorchFX;
import com.divinerpgextended.progress.ProgressSpawns;
import com.divinerpgextended.registry.ModBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Water Lure Torch: extinguished - it just stands; Arcanium with right click - burns for {@link #MAX_TICKS} (8 minutes; more Arcanium -
 * again for a full 8 minutes), and while it burns, Divine mobs of this biome appear more often within {@link #RADIUS} blocks (no more than
 * {@link #CAP} nearby). Bubbles instead of smoke. The burning one is a separate block with a counter ({@link Tile}); burned out - extinguished again.
 */
public class BlockLureTorch extends BlockTorch implements ITileEntityProvider {

    public static final int RADIUS = 24, CAP = 12, MAX_TICKS = 9600, EVERY = 40;
    private final boolean lit;

    public BlockLureTorch(boolean lit) {
        this.lit = lit;
        setLightLevel(lit ? 0.9F : 0.0F);
        setHardness(0.0F);
        setStepSound(soundTypeWood);
        setBlockName("dre.lureTorch");
        setBlockTextureName("divinerpgextended:lure_torch" + (lit ? "_lit" : ""));
        if (!lit) setCreativeTab(DreTab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon(getTextureName());
    }

    @Override
    public Item getItemDropped(int meta, Random r, int fortune) {
        return Item.getItemFromBlock(ModBlocks.lureTorch);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World w, int x, int y, int z) {
        return Item.getItemFromBlock(ModBlocks.lureTorch);
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return lit;
    }

    @Override
    public TileEntity createNewTileEntity(World w, int meta) {
        return lit ? new Tile() : null;
    }

    /** Arcanium: light or add burning time; a click on a burning one without Arcanium - how much longer it will burn. */
    @Override
    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float hx, float hy, float hz) {
        ItemStack held = p.getHeldItem();
        if (held == null || held.getItem() != ArcanaItems.arcanium) {
            if (!lit) return false;
            if (!w.isRemote) tellLeft(w, x, y, z, p);
            return true;
        }
        if (w.isRemote) return true;
        if (!Protection.canBuild(p, x, y, z)) return true; // someone else's torch in his region: it lures mobs to his base
        int meta = w.getBlockMetadata(x, y, z);
        if (!lit) w.setBlock(x, y, z, ModBlocks.lureTorchLit, meta, 3);
        TileEntity te = w.getTileEntity(x, y, z);
        if (!(te instanceof Tile)) return true;
        Tile t = (Tile) te;
        long now = w.getTotalWorldTime();
        if (t.until - now >= MAX_TICKS) return true; // already burning at full - do not spend Arcanium
        t.until = now + MAX_TICKS;
        t.markDirty();
        if (!p.capabilities.isCreativeMode && --held.stackSize <= 0) p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
        w.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.splash", 0.5F, 1.4F);
        tellLeft(w, x, y, z, p);
        return true;
    }

    /** How much longer to burn, in ticks (0 - not burning). */
    public static long left(World w, int x, int y, int z) {
        TileEntity te = w.getTileEntity(x, y, z);
        return te instanceof Tile ? Math.max(0, ((Tile) te).until - w.getTotalWorldTime()) : 0;
    }

    static void tellLeft(World w, int x, int y, int z, EntityPlayer p) {
        long sec = left(w, x, y, z) / 20;
        p.addChatMessage(new ChatComponentTranslation("dre.chat.lure_left", String.format("%d:%02d", sec / 60, sec % 60)));
    }

    /** Bubbles above the head (burning only). */
    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int x, int y, int z, Random r) {
        if (!lit) return;
        int meta = w.getBlockMetadata(x, y, z);
        double px = x + 0.5, py = y + 0.7, pz = z + 0.5, up = 0.22, off = 0.27;
        if (meta == 1) { px -= off; py += up; }
        else if (meta == 2) { px += off; py += up; }
        else if (meta == 3) { pz -= off; py += up; }
        else if (meta == 4) { pz += off; py += up; }
        TorchFX.bubbles(w, px, py, pz, r);
    }

    /** Burning torch: until which tick it burns; calls Divine mobs. */
    public static class Tile extends TileEntity {

        public long until;

        @Override
        public void updateEntity() {
            if (worldObj.isRemote) return;
            long now = worldObj.getTotalWorldTime();
            if (now >= until) { // burned out
                worldObj.setBlock(xCoord, yCoord, zCoord, ModBlocks.lureTorch, worldObj.getBlockMetadata(xCoord, yCoord, zCoord), 3);
                return;
            }
            // nobody to show to: without a player within 48 blocks we do not call (and do not touch nearby chunks)
            if (now % EVERY == 0 && worldObj.getClosestPlayer(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 48) != null) lure(worldObj, xCoord, yCoord, zCoord, worldObj.rand);
        }

        @Override
        public void readFromNBT(NBTTagCompound t) {
            super.readFromNBT(t);
            until = t.getLong("Until");
        }

        @Override
        public void writeToNBT(NBTTagCompound t) {
            super.writeToNBT(t);
            t.setLong("Until", until);
        }
    }

    /** Divine mobs nearby (for the limit). */
    static int divineNear(World w, int x, int y, int z) {
        int n = 0;
        for (Object o : w.getEntitiesWithinAABB(EntityLiving.class, AxisAlignedBB.getBoundingBox(x - 32, y - 16, z - 32, x + 32, y + 16, z + 32)))
            if (o.getClass().getName().startsWith("net.divinerpg.")) n++;
        return n;
    }

    /** One call attempt: a Divine mob from this biome's lists (a monster, and if there are none - any) at a random spot around. */
    @SuppressWarnings("unchecked")
    public static EntityLiving lure(World w, int x, int y, int z, Random r) {
        if (divineNear(w, x, y, z) >= CAP) return null;
        int sx = x + r.nextInt(2 * RADIUS + 1) - RADIUS, sz = z + r.nextInt(2 * RADIUS + 1) - RADIUS;
        if (!w.blockExists(sx, y, sz)) return null; // a spot in an unloaded chunk - skip, we do not load
        BiomeGenBase b = w.getBiomeGenForCoords(sx, sz);
        List<BiomeGenBase.SpawnListEntry> pool = new ArrayList<BiomeGenBase.SpawnListEntry>();
        for (EnumCreatureType t : new EnumCreatureType[] { EnumCreatureType.monster, EnumCreatureType.creature, EnumCreatureType.waterCreature })
            for (Object o : b.getSpawnableList(t)) {
                BiomeGenBase.SpawnListEntry e = (BiomeGenBase.SpawnListEntry) o;
                if (e.entityClass.getName().startsWith("net.divinerpg.")) pool.add(e);
            }
        if (pool.isEmpty()) return null;
        BiomeGenBase.SpawnListEntry pick = pool.get(r.nextInt(pool.size()));
        for (int dy = -8; dy <= 8; dy++) {
            int sy = y + dy;
            if (!w.getBlock(sx, sy - 1, sz).getMaterial().isSolid() && pick.entityClass.getName().indexOf("Shark") < 0) continue;
            if (!w.isAirBlock(sx, sy, sz) && w.getBlock(sx, sy, sz).getMaterial() != Material.water) continue;
            try {
                EntityLiving m = (EntityLiving) pick.entityClass.getConstructor(World.class).newInstance(w);
                m.setLocationAndAngles(sx + 0.5, sy, sz + 0.5, r.nextFloat() * 360, 0);
                if (!m.getCanSpawnHere()) continue;
                // ranks: the torch does not call a mob that is out of story order for the players standing nearby (like natural spawn)
                if (ProgressSpawns.denied(w, m, m.posX, m.posZ)) return null;
                w.spawnEntityInWorld(m);
                m.onSpawnWithEgg(null);
                return m;
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
