package com.divinerpgextended.core;

import java.util.function.Consumer;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * The steps of one rule listener (Combat, PlayerActions, EntityRules...) run the way the event bus runs listeners: in order, and once a
 * step cancels the event the steps after it are skipped. Every listener of an event that can be cancelled runs its steps through
 * {@link #run}, so a step that starts cancelling needs nothing else. A step that must also see cancelled events is called directly, in a
 * listener with {@code receiveCanceled = true}, before the steps that must not.
 */
public final class Steps {

    private Steps() {}

    @SafeVarargs
    public static <E extends Event> void run(E e, Consumer<? super E>... steps) {
        for (Consumer<? super E> s : steps) {
            if (e.isCanceled()) return;
            s.accept(e);
        }
    }

    /** For a pipeline whose steps have their own entity filters (LivingTicks): the event is not cancelled, the next step may run. */
    public static boolean live(Event e) {
        return !e.isCanceled();
    }
}
