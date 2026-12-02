package com.divinerpgextended.fishing;

import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.divinerpgextended.block.BlockArcaneConcentrate;
import com.divinerpgextended.realm.Realm;
import com.divinerpgextended.registry.ModBlocks;
import com.divinerpgextended.world.Biomes;
import com.divinerpgextended.world.twilight.TwilightWorld;

/** Where we fish: the catch and crates depend on the dimension, biome, depth and liquid. */
public enum Zone {

    OCEAN, FRESH, SNOW, ICEIKA, JUNGLE, DESERT, CAVE, HELL, ARCANA, EDEN, WILDWOOD, APALACHIA, SKYTHERN, MORTUM, DREAM,
    /** A pond on a Skythern cloud island (new zones - only at the end: the zone number is the crate meta). */
    CLOUD;

    /** Twilight dimension (golden fish, dimension gear in crates). */
    public boolean twilight() {
        return this == EDEN || this == WILDWOOD || this == APALACHIA || this == SKYTHERN || this == MORTUM || this == CLOUD;
    }

    /** The zone's dimension for gear in crates (clouds - Skythern) or null. */
    public TwilightWorld world() {
        switch (this) {
            case EDEN: return TwilightWorld.EDEN;
            case WILDWOOD: return TwilightWorld.WILDWOOD;
            case APALACHIA: return TwilightWorld.APALACHIA;
            case SKYTHERN: case CLOUD: return TwilightWorld.SKYTHERN;
            case MORTUM: return TwilightWorld.MORTUM;
            default: return null;
        }
    }

    /** Water in a cloud island pond: under the bobber or at the sides of the pond - clouds. */
    public static boolean cloudPond(World w, int x, int y, int z) {
        Block cloud = ModBlocks.cloud;
        int n = 0;
        for (int dy = -3; dy <= 0; dy++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
            if (w.getBlock(x + dx, y + dy, z + dz) == cloud && ++n >= 4) return true;
        return false;
    }

    public String key() {
        return name().toLowerCase();
    }

    public static Zone at(World w, double px, double py, double pz, boolean lava) {
        if (lava) return HELL;
        int d = w.provider.dimensionId;
        if (Realm.NETHER.is(d)) return HELL;
        if (Realm.ICEIKA.is(d)) return ICEIKA;
        // Arcana fish only in arcane concentrate (fountain halls), wherever it is; the rest of Arcana's water is fresh
        if (BlockArcaneConcentrate.at(w, px, py, pz) || BlockArcaneConcentrate.at(w, px, py - 0.5, pz)) return ARCANA;
        if (Realm.ARCANA.is(d)) return FRESH;
        if (Realm.EDEN.is(d)) return EDEN;
        if (Realm.WILDWOOD.is(d)) return WILDWOOD;
        if (Realm.APALACHIA.is(d)) return APALACHIA;
        if (Realm.SKYTHERN.is(d))
            return cloudPond(w, MathHelper.floor_double(px), MathHelper.floor_double(py), MathHelper.floor_double(pz)) ? CLOUD : SKYTHERN;
        if (Realm.MORTUM.is(d)) return MORTUM;
        if (Realm.VETHEA.is(d)) return DREAM;
        int x = MathHelper.floor_double(px), y = MathHelper.floor_double(py), z = MathHelper.floor_double(pz);
        if (y < 48 && !w.canBlockSeeTheSky(x, y + 1, z)) return CAVE;
        BiomeGenBase b = w.getBiomeGenForCoords(x, z);
        if (b == null) return FRESH;
        if (Biomes.ocean(b) || Biomes.beach(b)) return OCEAN;
        if (b.getEnableSnow() || BiomeDictionary.isBiomeOfType(b, BiomeDictionary.Type.SNOWY)) return SNOW;
        if (BiomeDictionary.isBiomeOfType(b, BiomeDictionary.Type.JUNGLE)) return JUNGLE;
        if (BiomeDictionary.isBiomeOfType(b, BiomeDictionary.Type.SANDY) && !BiomeDictionary.isBiomeOfType(b,
            BiomeDictionary.Type.BEACH)) return DESERT;
        return FRESH;
    }
}
