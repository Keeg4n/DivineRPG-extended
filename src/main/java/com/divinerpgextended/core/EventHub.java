package com.divinerpgextended.core;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;

/**
 * The only place where the add-on's event handlers are registered. {@link #forge} and {@link #fml} put the object on the same bus as
 * before; on top of that the object's methods marked {@link OnLivingUpdate} go to {@link LivingUpdates} (once per object, whichever bus
 * it is registered on). {@link #off} takes a handler that listens only for a while (/dredebug) off the buses again.
 */
public final class EventHub {

    private static final Set<Object> SCANNED = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());

    private EventHub() {}

    /** Register on the Forge bus (MinecraftForge.EVENT_BUS). */
    public static <T> T forge(T handler) {
        MinecraftForge.EVENT_BUS.register(handler);
        scan(handler);
        return handler;
    }

    /** Register on the FML bus (ticks, logins, input). */
    public static <T> T fml(T handler) {
        FMLCommonHandler.instance().bus().register(handler);
        scan(handler);
        return handler;
    }

    /**
     * Take the handler off both buses (a bus it is not on is skipped). Its {@link OnLivingUpdate} methods stay: such a handler must not
     * have them.
     */
    public static void off(Object handler) {
        MinecraftForge.EVENT_BUS.unregister(handler);
        FMLCommonHandler.instance().bus().unregister(handler);
    }

    /** Synchronized: the debug handlers are put on at run time, by the server thread and the client thread of one game. */
    /**
     * Startup check: every class with an {@link OnLivingUpdate} method (from FML's annotation table) must have been registered here,
     * otherwise its methods never run and nothing else would tell - an ERROR line names it.
     */
    public static void checkLivingUpdates(cpw.mods.fml.common.discovery.ASMDataTable asm) {
        Set<String> scanned = new java.util.HashSet<String>();
        synchronized (EventHub.class) {
            for (Object o : SCANNED) scanned.add(o.getClass().getName());
        }
        Set<String> missing = new java.util.TreeSet<String>();
        for (cpw.mods.fml.common.discovery.ASMDataTable.ASMData d : asm.getAll(OnLivingUpdate.class.getName())) {
            String c = d.getClassName().replace('/', '.');
            if (c.startsWith("com.divinerpgextended.") && !scanned.contains(c)) missing.add(c);
        }
        for (String c : missing)
            com.divinerpgextended.DivineRPGExtended.LOG.error("@OnLivingUpdate methods of {} never run: no instance of the class is registered with EventHub", c);
    }

    private static synchronized void scan(Object handler) {
        if (!SCANNED.add(handler)) return;
        for (Method m : handler.getClass().getMethods()) {
            OnLivingUpdate a = m.getAnnotation(OnLivingUpdate.class);
            if (a != null) LivingUpdates.add(handler, m, a);
        }
    }
}
