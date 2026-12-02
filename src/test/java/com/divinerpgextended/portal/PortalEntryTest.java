package com.divinerpgextended.portal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * PortalEntry against a model of a player's server tick: the tick start (the add-on's check), the portal pause countdown, the tick end (the
 * add-on's hold), then the movement packet that may touch a portal (DivineRPG's BlockModPortal: renew a running pause to 10, send at zero).
 * Distances: 0 - inside the portal, 1 - within a block of it, 2 and more - farther.
 */
public class PortalEntryTest {

    /** The tick on which a player is sent and by whom; -1 - never. */
    static final class Run {

        int divineAt = -1, addonAt = -1;
    }

    /**
     * Walk the path (the distance at the start of each tick; the movement packet of tick i takes the player to path[i + 1]), from the pause
     * given. addon - with PortalEntry, otherwise DivineRPG alone.
     */
    static Run run(int[] path, int pause, boolean addon) {
        Run r = new Run();
        boolean armed = false;
        for (int i = 0; i < path.length; i++) {
            int d = path[i];
            if (addon && PortalEntry.enters(d == 0, armed, pause)) {
                r.addonAt = i;
                return r;
            }
            if (pause > 0) pause--;
            if (addon && PortalEntry.watches(armed, pause)) {
                armed = d <= 1;
                if (armed) pause = PortalEntry.hold(pause);
            }
            int next = i + 1 < path.length ? path[i + 1] : d;
            if (next == 0) {
                if (pause > 0) pause = PortalEntry.COOLDOWN;
                else {
                    r.divineAt = i;
                    return r;
                }
            }
        }
        return r;
    }

    static int[] path(int... d) {
        return d;
    }

    /** The add-on sends exactly the players DivineRPG would send, one tick later, and DivineRPG itself never does. */
    static void sameAsDivine(int[] path, int pause) {
        Run divine = run(path, pause, false), addon = run(path, pause, true);
        assertEquals("DivineRPG must not send with the add-on", -1, addon.divineAt);
        if (divine.divineAt < 0) assertEquals(-1, addon.addonAt);
        else assertEquals(divine.divineAt + 1, addon.addonAt);
    }

    @Test
    public void walkingIn() {
        sameAsDivine(path(6, 5, 4, 3, 2, 1, 1, 0, 0, 0), 0);
        sameAsDivine(path(3, 2, 1, 0, 0), 0);
        sameAsDivine(path(1, 0, 0), 0);
        assertTrue(run(path(3, 2, 1, 0, 0), 0, true).addonAt > 0);
    }

    /** Arrived inside the paired portal: neither sends back while the player stays, the pause renewed by every touch. */
    @Test
    public void arrivalDoesNotBounce() {
        int[] stay = new int[100];
        sameAsDivine(stay, PortalEntry.COOLDOWN);
        assertEquals(-1, run(stay, PortalEntry.COOLDOWN, true).addonAt);
    }

    /**
     * Out of the portal for k ticks (next to it or farther, walking back through the block next to it) and back in: sent only once the
     * pause ran out, as by DivineRPG.
     */
    @Test
    public void stepOutAndBack() {
        for (int far = 1; far <= 3; far++) {
            for (int k = 0; k <= 25; k++) {
                int back = far > 1 ? 1 : 0;
                int[] p = new int[5 + k + back + 5];
                for (int i = 5; i < 5 + k; i++) p[i] = far;
                if (back > 0) p[5 + k] = 1;
                sameAsDivine(p, PortalEntry.COOLDOWN);
            }
        }
    }

    /** Standing next to a portal with the pause held for long does not send anyone, and leaving drops the hold. */
    @Test
    public void standingNextToIt() {
        int[] p = new int[60];
        for (int i = 0; i < p.length; i++) p[i] = i < 40 ? 1 : 2;
        sameAsDivine(p, 0);
        assertEquals(-1, run(p, 0, true).addonAt);
    }

    /** The documented limit: a single packet that carries the player more than a block into the portal reaches DivineRPG first. */
    @Test
    public void fasterThanTheHold() {
        Run r = run(path(4, 2, 0, 0), 0, true);
        assertEquals(1, r.divineAt);
    }
}
