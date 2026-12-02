package com.divinerpgextended.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.divinerpgextended.realm.Realm;

/**
 * Eden and Wildwood: when population of a new chunk puts blocks (lakes, flowers, ore, crowns) into a neighboring chunk that the
 * player already has, Minecraft sends them as a batch of single blocks, and the client recomputes the column's sky light for each -
 * for an island over the void this is a freeze of up to a second. Instead of the batch we send the chunk's changed sections whole (as
 * Minecraft itself does at 64+ changes): the client accepts them without recomputing for every block, and finishes the light spread out over time
 * ({@link com.divinerpgextended.client.render.TwilightRelight}). Ordinary changes (a player breaking and placing) - as before.
 */
public class PopulationResend implements IWorldAccess {

    private final WorldServer world;

    PopulationResend(WorldServer world) {
        this.world = world;
    }

    public static boolean applies(int dim) {
        return Realm.EDEN.is(dim) || Realm.WILDWOOD.is(dim);
    }

    /**
     * Populations of Eden and Wildwood chunks in progress, between Forge's PopulateChunkEvent.Pre and Post: only their blocks are resent
     * whole. DivineRPG 1.4.1.5's Eden and Wildwood providers post neither, so there nothing is marked and their population reaches the
     * players block by block, as in plain DivineRPG; a DivineRPG build whose providers post the events (like vanilla) gets the whole sections.
     */
    private static int populating;

    public static void onPre(PopulateChunkEvent.Pre e) {
        if (!e.world.isRemote && applies(e.world.provider.dimensionId)) populating++;
    }

    public static void onPost(PopulateChunkEvent.Post e) {
        if (!e.world.isRemote && applies(e.world.provider.dimensionId) && populating > 0) populating--;
    }

    public static class Installer {

        public static void onLoad(WorldEvent.Load e) {
            if (e.world instanceof WorldServer && applies(e.world.provider.dimensionId))
                e.world.addWorldAccess(new PopulationResend((WorldServer) e.world));
        }
    }

    @Override
    public void markBlockForUpdate(int x, int y, int z) {
        if (populating == 0) return;
        PlayerManager.PlayerInstance w = world.getPlayerManager().getOrCreateChunkWatcher(x >> 4, z >> 4, false);
        if (w == null) return; // the chunk is not loaded by anyone - nothing to send
        int n = w.numberOfTilesToUpdate;
        if (n > 0 && n < 64) w.numberOfTilesToUpdate = 64; // the sections are already marked by Minecraft - they go out whole
    }

    @Override
    public void markBlockForRenderUpdate(int x, int y, int z) {}

    @Override
    public void markBlockRangeForRenderUpdate(int a, int b, int c, int d, int e, int f) {}

    @Override
    public void playSound(String s, double x, double y, double z, float v, float p) {}

    @Override
    public void playSoundToNearExcept(EntityPlayer pl, String s, double x, double y, double z, float v, float p) {}

    @Override
    public void spawnParticle(String s, double x, double y, double z, double a, double b, double c) {}

    @Override
    public void onEntityCreate(Entity e) {}

    @Override
    public void onEntityDestroy(Entity e) {}

    @Override
    public void playRecord(String s, int x, int y, int z) {}

    @Override
    public void broadcastSound(int id, int x, int y, int z, int d) {}

    @Override
    public void playAuxSFX(EntityPlayer pl, int id, int x, int y, int z, int d) {}

    @Override
    public void destroyBlockPartially(int id, int x, int y, int z, int p) {}

    @Override
    public void onStaticEntitiesChanged() {}
}
