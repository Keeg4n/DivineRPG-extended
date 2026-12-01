package com.divinerpgextended.item;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Pet Whistle (pets of Divine, of the addon, ghosts from the ghost bone and summons on arcana: slime, crab, eye, shark).
 * <ul>
 * <li>Right click - all your pets in the loaded part of the world (except sitting ones) jump to you and drop their target.</li>
 * <li>Hitting your pet with the whistle - it leaves. One that came from an egg (Grizzle, Fyracryx, Seimer, Golem Of Rejuv, Paratiku)
 * returns as an egg, and in the egg it is itself ({@link #PET}: name, health, training) - the same one hatches from such an egg. A ghost
 * disperses, other tamed ones simply leave.</li>
 * </ul>
 * Pets of one owner do not touch each other ({@link Events}): they do not target and do not hurt each other, even if the owner hit one.
 */
public class ItemPetWhistle extends Item {

    /** The pet saved in the egg. */
    public static final String PET = "DrePet";
    public static final int COOLDOWN = 40;
    private static final String USED = "dreWhistleAt";

    public ItemPetWhistle() {
        setUnlocalizedName("dre.petWhistle");
        setTextureName("divinerpgextended:petWhistle");
        setCreativeTab(com.divinerpgextended.DreTab.TAB);
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
        if (w.isRemote) return s;
        long now = w.getTotalWorldTime();
        long at = p.getEntityData().getLong(USED);
        if (now - at < COOLDOWN && now >= at) return s;
        p.getEntityData().setLong(USED, now);
        int n = call(p);
        w.playSoundAtEntity(p, "note.pling", 1.0F, 2.0F);
        p.addChatMessage(new ChatComponentTranslation(n > 0 ? "dre.chat.whistle" : "dre.chat.whistle_none", n));
        return s;
    }

    /** Call: the owner's pets to them, without targets. @return how many came */
    public static int call(EntityPlayer p) {
        int n = 0;
        com.divinerpgextended.magic.ArcaneSummons.forget(p);
        for (Entity e : pets(p)) {
            calm(e);
            if (e instanceof EntityTameable && ((EntityTameable) e).isSitting()) continue;
            double a = p.getRNG().nextDouble() * Math.PI * 2;
            e.setLocationAndAngles(p.posX + Math.cos(a) * 1.5, p.posY, p.posZ + Math.sin(a) * 1.5, e.rotationYaw, e.rotationPitch);
            e.fallDistance = 0;
            if (e instanceof EntityLiving) ((EntityLiving) e).getNavigator().clearPathEntity();
            if (p.worldObj instanceof WorldServer) ((WorldServer) p.worldObj).func_147487_a("portal", e.posX, e.posY + e.height / 2, e.posZ, 12, 0.3, 0.4, 0.3, 0.3);
            n++;
        }
        return n;
    }

    /** Drop the target. */
    static void calm(Entity e) {
        if (e instanceof EntityLiving) ((EntityLiving) e).setAttackTarget(null);
        if (e instanceof EntityCreature) ((EntityCreature) e).setTarget(null);
        if (e instanceof net.minecraft.entity.EntityLivingBase) ((net.minecraft.entity.EntityLivingBase) e).setRevengeTarget(null);
    }

    /** The player's pets in their world (loaded ones). */
    public static List<Entity> pets(EntityPlayer p) {
        List<Entity> out = new ArrayList<Entity>();
        for (Object o : p.worldObj.loadedEntityList.toArray()) {
            Entity e = (Entity) o;
            if (e.isEntityAlive() && pet(e) && owner(e) == p) out.add(e);
        }
        return out;
    }

    /** A Divine or addon pet (tamed), a ghost from the ghost bone or an arcana summon. */
    public static boolean pet(Entity e) {
        if (e instanceof com.divinerpgextended.magic.EntityArcaneWraith || e instanceof com.divinerpgextended.magic.AnchorSummons.Summon) return true;
        if (!(e instanceof EntityTameable) || !((EntityTameable) e).isTamed()) return false;
        String cls = e.getClass().getName();
        return cls.startsWith("net.divinerpg.") || cls.startsWith("com.divinerpgextended.");
    }

    /**
     * The pet's owner or null. Divine records the player's name as the owner, vanilla ones - a UUID; a ghost knows its owner itself.
     */
    public static EntityPlayer owner(Entity e) {
        if (e instanceof com.divinerpgextended.magic.EntityArcaneWraith) return ((com.divinerpgextended.magic.EntityArcaneWraith) e).owner();
        if (e instanceof com.divinerpgextended.magic.AnchorSummons.Summon) return ((com.divinerpgextended.magic.AnchorSummons.Summon) e).owner();
        if (!(e instanceof EntityTameable)) return null;
        String s = ((EntityTameable) e).func_152113_b();
        if (s == null || s.isEmpty()) return null;
        try {
            EntityPlayer byId = e.worldObj.func_152378_a(UUID.fromString(s));
            if (byId != null) return byId;
        } catch (IllegalArgumentException notUuid) {}
        return e.worldObj.getPlayerEntityByName(s);
    }

    /** The owner string (for comparison when the owner is offline). */
    static String ownerKey(Entity e) {
        EntityPlayer p = owner(e);
        if (p != null) return p.getUniqueID().toString();
        return e instanceof EntityTameable ? ((EntityTameable) e).func_152113_b() : null;
    }

    /** Both are pets of one owner. */
    public static boolean kin(Entity a, Entity b) {
        if (a == null || b == null || a == b || !pet(a) || !pet(b)) return false;
        String ka = ownerKey(a), kb = ownerKey(b);
        return ka != null && ka.equals(kb);
    }

    /** The entity class an entity tag names (null - an unknown id). Checked before the entity is created from an item's tag. */
    public static Class<?> savedClass(NBTTagCompound saved) {
        return (Class<?>) EntityList.stringToClassMapping.get(saved.getString("id"));
    }

    /**
     * Whether a saved entity holds an item anywhere in its tag (equipment, an inventory of another mod...). Such a pet is not packed into an
     * egg or the carrier - the items would hide there from moderation (/dreinv and inventory views do not see them) - and such a tag is not
     * let out either: an edited one could drop forged items.
     */
    public static boolean holdsItems(NBTBase t) {
        if (t instanceof NBTTagCompound) {
            NBTTagCompound c = (NBTTagCompound) t;
            if (c.hasKey("id", 2) && c.hasKey("Count", 1)) return true; // a saved ItemStack
            for (Object k : c.func_150296_c()) if (holdsItems(c.getTag((String) k))) return true;
        } else if (t instanceof NBTTagList) {
            NBTTagList l = (NBTTagList) t.copy();
            while (l.tagCount() > 0) if (holdsItems(l.removeTag(l.tagCount() - 1))) return true;
        }
        return false;
    }

    /** The egg the pet came from (null - not from an egg). */
    public static ItemStack eggOf(Entity e) {
        if (e instanceof net.divinerpg.entities.vanilla.EntityGrizzle)
            return new ItemStack(net.divinerpg.utils.items.VanillaItemsOther.grizzleEgg, 1, ((net.divinerpg.entities.vanilla.EntityGrizzle) e).getColor());
        if (e instanceof net.divinerpg.entities.arcana.EntityFyracryx) return new ItemStack(net.divinerpg.utils.items.ArcanaItems.fyracryxSpawner);
        if (e instanceof net.divinerpg.entities.arcana.EntitySeimer) return new ItemStack(net.divinerpg.utils.items.ArcanaItems.seimerSpawner);
        if (e instanceof net.divinerpg.entities.arcana.EntityGolemOfRejuv) return new ItemStack(net.divinerpg.utils.items.ArcanaItems.golemSpawner);
        if (e instanceof net.divinerpg.entities.arcana.EntityParatiku) return new ItemStack(net.divinerpg.utils.items.ArcanaItems.paratikuSpawner);
        return null;
    }

    /** Before the entity is created from an egg's tag: a Divine or add-on tameable class and no items in the tag. */
    static boolean hatchable(NBTTagCompound saved) {
        Class<?> c = savedClass(saved);
        if (c == null || !EntityTameable.class.isAssignableFrom(c) || holdsItems(saved)) return false;
        String n = c.getName();
        return n.startsWith("net.divinerpg.") || n.startsWith("com.divinerpgextended.");
    }

    /** Release a pet with the whistle: the egg (with it inside) goes to the owner, a ghost disperses, others leave. */
    public static ItemStack dismiss(EntityPlayer p, Entity e) {
        // two hits in one tick: the pet is already released (setDead leaves it in the world until the end of the tick) - and a dead one is not
        // written, so a plain Divine egg came out the second time, which hatched a new pet
        if (e == null || e.isDead) return null;
        ItemStack egg = eggOf(e);
        if (egg != null) {
            NBTTagCompound t = new NBTTagCompound();
            if (!e.writeToNBTOptional(t)) return null; // the pet could not be written - it stays, no empty egg
            if (holdsItems(t)) { // such an egg would not hatch (onUseEgg) - the pet stays
                p.addChatMessage(new ChatComponentTranslation("dre.chat.whistle_items"));
                return null;
            }
            NBTTagCompound tag = new NBTTagCompound();
            tag.setTag(PET, t);
            tag.setString("DrePetName", e.getCommandSenderName());
            egg.setTagCompound(tag);
            if (!p.inventory.addItemStackToInventory(egg)) p.entityDropItem(egg, 0.5F);
        }
        if (p.worldObj instanceof WorldServer) ((WorldServer) p.worldObj).func_147487_a("portal", e.posX, e.posY + e.height / 2, e.posZ, 30, 0.4, 0.5, 0.4, 0.5);
        p.worldObj.playSoundAtEntity(e, "mob.endermen.portal", 0.8F, 1.6F);
        e.setDead();
        return egg;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack s, EntityPlayer p, List list, boolean adv) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("dre.tooltip.whistle"));
    }

    public static class Events {

        /** An egg with a pet: who is inside. */
        public static void onTooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent e) {
            if (e.itemStack == null || !e.itemStack.hasTagCompound() || !e.itemStack.getTagCompound().hasKey(PET)) return;
            e.toolTip.add(1, EnumChatFormatting.LIGHT_PURPLE + com.divinerpgextended.client.TooltipShift.KEEP
                + StatCollector.translateToLocalFormatted("dre.tooltip.egg_pet", e.itemStack.getTagCompound().getString("DrePetName")));
        }

        /** Hitting your pet with the whistle - release it. */
        public static void onAttack(AttackEntityEvent e) {
            ItemStack held = e.entityPlayer.getHeldItem();
            if (held == null || !(held.getItem() instanceof ItemPetWhistle) || !pet(e.target)) return;
            e.setCanceled(true);
            if (e.entityPlayer.worldObj.isRemote) return;
            if (owner(e.target) != e.entityPlayer) {
                e.entityPlayer.addChatMessage(new ChatComponentTranslation("dre.chat.whistle_not_yours"));
                return;
            }
            dismiss(e.entityPlayer, e.target);
        }

        /** Pets of one owner do not target each other. */
        public static void onTarget(LivingSetAttackTargetEvent e) {
            if (e.target == null || e.entityLiving.worldObj.isRemote || !kin(e.entityLiving, e.target)) return;
            calm(e.entityLiving);
        }

        /** ...and do not hurt each other. */
        public static void onHurt(LivingAttackEvent e) {
            if (e.entityLiving.worldObj.isRemote) return;
            Entity src = e.source.getEntity();
            if (src != null && kin(src, e.entityLiving)) {
                e.setCanceled(true);
                calm(src);
            }
        }

        /**
         * An egg with a pet inside: that same pet hatches, not a new one (instead of Divine's summon). Only on the server: a click cancelled
         * on the client is not sent to the server at all (Minecraft.func_147121_ag); Divine's eggs spawn nothing on the client themselves.
         */
        public static void onUseEgg(PlayerInteractEvent e) {
            if (e.world.isRemote || e.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
            ItemStack held = e.entityPlayer.getHeldItem();
            if (held == null || !held.hasTagCompound() || !held.getTagCompound().hasKey(PET)) return;
            e.useItem = cpw.mods.fml.common.eventhandler.Event.Result.DENY;
            e.setCanceled(true);
            // only what the whistle puts into this kind of egg: the tag can be edited (creative, NBT editors) to hold any entity
            NBTTagCompound saved = held.getTagCompound().getCompoundTag(PET);
            Entity pet = hatchable(saved) ? EntityList.createEntityFromNBT(saved, e.world) : null;
            ItemStack kind = pet == null ? null : eggOf(pet);
            if (kind == null || kind.getItem() != held.getItem() || !pet(pet)) {
                e.entityPlayer.addChatMessage(new ChatComponentTranslation("dre.chat.egg_refused"));
                com.divinerpgextended.audit.Audit.log(e.entityPlayer, "Pet egg refused", saved.getString("id") + " in " + held.getDisplayName());
                return; // the egg stays as it is
            }
            pet.setLocationAndAngles(e.x + 0.5, e.y + 1, e.z + 0.5, e.entityPlayer.rotationYaw + 180F, 0F);
            pet.fallDistance = 0;
            if (!e.world.spawnEntityInWorld(pet)) return;
            if (!e.entityPlayer.capabilities.isCreativeMode && --held.stackSize <= 0)
                e.entityPlayer.inventory.setInventorySlotContents(e.entityPlayer.inventory.currentItem, null);
        }
    }
}
