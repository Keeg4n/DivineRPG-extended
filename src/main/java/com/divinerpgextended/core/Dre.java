package com.divinerpgextended.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The mod's id, log and FML object, here so that no package has to import the entry class DivineRPGExtended. */
public final class Dre {

    public static final String MODID = "divinerpgextended";
    public static final Logger LOG = LogManager.getLogger(MODID);

    /**
     * The @Mod object, which FML takes to find this mod in openGui, registerModEntity and registerGuiHandler. Set by the
     * DivineRPGExtended constructor, before any FML event.
     */
    public static Object mod;

    /** The client's side of common code: the defaults on a dedicated server, ClientProxy on a client (set by its constructor). */
    public static ClientSide client = new ClientSide() {};

    private Dre() {}
}
