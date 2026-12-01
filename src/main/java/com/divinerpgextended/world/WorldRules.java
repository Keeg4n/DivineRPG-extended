package com.divinerpgextended.world;

import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.divinerpgextended.boss.TorchWards;
import com.divinerpgextended.core.Steps;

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

    @SubscribeEvent
    public void chunkLoad(ChunkEvent.Load e) {
        ChunkScan.onLoad(e); // one pass: torches (TorchWards), old Apalachia rails (BlockSkyRail.Adopt), Dream Water (DreamWaterWorlds)
    }

    @SubscribeEvent
    public void chunkUnload(ChunkEvent.Unload e) {
        TorchWards.onChunkUnload(e);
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
        }
    }
}
