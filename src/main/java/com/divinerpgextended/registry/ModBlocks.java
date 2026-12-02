package com.divinerpgextended.registry;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraftforge.fluids.Fluid;

import com.divinerpgextended.block.BlockBossAltar;
import com.divinerpgextended.block.BlockBrazier;
import com.divinerpgextended.block.BlockFrostIce;
import com.divinerpgextended.block.BlockBubbleCurtain;
import com.divinerpgextended.block.BlockBurrow;
import com.divinerpgextended.block.BlockCarcinusHeart;
import com.divinerpgextended.block.BlockHearth;
import com.divinerpgextended.block.BlockPlain;
import com.divinerpgextended.block.BlockSharkNest;
import com.divinerpgextended.block.BlockTrapFloor;
import com.divinerpgextended.station.BlockWandererAnvil;
import com.divinerpgextended.station.TileWandererAnvil;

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
    public static net.minecraftforge.fluids.Fluid arcaneFluid;
    public static net.minecraftforge.fluids.Fluid dreamWaterFluid;
    public static net.minecraftforge.fluids.Fluid letheFluid;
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
        lairSpawner = new com.divinerpgextended.block.BlockLairSpawner();
        GameRegistry.registerBlock(lairSpawner, "lairSpawner");
        GameRegistry.registerTileEntity(com.divinerpgextended.block.BlockLairSpawner.Tile.class, "divinerpgextended:lairSpawner");
        burrow = new BlockBurrow();
        GameRegistry.registerBlock(burrow, "burrow");
        bubbleCurtain = new BlockBubbleCurtain();
        GameRegistry.registerBlock(bubbleCurtain, "bubbleCurtain");
        carcinusHeart = new BlockCarcinusHeart();
        GameRegistry.registerBlock(carcinusHeart, "carcinusHeart");
        GameRegistry.registerTileEntity(com.divinerpgextended.block.TileSkyRail.class, "divinerpgextended:skyRail");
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
        arenaAltar = new com.divinerpgextended.block.BlockArenaAltar();
        GameRegistry.registerBlock(arenaAltar, "arenaAltar");
        jungleOre = new com.divinerpgextended.block.BlockJungleOre();
        GameRegistry.registerBlock(jungleOre, "jungleOre");
        jungleAltar = new BlockBossAltar(BlockBossAltar.JUNGLE);
        GameRegistry.registerBlock(jungleAltar, "jungleAltar");
        ayeracoAltar = new BlockBossAltar(BlockBossAltar.AYERACO);
        GameRegistry.registerBlock(ayeracoAltar, "ayeracoAltar");
        trapFloor = new BlockTrapFloor();
        GameRegistry.registerBlock(trapFloor, "trapFloor");
        for (com.divinerpgextended.world.twilight.TwilightWorld w : com.divinerpgextended.world.twilight.TwilightWorld.values()) {
            worldTorch[w.ordinal()] = new com.divinerpgextended.block.BlockWorldTorch(w, TORCH_COLOR[w.ordinal()]);
            GameRegistry.registerBlock(worldTorch[w.ordinal()], "worldTorch_" + w.key());
        }
        // twilight world lamps - a pair to Divine's Eden lamp (the same flickering frame, the world's color): full light, crafted as in Divine
        // (iron around a world shard); addon structures are lit with them instead of glowstone
        for (com.divinerpgextended.world.twilight.TwilightWorld w : com.divinerpgextended.world.twilight.TwilightWorld.values()) {
            if (w == com.divinerpgextended.world.twilight.TwilightWorld.EDEN) continue;
            worldLamp[w.ordinal()] = new BlockPlain(Material.glass, Block.soundTypeGlass).setHardness(3.0F).setResistance(10.0F).setLightLevel(1.0F)
                .setBlockName("dre.worldLamp." + w.key()).setBlockTextureName("divinerpgextended:world_lamp_" + w.key());
            GameRegistry.registerBlock(worldLamp[w.ordinal()], "worldLamp_" + w.key());
        }
        for (com.divinerpgextended.block.BlockVetheaPlanks.Wood w : com.divinerpgextended.block.BlockVetheaPlanks.Wood.values()) {
            vetheaPlanks[w.ordinal()] = new com.divinerpgextended.block.BlockVetheaPlanks(w);
            GameRegistry.registerBlock(vetheaPlanks[w.ordinal()], "vetheaPlanks_" + w.key());
            net.minecraft.init.Blocks.fire.setFireInfo(vetheaPlanks[w.ordinal()], 5, 20); // burn like planks (after registration - the id is needed)
            net.minecraftforge.oredict.OreDictionary.registerOre("plankWood", vetheaPlanks[w.ordinal()]);
            GameRegistry.addShapelessRecipe(new net.minecraft.item.ItemStack(vetheaPlanks[w.ordinal()], 4), w.log());
        }
        skyRail = new com.divinerpgextended.block.BlockSkyRail();
        GameRegistry.registerBlock(skyRail, "skyRail");
        apalachiaRail = new com.divinerpgextended.block.BlockApalachiaRail();
        GameRegistry.registerBlock(apalachiaRail, "apalachiaRail");
        skyBoostRail = new com.divinerpgextended.block.BlockSkyBoostRail();
        GameRegistry.registerBlock(skyBoostRail, "skyBoostRail");
        letheFluid = new net.minecraftforge.fluids.Fluid("dre_lethe").setLuminosity(4).setDensity(1100).setViscosity(1600);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(letheFluid);
        letheFluid = net.minecraftforge.fluids.FluidRegistry.getFluid("dre_lethe");
        lethe = new com.divinerpgextended.block.BlockLethe(letheFluid, true); // since 0.99.111 the river flows like Lethe from a bucket (both blocks stay for old worlds)
        GameRegistry.registerBlock(lethe, "lethe");
        if (letheFluid.getBlock() == null) letheFluid.setBlock(lethe);
        letheFlowing = new com.divinerpgextended.block.BlockLethe(standIn(letheFluid), true); // from a bucket - it flows
        GameRegistry.registerBlock(letheFlowing, "letheFlowing");
        ModItems.letheBucket = new com.divinerpgextended.item.ItemLetheBucket();
        GameRegistry.registerItem(ModItems.letheBucket, "letheBucket");
        net.minecraftforge.fluids.FluidContainerRegistry.registerFluidContainer(letheFluid, new net.minecraft.item.ItemStack(ModItems.letheBucket),
            new net.minecraft.item.ItemStack(net.minecraft.init.Items.bucket));
        netherTorch = new com.divinerpgextended.block.BlockWorldTorch(0xFF6A1A);
        GameRegistry.registerBlock(netherTorch, "worldTorch_nether");
        for (int coal = 0; coal < 2; coal++) // coal or charcoal above a blaze rod (instead of a stick)
            GameRegistry.addRecipe(new net.minecraft.item.ItemStack(netherTorch, 4), "C", "B", 'C', new net.minecraft.item.ItemStack(net.minecraft.init.Items.coal, 1, coal),
                'B', net.minecraft.init.Items.blaze_rod);
        // Iceika torches (ice shards on a frozen stick) and Vethea torches (gray pearl on a stick): 4 each
        iceikaTorch = new com.divinerpgextended.block.BlockWorldTorch("iceika", 0x9FE0FF);
        GameRegistry.registerBlock(iceikaTorch, "worldTorch_iceika");
        GameRegistry.addRecipe(new net.minecraft.item.ItemStack(iceikaTorch, 4), "C", "S", 'C', net.divinerpg.utils.items.IceikaItems.iceShards, 'S',
            com.divinerpgextended.world.twilight.TwilightCrafts.stick(com.divinerpgextended.world.twilight.WorldWood.FROZEN));
        vetheaTorch = new com.divinerpgextended.block.BlockWorldTorch("vethea", 0xB070FF);
        GameRegistry.registerBlock(vetheaTorch, "worldTorch_vethea");
        GameRegistry.addRecipe(new net.minecraft.item.ItemStack(vetheaTorch, 4), "C", "S", 'C', net.divinerpg.utils.items.VetheaItems.dirtyPearls, 'S',
            net.minecraft.init.Items.stick);
        // arcane concentrate: the liquid of the Arcana fountain halls
        arcaneFluid = new net.minecraftforge.fluids.Fluid("dre_arcane").setLuminosity(9);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(arcaneFluid);
        arcaneFluid = net.minecraftforge.fluids.FluidRegistry.getFluid("dre_arcane");
        arcaneConcentrate = new com.divinerpgextended.block.BlockArcaneConcentrate(arcaneFluid);
        GameRegistry.registerBlock(arcaneConcentrate, "arcaneConcentrate");
        // Water Lure Torch: a water ingot above a water blaze rod, 1 piece; burns on arcanium
        sofa = new com.divinerpgextended.easter.BlockSofa();
        GameRegistry.registerBlock(sofa, com.divinerpgextended.easter.BlockSofa.ItemSofa.class, "sofa");
        GameRegistry.registerTileEntity(com.divinerpgextended.easter.BlockSofa.TileSofa.class, "dreSofa");
        lureTorch = new com.divinerpgextended.block.BlockLureTorch(false);
        GameRegistry.registerBlock(lureTorch, "lureTorch");
        lureTorchLit = new com.divinerpgextended.block.BlockLureTorch(true);
        GameRegistry.registerBlock(lureTorchLit, "lureTorchLit");
        GameRegistry.registerTileEntity(com.divinerpgextended.block.BlockLureTorch.Tile.class, "dreLureTorch");
        // Arcane Brewing Stand (sold by Vatticus)
        arcaneBrewer = new com.divinerpgextended.magic.BlockArcaneBrewer();
        GameRegistry.registerBlock(arcaneBrewer, "arcaneBrewer");
        GameRegistry.registerTileEntity(com.divinerpgextended.magic.TileArcaneBrewer.class, "dreArcaneBrewer");
        GameRegistry.addRecipe(new net.minecraft.item.ItemStack(lureTorch), "I", "R", 'I', net.divinerpg.utils.items.VanillaItemsOther.aquaticIngot, 'R',
            net.divinerpg.utils.items.VanillaItemsOther.aquaticBlazeRod);
        dreamCarrots = new com.divinerpgextended.block.DreamCrops.Carrot();
        GameRegistry.registerBlock(dreamCarrots, "dreamCarrots");
        dreamMelon = new com.divinerpgextended.block.DreamCrops.Melon();
        GameRegistry.registerBlock(dreamMelon, "dreamMelon");
        dreamMelonStem = new com.divinerpgextended.block.DreamCrops.Stem(dreamMelon);
        GameRegistry.registerBlock(dreamMelonStem, "dreamMelonStem");
        ModItems.dreamMelonSeeds = new net.minecraft.item.ItemSeeds(dreamMelonStem, net.minecraft.init.Blocks.farmland).setUnlocalizedName("dre.dreamMelonSeeds")
            .setTextureName("divinerpgextended:dream_melon_seeds");
        GameRegistry.registerItem(ModItems.dreamMelonSeeds, "dreamMelonSeeds");
        GameRegistry.addShapelessRecipe(new net.minecraft.item.ItemStack(ModItems.dreamMelonSeeds), net.divinerpg.utils.items.VetheaItems.dreamMelon);
        GameRegistry.addRecipe(new net.minecraft.item.ItemStack(dreamMelon), "MMM", "MMM", "MMM", 'M', net.divinerpg.utils.items.VetheaItems.dreamMelon);
        // dream water: density below zero - flows upward
        dreamWaterFluid = new net.minecraftforge.fluids.Fluid("dre_dreamwater").setLuminosity(6).setDensity(-1000).setViscosity(1000);
        net.minecraftforge.fluids.FluidRegistry.registerFluid(dreamWaterFluid);
        dreamWaterFluid = net.minecraftforge.fluids.FluidRegistry.getFluid("dre_dreamwater");
        dreamWater = new com.divinerpgextended.block.BlockDreamWater(dreamWaterFluid);
        GameRegistry.registerBlock(dreamWater, "dreamWater");
        if (dreamWaterFluid.getBlock() == null) dreamWaterFluid.setBlock(dreamWater);
        ModItems.dreamWaterBucket = new net.minecraft.item.ItemBucket(dreamWater).setContainerItem(net.minecraft.init.Items.bucket).setMaxStackSize(1)
            .setUnlocalizedName("dre.dreamWaterBucket").setTextureName("divinerpgextended:dreamwater_bucket").setCreativeTab(com.divinerpgextended.DreTab.TAB);
        GameRegistry.registerItem(ModItems.dreamWaterBucket, "dreamWaterBucket");
        net.minecraftforge.fluids.FluidContainerRegistry.registerFluidContainer(dreamWaterFluid, new net.minecraft.item.ItemStack(ModItems.dreamWaterBucket),
            new net.minecraft.item.ItemStack(net.minecraft.init.Items.bucket));
        lockedChest = new com.divinerpgextended.block.BlockLockedChest();
        GameRegistry.registerBlock(lockedChest, com.divinerpgextended.block.BlockLockedChest.ItemLockedChest.class, "lockedChest");
        GameRegistry.registerTileEntity(com.divinerpgextended.block.TileLockedChest.class, "divinerpgextended:lockedChest");
        cloud = new com.divinerpgextended.block.BlockCloud();
        GameRegistry.registerBlock(cloud, "cloud");
        windTotem = new com.divinerpgextended.block.BlockWindTotem();
        GameRegistry.registerBlock(windTotem, "windTotem");
        // gate stones: the portal frame to the next twilight world (the Eden Gate Stone - to Wildwood and so on), assembled from blocks of the
        // world's stones around the guardian heart that the Great Cadillion of that world drops
        for (com.divinerpgextended.world.twilight.TwilightWorld w : com.divinerpgextended.world.twilight.TwilightWorld.GROVES) {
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
