package com.divinerpgextended.world;

import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.divinerpgextended.arcana.FurnaceRoles;
import com.divinerpgextended.boss.TorchWards;
import com.divinerpgextended.compat.DivineFeatures;
import com.divinerpgextended.core.Steps;
import com.divinerpgextended.world.twilight.WorldGenNests;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The add-on's rules for the world itself: worlds and chunks loading and unloading, note blocks; {@link Generation} - map generators and
 * population (Forge posts those on its terrain bus). Within one event the steps go top to bottom, in the order they were registered.
 */
public class WorldRules {

    @SubscribeEvent
    public void worldLoad(WorldEvent.Load e) {
        PopulationResend.Installer.onLoad(e);
    }

    /**
     * A world unloads: the rules forget what they keep about its entities and places, otherwise they would hold it in memory (and its
     * dimension's next world would find stale entries). A client world - the client's own caches (ClientProxy).
     */
    @SubscribeEvent
    public void worldUnload(WorldEvent.Unload e) {
        if (e.world.isRemote) {
            com.divinerpgextended.DivineRPGExtended.proxy.worldUnloadClient(e);
            return;
        }
        com.divinerpgextended.perk.RangedRoles.onWorldUnload(e);
        com.divinerpgextended.perk.EarlyWeapons.onWorldUnload(e);
        com.divinerpgextended.perk.EnderGear.onWorldUnload(e);
        com.divinerpgextended.perk.MeleeRoles.onWorldUnload(e);
        com.divinerpgextended.magic.ArcaneHoming.onWorldUnload(e);
        com.divinerpgextended.magic.AnchorSummons.onWorldUnload(e);
        com.divinerpgextended.boss.AyeracoHorde.onWorldUnload(e);
        com.divinerpgextended.boss.WatcherHunt.onWorldUnload(e);
        FurnaceRoles.onWorldUnload(e);
    }

    @SubscribeEvent
    public void chunkLoad(ChunkEvent.Load e) {
        ChunkScan.onLoad(e); // one pass: torches (TorchWards), old Apalachia rails (BlockSkyRail.Adopt), Dream Water (DreamWaterWorlds)
        FurnaceRoles.onChunkLoad(e); // the chunk's tile entities: Divine furnaces
    }

    @SubscribeEvent
    public void chunkUnload(ChunkEvent.Unload e) {
        TorchWards.onChunkUnload(e);
        FurnaceRoles.onChunkUnload(e);
    }

    @SubscribeEvent
    public void chunkData(ChunkDataEvent.Load e) {
        SkyRepair.onLoad(e);
        ChunkScan.onData(e);
    }

    @SubscribeEvent
    public void chunkSave(ChunkDataEvent.Save e) {
        ChunkScan.onSave(e);
    }

    @SubscribeEvent
    public void noteBlock(NoteBlockEvent.Play e) {
        Steps.run(e, NoteInstruments::onPlay);
    }

    /** A chunk provider starts populating a chunk (vanilla, Divine's Mortum - Vethea 1.4.1.5 posts only Post - and Divine builds that post it everywhere). */
    @SubscribeEvent
    public void populatePre(PopulateChunkEvent.Pre e) {
        DivineFeatures.onPopulatePre(e); // which worlds' providers post the population events (logged at their first new chunk)
        PopulationResend.onPre(e);
    }

    @SubscribeEvent
    public void populatePost(PopulateChunkEvent.Post e) {
        PopulationResend.onPost(e);
    }

    /** On MinecraftForge.TERRAIN_GEN_BUS. */
    public static class Generation {

        @SubscribeEvent
        public void mapGen(InitMapGenEvent e) {
            ScatterGen.Init.onInit(e);
            VanillaClearance.onInit(e);
        }

        @SubscribeEvent
        public void populate(PopulateChunkEvent.Populate e) {
            VanillaClearance.onPopulate(e);
            WorldGenThrone.Guard.onPopulate(e);
        }

        @SubscribeEvent
        public void decorate(DecorateBiomeEvent.Decorate e) {
            WorldGenThrone.Guard.onDecorate(e);
            WorldGenNests.TempleGuard.onDecorate(e);
        }
    }
}
