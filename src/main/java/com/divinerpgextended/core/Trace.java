package com.divinerpgextended.core;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Notes of the add-on's mechanics for whoever traces them (/dredebug: chat and the debug CSV). Nothing listens by default, and then a note
 * costs one field read; /dredebug installs a {@link Sink} while somebody has it on. A message that takes work to build (numbers,
 * String.format) is built only when someone listens:
 *
 * <pre>
 * if (Trace.on(p)) Trace.note(p, "Boss damage x" + Math.pow(k, n));
 * </pre>
 *
 * A constant message needs no check: {@code Trace.note(p, "Blue Flame: fire does not hurt")}. Notes are taken on the server only.
 */
public final class Trace {

    /** Where the notes go while someone traces. */
    public interface Sink {

        /** A note about an entity (the player, his target, a boss): server thread, the entity is not null. */
        void note(Entity who, String text);
    }

    private static volatile Sink sink;

    private Trace() {}

    /** Puts the sink in (null - takes it out): /dredebug, while at least one player has it on. */
    public static void sink(Sink s) {
        sink = s;
    }

    /** Someone may take a note about this entity: only then is the message worth building. */
    public static boolean on(Entity who) {
        return sink != null && who != null && !who.worldObj.isRemote;
    }

    public static void note(Entity who, String text) {
        Sink s = sink;
        if (s != null && who != null && !who.worldObj.isRemote) s.note(who, text);
    }

    /** A note about a mob (a boss) for every player within r blocks of it. */
    public static void noteNear(Entity mob, double r, String text) {
        Sink s = sink;
        if (s == null || mob == null || mob.worldObj.isRemote) return;
        for (Object o : mob.worldObj.getEntitiesWithinAABB(EntityPlayer.class, mob.boundingBox.expand(r, r, r))) s.note((Entity) o, text);
    }
}
