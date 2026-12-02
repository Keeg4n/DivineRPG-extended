package com.divinerpgextended.world;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.IChunkProvider;

import org.junit.Test;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;

public class GeneratorsTest {

    /** A world that knows only its seed (FML's generateWorld asks the world for nothing else): made without running a constructor. */
    static final class SeedWorld extends World {

        long seed;

        private SeedWorld() {
            super(null, null, (WorldProvider) null, null, null);
        }

        static SeedWorld of(long seed) throws Exception {
            Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            SeedWorld w = (SeedWorld) ((sun.misc.Unsafe) f.get(null)).allocateInstance(SeedWorld.class);
            w.seed = seed;
            return w;
        }

        @Override
        public long getSeed() {
            return seed;
        }

        @Override
        protected IChunkProvider createChunkProvider() {
            return null;
        }

        @Override
        protected int func_152379_p() {
            return 0;
        }

        @Override
        public Entity getEntityByID(int id) {
            return null;
        }
    }

    /** Notes when it is called and the first numbers of the random it gets. */
    static final class Recorder implements IWorldGenerator {

        final String name;
        final List<String> calls;
        long[] got;

        Recorder(String name, List<String> calls) {
            this.name = name;
            this.calls = calls;
        }

        @Override
        public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider gen, IChunkProvider prov) {
            calls.add(name);
            got = new long[] { rand.nextLong(), rand.nextLong(), rand.nextLong() };
        }
    }

    /**
     * Generators of one weight run as one: in the listed order, and each gets the same random as when FML runs it as a generator of its own
     * (the reference is FML's own GameRegistry.generateWorld with the same three at distinct weights). The Carcinus lair rebuilds that
     * random later from the seed.
     */
    @Test
    public void inOrderRunsThePartsInOrderWithTheirFmlRandom() throws Exception {
        List<String> fmlCalls = new ArrayList<String>(), ownCalls = new ArrayList<String>();
        Recorder a = new Recorder("a", fmlCalls), b = new Recorder("b", fmlCalls), c = new Recorder("c", fmlCalls);
        GameRegistry.registerWorldGenerator(c, -1);
        GameRegistry.registerWorldGenerator(a, -3);
        GameRegistry.registerWorldGenerator(b, -2);
        Recorder a2 = new Recorder("a", ownCalls), b2 = new Recorder("b", ownCalls), c2 = new Recorder("c", ownCalls);
        Generators.InOrder all = new Generators.InOrder(a2, b2, c2);
        for (long seed : new long[] { 0L, 1L, -1L, 42L, Long.MIN_VALUE, 0x123456789ABCDEFL }) {
            for (int[] ch : new int[][] { { 0, 0 }, { 1, -1 }, { -30, 17 }, { 1875000, -1875000 } }) {
                fmlCalls.clear();
                ownCalls.clear();
                SeedWorld w = SeedWorld.of(seed);
                GameRegistry.generateWorld(ch[0], ch[1], w, null, null);
                all.generate(new Random(seed ^ 77), ch[0], ch[1], w, null, null); // the incoming state does not matter
                String at = "seed " + seed + " chunk " + ch[0] + "," + ch[1];
                assertEquals(at, Arrays.asList("a", "b", "c"), fmlCalls);
                assertEquals(at, fmlCalls, ownCalls);
                assertArrayEquals(at, a.got, a2.got);
                assertArrayEquals(at, b.got, b2.got);
                assertArrayEquals(at, c.got, c2.got);
                assertArrayEquals(at, a.got, c2.got); // the second and third start afresh too
                assertEquals(at, a.got[0], WorldGenLairs.populateRandom(seed, ch[0], ch[1]).nextLong());
            }
        }
    }
}
