package com.divinerpgextended.vethea;

import net.divinerpg.blocks.vethea.container.tileentity.TileEntityInfusionTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * The add-on's window of DivineRPG's infusion altar, laid out like Divine's (the same texture, {@link com.divinerpgextended.client.gui.GuiInfusion}):
 * boulders and the template lie in the altar's own slots 0 and 1, the result slot shows what {@link Infusion} makes of them and is never
 * stored. Divine's altar keeps ticking and writes its own exact-count result into its slot 2, which this window does not show.
 */
public class ContainerInfusion extends Container {

    static final int LUMP = 0, TEMPLATE = 1, RESULT = 2, PLAYER = 3, HOTBAR = PLAYER + 27, END = PLAYER + 36;

    public final TileEntityInfusionTable altar;

    public ContainerInfusion(InventoryPlayer inv, TileEntityInfusionTable te) {
        altar = te;
        addSlotToContainer(new Slot(te, 0, 18, 39));
        addSlotToContainer(new Slot(te, 1, 18, 59));
        addSlotToContainer(new ResultSlot(new Result(te), 63, 49));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(inv, c, 8 + c * 18, 142));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return altar.isUseableByPlayer(p);
    }

    /**
     * Shift-click: the result goes into the inventory and is paid only once it is there (repeated by the container while the inputs give
     * the same result); the inputs go back to the inventory; from the inventory boulders go to the upper slot, templates to the lower.
     */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        if (index == RESULT) {
            ItemStack out = slot.getStack();
            if (!room(out)) return null;
            ItemStack paid = slot.decrStackSize(1);
            if (paid == null) return null;
            mergeItemStack(paid, PLAYER, END, true); // fits whole: checked above
            slot.onPickupFromSlot(p, paid);
            return out;
        }
        ItemStack s = slot.getStack(), copy = s.copy();
        boolean moved;
        if (index < RESULT) moved = mergeItemStack(s, PLAYER, END, true);
        else if (Infusion.lump(s)) moved = mergeItemStack(s, LUMP, LUMP + 1, false);
        else if (Infusion.template(s)) moved = mergeItemStack(s, TEMPLATE, TEMPLATE + 1, false);
        else if (index < HOTBAR) moved = mergeItemStack(s, HOTBAR, END, false);
        else moved = mergeItemStack(s, PLAYER, HOTBAR, false);
        if (!moved) return null;
        if (s.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (s.stackSize == copy.stackSize) return null;
        slot.onPickupFromSlot(p, s);
        return copy;
    }

    /** The whole stack fits into the player's slots the way mergeItemStack fills them: onto equal stacks with room, or into an empty slot. */
    private boolean room(ItemStack s) {
        int left = s.stackSize;
        for (int i = PLAYER; i < END && left > 0; i++) {
            ItemStack h = ((Slot) inventorySlots.get(i)).getStack();
            if (h == null) return true;
            if (s.isStackable() && h.getItem() == s.getItem() && (!s.getHasSubtypes() || s.getItemDamage() == h.getItemDamage())
                && ItemStack.areItemStackTagsEqual(s, h)) left -= Math.max(0, s.getMaxStackSize() - h.stackSize);
        }
        return left <= 0;
    }

    /** A double click does not collect from the result slot (it would take results one by one). */
    @Override
    public boolean func_94530_a(ItemStack s, Slot slot) {
        return !(slot instanceof ResultSlot) && super.func_94530_a(s, slot);
    }

    @Override
    public boolean canDragIntoSlot(Slot slot) {
        return !(slot instanceof ResultSlot);
    }

    /** The result slot: nothing can be put in. */
    static final class ResultSlot extends Slot {

        ResultSlot(Result r, int x, int y) {
            super(r, 0, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack s) {
            return false;
        }
    }

    /** The result as an inventory of one slot: computed from the altar's inputs at every look, taking it charges its cost. */
    static final class Result implements IInventory {

        private final IInventory altar;

        Result(IInventory altar) {
            this.altar = altar;
        }

        @Override
        public int getSizeInventory() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int i) {
            return Infusion.result(altar);
        }

        @Override
        public ItemStack decrStackSize(int i, int n) {
            return n > 0 ? Infusion.take(altar) : null;
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int i) {
            return null;
        }

        /** What the slot shows is computed: nothing is put there (the client gets the server's result the same way). */
        @Override
        public void setInventorySlotContents(int i, ItemStack s) {}

        @Override
        public String getInventoryName() {
            return altar.getInventoryName();
        }

        @Override
        public boolean hasCustomInventoryName() {
            return altar.hasCustomInventoryName();
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public void markDirty() {
            altar.markDirty();
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer p) {
            return altar.isUseableByPlayer(p);
        }

        @Override
        public void openInventory() {}

        @Override
        public void closeInventory() {}

        @Override
        public boolean isItemValidForSlot(int i, ItemStack s) {
            return false;
        }
    }
}
