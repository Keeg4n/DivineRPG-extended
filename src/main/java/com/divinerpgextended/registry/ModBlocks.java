package com.divinerpgextended.registry;

import net.divinerpg.utils.items.IceikaItems;
import net.divinerpg.utils.items.VanillaItemsOther;
import net.divinerpg.utils.items.VetheaItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;

import com.divinerpgextended.DreTab;
import com.divinerpgextended.block.BlockApalachiaRail;
import com.divinerpgextended.block.BlockArcaneConcentrate;
import com.divinerpgextended.block.BlockArenaAltar;
import com.divinerpgextended.block.BlockBossAltar;
import com.divinerpgextended.block.BlockBrazier;
import com.divinerpgextended.block.BlockBubbleCurtain;
import com.divinerpgextended.block.BlockBurrow;
import com.divinerpgextended.block.BlockCarcinusHeart;
import com.divinerpgextended.block.BlockCloud;
import com.divinerpgextended.block.BlockDreamWater;
import com.divinerpgextended.block.BlockFrostIce;
import com.divinerpgextended.block.BlockHearth;
import com.divinerpgextended.block.BlockJungleOre;
import com.divinerpgextended.block.BlockLairSpawner;
import com.divinerpgextended.block.BlockLethe;
import com.divinerpgextended.block.BlockLockedChest;
import com.divinerpgextended.block.BlockLureTorch;
import com.divinerpgextended.block.BlockPlain;
import com.divinerpgextended.block.BlockSharkNest;
import com.divinerpgextended.block.BlockSkyBoostRail;
import com.divinerpgextended.block.BlockSkyRail;
import com.divinerpgextended.block.BlockTrapFloor;
import com.divinerpgextended.block.BlockVetheaPlanks;
import com.divinerpgextended.block.BlockWindTotem;
import com.divinerpgextended.block.BlockWorldTorch;
import com.divinerpgextended.block.DreamCrops;
import com.divinerpgextended.block.TileLockedChest;
import com.divinerpgextended.block.TileSkyRail;
import com.divinerpgextended.easter.BlockSofa;
import com.divinerpgextended.item.ItemLetheBucket;
import com.divinerpgextended.magic.BlockArcaneBrewer;
import com.divinerpgextended.magic.TileArcaneBrewer;
import com.divinerpgextended.station.BlockWandererAnvil;
import com.divinerpgextended.station.TileWandererAnvil;
import com.divinerpgextended.world.twilight.TwilightCrafts;
import com.divinerpgextended.world.twilight.TwilightWorld;
import com.divinerpgextended.world.twilight.WorldWood;

import cpw.mods.fml.common.registry.GameRegistry;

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
    private static final int[] TORCH_COLOR = { 0xFFD23F, 0x7FC4E6, 0xFF4FD8, 0xA8DCFF, 0xE01010 }; // sparks for the emblems: sun, moon, rift, sky, blood

    private ModBlocks() {}

    public static void register() {
        wandererAnvil = new BlockWandererAnvil();
        GameRegistry.registerBlock(wandererAnvil, "wandererAnvil");
        GameRegistry.registerTileEntity(TileWandererAnvil.class, "divinerpgextended:wandererAnvil");
        carcinusAltar = new BlockBossAltar(BlockBossAltar.CARCINUS);
        GameRegistry.registerBlock(carcinusAltar, "carcinusAltar");
        glaconAltar = new BlockBossAltar(BlockBossAltar.SNOW_GLACON);
        GameRegistry.registerBlock(glaconAltar, "glaconAltar");
        lairSpawner = new BlockLairSpawner();
        GameRegistry.registerBlock(lairSpawner, "lairSpawner");
        GameRegistry.registerTileEntity(BlockLairSpawner.Tile.class, "divinerpgextended:lairSpawner");
        burrow = new BlockBurrow();
        GameRegistry.registerBlock(burrow, "burrow");
        bubbleCurtain = new BlockBubbleCurtain();
        GameRegistry.registerBlock(bubbleCurtain, "bubbleCurtain");
        carcinusHeart = new BlockCarcinusHeart();
        GameRegistry.registerBlock(carcinusHeart, "carcinusHeart");
        GameRegistry.registerTileEntity(TileSkyRail.class, "divinerpgextended:skyRail");
        GameRegistry.registerTileEntity(BlockCarcinusHeart.Tile.class, "divinerpgextended:carcinusHeart");
        sharkNest = new BlockSharkNest();
        GameRegistry.registerBlock(sharkNest, "sharkNest");
        GameRegistry.registerTileEntity(BlockSharkNest.Tile.class, "divinerpgextended:sharkNest");
        hearth = new BlockHearth();
        GameRegistry.registerBlock(hearth, "hearth");
        frostIce = new BlockFrostIce();
        GameRegistry.registerBlock(frostIce, "frostIce");
        brazier = new BlockBrazier();
        GameRegistry.registerBlock(brazier, "brazier");
        throneAltar = new BlockBossAltar(BlockBossAltar.THRONE);
        GameRegistry.registerBlock(throneAltar, "throneAltar");
        // Rime Ore: deep in Iceika, in frozen stone. Mined with an iron pickaxe and better, smelts into a Rime Ingot
        rimeOre = new BlockPlain(Material.rock, Block.soundTypePiston).setHardness(3.0F).setResistance(5.0F).setBlockName("dre.rimeOre")
            .setBlockTextureName("divinerpgextended:rimeOre");
        rimeOre.setHarvestLevel("pickaxe", 2);
        GameRegistry.registerBlock(rimeOre, "rimeOre");
        tombAltar = new BlockBossAltar(BlockBossAltar.TOMB);
        GameRegistry.registerBlock(tombAltar, "tombAltar");
        nestAltar = new BlockBossAltar(BlockBossAltar.NEST);
        GameRegistry.registerBlock(nestAltar, "nestAltar");
        arenaAltar = new BlockArenaAltar();
        GameRegistry.registerBlock(arenaAltar, "arenaAltar");
        jungleOre = new BlockJungleOre();
        GameRegistry.registerBlock(jungleOre, "jungleOre");
        jungleAltar = new BlockBossAltar(BlockBossAltar.JUNGLE);
        GameRegistry.registerBlock(jungleAltar, "jungleAltar");
        ayeracoAltar = new BlockBossAltar(BlockBossAltar.AYERACO);
        GameRegistry.registerBlock(ayeracoAltar, "ayeracoAltar");
        trapFloor = new BlockTrapFloor();
        GameRegistry.registerBlock(trapFloor, "trapFloor");
        for (TwilightWorld w : TwilightWorld.values()) {
            worldTorch[w.ordinal()] = new BlockWorldTorch(w, TORCH_COLOR[w.ordinal()]);
            GameRegistry.registerBlock(worldTorch[w.ordinal()], "worldTorch_" + w.key());
        }
        // twilight world lamps - a pair to Divine's Eden lamp (the same flickering frame, the world's color): full light, crafted as in Divine
        // (iron around a world shard); addon structures are lit with them instead of glowstone
        for (TwilightWorld w : TwilightWorld.values()) {
            if (w == TwilightWorld.EDEN) continue;
            worldLamp[w.ordinal()] = new BlockPlain(Material.glass, Block.soundTypeGlass).setHardness(3.0F).setResistance(10.0F).setLightLevel(1.0F)
                .setBlockName("dre.worldLamp." + w.key()).setBlockTextureName("divinerpgextended:world_lamp_" + w.key());
            GameRegistry.registerBlock(worldLamp[w.ordinal()], "worldLamp_" + w.key());
        }
        for (BlockVetheaPlanks.Wood w : BlockVetheaPlanks.Wood.values()) {
            vetheaPlanks[w.ordinal()] = new BlockVetheaPlanks(w);
            GameRegistry.registerBlock(vetheaPlanks[w.ordinal()], "vetheaPlanks_" + w.key());
            Blocks.fire.setFireInfo(vetheaPlanks[w.ordinal()], 5, 20); // burn like planks (after registration - the id is needed)
            OreDictionary.registerOre("plankWood", vetheaPlanks[w.ordinal()]);
            GameRegistry.addShapelessRecipe(new ItemStack(vetheaPlanks[w.ordinal()], 4), w.log());
        }
        skyRail = new BlockSkyRail();
        GameRegistry.registerBlock(skyRail, "skyRail");
        apalachiaRail = new BlockApalachiaRail();
        GameRegistry.registerBlock(apalachiaRail, "apalachiaRail");
        skyBoostRail = new BlockSkyBoostRail();
        GameRegistry.registerBlock(skyBoostRail, "skyBoostRail");
        letheFluid = new Fluid("dre_lethe").setLuminosity(4).setDensity(1100).setViscosity(1600);
        FluidRegistry.registerFluid(letheFluid);
        letheFluid = FluidRegistry.getFluid("dre_lethe");
        lethe = new BlockLethe(letheFluid, true); // since 0.99.111 the river flows like Lethe from a bucket (both blocks stay for old worlds)
        GameRegistry.registerBlock(lethe, "lethe");
        if (letheFluid.getBlock() == null) letheFluid.setBlock(lethe);
        letheFlowing = new BlockLethe(standIn(letheFluid), true); // from a bucket - it flows
        GameRegistry.registerBlock(letheFlowing, "letheFlowing");
        ModItems.letheBucket = new ItemLetheBucket();
        GameRegistry.registerItem(ModItems.letheBucket, "letheBucket");
        FluidContainerRegistry.registerFluidContainer(letheFluid, new ItemStack(ModItems.letheBucket),
            new ItemStack(Items.bucket));
        netherTorch = new BlockWorldTorch(0xFF6A1A);
        GameRegistry.registerBlock(netherTorch, "worldTorch_nether");
        for (int coal = 0; coal < 2; coal++) // coal or charcoal above a blaze rod (instead of a stick)
            GameRegistry.addRecipe(new ItemStack(netherTorch, 4), "C", "B", 'C', new ItemStack(Items.coal, 1, coal),
                'B', Items.blaze_rod);
        // Iceika torches (ice shards on a frozen stick) and Vethea torches (gray pearl on a stick): 4 each
        iceikaTorch = new BlockWorldTorch("iceika", 0x9FE0FF);
        GameRegistry.registerBlock(iceikaTorch, "worldTorch_iceika");
        GameRegistry.addRecipe(new ItemStack(iceikaTorch, 4), "C", "S", 'C', IceikaItems.iceShards, 'S',
            TwilightCrafts.stick(WorldWood.FROZEN));
        vetheaTorch = new BlockWorldTorch("vethea", 0xB070FF);
        GameRegistry.registerBlock(vetheaTorch, "worldTorch_vethea");
        GameRegistry.addRecipe(new ItemStack(vetheaTorch, 4), "C", "S", 'C', VetheaItems.dirtyPearls, 'S',
            Items.stick);
        // arcane concentrate: the liquid of the Arcana fountain halls
        arcaneFluid = new Fluid("dre_arcane").setLuminosity(9);
        FluidRegistry.registerFluid(arcaneFluid);
        arcaneFluid = FluidRegistry.getFluid("dre_arcane");
        arcaneConcentrate = new BlockArcaneConcentrate(arcaneFluid);
        GameRegistry.registerBlock(arcaneConcentrate, "arcaneConcentrate");
        // Water Lure Torch: a water ingot above a water blaze rod, 1 piece; burns on arcanium
        sofa = new BlockSofa();
        GameRegistry.registerBlock(sofa, BlockSofa.ItemSofa.class, "sofa");
        GameRegistry.registerTileEntity(BlockSofa.TileSofa.class, "dreSofa");
        lureTorch = new BlockLureTorch(false);
        GameRegistry.registerBlock(lureTorch, "lureTorch");
        lureTorchLit = new BlockLureTorch(true);
        GameRegistry.registerBlock(lureTorchLit, "lureTorchLit");
        GameRegistry.registerTileEntity(BlockLureTorch.Tile.class, "dreLureTorch");
        // Arcane Brewing Stand (sold by Vatticus)
        arcaneBrewer = new BlockArcaneBrewer();
        GameRegistry.registerBlock(arcaneBrewer, "arcaneBrewer");
        GameRegistry.registerTileEntity(TileArcaneBrewer.class, "dreArcaneBrewer");
        GameRegistry.addRecipe(new ItemStack(lureTorch), "I", "R", 'I', VanillaItemsOther.aquaticIngot, 'R',
            VanillaItemsOther.aquaticBlazeRod);
        dreamCarrots = new DreamCrops.Carrot();
        GameRegistry.registerBlock(dreamCarrots, "dreamCarrots");
        dreamMelon = new DreamCrops.Melon();
        GameRegistry.registerBlock(dreamMelon, "dreamMelon");
        dreamMelonStem = new DreamCrops.Stem(dreamMelon);
        GameRegistry.registerBlock(dreamMelonStem, "dreamMelonStem");
        ModItems.dreamMelonSeeds = new ItemSeeds(dreamMelonStem, Blocks.farmland).setUnlocalizedName("dre.dreamMelonSeeds")
            .setTextureName("divinerpgextended:dream_melon_seeds");
        GameRegistry.registerItem(ModItems.dreamMelonSeeds, "dreamMelonSeeds");
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.dreamMelonSeeds), VetheaItems.dreamMelon);
        GameRegistry.addRecipe(new ItemStack(dreamMelon), "MMM", "MMM", "MMM", 'M', VetheaItems.dreamMelon);
        // dream water: density below zero - flows upward
        dreamWaterFluid = new Fluid("dre_dreamwater").setLuminosity(6).setDensity(-1000).setViscosity(1000);
        FluidRegistry.registerFluid(dreamWaterFluid);
        dreamWaterFluid = FluidRegistry.getFluid("dre_dreamwater");
        dreamWater = new BlockDreamWater(dreamWaterFluid);
        GameRegistry.registerBlock(dreamWater, "dreamWater");
        if (dreamWaterFluid.getBlock() == null) dreamWaterFluid.setBlock(dreamWater);
        ModItems.dreamWaterBucket = new ItemBucket(dreamWater).setContainerItem(Items.bucket).setMaxStackSize(1)
            .setUnlocalizedName("dre.dreamWaterBucket").setTextureName("divinerpgextended:dreamwater_bucket").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(ModItems.dreamWaterBucket, "dreamWaterBucket");
        FluidContainerRegistry.registerFluidContainer(dreamWaterFluid, new ItemStack(ModItems.dreamWaterBucket),
            new ItemStack(Items.bucket));
        lockedChest = new BlockLockedChest();
        GameRegistry.registerBlock(lockedChest, BlockLockedChest.ItemLockedChest.class, "lockedChest");
        GameRegistry.registerTileEntity(TileLockedChest.class, "divinerpgextended:lockedChest");
        cloud = new BlockCloud();
        GameRegistry.registerBlock(cloud, "cloud");
        windTotem = new BlockWindTotem();
        GameRegistry.registerBlock(windTotem, "windTotem");
        // gate stones: the portal frame to the next twilight world (the Eden Gate Stone - to Wildwood and so on), assembled from blocks of the
        // world's stones around the guardian heart that the Great Cadillion of that world drops
        for (TwilightWorld w : TwilightWorld.GROVES) {
            gateStone[w.meta] = new BlockPlain(Material.rock, Block.soundTypeStone).setHardness(3.0F).setResistance(30.0F).setLightLevel(0.4F)
                .setBlockName("dre.gateStone." + w.key()).setBlockTextureName("divinerpgextended:gate_stone_" + w.key());
            GameRegistry.registerBlock(gateStone[w.meta], "gateStone_" + w.key());
        }
    }

    /**
     * An unregistered copy of a fluid's name and the numbers a fluid block reads from it, for a second block of the same fluid. Forge's
     * BlockFluidBase links the fluid it is built with to itself (Fluid.setBlock), and FML warns on every start when the fluid is already
     * linked to another block. The block still is of the registered fluid: it finds it by name (BlockFluidBase.getFluid).
     */
    private static Fluid standIn(Fluid f) {
        return new Fluid(f.getName()).setLuminosity(f.getLuminosity()).setDensity(f.getDensity()).setTemperature(f.getTemperature())
            .setViscosity(f.getViscosity());
    }
}
