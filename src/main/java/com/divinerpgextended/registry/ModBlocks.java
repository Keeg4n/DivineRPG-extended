package com.divinerpgextended.registry;

import net.minecraft.block.Block;
import net.minecraftforge.fluids.Fluid;

/** The add-on's blocks and fluids, which every feature reads; setup/BlockRegistration makes them in preInit. */
public final class ModBlocks {

    public static Block wandererAnvil, sofa;
    public static Block carcinusAltar;
    public static Block glaconAltar, lairSpawner;
    public static Block burrow;
    public static Block carcinusHeart;
    public static Block bubbleCurtain;
    public static Block sharkNest;
    public static Block hearth;
    public static Block frostIce;
    public static Block brazier;
    public static Block throneAltar;
    public static Block rimeOre;
    public static Block tombAltar;
    public static Block nestAltar;
    public static Block arenaAltar;
    public static Block jungleOre, jungleAltar;
    public static Block ayeracoAltar;
    public static Block trapFloor;
    /** Locked Arcana chests and world reliquaries (kind - meta). */
    public static Block lockedChest;
    /** Twilight world torches by TwilightWorld index. */
    public static final Block[] worldTorch = new Block[5];
    /** Gate stones by grove world (TwilightWorld.meta): the portal frame to the next world. */
    public static final Block[] gateStone = new Block[4];
    public static Block windTotem;
    public static Block cloud;
    public static Block skyRail, apalachiaRail, skyBoostRail, lethe, letheFlowing;
    public static Block dreamCarrots, dreamMelon, dreamMelonStem, netherTorch, dreamWater, iceikaTorch, vetheaTorch, lureTorch, lureTorchLit, arcaneConcentrate, arcaneBrewer;
    public static Fluid arcaneFluid;
    public static Fluid dreamWaterFluid;
    public static Fluid letheFluid;
    /** Twilight world lamps by TwilightWorld index; [EDEN] is empty - Eden uses Divine's lamp. */
    public static final Block[] worldLamp = new Block[5];
    /** Planks of Vethea wood (by {@link com.divinerpgextended.block.BlockVetheaPlanks.Wood}). */
    public static final Block[] vetheaPlanks = new Block[4];

    private ModBlocks() {}
}
