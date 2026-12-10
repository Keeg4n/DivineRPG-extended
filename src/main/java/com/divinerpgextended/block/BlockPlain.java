package com.divinerpgextended.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import com.divinerpgextended.registry.DreTab;

/**
 * A block with no behaviour of its own (Rime Ore, world lamps, gate stones), in the add-on's creative tab: what it is - hardness, light,
 * name and texture - is set where it is registered ({@link com.divinerpgextended.registry.ModBlocks}).
 */
public class BlockPlain extends Block {

    public BlockPlain(Material material, Block.SoundType sound) {
        super(material);
        setStepSound(sound);
        setCreativeTab(DreTab.TAB);
    }
}
