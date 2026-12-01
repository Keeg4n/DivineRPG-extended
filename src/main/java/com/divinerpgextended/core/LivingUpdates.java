package com.divinerpgextended.core;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * One Forge listener of the living update per priority for all {@link OnLivingUpdate} handlers of the add-on. For each entity class
 * the list of handlers that concern it is computed once (separately for the server and the client), so an entity of a class nobody
 * handles costs one listener call and an empty loop. Handlers of one priority run in registration order, as on the bus.
 */
public final class LivingUpdates {

    private static final class Handler {

        final Class<?>[] types;
        final boolean client;
        final Consumer<LivingUpdateEvent> fn;
        final String name;

        Handler(Class<?>[] types, boolean client, Consumer<LivingUpdateEvent> fn, String name) {
            this.types = types;
            this.client = client;
            this.fn = fn;
            this.name = name;
        }

        boolean wants(Class<?> c) {
            for (Class<?> t : types) if (t.isAssignableFrom(c)) return true;
            return false;
        }
    }

    private static final Handler[] NONE = new Handler[0];
    private static final EventPriority[] PRIORITIES = EventPriority.values();
    @SuppressWarnings("unchecked")
    private static final List<Handler>[] BY_PRIORITY = new List[PRIORITIES.length];
    /** [priority] -> entity class -> handlers, server and client apart (each is touched by its own thread). */
    @SuppressWarnings("unchecked")
    private static final Map<Class<?>, Handler[]>[] SERVER = new Map[PRIORITIES.length], CLIENT = new Map[PRIORITIES.length];
    private static final boolean[] LISTENING = new boolean[PRIORITIES.length];

    private LivingUpdates() {}

    static void add(Object target, Method m, OnLivingUpdate a) {
        int p = a.priority().ordinal();
        if (BY_PRIORITY[p] == null) {
            BY_PRIORITY[p] = new ArrayList<Handler>();
            SERVER[p] = new HashMap<Class<?>, Handler[]>();
            CLIENT[p] = new HashMap<Class<?>, Handler[]>();
        }
        BY_PRIORITY[p].add(new Handler(a.value(), a.client(), bind(target, m), target.getClass().getName() + "." + m.getName()));
        SERVER[p].clear();
        CLIENT[p].clear();
        if (!LISTENING[p]) {
            LISTENING[p] = true;
            MinecraftForge.EVENT_BUS.register(listener(a.priority()));
        }
    }

    /** Handlers of one priority for an entity class (computed on first sight). */
    private static Handler[] handlers(int p, boolean client, Class<?> c) {
        Map<Class<?>, Handler[]> cache = client ? CLIENT[p] : SERVER[p];
        Handler[] hs = cache.get(c);
        if (hs == null) {
            List<Handler> l = new ArrayList<Handler>();
            for (Handler h : BY_PRIORITY[p]) if ((!client || h.client) && h.wants(c)) l.add(h);
            hs = l.isEmpty() ? NONE : l.toArray(new Handler[l.size()]);
            cache.put(c, hs);
        }
        return hs;
    }

    static void dispatch(LivingUpdateEvent e, EventPriority priority) {
        int p = priority.ordinal();
        for (Handler h : handlers(p, e.entityLiving.worldObj.isRemote, e.entityLiving.getClass())) {
            if (e.isCanceled()) return; // as on the bus: a cancelled update goes no further
            h.fn.accept(e);
        }
    }

    /** Names of the handlers an entity class goes through on the server (for the listener count and tests). */
    public static List<String> handlerNames(Class<?> c) {
        List<String> names = new ArrayList<String>();
        for (int p = 0; p < PRIORITIES.length; p++) if (BY_PRIORITY[p] != null) for (Handler h : handlers(p, false, c)) names.add(h.name);
        return names;
    }

    /** A direct call of the handler method: a generated lambda, without reflection on every call. */
    @SuppressWarnings("unchecked")
    private static Consumer<LivingUpdateEvent> bind(Object target, Method m) {
        try {
            m.setAccessible(true);
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            MethodHandle mh = lookup.unreflect(m);
            try {
                CallSite site = LambdaMetafactory.metafactory(lookup, "accept", MethodType.methodType(Consumer.class, m.getDeclaringClass()),
                    MethodType.methodType(void.class, Object.class), mh, MethodType.methodType(void.class, LivingUpdateEvent.class));
                return (Consumer<LivingUpdateEvent>) site.getTarget().invoke(target);
            } catch (Throwable notPublic) {
                // a class the lambda cannot see (not public): the bound method handle
                final MethodHandle bound = mh.bindTo(target);
                return e -> {
                    try {
                        bound.invoke(e);
                    } catch (RuntimeException | Error x) {
                        throw x;
                    } catch (Throwable x) {
                        throw new RuntimeException(x);
                    }
                };
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("living update handler " + m + " is not accessible", e);
        }
    }

    private static Object listener(EventPriority p) {
        switch (p) {
            case HIGHEST: return new Highest();
            case HIGH: return new High();
            case LOW: return new Low();
            case LOWEST: return new Lowest();
            default: return new Normal();
        }
    }

    public static final class Highest {

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void on(LivingUpdateEvent e) {
            dispatch(e, EventPriority.HIGHEST);
        }
    }

    public static final class High {

        @SubscribeEvent(priority = EventPriority.HIGH)
        public void on(LivingUpdateEvent e) {
            dispatch(e, EventPriority.HIGH);
        }
    }

    public static final class Normal {

        @SubscribeEvent
        public void on(LivingUpdateEvent e) {
            dispatch(e, EventPriority.NORMAL);
        }
    }

    public static final class Low {

        @SubscribeEvent(priority = EventPriority.LOW)
        public void on(LivingUpdateEvent e) {
            dispatch(e, EventPriority.LOW);
        }
    }

    public static final class Lowest {

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void on(LivingUpdateEvent e) {
            dispatch(e, EventPriority.LOWEST);
        }
    }
}
