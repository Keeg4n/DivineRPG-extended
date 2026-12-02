package com.divinerpgextended.world.gen.core;

/**
 * Small math the add-on's world generation shares: seeds of a region or chunk and the distance to the nearest pillar of a ring. The seed
 * mixes multiply the coordinates by vanilla's two constants; the three forms are the ones the structures were first placed with and stay
 * as they are, otherwise structures in existing worlds would move.
 */
public final class GenMath {

    private GenMath() {}

    /** World seed, coordinates and a salt mixed by XOR (most features and per-block hashes). */
    public static long seed(long world, long x, long z, long salt) {
        return world ^ x * 341873128712L ^ z * 132897987541L ^ salt;
    }

    /** The coordinates added, then mixed with the world seed and a salt by XOR (lairs, throne, nests). */
    public static long seedSum(long world, long x, long z, long salt) {
        return world ^ (x * 341873128712L + z * 132897987541L) ^ salt;
    }

    /** Everything added, like vanilla's World.setRandomSeed (scattered features). */
    public static long seedAdd(long world, long x, long z, long salt) {
        return x * 341873128712L + z * 132897987541L + world + salt;
    }

    /**
     * The seed FML's GameRegistry.generateWorld gives the random before each world generator of chunk (chunkX, chunkZ). Written as in FML:
     * "nextLong() >> 2 + 1L" is a shift by 3.
     */
    public static long fmlChunkSeed(long world, int chunkX, int chunkZ) {
        java.util.Random r = new java.util.Random(world);
        long xSeed = r.nextLong() >> 2 + 1L, zSeed = r.nextLong() >> 2 + 1L;
        return (xSeed * chunkX + zSeed * chunkZ) ^ world;
    }

    /** Distance from (dx, dz) to the nearest of count points evenly spaced on a ring of radius ring, starting at angle phase. */
    public static double ringDist(double dx, double dz, double ring, int count, double phase) {
        double a = Math.atan2(dz, dx) - phase, step = Math.PI * 2 / count;
        double k = Math.round(a / step);
        double ca = k * step + phase;
        double px = Math.cos(ca) * ring, pz = Math.sin(ca) * ring;
        return Math.sqrt((dx - px) * (dx - px) + (dz - pz) * (dz - pz));
    }
}
