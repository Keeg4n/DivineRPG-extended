package com.divinerpgextended.asm.hooks;

import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import com.divinerpgextended.progress.ProgressSpawns;

/** Called from WorldServer.spawnRandomCreature ({@link SpawnTransformer}). */
public final class SpawnHooks {

    private SpawnHooks() {}

    /** Like ForgeEventFactory.getPotentialSpawns, but without kinds above the rank of nearby players. */
    public static List<BiomeGenBase.SpawnListEntry> potentialSpawns(WorldServer w, EnumCreatureType type, int x, int y, int z,
        List<BiomeGenBase.SpawnListEntry> list) {
        List<BiomeGenBase.SpawnListEntry> l = ForgeEventFactory.getPotentialSpawns(w, type, x, y, z, list);
        return ProgressSpawns.candidates(w, x, z, l);
    }

    /** Creatures at chunk generation (SpawnerAnimals.performWorldGenSpawning): without kinds above the rank of nearby players. */
    public static List<BiomeGenBase.SpawnListEntry> worldGenSpawns(List<BiomeGenBase.SpawnListEntry> list, World w, int x, int z) {
        return ProgressSpawns.candidates(w, x, z, list);
    }
}
