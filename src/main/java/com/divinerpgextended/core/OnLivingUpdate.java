package com.divinerpgextended.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import net.minecraft.entity.EntityLivingBase;

import cpw.mods.fml.common.eventhandler.EventPriority;

/**
 * A handler of the living update (LivingUpdateEvent) called through {@link LivingUpdates} instead of the Forge bus: only for entities
 * of the given classes (or interfaces), and only on the server unless {@link #client()} is set. The method is
 * {@code public void name(LivingEvent.LivingUpdateEvent e)}; the object must be registered through {@link EventHub}.
 * <p>
 * The living update fires for every entity every tick; each Forge listener costs a call even when it returns at once. With the class
 * filter a zombie goes only through the handlers that concern every entity.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface OnLivingUpdate {

    /** Entities the handler is for: an entity of any of these classes or interfaces. */
    Class<?>[] value() default { EntityLivingBase.class };

    /** Also on the client (by default the server only). */
    boolean client() default false;

    EventPriority priority() default EventPriority.NORMAL;
}
