package com.divinerpgextended.setup;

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
import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.station.BlockWandererAnvil;
import com.divinerpgextended.station.TileWandererAnvil;
import com.divinerpgextended.world.twilight.TwilightCrafts;
import com.divinerpgextended.world.twilight.TwilightWorld;
import com.divinerpgextended.world.twilight.WorldWood;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Makes and registers the add-on's blocks, fluids and tile entities, once in preInit after the items (CommonProxy). The blocks are
 * held by registry/ModBlocks, which every feature reads; making them is here, so that ModBlocks needs none of the feature classes.
 */
public final class BlockRegistration {

    private static final int[] TORCH_COLOR = { 0xFFD23F, 0x7FC4E6, 0xFF4FD8, 0xA8DCFF, 0xE01010 }; // sparks for the emblems: sun, moon, rift, sky, blood

    private BlockRegistration() {}

    public static void register() {
        ModBlocks.wandererAnvil = new BlockWandererAnvil();
        GameRegistry.registerBlock(ModBlocks.wandererAnvil, "wandererAnvil");
        GameRegistry.registerTileEntity(TileWandererAnvil.class, "divinerpgextended:wandererAnvil");
        ModBlocks.carcinusAltar = new BlockBossAltar(BlockBossAltar.CARCINUS);
        GameRegistry.registerBlock(ModBlocks.carcinusAltar, "carcinusAltar");
        ModBlocks.glaconAltar = new BlockBossAltar(BlockBossAltar.SNOW_GLACON);
        GameRegistry.registerBlock(ModBlocks.glaconAltar, "glaconAltar");
        ModBlocks.lairSpawner = new BlockLairSpawner();
        GameRegistry.registerBlock(ModBlocks.lairSpawner, "lairSpawner");
        GameRegistry.registerTileEntity(BlockLairSpawner.Tile.class, "divinerpgextended:lairSpawner");
        ModBlocks.burrow = new BlockBurrow();
        GameRegistry.registerBlock(ModBlocks.burrow, "burrow");
        ModBlocks.bubbleCurtain = new BlockBubbleCurtain();
        GameRegistry.registerBlock(ModBlocks.bubbleCurtain, "bubbleCurtain");
        ModBlocks.carcinusHeart = new BlockCarcinusHeart();
        GameRegistry.registerBlock(ModBlocks.carcinusHeart, "carcinusHeart");
        GameRegistry.registerTileEntity(TileSkyRail.class, "divinerpgextended:skyRail");
        GameRegistry.registerTileEntity(BlockCarcinusHeart.Tile.class, "divinerpgextended:carcinusHeart");
        ModBlocks.sharkNest = new BlockSharkNest();
        GameRegistry.registerBlock(ModBlocks.sharkNest, "sharkNest");
        GameRegistry.registerTileEntity(BlockSharkNest.Tile.class, "divinerpgextended:sharkNest");
        ModBlocks.hearth = new BlockHearth();
        GameRegistry.registerBlock(ModBlocks.hearth, "hearth");
        ModBlocks.frostIce = new BlockFrostIce();
        GameRegistry.registerBlock(ModBlocks.frostIce, "frostIce");
        ModBlocks.brazier = new BlockBrazier();
        GameRegistry.registerBlock(ModBlocks.brazier, "brazier");
        ModBlocks.throneAltar = new BlockBossAltar(BlockBossAltar.THRONE);
        GameRegistry.registerBlock(ModBlocks.throneAltar, "throneAltar");
        // Rime Ore: deep in Iceika, in frozen stone. Mined with an iron pickaxe and better, smelts into a Rime Ingot
        ModBlocks.rimeOre = new BlockPlain(Material.rock, Block.soundTypePiston).setHardness(3.0F).setResistance(5.0F).setBlockName("dre.rimeOre")
            .setBlockTextureName("divinerpgextended:rimeOre");
        ModBlocks.rimeOre.setHarvestLevel("pickaxe", 2);
        GameRegistry.registerBlock(ModBlocks.rimeOre, "rimeOre");
        ModBlocks.tombAltar = new BlockBossAltar(BlockBossAltar.TOMB);
        GameRegistry.registerBlock(ModBlocks.tombAltar, "tombAltar");
        ModBlocks.nestAltar = new BlockBossAltar(BlockBossAltar.NEST);
        GameRegistry.registerBlock(ModBlocks.nestAltar, "nestAltar");
        ModBlocks.arenaAltar = new BlockArenaAltar();
        GameRegistry.registerBlock(ModBlocks.arenaAltar, "arenaAltar");
        ModBlocks.jungleOre = new BlockJungleOre();
        GameRegistry.registerBlock(ModBlocks.jungleOre, "jungleOre");
        ModBlocks.jungleAltar = new BlockBossAltar(BlockBossAltar.JUNGLE);
        GameRegistry.registerBlock(ModBlocks.jungleAltar, "jungleAltar");
        ModBlocks.ayeracoAltar = new BlockBossAltar(BlockBossAltar.AYERACO);
        GameRegistry.registerBlock(ModBlocks.ayeracoAltar, "ayeracoAltar");
        ModBlocks.trapFloor = new BlockTrapFloor();
        GameRegistry.registerBlock(ModBlocks.trapFloor, "trapFloor");
        for (TwilightWorld w : TwilightWorld.values()) {
            ModBlocks.worldTorch[w.ordinal()] = new BlockWorldTorch(w, TORCH_COLOR[w.ordinal()]);
            GameRegistry.registerBlock(ModBlocks.worldTorch[w.ordinal()], "worldTorch_" + w.key());
        }
        // twilight world lamps - a pair to Divine's Eden lamp (the same flickering frame, the world's color): full light, crafted as in Divine
        // (iron around a world shard); addon structures are lit with them instead of glowstone
        for (TwilightWorld w : TwilightWorld.values()) {
            if (w == TwilightWorld.EDEN) continue;
            ModBlocks.worldLamp[w.ordinal()] = new BlockPlain(Material.glass, Block.soundTypeGlass).setHardness(3.0F).setResistance(10.0F).setLightLevel(1.0F)
                .setBlockName("dre.worldLamp." + w.key()).setBlockTextureName("divinerpgextended:world_lamp_" + w.key());
            GameRegistry.registerBlock(ModBlocks.worldLamp[w.ordinal()], "worldLamp_" + w.key());
        }
        for (BlockVetheaPlanks.Wood w : BlockVetheaPlanks.Wood.values()) {
            ModBlocks.vetheaPlanks[w.ordinal()] = new BlockVetheaPlanks(w);
            GameRegistry.registerBlock(ModBlocks.vetheaPlanks[w.ordinal()], "vetheaPlanks_" + w.key());
            Blocks.fire.setFireInfo(ModBlocks.vetheaPlanks[w.ordinal()], 5, 20); // burn like planks (after registration - the id is needed)
            OreDictionary.registerOre("plankWood", ModBlocks.vetheaPlanks[w.ordinal()]);
            GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.vetheaPlanks[w.ordinal()], 4), w.log());
        }
        ModBlocks.skyRail = new BlockSkyRail();
        GameRegistry.registerBlock(ModBlocks.skyRail, "skyRail");
        ModBlocks.apalachiaRail = new BlockApalachiaRail();
        GameRegistry.registerBlock(ModBlocks.apalachiaRail, "apalachiaRail");
        ModBlocks.skyBoostRail = new BlockSkyBoostRail();
        GameRegistry.registerBlock(ModBlocks.skyBoostRail, "skyBoostRail");
        ModBlocks.letheFluid = new Fluid("dre_lethe").setLuminosity(4).setDensity(1100).setViscosity(1600);
        FluidRegistry.registerFluid(ModBlocks.letheFluid);
        ModBlocks.letheFluid = FluidRegistry.getFluid("dre_lethe");
        ModBlocks.lethe = new BlockLethe(ModBlocks.letheFluid, true); // since 0.99.111 the river flows like Lethe from a bucket (both blocks stay for old worlds)
        GameRegistry.registerBlock(ModBlocks.lethe, "lethe");
        if (ModBlocks.letheFluid.getBlock() == null) ModBlocks.letheFluid.setBlock(ModBlocks.lethe);
        ModBlocks.letheFlowing = new BlockLethe(standIn(ModBlocks.letheFluid), true); // from a bucket - it flows
        GameRegistry.registerBlock(ModBlocks.letheFlowing, "letheFlowing");
        ModItems.letheBucket = new ItemLetheBucket();
        GameRegistry.registerItem(ModItems.letheBucket, "letheBucket");
        FluidContainerRegistry.registerFluidContainer(ModBlocks.letheFluid, new ItemStack(ModItems.letheBucket),
            new ItemStack(Items.bucket));
        ModBlocks.netherTorch = new BlockWorldTorch(0xFF6A1A);
        GameRegistry.registerBlock(ModBlocks.netherTorch, "worldTorch_nether");
        for (int coal = 0; coal < 2; coal++) // coal or charcoal above a blaze rod (instead of a stick)
            GameRegistry.addRecipe(new ItemStack(ModBlocks.netherTorch, 4), "C", "B", 'C', new ItemStack(Items.coal, 1, coal),
                'B', Items.blaze_rod);
        // Iceika torches (ice shards on a frozen stick) and Vethea torches (gray pearl on a stick): 4 each
        ModBlocks.iceikaTorch = new BlockWorldTorch("iceika", 0x9FE0FF);
        GameRegistry.registerBlock(ModBlocks.iceikaTorch, "worldTorch_iceika");
        GameRegistry.addRecipe(new ItemStack(ModBlocks.iceikaTorch, 4), "C", "S", 'C', IceikaItems.iceShards, 'S',
            TwilightCrafts.stick(WorldWood.FROZEN));
        ModBlocks.vetheaTorch = new BlockWorldTorch("vethea", 0xB070FF);
        GameRegistry.registerBlock(ModBlocks.vetheaTorch, "worldTorch_vethea");
        GameRegistry.addRecipe(new ItemStack(ModBlocks.vetheaTorch, 4), "C", "S", 'C', VetheaItems.dirtyPearls, 'S',
            Items.stick);
        // arcane concentrate: the liquid of the Arcana fountain halls
        ModBlocks.arcaneFluid = new Fluid("dre_arcane").setLuminosity(9);
        FluidRegistry.registerFluid(ModBlocks.arcaneFluid);
        ModBlocks.arcaneFluid = FluidRegistry.getFluid("dre_arcane");
        ModBlocks.arcaneConcentrate = new BlockArcaneConcentrate(ModBlocks.arcaneFluid);
        GameRegistry.registerBlock(ModBlocks.arcaneConcentrate, "arcaneConcentrate");
        // Water Lure Torch: a water ingot above a water blaze rod, 1 piece; burns on arcanium
        ModBlocks.sofa = new BlockSofa();
        GameRegistry.registerBlock(ModBlocks.sofa, BlockSofa.ItemSofa.class, "sofa");
        GameRegistry.registerTileEntity(BlockSofa.TileSofa.class, "dreSofa");
        ModBlocks.lureTorch = new BlockLureTorch(false);
        GameRegistry.registerBlock(ModBlocks.lureTorch, "lureTorch");
        ModBlocks.lureTorchLit = new BlockLureTorch(true);
        GameRegistry.registerBlock(ModBlocks.lureTorchLit, "lureTorchLit");
        GameRegistry.registerTileEntity(BlockLureTorch.Tile.class, "dreLureTorch");
        // Arcane Brewing Stand (sold by Vatticus)
        ModBlocks.arcaneBrewer = new BlockArcaneBrewer();
        GameRegistry.registerBlock(ModBlocks.arcaneBrewer, "arcaneBrewer");
        GameRegistry.registerTileEntity(TileArcaneBrewer.class, "dreArcaneBrewer");
        GameRegistry.addRecipe(new ItemStack(ModBlocks.lureTorch), "I", "R", 'I', VanillaItemsOther.aquaticIngot, 'R',
            VanillaItemsOther.aquaticBlazeRod);
        ModBlocks.dreamCarrots = new DreamCrops.Carrot();
        GameRegistry.registerBlock(ModBlocks.dreamCarrots, "dreamCarrots");
        ModBlocks.dreamMelon = new DreamCrops.Melon();
        GameRegistry.registerBlock(ModBlocks.dreamMelon, "dreamMelon");
        ModBlocks.dreamMelonStem = new DreamCrops.Stem(ModBlocks.dreamMelon);
        GameRegistry.registerBlock(ModBlocks.dreamMelonStem, "dreamMelonStem");
        ModItems.dreamMelonSeeds = new ItemSeeds(ModBlocks.dreamMelonStem, Blocks.farmland).setUnlocalizedName("dre.dreamMelonSeeds")
            .setTextureName("divinerpgextended:dream_melon_seeds");
        GameRegistry.registerItem(ModItems.dreamMelonSeeds, "dreamMelonSeeds");
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.dreamMelonSeeds), VetheaItems.dreamMelon);
        GameRegistry.addRecipe(new ItemStack(ModBlocks.dreamMelon), "MMM", "MMM", "MMM", 'M', VetheaItems.dreamMelon);
        // dream water: density below zero - flows upward
        ModBlocks.dreamWaterFluid = new Fluid("dre_dreamwater").setLuminosity(6).setDensity(-1000).setViscosity(1000);
        FluidRegistry.registerFluid(ModBlocks.dreamWaterFluid);
        ModBlocks.dreamWaterFluid = FluidRegistry.getFluid("dre_dreamwater");
        ModBlocks.dreamWater = new BlockDreamWater(ModBlocks.dreamWaterFluid);
        GameRegistry.registerBlock(ModBlocks.dreamWater, "dreamWater");
        if (ModBlocks.dreamWaterFluid.getBlock() == null) ModBlocks.dreamWaterFluid.setBlock(ModBlocks.dreamWater);
        ModItems.dreamWaterBucket = new ItemBucket(ModBlocks.dreamWater).setContainerItem(Items.bucket).setMaxStackSize(1)
            .setUnlocalizedName("dre.dreamWaterBucket").setTextureName("divinerpgextended:dreamwater_bucket").setCreativeTab(DreTab.TAB);
        GameRegistry.registerItem(ModItems.dreamWaterBucket, "dreamWaterBucket");
        FluidContainerRegistry.registerFluidContainer(ModBlocks.dreamWaterFluid, new ItemStack(ModItems.dreamWaterBucket),
            new ItemStack(Items.bucket));
        ModBlocks.lockedChest = new BlockLockedChest();
        GameRegistry.registerBlock(ModBlocks.lockedChest, BlockLockedChest.ItemLockedChest.class, "lockedChest");
        GameRegistry.registerTileEntity(TileLockedChest.class, "divinerpgextended:lockedChest");
        ModBlocks.cloud = new BlockCloud();
        GameRegistry.registerBlock(ModBlocks.cloud, "cloud");
        ModBlocks.windTotem = new BlockWindTotem();
        GameRegistry.registerBlock(ModBlocks.windTotem, "windTotem");
        // gate stones: the portal frame to the next twilight world (the Eden Gate Stone - to Wildwood and so on), assembled from blocks of the
        // world's stones around the guardian heart that the Great Cadillion of that world drops
        for (TwilightWorld w : TwilightWorld.GROVES) {
            ModBlocks.gateStone[w.meta] = new BlockPlain(Material.rock, Block.soundTypeStone).setHardness(3.0F).setResistance(30.0F).setLightLevel(0.4F)
                .setBlockName("dre.gateStone." + w.key()).setBlockTextureName("divinerpgextended:gate_stone_" + w.key());
            GameRegistry.registerBlock(ModBlocks.gateStone[w.meta], "gateStone_" + w.key());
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
