package com.divinerpgextended.station;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.divinerpgextended.accessory.Accessories;
import com.divinerpgextended.accessory.CommandDreInv;
import com.divinerpgextended.accessory.ContainerAccessories;
import com.divinerpgextended.client.gui.GuiAccessories;
import com.divinerpgextended.client.gui.GuiArcaneBrewer;
import com.divinerpgextended.client.gui.GuiInfusion;
import com.divinerpgextended.magic.ContainerArcaneBrewer;
import com.divinerpgextended.magic.TileArcaneBrewer;
import com.divinerpgextended.vethea.ContainerInfusion;

import cpw.mods.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    public static final int ANVIL = 0, ACCESSORIES = 1, BREWER = 2, ALTAR = 3, INFUSION = 4;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == ANVIL && te instanceof TileWandererAnvil) {
            return new ContainerWandererAnvil(player.inventory, (TileWandererAnvil) te);
        }
        if (id == ACCESSORIES) {
            // admin (/dreinv) views other players' - otherwise their own
            Accessories target = CommandDreInv.takePending(player);
            return new ContainerAccessories(player,
                target != null ? target : Accessories.of(player));
        }
        if (id == BREWER && te instanceof TileArcaneBrewer) {
            return new ContainerArcaneBrewer(player.inventory, (TileArcaneBrewer) te);
        }
        if (id == ALTAR && AltarLogic.altar(world, x, y, z)) return new ContainerCorruptAltar(player.inventory, world, x, y, z);
        if (id == INFUSION && te instanceof TileEntityInfusionTable) return new ContainerInfusion(player.inventory, (TileEntityInfusionTable) te);
        return null;
    }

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
