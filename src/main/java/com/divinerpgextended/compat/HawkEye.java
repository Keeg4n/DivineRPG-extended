package com.divinerpgextended.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.divinerpgextended.DivineRPGExtended;

/**
 * HawkEye (a Bukkit log plugin on a hybrid server) for the audit ({@link com.divinerpgextended.audit.Audit}): an OTHER-type entry with the
 * action "DRE ...". Looked up once; without Bukkit or HawkEye it stays silent, and after a failed write it stops writing.
 */
public final class HawkEye {

    private static boolean tried, ok;
    private static Object plugin;
    private static Method add, getWorlds;
    private static Constructor<?> location;

    private HawkEye() {}

    private static void init() {
        tried = true;
        if (!Bukkit.present()) return; // an ordinary server or singleplayer
        try {
            Class<?> bukkit = Bukkit.type("org.bukkit.Bukkit");
            Object pm = bukkit.getMethod("getPluginManager").invoke(null);
            Object pl = pm.getClass().getMethod("getPlugin", String.class).invoke(pm, "HawkEye");
            if (pl == null || !(Boolean) pl.getClass().getMethod("isEnabled").invoke(pl)) return;
            ClassLoader cl = pl.getClass().getClassLoader();
            Class<?> api = Class.forName("uk.co.oliwali.HawkEye.util.HawkEyeAPI", true, cl);
            Class<?> loc = Class.forName("org.bukkit.Location", true, cl);
            add = api.getMethod("addCustomEntry", Class.forName("org.bukkit.plugin.java.JavaPlugin", true, cl), String.class,
                String.class, loc, String.class);
            location = loc.getConstructor(Class.forName("org.bukkit.World", true, cl), double.class, double.class, double.class);
            getWorlds = bukkit.getMethod("getWorlds");
            plugin = pl;
            ok = true;
            DivineRPGExtended.LOG.info("Audit: HawkEye found, addon actions are written to it (actions \"DRE ...\", type OTHER)");
        } catch (ClassNotFoundException e) {
            // no HawkEye classes - nothing to write to
        } catch (Throwable t) {
            DivineRPGExtended.LOG.warn("Audit: HawkEye is present, but connecting to its API failed", t);
        }
    }

    /** Bukkit world for a Forge world: on Cauldron/Thermos World has getWorld(), otherwise we look through getHandle(). */
    private static Object world(World w) throws Exception {
        try {
            Object o = w.getClass().getMethod("getWorld").invoke(w);
            if (o != null) return o;
        } catch (NoSuchMethodException ignored) {}
        for (Object bw : (List<?>) getWorlds.invoke(null)) {
            if (bw.getClass().getMethod("getHandle").invoke(bw) == w) return bw;
        }
        return null;
    }

    /** One entry for the player's action at his position. */
    public static void add(EntityPlayer p, String action, String data) {
        if (!tried) init();
        if (!ok) return;
        try {
            Object bw = world(p.worldObj);
            if (bw == null) return;
            Object loc = location.newInstance(bw, p.posX, p.posY, p.posZ);
            String d = data.length() > 200 ? data.substring(0, 200) : data;
            add.invoke(null, plugin, "DRE " + action, p.getCommandSenderName(), loc, d);
        } catch (Throwable t) {
            DivineRPGExtended.LOG.warn("Audit: writing to HawkEye failed", t);
            ok = false;
        }
    }
}
