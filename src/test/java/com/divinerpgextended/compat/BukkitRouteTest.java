package com.divinerpgextended.compat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.divinerpgextended.compat.Bukkit.Route;

/** Which way the claim checks reach Bukkit, and the startup line that says so. */
public class BukkitRouteTest {

    @Test
    public void theRouteFollowsBukkitThenTheLibrary() {
        assertEquals(Route.NONE, Route.of(false, false));
        // the library without the Bukkit API (a client, plain Forge): nothing to ask, the library is never called
        assertEquals(Route.NONE, Route.of(false, true));
        assertEquals(Route.LIBRARY, Route.of(true, true));
        assertEquals(Route.REFLECTION, Route.of(true, false));
    }

    @Test
    public void startupLines() {
        assertEquals("Claims: via BukkitEventsLib (trial block place, block break, hit and teleport events); the WorldGuard pvp flag and "
            + "HawkEye by reflection", Route.LIBRARY.line());
        assertEquals("Claims: via reflection (trial block place, block break, hit and teleport events, the WorldGuard pvp flag, HawkEye) - "
            + "BukkitEventsLib is not installed, it is recommended (github.com/RedServer/BukkitEventsLib, branch mc-1.7.10)",
            Route.REFLECTION.line());
        assertEquals("Claims: no Bukkit (plain Forge or a client) - Forge's own trial events, fast teleports are not checked",
            Route.NONE.line());
    }
}
