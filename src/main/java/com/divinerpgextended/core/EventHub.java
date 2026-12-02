package com.divinerpgextended.core;

import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;

/**
 * The only place where the add-on's event handlers are registered: {@link #forge} and {@link #fml} put the object on its bus, {@link #off}
 * takes a handler that listens only for a while (/dredebug) off the buses again, {@link #offForeign} takes another mod's handler off
 * when the add-on does its work itself.
 */
public final class EventHub {

    private EventHub() {}

    /** Register on the Forge bus (MinecraftForge.EVENT_BUS). */
    public static <T> T forge(T handler) {
        MinecraftForge.EVENT_BUS.register(handler);
        return handler;
    }

    /** Register on the FML bus (ticks, logins, input). */
    public static <T> T fml(T handler) {
        FMLCommonHandler.instance().bus().register(handler);
        return handler;
    }

    /** Take the handler off both buses (a bus it is not on is skipped). */
    public static void off(Object handler) {
        MinecraftForge.EVENT_BUS.unregister(handler);
        FMLCommonHandler.instance().bus().unregister(handler);
    }

    /**
     * Take every handler of this class off the Forge bus (another mod's, registered before the add-on's postInit), found in the bus's
     * handler map (EventBus.listeners, public by the access transformer). Returns how many were taken off: 0 - none is registered.
     */
    public static int offForeign(Class<?> type) {
        List<Object> found = new ArrayList<Object>();
        for (Object h : MinecraftForge.EVENT_BUS.listeners.keySet()) if (type.isInstance(h)) found.add(h);
        for (Object h : found) MinecraftForge.EVENT_BUS.unregister(h);
        return found.size();
    }
}
