package com.divinerpgextended.station;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.accessory.CommandDreInv;
import com.divinerpgextended.accessory.ContainerAccessories;
import com.divinerpgextended.magic.ContainerArcaneBrewer;
import com.divinerpgextended.magic.TileArcaneBrewer;
import com.divinerpgextended.registry.GuiIds;
import com.divinerpgextended.vethea.ContainerInfusion;

import cpw.mods.fml.common.network.IGuiHandler;

/** The containers of the add-on's GUIs, by their ids (registry/GuiIds); the screens are client/gui/ClientGuiHandler. */
public class GuiHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == GuiIds.ANVIL && te instanceof TileWandererAnvil) {
            return new ContainerWandererAnvil(player.inventory, (TileWandererAnvil) te);
        }
        if (id == GuiIds.ACCESSORIES) {
            // admin (/dreinv) views other players' - otherwise their own
            Accessories target = CommandDreInv.takePending(player);
            return new ContainerAccessories(player,
                target != null ? target : Accessories.of(player));
        }
        if (id == GuiIds.BREWER && te instanceof TileArcaneBrewer) {
            return new ContainerArcaneBrewer(player.inventory, (TileArcaneBrewer) te);
        }
        if (id == GuiIds.ALTAR && AltarLogic.altar(world, x, y, z)) return new ContainerCorruptAltar(player.inventory, world, x, y, z);
        if (id == GuiIds.INFUSION && te instanceof TileEntityInfusionTable) return new ContainerInfusion(player.inventory, (TileEntityInfusionTable) te);
        return null;
    }

    /** The screens are client code: ClientGuiHandler (client/gui), which the client registers instead of this one. */
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
