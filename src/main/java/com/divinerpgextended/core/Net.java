package com.divinerpgextended.core;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;

/**
 * The add-on's network channel. The name "dre_cold" is historical: the Iceika cold was its first message. The messages and their
 * fixed discriminators are listed in setup/Messages.
 */
public final class Net {

    public static final SimpleNetworkWrapper CH = NetworkRegistry.INSTANCE.newSimpleChannel("dre_cold");

    private Net() {}
}
