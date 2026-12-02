package com.divinerpgextended.nei;

import net.divinerpg.utils.blocks.ArcanaBlocks;
import net.divinerpg.utils.blocks.TwilightBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.divinerpgextended.DivineRPGExtended;
import com.divinerpgextended.Tags;
import com.divinerpgextended.registry.ModBlocks;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;

/**
 * NEI hookup (NEI finds the NEI*Config classes itself): fishing, crate and merchant tabs. Works on both classic
 * NEI (ChickenBones 1.0.5) and NEI from GTNH: everything classic lacks (catalysts, tab descriptions) lives in
 * {@link NeiGtnh}, this class is loaded only with NEI from GTNH.
 */
public class NEIDivineRPGExtendedConfig implements IConfigureNEI {

    static final String MOD = "DivineRPG Extended", MODID = "divinerpgextended";

    @Override
    public void loadConfig() {
        FishingHandler fishing = new FishingHandler();
        CrateHandler crates = new CrateHandler();
        TradeHandler trades = new TradeHandler();
        API.registerRecipeHandler(fishing);
        API.registerUsageHandler(fishing);
        API.registerRecipeHandler(crates);
        API.registerUsageHandler(crates);
        API.registerRecipeHandler(trades);
        API.registerUsageHandler(trades);
        InfusionHandler infusion = new InfusionHandler();
        API.registerRecipeHandler(infusion);
        API.registerUsageHandler(infusion);
        BrewingHandler brewing = new BrewingHandler();
        API.registerRecipeHandler(brewing);
        API.registerUsageHandler(brewing);
        AnvilHandler anvil = new AnvilHandler();
        API.registerRecipeHandler(anvil);
        API.registerUsageHandler(anvil);
        // service rail blocks (placed by rail items) and the removed Divine rails
        for (Block b : new Block[] { ModBlocks.skyRail,
            ModBlocks.apalachiaRail, ModBlocks.skyBoostRail,
            ModBlocks.letheFlowing, ModBlocks.dreamCarrots,
            ModBlocks.lureTorchLit,
            ModBlocks.dreamMelonStem,
            ModBlocks.lairSpawner, // the spawner inside lairs (the snow cave): built by the lair, not obtainable
            TwilightBlocks.apalachiaRails, ArcanaBlocks.arcaniteRails })
            if (b != null) API.hideItem(new ItemStack(b));
        try {
            NeiSort.install();
        } catch (Throwable t) {
            DivineRPGExtended.LOG.warn("NEI: addon item order not connected - " + t);
        }
        if (!Nei.gtnh()) return;
        try {
            NeiGtnh.setup(fishing, brewing);
        } catch (Throwable t) {
            DivineRPGExtended.LOG.warn("NEI: catalysts and tab descriptions not connected - " + t);
        }
    }

    @Override
    public String getName() {
        return MOD;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
