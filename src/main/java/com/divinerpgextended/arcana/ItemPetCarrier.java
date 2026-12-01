package com.divinerpgextended.arcana;

import java.util.Iterator;
import java.util.List;

import net.divinerpg.entities.base.InfiniteTrade;
import net.divinerpg.entities.vanilla.EntityLivestockMerchant;
import net.divinerpg.utils.items.VanillaItemsOther;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Facing;
import net.minecraft.util.StatCollector;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.divinerpgextended.item.ItemPetWhistle;
import com.divinerpgextended.registry.ModItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;


/**
 * Pet Carrier (sold by the Livestock Merchant). Right click your own pet - it folds into the carrier with everything
 * (name, health, training level); right click a block - release. This way a pet can be carried to another world. Only the pets of
 * {@link #carriable} and only without items ({@link ItemPetWhistle#holdsItems}).
 */
public class ItemPetCarrier extends Item {

    private static final String PET = "dreCarriedPet";

    public ItemPetCarrier() {
        setMaxStackSize(1);
        setUnlocalizedName("dre.petCarrier");
        setTextureName("divinerpgextended:petCarrier");
        setCreativeTab(com.divinerpgextended.DreTab.TAB);
    }

    /**
     * Who travels in the carrier: tamed pets of Divine and of the add-on, the vanilla wolf and ocelot - creatures without an inventory of their
     * own. Checked on capture and again on release, by the class saved in the item: an edited item lets out nothing else (TNT, a minecart,
     * an item, a boss).
     */
    public static boolean carriable(Class<?> c) {
        if (c == null || !EntityTameable.class.isAssignableFrom(c) || IInventory.class.isAssignableFrom(c)) return false;
        if (c == EntityWolf.class || c == EntityOcelot.class) return true;
        String n = c.getName();
        return n.startsWith("net.divinerpg.") || n.startsWith("com.divinerpgextended.");
    }

    private static NBTTagCompound pet(ItemStack s) {
        return s.hasTagCompound() && s.getTagCompound().hasKey(PET) ? s.getTagCompound().getCompoundTag(PET) : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack s, int pass) {
        return pet(s) != null;
    }

    @Override
    public boolean onItemUse(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
        NBTTagCompound tag = pet(s);
        if (tag == null) return false;
        if (!p.canPlayerEdit(x, y, z, side, s)) return false; // someone else's protected region
        if (w.isRemote) return true;
        // only what the carrier could have taken: the item's tag can be edited (creative, NBT editors) to hold any entity
        Entity e = carriable(ItemPetWhistle.savedClass(tag)) && !ItemPetWhistle.holdsItems(tag) ? EntityList.createEntityFromNBT(tag, w) : null;
        if (!(e instanceof EntityTameable) || !((EntityTameable) e).isTamed()) {
            p.addChatMessage(new ChatComponentTranslation("dre.chat.carrier_refused"));
            com.divinerpgextended.audit.Audit.log(p, "Pet release refused", tag.getString("id"));
            return true; // the carrier keeps it
        }
        e.setLocationAndAngles(x + 0.5 + Facing.offsetsXForSide[side], y + Facing.offsetsYForSide[side], z + 0.5 + Facing.offsetsZForSide[side],
            p.rotationYaw, 0);
        if (!w.spawnEntityInWorld(e)) return false; // release is forbidden (protected region etc.) - the pet stays in the carrier
        com.divinerpgextended.audit.Audit.log(p, "Pet release", e.getCommandSenderName() + " @ " + x + " " + y + " " + z);
        s.getTagCompound().removeTag(PET);
        w.playSoundAtEntity(e, "random.pop", 0.6F, 0.8F);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        NBTTagCompound tag = pet(s);
        if (tag == null) {
            list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("dre.tooltip.carrier_empty"));
        } else {
            String name = tag.hasKey("CustomName") && tag.getString("CustomName").length() > 0 ? tag.getString("CustomName")
                : StatCollector.translateToLocal("entity." + tag.getString("id") + ".name");
            int lvl = tag.getCompoundTag("ForgeData").getInteger(PetTraining.LEVEL);
            list.add(EnumChatFormatting.AQUA + StatCollector.translateToLocalFormatted("dre.tooltip.carrier_full", name, lvl));
        }
    }

    public static class Handler {

        /** Right click your own pet with the carrier - fold it. */
        public static void onInteract(EntityInteractEvent e) {
            EntityPlayer p = e.entityPlayer;
            ItemStack held = p.getCurrentEquippedItem();
            if (held != null && held.getItem() == ModItems.petCarrier && e.target instanceof EntityTameable) {
                EntityTameable t = (EntityTameable) e.target;
                e.setCanceled(true);
                if (p.worldObj.isRemote || pet(held) != null || t.isDead) return; // dead = already folded this very tick (double click)
                if (!t.isTamed() || t.getOwner() != p) {
                    p.addChatMessage(new ChatComponentTranslation("dre.chat.carrier_not_yours"));
                    return;
                }
                if (!carriable(t.getClass())) {
                    p.addChatMessage(new ChatComponentTranslation("dre.chat.carrier_kind"));
                    return;
                }
                NBTTagCompound tag = new NBTTagCompound();
                if (!t.writeToNBTOptional(tag)) return;
                if (ItemPetWhistle.holdsItems(tag)) { // the items would hide in the carrier, out of moderation's sight
                    p.addChatMessage(new ChatComponentTranslation("dre.chat.carrier_items"));
                    return;
                }
                if (!held.hasTagCompound()) held.setTagCompound(new NBTTagCompound());
                held.getTagCompound().setTag(PET, tag);
                t.setDead();
                com.divinerpgextended.audit.Audit.log(p, "Pet capture", t.getCommandSenderName());
                p.worldObj.playSoundAtEntity(p, "random.pop", 0.6F, 1.4F);
                com.divinerpgextended.DreAchievements.give(p, com.divinerpgextended.DreAchievements.petCarrier);
                p.inventoryContainer.detectAndSendChanges();
                return;
            }
            // the Livestock Merchant sells the carrier (the Divine trading window builds the list on the client - we append on both sides)
            if (e.target instanceof EntityLivestockMerchant && !p.isSneaking()) {
                MerchantRecipeList list = ((EntityLivestockMerchant) e.target).getRecipes(p);
                if (list == null) return;
                for (Iterator<?> it = list.iterator(); it.hasNext();) {
                    ItemStack sell = ((MerchantRecipe) it.next()).getItemToSell();
                    if (sell != null && sell.getItem() == ModItems.petCarrier) it.remove();
                }
                list.add(new InfiniteTrade(new ItemStack(Items.leather, 8), new ItemStack(VanillaItemsOther.shadowCoins, 6),
                    new ItemStack(ModItems.petCarrier)));
            }
        }
    }
}
