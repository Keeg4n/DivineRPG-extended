package com.divinerpgextended.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import com.divinerpgextended.compat.DivineFeatures;
import com.divinerpgextended.vethea.VetheaLakes;
import com.divinerpgextended.world.gen.core.GenMath;
import com.divinerpgextended.world.twilight.CloudIslands;
import com.divinerpgextended.world.twilight.Reliquaries;
import com.divinerpgextended.world.twilight.WorldGenNests;
import com.divinerpgextended.world.twilight.WorldGenTwilightFeatures;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The add-on's world generators with their weights, in one list. FML runs generators by weight, lower first (Divine's DivineWorldgen is 0),
 * but keeps generators of equal weight in the order of a HashSet of identity hashes, which changes from start to start. Generators that
 * share a weight are therefore registered as one generator that calls them in the listed order, each with the random FML would have
 * given it; the weight stays, so the place among Divine's and other mods' generators does not change.
 */
public final class Generators {

    private Generators() {}

    public static void register() {
        // first, before any generator of the add-on: whether this Divine world's provider posted the population events (logged once)
        // overworld lairs: Carcinus sites and the Snow Glacon igloo with its shaft, then jungle ore and the well under a jungle temple (they
        // do not meet: the igloo stands in a snow field, the temple in a jungle; jungle ore replaces only stone, the shaft writes none)
        add(50, DivineFeatures::onGenerate, new WorldGenLairs(), new WorldGenJungleLair());
        add(55, new WorldGenTomb());
        add(60, new WorldGenThrone());
        add(62, new WorldGenNests());
        add(64, new WorldGenTwilightFeatures());
        add(66, new Reliquaries.Ships()); // Skythern ships with the Skythern reliquary
        add(67, new CloudIslands()); // cloud islands with a pond (fishing in the clouds)
        add(70, new ArcanaDoors());
        // three worlds: Iceika ore and decor, Vethea lakes, Arcana fountain halls
        add(100, new IceikaDecor(), new VetheaLakes(), new ArcanaFountain());
        add(101, new IceikaXmasTree());
        add(110, new ArcanaChests()); // after the fountain halls: the hall rebuilds the room
        // on top of chunk population, after lakes and other things from other mods: the overworld lair domes, the Nether and End lairs
        add(99000, new LairDomes(), new WorldGenOuterLairs());
        add(100000, new WorldGenThrone.Seal()); // last, after the generators of other mods
    }

    private static void add(int weight, IWorldGenerator... parts) {
        GameRegistry.registerWorldGenerator(parts.length == 1 ? parts[0] : new InOrder(parts), weight);
    }

    /** Generators of one weight, called in a fixed order; each gets the random seeded as FML seeds it before every generator. */
    static final class InOrder implements IWorldGenerator {

        private final IWorldGenerator[] parts;

        InOrder(IWorldGenerator... parts) {
            this.parts = parts.clone();
        }

        @Override
        public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider gen, IChunkProvider prov) {
            long seed = GenMath.fmlChunkSeed(world.getSeed(), chunkX, chunkZ);
            for (IWorldGenerator g : parts) {
                rand.setSeed(seed);
                g.generate(rand, chunkX, chunkZ, world, gen, prov);
            }
        }
    }
}
