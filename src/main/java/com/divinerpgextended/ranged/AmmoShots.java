package com.divinerpgextended.ranged;

import net.divinerpg.entities.arcana.projectile.EntityGrenade;
import net.divinerpg.entities.base.EntityDivineArrow;
import net.divinerpg.entities.twilight.EntityParticleBullet;
import net.divinerpg.entities.vanilla.projectile.EntityCorruptedBullet;
import net.divinerpg.entities.vanilla.projectile.EntityShooterBullet;
import net.divinerpg.items.arcana.ItemLaVekor;
import net.divinerpg.items.base.ItemModBow;
import net.divinerpg.items.base.ItemProjectileShooter;
import net.divinerpg.items.vanilla.ItemCorruptedCannon;
import net.divinerpg.libs.Sounds;
import net.divinerpg.utils.events.ArcanaHelper;
import net.divinerpg.utils.events.Ticker;
import net.divinerpg.utils.items.ArcanaItems;
import net.divinerpg.utils.items.VanillaItemsOther;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.divinerpgextended.util.DreUtil;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * Loaded ammo in DivineRPG's ranged weapons ({@link Ammo}): Divine's shooters only ask the inventory. When the add-on's rule gives a
 * different answer - ammo is loaded into the weapon, the weapon has Infinity, a blitz needs {@link Ammo#perShot} dust - the add-on fires
 * the weapon itself: Divine's use is denied and the same shot (projectile, damage, sound, cooldown, durability) is fired here with
 * {@link Ammo#canShoot} and {@link Ammo#spendShot}. Otherwise Divine shoots by itself, its inventory rule being the add-on's.
 * <ul>
 * <li>projectile shooters (cannons, staffs, phasers, blitzes, Vethean cannons), the Corrupted Cannon and La Vekor - right click
 * into the air, on the server; the client predicts as Divine does and gets the server's inventory back after the shot;</li>
 * <li>Divine bows - a bow with loaded arrows draws without arrows in the inventory ({@link #onNock}, both sides) and its release
 * shoots a loaded arrow ({@link #onLoose}: the server shoots, the client does not predict).</li>
 * </ul>
 */
public final class AmmoShots {

    private AmmoShots() {}

    /** Whether the add-on's ammo rule differs from Divine's "one from the inventory" for weapon w shooting cartridge a. */
    static boolean ruled(ItemStack w, Item a) {
        return a != null && (Ammo.infinity(w) || Ammo.has(w, a) || Ammo.perShot(w, a) > 1);
    }

    /** Right click into the air with a Divine shooter (after {@link RangedRoles#onUse} has armed phasers and blitzes): the shot by the add-on's rule. */
    public static void onUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.world.isRemote || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack w = p.getHeldItem();
        if (w == null || p.capabilities.isCreativeMode) return;
        Item i = w.getItem();
        if (i instanceof ItemProjectileShooter) {
            if (!ruled(w, ((ItemProjectileShooter) i).ammo)) return; // no cartridge (armed infinite) or Divine's own rule
            e.useItem = Event.Result.DENY;
            shooter(w, e.world, p);
        } else if (i.getClass() == ItemCorruptedCannon.class) {
            if (!ruled(w, VanillaItemsOther.corruptedBullet)) return;
            e.useItem = Event.Result.DENY;
            corruptedCannon(w, e.world, p);
        } else if (i.getClass() == ItemLaVekor.class) {
            if (!ruled(w, ArcanaItems.grenade)) return;
            e.useItem = Event.Result.DENY;
            laVekor(w, e.world, p);
        } else return;
        DreUtil.usedUp(p, w);
    }

    /** ItemProjectileShooter.onItemRightClick on the server, with the add-on's ammo rule. */
    static void shooter(ItemStack w, World world, EntityPlayer p) {
        ItemProjectileShooter g = (ItemProjectileShooter) w.getItem();
        if (!w.hasTagCompound()) w.setTagCompound(new NBTTagCompound());
        NBTTagCompound t = w.getTagCompound();
        if (Ticker.tick >= t.getLong(RangedRoles.SHOOT_TIME) && Ammo.canShoot(p.inventory, g.ammo)) {
            if (g.uses > -1) w.damageItem(1, p);
            Ammo.spendShot(p.inventory, g.ammo);
            world.playSoundAtEntity(p, g.soundName != null ? g.soundName : "random.bow", 1, 1);
            EntityThrowable bullet = g.hasParticle
                ? (g.projectileTex != null ? new EntityParticleBullet(world, p, g.damage, g.projectileTex, g.fx) : new EntityParticleBullet(world, p, g.damage, g.ammo, g.fx))
                : (g.projectileTex != null ? new EntityShooterBullet(world, p, g.damage, g.projectileTex) : new EntityShooterBullet(world, p, g.damage, g.ammo));
            world.spawnEntityInWorld(bullet);
            t.setLong(RangedRoles.SHOOT_TIME, Ticker.tick + g.delay * 4);
        }
        resync(p);
        long next = t.getLong(RangedRoles.SHOOT_TIME);
        if (next >= 100000 || next > Ticker.tick + g.delay * 4 + 1) t.setLong(RangedRoles.SHOOT_TIME, 0);
    }

    /** ItemCorruptedCannon.onItemRightClick on the server: four bullets, with the add-on's ammo rule. */
    static void corruptedCannon(ItemStack w, World world, EntityPlayer p) {
        if (!w.hasTagCompound()) w.setTagCompound(new NBTTagCompound());
        NBTTagCompound t = w.getTagCompound();
        if (Ticker.tick >= t.getLong(RangedRoles.SHOOT_TIME) && Ammo.canShoot(p.inventory, VanillaItemsOther.corruptedBullet)) {
            world.playSoundAtEntity(p, Sounds.ghastCannon.getPrefixedName(), 1.0F, 1.0F);
            for (int n = 0; n < 4; n++) {
                EntityThrowable b = new EntityCorruptedBullet(world, p);
                b.posX += (world.rand.nextDouble() - world.rand.nextDouble()) / 2;
                b.posY += (world.rand.nextDouble() - world.rand.nextDouble()) / 2;
                b.posZ += (world.rand.nextDouble() - world.rand.nextDouble()) / 2;
                world.spawnEntityInWorld(b);
                t.setLong(RangedRoles.SHOOT_TIME, Ticker.tick + 20);
            }
            Ammo.spendShot(p.inventory, VanillaItemsOther.corruptedBullet);
        }
        resync(p);
        long next = t.getLong(RangedRoles.SHOOT_TIME);
        if (next >= 100000 || next > Ticker.tick + 141) t.setLong(RangedRoles.SHOOT_TIME, 0);
    }

    /** ItemLaVekor.onItemRightClick on the server: a grenade for a cartridge and arcana (the price follows ArcanaRules). */
    static void laVekor(ItemStack w, World world, EntityPlayer p) {
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (Ammo.canShoot(p.inventory, ArcanaItems.grenade) && h != null && h.useBar(((ItemLaVekor) w.getItem()).arcana)) {
            Ammo.spendShot(p.inventory, ArcanaItems.grenade);
            Sounds.playSound(p, world, Sounds.laVekor);
            world.spawnEntityInWorld(new EntityGrenade(world, p));
        }
        resync(p); // the client took a grenade from its inventory in prediction
    }

    /** The client predicted the shot from its inventory: it gets the server's inventory back, as Divine's shooters send it. */
    private static void resync(EntityPlayer p) {
        if (p instanceof EntityPlayerMP) ((EntityPlayerMP) p).sendContainerToPlayer(p.inventoryContainer);
    }

    /** Divine's bow rule: its own Infinity - no arrows at all (arrowless bows, creative, the Infinity enchantment). */
    static boolean divineInfinite(EntityPlayer p, ItemStack w) {
        ItemModBow bow = (ItemModBow) w.getItem();
        return !bow.needArrow || p.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, w) > 0;
    }

    /** A Divine bow draws when the add-on's rule finds a shot (loaded arrows, Infinity) and Divine's does not (no arrow in the inventory). */
    public static void onNock(ArrowNockEvent e) {
        ItemStack w = e.result;
        EntityPlayer p = e.entityPlayer;
        if (w == null || !(w.getItem() instanceof ItemModBow) || !((ItemModBow) w.getItem()).needArrow || p.capabilities.isCreativeMode) return;
        Item a = ((ItemModBow) w.getItem()).arrow;
        if (p.inventory.hasItem(a) || !Ammo.canShoot(p.inventory, a)) return; // Divine draws by itself, or there is nothing to shoot
        p.setItemInUse(w, w.getMaxItemUseDuration());
        e.setCanceled(true);
    }

    /** A Divine bow with loaded arrows: the shot takes a loaded arrow (the server shoots; the client does not predict from its inventory). */
    public static void onLoose(ArrowLooseEvent e) {
        ItemStack w = e.bow;
        EntityPlayer p = e.entityPlayer;
        if (w == null || !(w.getItem() instanceof ItemModBow) || divineInfinite(p, w) || !Ammo.has(w, ((ItemModBow) w.getItem()).arrow)) return;
        e.setCanceled(true);
        if (!p.worldObj.isRemote) bow(w, p.worldObj, p, e.charge);
    }

    /** ItemModBow.onPlayerStoppedUsing after its event, with the arrow taken from the loaded ammo. */
    static void bow(ItemStack w, World world, EntityPlayer p, int charge) {
        ItemModBow bow = (ItemModBow) w.getItem();
        float timeRatio = ItemModBow.DEFAULT_MAX_USE_DURATION / bow.getMaxItemUseDuration(w); // integer division, as in Divine
        float f = ((float) charge / 20.0F) * timeRatio;
        f = (f * f + f * 2) / 3;
        if ((double) f < 0.1) return;
        if (f > 1) f = 1;
        EntityDivineArrow arrow = bow.arrow != null && bow.arrowTex == null
            ? new EntityDivineArrow(world, p, f * 2, bow.damageMin, bow.damageMax, bow.arrow.getUnlocalizedName().replace("item.", ""))
            : new EntityDivineArrow(world, p, f * 2, bow.damageMin, bow.damageMax, bow.arrowTex);
        arrow.setAmmoItem(bow.arrow);
        if (f == 1) arrow.setIsCritical(true);
        int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, w);
        if (power > 0) arrow.setDamage(arrow.getDamage() + (double) power * 0.5 + 0.5);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, w);
        if (punch > 0) arrow.setKnockbackStrength(punch);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, w) > 0) arrow.setFire(100);
        if (!bow.unbreakable) w.damageItem(1, p);
        world.playSoundAtEntity(p, bow.sound, 1.0F, 1.0F / (p.getRNG().nextFloat() * 0.4F + 1.2F) + f * 0.5F);
        Ammo.spendShot(p.inventory, bow.arrow);
        world.spawnEntityInWorld(arrow);
    }
}
