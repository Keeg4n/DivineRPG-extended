package com.divinerpgextended.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import com.divinerpgextended.DivineRPGExtended;

import cpw.mods.fml.common.Loader;

/**
 * Bukkit on a hybrid server (Cauldron, Thermos, KCauldron, Crucible): the add-on builds and runs without it. {@link #present} tells a
 * hybrid server from plain Forge once; the region and claim plugins (WorldGuard, GriefPrevention...) are asked about one action at a time
 * with a trial Bukkit event (block place, block break, a hit, a teleport). The {@link Route} is chosen once: RedServer's BukkitEventsLib
 * when it is installed ({@link BukkitEventsLib}, the only class that names the library or the Bukkit API, loaded only on that route),
 * otherwise the add-on's own reflection below. The WorldGuard pvp flag and {@link HawkEye} are plugin APIs the library does not cover:
 * reflection on both routes. A question either answers or throws, and the caller decides what an action it cannot check means: the
 * claim checks ({@link com.divinerpgextended.claims.Protection}, {@link com.divinerpgextended.claims.TeleportGuard}) refuse it, the audit
 * ({@link HawkEye}) stops writing to the plugin.
 */
public final class Bukkit {

    /** The mod id of RedServer's BukkitEventsLib (theandrey.bukkit.event.ModMain.MOD_ID). */
    public static final String EVENTS_LIB = "BukkitEventsLib";

    /** How the add-on reaches Bukkit. */
    public enum Route {
        /** Plain Forge or a client: nothing to ask, Protection posts Forge's own trial events, teleports pass. */
        NONE("no Bukkit (plain Forge or a client) - Forge's own trial events, fast teleports are not checked"),
        /** A hybrid server with BukkitEventsLib: its calls ({@link BukkitEventsLib}). */
        LIBRARY("via BukkitEventsLib (trial block place, block break, hit and teleport events); the WorldGuard pvp flag and HawkEye by "
            + "reflection"),
        /** A hybrid server without the library: the add-on's own reflection. */
        REFLECTION("via reflection (trial block place, block break, hit and teleport events, the WorldGuard pvp flag, HawkEye) - "
            + EVENTS_LIB + " is not installed, it is recommended (github.com/RedServer/BukkitEventsLib, branch mc-1.7.10)");

        private final String what;

        Route(String what) {
            this.what = what;
        }

        /** The route for a server with ({@code bukkit}) or without the Bukkit API and with or without the library. */
        static Route of(boolean bukkit, boolean library) {
            return !bukkit ? NONE : library ? LIBRARY : REFLECTION;
        }

        /** The startup line. */
        String line() {
            return "Claims: " + what;
        }
    }

    private static final ClassLoader LOADER = Bukkit.class.getClassLoader();
    /** null - not looked up yet, FALSE - plain Forge, TRUE - the Bukkit API is there. */
    private static Boolean present;
    private static Route route;
    private static Object pluginManager;
    private static Method callEvent, bukkitEntity;

    private Bukkit() {}

    /** The route (chosen once: the Bukkit API on the class path, the library among the loaded mods). */
    public static synchronized Route route() {
        if (route == null) route = Route.of(present(), Loader.isModLoaded(EVENTS_LIB));
        return route;
    }

    /** Once in postInit: which route the claim checks take. Without the library on a hybrid server this is a warning. */
    public static void logRoute() {
        Route r = route();
        if (r == Route.REFLECTION) DivineRPGExtended.LOG.warn(r.line());
        else DivineRPGExtended.LOG.info(r.line());
    }

    private static boolean library() {
        return route() == Route.LIBRARY;
    }

    /** A hybrid server: the Bukkit API is on the class path (looked up once). */
    public static synchronized boolean present() {
        if (present == null) {
            try {
                Class.forName("org.bukkit.Bukkit", false, LOADER);
                present = Boolean.TRUE;
            } catch (ClassNotFoundException e) {
                present = Boolean.FALSE;
            } catch (Throwable t) {
                present = Boolean.TRUE; // there, but broken: the checks fail and refuse
            }
        }
        return present;
    }

    /** A class of the Bukkit API: the add-on's class loader sees it on a hybrid server. */
    static Class<?> type(String name) throws ClassNotFoundException {
        return Class.forName(name, false, LOADER);
    }

    /** Bukkit's plugin manager (kept once the server has given one). */
    static synchronized Object pluginManager() throws Exception {
        if (pluginManager == null) pluginManager = type("org.bukkit.Bukkit").getMethod("getPluginManager").invoke(null);
        return pluginManager;
    }

    private static synchronized Method callEvent() throws Exception {
        if (callEvent == null) callEvent = type("org.bukkit.plugin.PluginManager").getMethod("callEvent", type("org.bukkit.event.Event"));
        return callEvent;
    }

    private static synchronized Method bukkitEntity() throws Exception {
        if (bukkitEntity == null) bukkitEntity = Entity.class.getMethod("getBukkitEntity");
        return bukkitEntity;
    }

    /** Posts a Bukkit event to the plugins. */
    static void call(Object event) throws Exception {
        callEvent().invoke(pluginManager(), event);
    }

    static boolean cancelled(Object event) throws Exception {
        return (Boolean) event.getClass().getMethod("isCancelled").invoke(event);
    }

    /** The Bukkit side of an entity (the hybrid core adds Entity.getBukkitEntity). */
    static Object entity(Entity e) throws Exception {
        return bukkitEntity().invoke(e);
    }

    // ---------------------------------------------------------------- claims: trial place, break and hit, the WorldGuard pvp flag

    private static boolean claimsChecked, claims;
    private static Method bukkitWorld;
    private static Object damageCause;
    private static Class<?> locationClass, damageEventClass, entityClass;

    private static boolean placeChecked;
    private static Constructor<?> placeEvent, breakEvent;
    private static Method getBlockAt, getState, getRelative, itemInHand;
    private static Object faceDown;

    private static boolean wgChecked;
    private static Method wgQuery, wgManager, wgRegions, wgAllows;
    private static Object pvpFlag, deny, wgQuerySource;

    /**
     * The claim checks can be asked: a hybrid server with the library, or one whose Bukkit side answers to reflection (looked up once).
     * Otherwise only the Forge checks remain ({@link com.divinerpgextended.claims.Protection}).
     */
    public static synchronized boolean claims() {
        if (claimsChecked) return claims;
        claimsChecked = true;
        if (!present()) return false;
        if (library()) return claims = true; // a library call that throws is refused by the caller
        try {
            bukkitWorld = World.class.getMethod("getWorld");
            bukkitEntity();
            locationClass = type("org.bukkit.Location");
            entityClass = type("org.bukkit.entity.Entity");
            damageEventClass = type("org.bukkit.event.entity.EntityDamageByEntityEvent");
            Class<?> cause = type("org.bukkit.event.entity.EntityDamageEvent$DamageCause");
            damageCause = cause.getField("ENTITY_ATTACK").get(null);
            Object pm = pluginManager();
            callEvent();
            claims = pm != null;
        } catch (Throwable t) {
            claims = false;
        }
        return claims;
    }

    /**
     * A trial Bukkit block place event at the point (the block is not placed): false - a plugin cancelled it or forbade building. On the
     * reflection route, once it fails, it keeps failing (the caller refuses).
     */
    public static boolean place(EntityPlayer p, int x, int y, int z) throws Exception {
        if (library()) return BukkitEventsLib.place(p, x, y, z);
        try {
            if (!placeChecked) {
                placeChecked = true;
                Class<?> bb = type("org.bukkit.block.Block"), face = type("org.bukkit.block.BlockFace");
                getBlockAt = type("org.bukkit.World").getMethod("getBlockAt", int.class, int.class, int.class);
                getState = bb.getMethod("getState");
                getRelative = bb.getMethod("getRelative", face);
                faceDown = face.getField("DOWN").get(null);
                itemInHand = type("org.bukkit.entity.HumanEntity").getMethod("getItemInHand");
                placeEvent = type("org.bukkit.event.block.BlockPlaceEvent").getConstructor(bb, type("org.bukkit.block.BlockState"), bb,
                    type("org.bukkit.inventory.ItemStack"), type("org.bukkit.entity.Player"), boolean.class);
            }
            if (placeEvent == null) throw new IllegalStateException("the block place check failed before");
            Object world = bukkitWorld.invoke(p.worldObj), block = getBlockAt.invoke(world, x, y, z), player = entity(p);
            Object ev = placeEvent.newInstance(block, getState.invoke(block), getRelative.invoke(block, faceDown), itemInHand.invoke(player), player, true);
            call(ev);
            if (cancelled(ev)) return false;
            return (Boolean) ev.getClass().getMethod("canBuild").invoke(ev); // some plugins forbid through setBuild(false)
        } catch (Throwable t) {
            placeEvent = null;
            throw t;
        }
    }

    /** A trial Bukkit block break event at the point (the block stays): false - a plugin cancelled it. */
    public static boolean breakBlock(EntityPlayer p, int x, int y, int z) throws Exception {
        if (library()) return BukkitEventsLib.breakBlock(p, x, y, z);
        if (breakEvent == null) {
            breakEvent = type("org.bukkit.event.block.BlockBreakEvent").getConstructor(type("org.bukkit.block.Block"), type("org.bukkit.entity.Player"));
            if (getBlockAt == null) getBlockAt = type("org.bukkit.World").getMethod("getBlockAt", int.class, int.class, int.class);
        }
        Object world = bukkitWorld.invoke(p.worldObj), block = getBlockAt.invoke(world, x, y, z), player = entity(p);
        Object ev = breakEvent.newInstance(block, player);
        call(ev);
        return !cancelled(ev);
    }

    /** WorldGuard pvp flag at the creature's position: deny. The plugin's API by reflection; the Bukkit world from the route. */
    public static boolean noPvpAt(Entity e) throws Exception {
        if (!wgChecked) worldGuard();
        if (pvpFlag == null) return false;
        Object world = library() ? BukkitEventsLib.world(e.worldObj) : bukkitWorld.invoke(e.worldObj);
        Object loc = locationClass.getConstructor(type("org.bukkit.World"), double.class, double.class, double.class)
            .newInstance(world, e.posX, e.posY, e.posZ);
        if (wgQuery != null) { // WorldGuard 6: RegionQuery.queryState(location, null, PVP)
            Object arr = java.lang.reflect.Array.newInstance(wgQuery.getParameterTypes()[2].getComponentType(), 1);
            java.lang.reflect.Array.set(arr, 0, pvpFlag);
            return wgQuery.invoke(wgQuerySource, loc, null, arr) == deny;
        }
        Object manager = wgManager.invoke(null, world); // WorldGuard 5
        return manager != null && !(Boolean) wgAllows.invoke(wgRegions.invoke(manager, loc), pvpFlag);
    }

    /** A trial hit with no damage: region plugins (WorldGuard, GriefPrevention...) cancel it. */
    public static boolean hitCancelled(Entity attacker, Entity victim) throws Exception {
        if (library()) return BukkitEventsLib.hitCancelled(attacker, victim);
        Object ev = damageEventClass.getConstructor(entityClass, entityClass, damageCause.getClass(), double.class)
            .newInstance(entity(attacker), entity(victim), damageCause, 0.0D);
        call(ev);
        return cancelled(ev);
    }

    /** WorldGuard pvp flag: we take the plugin classes with its class loader. */
    private static synchronized void worldGuard() {
        if (wgChecked) return;
        try {
            // plugin classes are visible only to its class loader: Class.forName from the mod does not find them
            Object pm = pluginManager();
            Object plugin = pm.getClass().getMethod("getPlugin", String.class).invoke(pm, "WorldGuard");
            if (plugin == null) { // without WorldGuard - only Bukkit trial events; at server start the plugin may not be loaded yet
                MinecraftServer srv = MinecraftServer.getServer();
                if (srv == null || srv.getTickCounter() > 600) wgChecked = true;
                return;
            }
            wgChecked = true;
            if (locationClass == null) locationClass = type("org.bukkit.Location"); // the library route skips the reflective lookups
            ClassLoader cl = plugin.getClass().getClassLoader();
            Class<?> wg = Class.forName("com.sk89q.worldguard.bukkit.WGBukkit", true, cl);
            pvpFlag = Class.forName("com.sk89q.worldguard.protection.flags.DefaultFlag", true, cl).getField("PVP").get(null);
            Class<?> sf = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag", true, cl);
            try {
                Object container = plugin.getClass().getMethod("getRegionContainer").invoke(plugin);
                wgQuerySource = container.getClass().getMethod("createQuery").invoke(container);
                wgQuery = wgQuerySource.getClass().getMethod("queryState", locationClass,
                    Class.forName("com.sk89q.worldguard.protection.association.RegionAssociable", true, cl), java.lang.reflect.Array.newInstance(sf, 0).getClass());
                deny = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag$State", true, cl).getField("DENY").get(null);
            } catch (Throwable old) {
                wgQuery = null;
                wgManager = wg.getMethod("getRegionManager", type("org.bukkit.World"));
                wgRegions = wgManager.getReturnType().getMethod("getApplicableRegions", locationClass);
                wgAllows = wgRegions.getReturnType().getMethod("allows", sf);
            }
            DivineRPGExtended.LOG.info("Claims: weapon effects are checked against the WorldGuard pvp flag");
        } catch (Throwable t) {
            wgChecked = true;
            pvpFlag = null;
            DivineRPGExtended.LOG.warn("Claims: WorldGuard pvp flag cannot be read, Bukkit probe events remain", t);
        }
    }

    // ---------------------------------------------------------------- teleports

    private static boolean teleportReady;
    private static Method playerWorld, playerLocation;
    private static Constructor<?> location, teleportEvent;
    private static Object enderPearl;

    /** The teleport event's classes: looked up again at each teleport until found (a failure refuses only that teleport). */
    private static synchronized void teleports() throws Exception {
        if (teleportReady) return;
        Class<?> world = type("org.bukkit.World");
        Class<?> player = type("org.bukkit.entity.Player");
        Class<?> loc = type("org.bukkit.Location");
        Class<?> causeCls = type("org.bukkit.event.player.PlayerTeleportEvent$TeleportCause");
        Class<?> ev = type("org.bukkit.event.player.PlayerTeleportEvent");
        bukkitEntity();
        playerWorld = player.getMethod("getWorld");
        playerLocation = player.getMethod("getLocation");
        callEvent();
        location = loc.getConstructor(world, double.class, double.class, double.class, float.class, float.class);
        teleportEvent = ev.getConstructor(player, loc, loc, causeCls);
        enderPearl = null;
        for (Object c : causeCls.getEnumConstants()) if ("ENDER_PEARL".equals(c.toString())) enderPearl = c;
        if (enderPearl == null) throw new NoSuchFieldException("PlayerTeleportEvent.TeleportCause.ENDER_PEARL");
        teleportReady = true;
    }

    /**
     * The regular Bukkit teleport event with cause ENDER_PEARL from the player's place to (x, y, z): false - a region plugin cancelled it.
     */
    public static boolean teleport(EntityPlayerMP p, double x, double y, double z) throws Exception {
        if (library()) return BukkitEventsLib.teleport(p, x, y, z);
        teleports();
        Object bp = entity(p);
        Object to = location.newInstance(playerWorld.invoke(bp), x, y, z, p.rotationYaw, p.rotationPitch);
        Object e = teleportEvent.newInstance(bp, playerLocation.invoke(bp), to, enderPearl);
        call(e);
        return !cancelled(e);
    }
}
