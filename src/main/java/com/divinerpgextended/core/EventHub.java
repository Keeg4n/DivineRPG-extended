package com.divinerpgextended.core;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;

/**
 * The only place where the add-on's event handlers are registered: {@link #forge} and {@link #fml} put the object on its bus, {@link #off}
 * takes a handler that listens only for a while (/dredebug) off the buses again.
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
}
