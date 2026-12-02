package com.divinerpgextended.block;

import java.util.Random;

import net.minecraft.block.BlockTorch;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.World;

import com.divinerpgextended.DreTab;
import com.divinerpgextended.client.render.TorchFX;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.world.twilight.TwilightWorld;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Twilight world torch: a world stick with world dust, brighter than ordinary and sparking in the world's color. The Nether Torch is made from a blaze
 * rod, Iceika and Vethea torches from ice shards and gray pearl. It repels Divine monsters only in its own world
 * ({@link com.divinerpgextended.world.TorchWards}).
 */
public class BlockWorldTorch extends BlockTorch {

    /** Torch world (null - not twilight: Nether, Iceika, Vethea - see {@link #key}). */
    public final TwilightWorld world;
    /** Torch key: twilight world, "nether", "iceika" or "vethea" (texture, name, particles). */
    public final String key;
    private final float r, g, b;

    public BlockWorldTorch(TwilightWorld world, int color) {
        this(world, world.key(), color);
    }

    /** Nether Torch. */
    public BlockWorldTorch(int color) {
        this(null, "nether", color);
    }

    /** Torch of another Divine world: "iceika" or "vethea". */
    public BlockWorldTorch(String key, int color) {
        this(null, key, color);
    }

    private BlockWorldTorch(TwilightWorld world, String key, int color) {
        this.world = world;
        this.key = key;
        r = (color >> 16 & 255) / 255F;
        g = (color >> 8 & 255) / 255F;
        b = (color & 255) / 255F;
        setLightLevel(1.0F);
        setHardness(0.0F);
        setStepSound(soundTypeWood);
        setBlockName("dre.worldTorch." + key);
        setBlockTextureName("divinerpgextended:world_torch_" + key);
        setCreativeTab(DreTab.TAB);
    }

    /** Dimension where the torch repels monsters. */
    public int dimension() {
        if (world != null) return world.dimension();
        if ("iceika".equals(key)) return Realm.ICEIKA.dimension();
        if ("vethea".equals(key)) return Realm.VETHEA.dimension();
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon(getTextureName());
    }

    /** World particles above the torch head (like the vanilla one, shifted toward the wall): {@link com.divinerpgextended.client.render.TorchFX}. */
    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int x, int y, int z, Random rand) {
        int meta = w.getBlockMetadata(x, y, z);
        double px = x + 0.5, py = y + 0.7, pz = z + 0.5, up = 0.22, off = 0.27;
        if (meta == 1) { px -= off; py += up; }
        else if (meta == 2) { px += off; py += up; }
        else if (meta == 3) { pz -= off; py += up; }
        else if (meta == 4) { pz += off; py += up; }
        TorchFX.spawn(w, world, key, px, py, pz, rand);
    }
}
