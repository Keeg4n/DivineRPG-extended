package com.divinerpgextended.progress;

import com.divinerpgextended.boss.Boss;

/**
 * The progression chain: the bosses in the order the add-on leads a player through them, with the Vethea gate before Lady Luna. Lord
 * Vatticus names the first milestone not passed yet; the inventory badge ({@link com.divinerpgextended.client.gui.MilestoneBadge}) shows the
 * last one passed. Only the order matters, nothing is saved by it: a milestone is passed by the killed-boss mask ({@link BossProgress}).
 */
public enum Milestone {

    CARCINUS(Boss.CARCINUS),
    SNOW_GLACON(Boss.SNOW_GLACON),
    LICH_KING(Boss.LICH_KING),
    ANCIENT_ENTITY(Boss.ANCIENT_ENTITY),
    WATCHER(Boss.WATCHER),
    EDEN(Boss.CADILLION_EDEN),
    WILDWOOD(Boss.CADILLION_WILDWOOD),
    APALACHIA(Boss.CADILLION_APALACHIA),
    SKYTHERN(Boss.CADILLION_SKYTHERN),
    TWILIGHT_DEMON(Boss.TWILIGHT_DEMON),
    KAROT(Boss.KAROT),
    /** The Spirit of the Universe bosses: Vethea is open ({@link ProgressSpawns#vetheaOpen}). */
    VETHEA(null),
    LADY_LUNA(Boss.LADY_LUNA);

    /** The boss whose victory passes the milestone; null for {@link #VETHEA}, which takes several. */
    public final Boss boss;

    Milestone(Boss boss) {
        this.boss = boss;
    }

    public boolean passed(int mask) {
        return boss != null ? (mask & boss.bit()) != 0 : ProgressSpawns.vetheaOpen(mask);
    }

    /** The last passed milestone of the chain, null before the first. An earlier one skipped (a boss summoned by someone else) does not lower it. */
    public static Milestone last(int mask) {
        Milestone last = null;
        for (Milestone m : values()) if (m.passed(mask)) last = m;
        return last;
    }

    /** The first milestone not passed yet, null when all are: what to do next. */
    public static Milestone next(int mask) {
        for (Milestone m : values()) if (!m.passed(mask)) return m;
        return null;
    }

    public String key() {
        return name().toLowerCase();
    }
}
