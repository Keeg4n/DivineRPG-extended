package com.divinerpgextended.client.gui;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.divinerpgextended.magic.TileArcaneBrewer;
import com.divinerpgextended.station.AltarLogic;
import com.divinerpgextended.station.GuiCorruptAltar;
import com.divinerpgextended.station.GuiHandler;
import com.divinerpgextended.station.GuiWandererAnvil;
import com.divinerpgextended.station.TileWandererAnvil;

/** The client's GUI handler: the containers of {@link GuiHandler} and the screens that show them. */
public class ClientGuiHandler extends GuiHandler {

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == ANVIL && te instanceof TileWandererAnvil) {
            return new GuiWandererAnvil(player.inventory, (TileWandererAnvil) te);
        }
        if (id == ACCESSORIES) return new GuiAccessories(player, x, y == 1);
        if (id == BREWER && te instanceof TileArcaneBrewer) {
            return new GuiArcaneBrewer(player.inventory, (TileArcaneBrewer) te);
        }
        if (id == ALTAR && AltarLogic.altar(world, x, y, z)) return new GuiCorruptAltar(player.inventory, world, x, y, z);
        if (id == INFUSION && te instanceof TileEntityInfusionTable) return new GuiInfusion(player.inventory, (TileEntityInfusionTable) te);
        return null;
    }
}
