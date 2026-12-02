package com.divinerpgextended.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.entities.twilight.EntityKarot;
import net.divinerpg.entities.twilight.EntityTwilightDemon;
import net.divinerpg.entities.twilight.projectile.EntityTwilightDemonShot;
import net.divinerpg.utils.blocks.VanillaBlocks;
import net.divinerpg.utils.items.TwilightItemsOther;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.google.common.collect.Multimap;

import com.divinerpgextended.realm.Realm;


/**
 * Bosses of the Mortum Demonic Circle:
 * <ul>
 * <li>Twilight Demon is a mage. He can be hurt only by a phaser (anything else is x{@link #NON_PHASER}); bowstrings snap near him. Instead of Divine projectiles (nausea) he casts spells in turn every {@link #SPELL} ticks: runes under the target's feet
 * explode after {@link #RUNE_FUSE} ticks (move away), a "blink" - he teleports around the courtyard and hits with three shadow projectiles.
 * Dilemma: three phases; at 2/3 and 1/3 health he freezes ({@link #OFFER} ticks, invulnerable) and
 * offers to part ways. If left alone, he goes into the darkness: the victory is counted, but the trophies are only for this phase. If hit, the fight
 * continues and he is angrier: in phase 2 he shoots more often and summons demons, in phase 3 - darkness (blindness) and a crowd. A full victory gives
 * all the trophies.</li>
 * <li>Karot is a mirror. He copies the gear of whoever he fights: hits like his weapon, takes a blow like his armor.
 * You came in top gear - hard, but also more trophies (by the strongest gear during the fight); naked - easy and modest.
 * An armor tier is not required against Karot ({@link BossDamage}).</li>
 * </ul>
 */
public class MortumBosses {

    /** The Twilight Demon's minions: the Demon's entity id (int). The archer's runners and the Dramcryx's adds saved by older builds carry it as a boolean ({@link ArenaCalm#KEEP} now). */
    public static final String DEMON_ADD = "dreDemonAdd";
    public static final String PHASE = "drePhase", OFFER_LEFT = "dreOffer", MIRROR_W = "dreMirrorW", MIRROR_A = "dreMirrorA",
        MAX_POWER = "dreMirrorMax", STAGE = "dreStage", SPIRE = "dreSpire", FOCUS_OUT = "dreFocusOut", HINT = "dreHint";
    /**
     * Tower fight: at these fractions of health the Demon goes one floor up (courtyard - hall - library - laboratory - chambers - top
     * floor - crown hall); floors are counted from the platform floor.
     */
    public static final float[] STAGE_AT = { 0.85F, 0.72F, 0.60F, 0.48F, 0.36F, 0.24F };
    public static final int[] STAGE_FLOOR = { 0, 7, 14, 21, 28, 35 };
    /** The focus in the crown is broken - after this many ticks the Demon lights it again. */
    public static final int FOCUS_RELIGHT = 600;
    public static final float GUST = 1.4F;
    public static final int OFFER = 200;
    public static final float NON_PHASER = 0.1F, RUNE_DMG = 10;
    public static final int SPELL = 80, RUNE_FUSE = 30, RUNES = 3, BOLTS = 3;
    /** A weapon with this damage - Karot hits with full Divine strength; a fist - 0.2, top weapons - up to x3. */
    public static final float MIRROR_REF = 10F;
    /**
     * Karot reflects projectiles: to the shooter - REFLECT of the damage. Every GAZE_EVERY ticks he goes to the mirror wall and for GAZE ticks
     * looks into the mirror - he stands still, and projectiles hit him GAZE_DMG times harder. Melee - always.
     */
    public static final int GAZE_EVERY = 160, GAZE = 60;
    public static final float REFLECT = 0.5F, GAZE_DMG = 1.5F;
    public static final String GAZE_LEFT = "dreGaze";

    // ---------------- Twilight Demon ----------------

    public static int phase(EntityLivingBase e) {
        return e.getEntityData().getInteger(PHASE);
    }

    /** Armed runes of each Demon's spell: {x, y, z, explosion tick} (weak keys: a Demon gone from the world takes his runes along). */
    private static final Map<EntityTwilightDemon, List<double[]>> ARMED_RUNES = new WeakHashMap<EntityTwilightDemon, List<double[]>>();

    static List<double[]> armedRunes(EntityTwilightDemon d) {
        List<double[]> l = ARMED_RUNES.get(d);
        if (l == null) ARMED_RUNES.put(d, l = new ArrayList<double[]>());
        return l;
    }

    // ---------------- steps of the rule listeners

    /** The server turns of the Demon and Karot (a step of LivingTicks; it runs before Divine's own onLivingUpdate, as the turns did from inside it). */
    public static void onUpdate(LivingUpdateEvent e) {
        if (e.entityLiving instanceof EntityTwilightDemon) demonTurn((EntityTwilightDemon) e.entityLiving);
        else if (e.entityLiving instanceof EntityKarot) karotTurn((EntityKarot) e.entityLiving);
    }

    /** The Demon dodges ({@link #demonDodges}), Karot's mirror reflects ({@link #mirrorReflects}): a step of Combat, before the other hit rules. */
    public static void onAttack(LivingAttackEvent e) {
        EntityLivingBase v = e.entityLiving;
        if (v.worldObj.isRemote) return;
        if (v instanceof EntityTwilightDemon && demonDodges((EntityTwilightDemon) v, e.source)
            || v instanceof EntityKarot && mirrorReflects((EntityKarot) v, e.source, e.ammount)) e.setCanceled(true);
    }

    /**
     * The trophies of the Demon and Karot join the drops first (a step of Combat, the first drop rule), where Divine's dropFewItems puts its
     * own: only while mobs drop loot (the doMobLoot rule), and the later drop rules see them.
     */
    public static void onDrops(LivingDropsEvent e) {
        EntityLivingBase v = e.entityLiving;
        if (v.worldObj.isRemote || !(v instanceof EntityTwilightDemon || v instanceof EntityKarot) || v.isChild()
            || !v.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) return;
        List<ItemStack> won = v instanceof EntityTwilightDemon ? trophies((EntityTwilightDemon) v) : trophies((EntityKarot) v);
        for (ItemStack s : won) {
            EntityItem item = new EntityItem(v.worldObj, v.posX, v.posY + 1, v.posZ, s); // as entityDropItem(s, 1) puts it
            item.delayBeforeCanPickup = 10;
            e.drops.add(item);
        }
    }

    /** The Demon casts spells instead of Divine's projectiles (nausea): his shots never join the world (a step of EntityRules). */
    public static void onJoin(EntityJoinWorldEvent e) {
        if (!e.world.isRemote && e.entity instanceof EntityTwilightDemonShot && ((EntityThrowable) e.entity).getThrower() instanceof EntityTwilightDemon) e.setCanceled(true);
    }

    /** The Demon's server turn ({@link #onUpdate}): runes, the offer, tower floors, spells and summons. */
    public static void demonTurn(EntityTwilightDemon d) {
        NBTTagCompound tag = d.getEntityData();
        WorldServer ws = (WorldServer) d.worldObj;
        burnRunes(d, ws);
        int offer = tag.getInteger(OFFER_LEFT);
        if (offer > 0) {
            d.motionX = d.motionZ = 0;
            d.getNavigator().clearPathEntity();
            if (offer % 5 == 0) ws.func_147487_a("portal", d.posX, d.posY + 2, d.posZ, 20, 1.5, 1.5, 1.5, 0.5);
            tag.setInteger(OFFER_LEFT, offer - 1);
            if (offer == 1) leave(d);
            return;
        }
        int phase = tag.getInteger(PHASE);
        float f = d.getHealth() / d.getMaxHealth();
        int stage = tag.getInteger(STAGE);
        int[] sp = spire(d);
        if (sp != null && stage < STAGE_AT.length && f <= STAGE_AT[stage]) {
            climb(d, stage + 1);
            return;
        }
        if (phase == 0 && f <= 2 / 3F || phase == 1 && f <= 1 / 3F) {
            tag.setInteger(OFFER_LEFT, OFFER);
            say(d, "dre.chat.demon_offer");
            d.worldObj.playSoundAtEntity(d, "mob.wither.idle", 2.0F, 0.5F);
            return;
        }
        if (sp != null && stage == STAGE_AT.length) crownTick(d, sp);
        EntityPlayer target = d.worldObj.getClosestVulnerablePlayerToEntity(d, 40);
        if (target != null && d.ticksExisted % SPELL == 0) {
            int spell = d.ticksExisted / SPELL % 2;
            if (spell == 0) runes(d, target);
            else blink(d, target, BOLTS + (stage >= 2 ? 2 : 0));
        }
        if ((phase >= 1 || stage >= 1) && d.ticksExisted % 300 == 0) summon(d, net.divinerpg.entities.twilight.EntityMortumDemon.class, phase >= 2 || stage >= 5 ? 3 : 2);
        if (stage >= 3 && d.ticksExisted % 200 == 100) fumes(d);
        if (stage >= 4 && d.ticksExisted % 240 == 60) gust(d);
        if ((phase >= 2 || stage >= 5) && d.ticksExisted % 200 == 0) {
            for (EntityPlayer p : players(d, 30)) p.addPotionEffect(new PotionEffect(Potion.blindness.id, 70, 0));
            d.worldObj.playSoundAtEntity(d, "mob.wither.ambient", 2.0F, 0.4F);
            summon(d, net.divinerpg.entities.twilight.EntitySoulSpider.class, 5);
        }
    }

    /** Runes around the target: they glow for RUNE_FUSE ticks, then explode (damage and launch for those nearby; blocks stay intact). */
    public static int runes(EntityTwilightDemon d, EntityLivingBase t) {
        int n = 0;
        for (int i = 0; i < RUNES; i++) {
            double x = i == 0 ? t.posX : t.posX + (d.getRNG().nextDouble() - 0.5) * 7, z = i == 0 ? t.posZ : t.posZ + (d.getRNG().nextDouble() - 0.5) * 7;
            armedRunes(d).add(new double[] { x, t.posY, z, d.worldObj.getTotalWorldTime() + RUNE_FUSE });
            n++;
        }
        d.worldObj.playSoundAtEntity(t, "mob.wither.idle", 0.7F, 1.6F);
        return n;
    }

    // ---------------- tower: fight by floors

    /** Center of the tower arena {x, z} (null - the Demon was not summoned at a tower). Remembered on the first turn in the arena. */
    public static int[] spire(EntityTwilightDemon d) {
        NBTTagCompound tag = d.getEntityData();
        int[] s = tag.getIntArray(SPIRE);
        if (s.length == 2) return s;
        int[] h = LairSummons.home(d);
        if (h == null || tag.getInteger(STAGE) > 0 || !Realm.MORTUM.is(d.worldObj))
            return null;
        if (com.divinerpgextended.world.twilight.MortumArenas.typeAt(d.worldObj, h) != com.divinerpgextended.world.twilight.MortumArenas.Type.DEMON) return null;
        s = new int[] { h[0], h[2] };
        tag.setIntArray(SPIRE, s);
        return s;
    }

    /** Floor of the fight stage (stage 1..6) in the world. */
    public static int floorOf(int stage) {
        return com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TOP + STAGE_FLOOR[stage - 1];
    }

    /** The player is on the Demon's floor: inside the tower and between the floor and the ceiling of the stage. */
    public static boolean onFloor(EntityTwilightDemon d, EntityPlayer p) {
        int stage = d.getEntityData().getInteger(STAGE);
        int[] sp = d.getEntityData().getIntArray(SPIRE);
        if (stage <= 0 || sp.length != 2) return true;
        double tx = sp[0] + com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TX + 0.5, tz = sp[1] + com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TZ + 0.5;
        double dx = p.posX - tx, dz = p.posZ - tz;
        int fl = floorOf(stage);
        return dx * dx + dz * dz <= (com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TR + 0.5) * (com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TR + 0.5)
            && p.posY >= fl && p.posY <= fl + 7;
    }

    /** Go up to floor stage: smoke, teleport to a free spot of the floor, leash to the floor, a word to the players. */
    public static boolean climb(EntityTwilightDemon d, int stage) {
        int[] sp = spire(d);
        if (sp == null) return false;
        NBTTagCompound tag = d.getEntityData();
        tag.setInteger(STAGE, stage);
        WorldServer ws = (WorldServer) d.worldObj;
        ws.func_147487_a("largesmoke", d.posX, d.posY + 2, d.posZ, 60, 1.2, 2, 1.2, 0.05);
        int tx = sp[0] + com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TX, tz = sp[1] + com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TZ;
        int fl = floorOf(stage);
        int[][] spots = { { 0, 3 }, { 0, -3 }, { 3, 0 }, { -3, 0 }, { 2, 2 }, { -2, -2 }, { 0, 0 } };
        int[] at = spots[0];
        double ox = d.posX, oy = d.posY, oz = d.posZ;
        for (int[] s : spots) {
            d.setPosition(tx + s[0] + 0.5, fl + 1, tz + s[1] + 0.5);
            if (d.worldObj.getCollidingBoundingBoxes(d, d.boundingBox).isEmpty()) {
                at = s;
                break;
            }
        }
        d.setPosition(ox, oy, oz);
        d.motionX = d.motionY = d.motionZ = 0;
        d.fallDistance = 0;
        d.getNavigator().clearPathEntity();
        d.setPositionAndUpdate(tx + at[0] + 0.5, fl + 1, tz + at[1] + 0.5);
        LairSummons.leash(d, tx + at[0], fl + 1, tz + at[1], com.divinerpgextended.world.twilight.MortumArenas.SPIRE_TR - 1);
        ws.func_147487_a("portal", d.posX, d.posY + 2, d.posZ, 60, 1, 2, 1, 0.6);
        d.worldObj.playSoundAtEntity(d, "mob.endermen.portal", 2.0F, 0.4F);
        if (stage == STAGE_AT.length) {
            relight(d, sp);
            say(d, "dre.chat.demon_crown");
        } else say(d, stage == 1 ? "dre.chat.demon_tower" : "dre.chat.demon_climb");
        return true;
    }

    static boolean focusLit(net.minecraft.world.World w, int[] sp) {
        int[] f = com.divinerpgextended.world.twilight.MortumArenas.crownFocus();
        return w.getBlock(sp[0] + f[0], f[1], sp[1] + f[2]) == com.divinerpgextended.world.twilight.MortumArenas.focusBlock();
    }

    /** Light the main focus on the pedestal of the crown hall. */
    public static void relight(EntityTwilightDemon d, int[] sp) {
        int[] f = com.divinerpgextended.world.twilight.MortumArenas.crownFocus();
        d.worldObj.setBlock(sp[0] + f[0], f[1], sp[1] + f[2], com.divinerpgextended.world.twilight.MortumArenas.focusBlock(), 0, 3);
        d.getEntityData().setInteger(FOCUS_OUT, 0);
        ((WorldServer) d.worldObj).func_147487_a("witchMagic", sp[0] + f[0] + 0.5, f[1] + 0.5, sp[1] + f[2] + 0.5, 40, 0.5, 0.5, 0.5, 0.1);
    }

    /** Crown hall: a thread stretches from the burning focus to the Demon; a broken focus is lit again by the Demon after FOCUS_RELIGHT ticks. */
    private static void crownTick(EntityTwilightDemon d, int[] sp) {
        NBTTagCompound tag = d.getEntityData();
        int[] f = com.divinerpgextended.world.twilight.MortumArenas.crownFocus();
        double fx = sp[0] + f[0] + 0.5, fy = f[1] + 0.5, fz = sp[1] + f[2] + 0.5;
        if (focusLit(d.worldObj, sp)) {
            if (d.ticksExisted % 4 == 0) {
                WorldServer ws = (WorldServer) d.worldObj;
                for (int i = 1; i < 6; i++) {
                    double k = i / 6.0;
                    ws.func_147487_a("witchMagic", fx + (d.posX - fx) * k, fy + (d.posY + 2 - fy) * k, fz + (d.posZ - fz) * k, 1, 0, 0, 0, 0);
                }
            }
            return;
        }
        int out = tag.getInteger(FOCUS_OUT) + 1;
        tag.setInteger(FOCUS_OUT, out);
        if (out == 1) say(d, "dre.chat.demon_focus_broken");
        if (out >= FOCUS_RELIGHT) {
            relight(d, sp);
            say(d, "dre.chat.demon_focus_relit");
            d.worldObj.playSoundAtEntity(d, "mob.wither.idle", 2.0F, 0.6F);
        }
    }

    /** Poisonous fumes (laboratory and above): poison and nausea for those nearby. */
    public static int fumes(EntityTwilightDemon d) {
        int n = 0;
        ((WorldServer) d.worldObj).func_147487_a("mobSpell", d.posX, d.posY + 1, d.posZ, 80, 3.5, 1.2, 3.5, 0.5);
        for (EntityPlayer p : players(d, 7)) {
            p.addPotionEffect(new PotionEffect(Potion.poison.id, 80, 0));
            p.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0));
            n++;
        }
        d.worldObj.playSoundAtEntity(d, "mob.witch.idle", 1.5F, 0.5F);
        return n;
    }

    /** Gust (chambers and above): throws away from the Demon and upward - toward the windows and the stairs. */
    public static int gust(EntityTwilightDemon d) {
        int n = 0;
        ((WorldServer) d.worldObj).func_147487_a("cloud", d.posX, d.posY + 1, d.posZ, 60, 2.5, 0.8, 2.5, 0.3);
        for (EntityPlayer p : players(d, 8)) {
            double dx = p.posX - d.posX, dz = p.posZ - d.posZ, l = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
            p.addVelocity(dx / l * GUST, 0.45, dz / l * GUST);
            p.velocityChanged = true;
            n++;
        }
        d.worldObj.playSoundAtEntity(d, "mob.enderdragon.wings", 2.0F, 0.6F);
        return n;
    }

    /** Blink: to a random spot of the courtyard (within the leash) and three shadow projectiles at the target. */
    public static int blink(EntityTwilightDemon d, EntityLivingBase t) {
        return blink(d, t, BOLTS);
    }

    /** Blink with bolts shadow projectiles in a fan. */
    public static int blink(EntityTwilightDemon d, EntityLivingBase t, int bolts) {
        int[] h = LairSummons.home(d);
        WorldServer ws = (WorldServer) d.worldObj;
        ws.func_147487_a("largesmoke", d.posX, d.posY + 1.5, d.posZ, 30, 0.6, 1, 0.6, 0.02);
        if (h != null) {
            for (int a = 0; a < 8; a++) {
                double ang = d.getRNG().nextDouble() * Math.PI * 2, r = Math.min(6, h[3] - 2) + d.getRNG().nextDouble() * Math.max(0, h[3] - 8);
                double x = h[0] + 0.5 + Math.cos(ang) * r, z = h[2] + 0.5 + Math.sin(ang) * r;
                double ox = d.posX, oy = d.posY, oz = d.posZ;
                d.setPosition(x, h[1], z);
                if (d.worldObj.getCollidingBoundingBoxes(d, d.boundingBox).isEmpty()) {
                    d.setPositionAndUpdate(x, h[1], z);
                    break;
                }
                d.setPosition(ox, oy, oz);
            }
        }
        d.worldObj.playSoundAtEntity(d, "mob.endermen.portal", 1.5F, 0.5F);
        int n = 0;
        for (int i = 0; i < bolts; i++) {
            com.divinerpgextended.entity.EntityShadowBolt b = new com.divinerpgextended.entity.EntityShadowBolt(d.worldObj, d);
            double dx = t.posX - d.posX, dy = t.posY + t.height / 2 - (d.posY + d.getEyeHeight()), dz = t.posZ - d.posZ;
            double ang = Math.toRadians((i - (bolts - 1) / 2.0) * 8);
            double rx = dx * Math.cos(ang) - dz * Math.sin(ang), rz = dx * Math.sin(ang) + dz * Math.cos(ang);
            b.setThrowableHeading(rx, dy, rz, 1.3F, 0);
            if (d.worldObj.spawnEntityInWorld(b)) n++;
        }
        return n;
    }

    /** Runes: sparks while armed, explosion on schedule. */
    private static void burnRunes(EntityTwilightDemon d, WorldServer ws) {
        if (armedRunes(d).isEmpty()) return;
        long now = ws.getTotalWorldTime();
        for (java.util.Iterator<double[]> it = armedRunes(d).iterator(); it.hasNext();) {
            double[] r = it.next();
            double x = r[0], y = r[1], z = r[2];
            if (now < r[3]) {
                if (now % 4 == 0) ws.func_147487_a("witchMagic", x, y + 0.1, z, 12, 0.9, 0.02, 0.9, 0);
                continue;
            }
            it.remove();
            ws.func_147487_a("largeexplode", x, y + 0.5, z, 3, 0.5, 0.2, 0.5, 0);
            ws.playSoundEffect(x, y, z, "random.explode", 1.0F, 1.3F);
            for (EntityPlayer p : players(ws, x, y, z, 2.2)) {
                p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(d, d), RUNE_DMG);
                p.addVelocity(0, 0.7, 0);
                p.velocityChanged = true;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<EntityPlayer> players(net.minecraft.world.World w, double x, double y, double z, double r) {
        return w.getEntitiesWithinAABB(EntityPlayer.class, net.minecraft.util.AxisAlignedBB.getBoundingBox(x - r, y - 1, z - r, x + r, y + 3, z + r));
    }

    /** Bowstrings snap near the Demon. */
    public static void onLoose(net.minecraftforge.event.entity.player.ArrowLooseEvent e) {
        EntityPlayer p = e.entityPlayer;
        if (p.worldObj.isRemote) return;
        if (p.worldObj.getEntitiesWithinAABB(EntityTwilightDemon.class, p.boundingBox.expand(40, 20, 40)).isEmpty()) return;
        e.setCanceled(true);
        p.worldObj.playSoundAtEntity(p, "random.break", 0.8F, 1.4F);
        ((WorldServer) p.worldObj).func_147487_a("witchMagic", p.posX, p.posY + 1.2, p.posZ, 10, 0.3, 0.3, 0.3, 0.05);
    }

    @SuppressWarnings("unchecked")
    private static List<EntityPlayer> players(Entity d, double r) {
        return d.worldObj.getEntitiesWithinAABB(EntityPlayer.class, d.boundingBox.expand(r, r / 2, r));
    }

    private static void say(Entity d, String key) {
        for (EntityPlayer p : players(d, 40)) {
            ChatComponentTranslation m = new ChatComponentTranslation(key);
            m.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE).setItalic(true);
            p.addChatMessage(m);
        }
    }

    private static void summon(EntityLivingBase boss, Class<? extends EntityLiving> kind, int max) {
        int alive = 0;
        for (Object o : boss.worldObj.getEntitiesWithinAABB(EntityLiving.class, boss.boundingBox.expand(30, 15, 30)))
            if (((Entity) o).getEntityData().getInteger(DEMON_ADD) == boss.getEntityId()) alive++;
        for (int i = 0; i < 2 && alive + i < max; i++) {
            EntityLiving m = com.divinerpgextended.DreUtil.newEntity(kind, boss.worldObj);
            if (m == null) continue; // no constructor (World)
            double a = boss.worldObj.rand.nextDouble() * Math.PI * 2;
            m.setLocationAndAngles(boss.posX + Math.cos(a) * 5, boss.posY + 0.5, boss.posZ + Math.sin(a) * 5, 0, 0);
            if (!boss.worldObj.getCollidingBoundingBoxes(m, m.boundingBox).isEmpty()) continue;
            m.getEntityData().setInteger(DEMON_ADD, boss.getEntityId());
            BossMinions.mark(m, boss);
            boss.worldObj.spawnEntityInWorld(m);
        }
    }

    /**
     * For a hit on the Demon ({@link #onAttack}): true - the hit does not go through. In the tower he can't be reached while you are not on
     * his floor (from outside, through windows, from the stairs); in the crown hall - while the main focus burns. A hit during the offer is
     * a refusal: the fight continues, the phase advances.
     */
    public static boolean demonDodges(EntityTwilightDemon dm, DamageSource source) {
        NBTTagCompound tag = dm.getEntityData();
        int stage = tag.getInteger(STAGE);
        int[] sp = tag.getIntArray(SPIRE);
        if (stage > 0 && sp.length == 2 && source != DamageSource.outOfWorld && tag.getInteger(OFFER_LEFT) <= 0) {
            EntityPlayer by = source.getEntity() instanceof EntityPlayer ? (EntityPlayer) source.getEntity() : null;
            String why = by != null && !onFloor(dm, by) ? "dre.chat.demon_floor" : stage == STAGE_AT.length && focusLit(dm.worldObj, sp) ? "dre.chat.demon_focus" : null;
            if (why != null) {
                ((WorldServer) dm.worldObj).func_147487_a("witchMagic", dm.posX, dm.posY + 2, dm.posZ, 12, 0.6, 1, 0.6, 0.05);
                long now = dm.worldObj.getTotalWorldTime();
                if (by != null && now - tag.getLong(HINT) > 100) {
                    tag.setLong(HINT, now);
                    ChatComponentTranslation m = new ChatComponentTranslation(why);
                    m.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE).setItalic(true);
                    by.addChatMessage(m);
                }
                return true;
            }
        }
        if (tag.getInteger(OFFER_LEFT) <= 0) return false;
        if (!(source.getEntity() instanceof EntityPlayer)) return true;
        tag.setInteger(OFFER_LEFT, 0);
        tag.setInteger(PHASE, tag.getInteger(PHASE) + 1);
        say(dm, tag.getInteger(PHASE) >= 2 ? "dre.chat.demon_refuse2" : "dre.chat.demon_refuse");
        dm.worldObj.playSoundAtEntity(dm, "mob.wither.spawn", 1.5F, 0.6F);
        return true;
    }

    /** Left: the victory is counted for those who fought, trophies of this phase. */
    private static void leave(EntityTwilightDemon d) {
        int phase = d.getEntityData().getInteger(PHASE);
        say(d, "dre.chat.demon_leave");
        ((WorldServer) d.worldObj).func_147487_a("largesmoke", d.posX, d.posY + 2, d.posZ, 60, 1.5, 2, 1.5, 0.05);
        d.entityDropItem(new ItemStack(TwilightItemsOther.mortumSoul, 6 + phase * 4), 1);
        EntityPlayer near = d.worldObj.getClosestPlayerToEntity(d, 40);
        MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(d, near != null ? DamageSource.causePlayerDamage(near) : DamageSource.generic));
        d.setDead();
    }

    /** The Demon's trophies ({@link #onDrops}): a full victory (phase 3) - a statue and more souls. Halite weapons are taken out by HaliteDrops. */
    public static List<ItemStack> trophies(EntityTwilightDemon d) {
        List<ItemStack> l = new ArrayList<ItemStack>();
        if (phase(d) < 2) return l;
        l.add(new ItemStack(TwilightItemsOther.mortumSoul, 16));
        l.add(new ItemStack(Item.getItemFromBlock(VanillaBlocks.twilightDemonStatue)));
        return l;
    }

    /** Karot's trophies ({@link #onDrops}): souls by the strongest gear he mirrored, a statue for top gear. */
    public static List<ItemStack> trophies(EntityKarot k) {
        List<ItemStack> l = new ArrayList<ItemStack>();
        float power = k.getEntityData().getFloat(MAX_POWER);
        l.add(new ItemStack(TwilightItemsOther.mortumSoul, 4 + (int) (power * 4)));
        if (power >= 1.5F) l.add(new ItemStack(Item.getItemFromBlock(VanillaBlocks.karotStatue)));
        return l;
    }

    // ---------------- Karot ----------------

    /** Damage of the weapon in hand (as in the tooltip: 1 + the item's damage modifiers). */
    @SuppressWarnings("unchecked")
    public static float weaponDamage(EntityPlayer p) {
        ItemStack s = p.getHeldItem();
        float d = 1;
        if (s == null) return d;
        Multimap<String, AttributeModifier> m = s.getAttributeModifiers();
        for (AttributeModifier a : m.get(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName())) d += a.getAmount();
        return d;
    }

    /** Mirror strength: 0 - naked with a fist, 1 - average, 3+ - top. */
    public static float power(float weapon, int armor) {
        return weapon / 10F + armor / 20F;
    }

    /** Karot's server turn ({@link #onUpdate}): mirrors the fighter's gear, looks into the mirror on schedule. */
    public static void karotTurn(EntityKarot k) {
        if (k.ticksExisted % 10 == 0) mirror(k);
        gazeTick(k);
    }

    private static void mirror(EntityKarot k) {
        EntityLivingBase t = k.getAttackTarget();
        if (!(t instanceof EntityPlayer)) t = k.worldObj.getClosestVulnerablePlayerToEntity(k, 40);
        if (!(t instanceof EntityPlayer)) return;
        EntityPlayer p = (EntityPlayer) t;
        float w = weaponDamage(p);
        int a = p.getTotalArmorValue();
        NBTTagCompound tag = k.getEntityData();
        if (Math.abs(tag.getFloat(MIRROR_W) - w) > 0.01 || tag.getInteger(MIRROR_A) != a) {
            tag.setFloat(MIRROR_W, w);
            tag.setInteger(MIRROR_A, a);
            ((WorldServer) k.worldObj).func_147487_a("mobSpell", k.posX, k.posY + 2, k.posZ, 30, 1.5, 1.5, 1.5, 1);
            k.worldObj.playSoundAtEntity(k, "random.orb", 1.0F, 0.5F);
        }
        tag.setFloat(MAX_POWER, Math.max(tag.getFloat(MAX_POWER), power(w, a)));
    }

    /** Karot's turn: looks into the mirror (stands, sparks) or goes to the mirror on schedule. */
    private static void gazeTick(EntityKarot k) {
        if (LairSummons.home(k) == null) return;
        NBTTagCompound tag = k.getEntityData();
        int g = tag.getInteger(GAZE_LEFT);
        if (g > 0) {
            tag.setInteger(GAZE_LEFT, g - 1);
            k.motionX = k.motionZ = 0;
            k.getNavigator().clearPathEntity();
            if (g % 5 == 0) ((WorldServer) k.worldObj).func_147487_a("magicCrit", k.posX, k.posY + k.height, k.posZ, 6, 0.4, 0.3, 0.4, 0.05);
            return;
        }
        if (k.ticksExisted % GAZE_EVERY == GAZE_EVERY / 2 && k.worldObj.getClosestVulnerablePlayerToEntity(k, 40) != null) gaze(k);
    }

    /** Go to the mirror wall and freeze: projectiles hurt him again. */
    public static boolean gaze(EntityKarot k) {
        int[] h = LairSummons.home(k);
        if (h == null) return false;
        int m = com.divinerpgextended.world.twilight.MortumArenas.MIRROR_H - 3; // Karot is 3.25 wide - he touches the mirrors from closer
        int[][] spots = { { m, -4 }, { m, 4 }, { -m, -4 }, { -m, 4 }, { -4, m }, { 4, m }, { -4, -m }, { 4, -m } };
        int start = k.getRNG().nextInt(spots.length);
        double ox = k.posX, oy = k.posY, oz = k.posZ;
        for (int i = 0; i < spots.length; i++) {
            int[] s = spots[(start + i) % spots.length];
            k.setPosition(h[0] + s[0] + 0.5, h[1], h[2] + s[1] + 0.5);
            if (!k.worldObj.getCollidingBoundingBoxes(k, k.boundingBox).isEmpty()) continue;
            k.setPosition(ox, oy, oz);
            ((WorldServer) k.worldObj).func_147487_a("portal", ox, oy + 1, oz, 30, 0.6, 1, 0.6, 0.5);
            k.setPositionAndUpdate(h[0] + s[0] + 0.5, h[1], h[2] + s[1] + 0.5);
            k.rotationYaw = k.rotationYawHead = (float) Math.toDegrees(Math.atan2(s[0], -s[1])); // facing the wall
            k.getEntityData().setInteger(GAZE_LEFT, GAZE);
            k.worldObj.playSoundAtEntity(k, "random.glass", 1.2F, 0.6F);
            return true;
        }
        k.setPosition(ox, oy, oz);
        return false;
    }

    /** For a hit on Karot ({@link #onAttack}): true - a projectile at him while he is not looking into the mirror is reflected back at the shooter. */
    public static boolean mirrorReflects(EntityKarot k, DamageSource source, float amount) {
        if (LairSummons.home(k) == null) return false;
        Entity direct = source.getSourceOfDamage(), owner = source.getEntity();
        if (direct == null || direct == owner || k.getEntityData().getInteger(GAZE_LEFT) > 0) return false; // melee or the mirror window
        ((WorldServer) k.worldObj).func_147487_a("magicCrit", k.posX, k.posY + k.height / 2, k.posZ, 15, 0.6, 0.8, 0.6, 0.2);
        k.worldObj.playSoundAtEntity(k, "random.glass", 0.8F, 1.6F);
        direct.setDead();
        if (owner instanceof EntityLivingBase && owner != k) ((EntityLivingBase) owner).attackEntityFrom(DamageSource.causeThornsDamage(k), amount * REFLECT);
        return true;
    }

    /** Karot hits like the player's weapon and takes a blow like the player's armor. The Twilight Demon is pierced only by a phaser. */
    public static void onHurt(LivingHurtEvent e) {
        if (e.entityLiving.worldObj.isRemote) return;
        if (e.entityLiving instanceof EntityTwilightDemon && e.source != DamageSource.outOfWorld
            && com.divinerpgextended.perk.RangedRoles.kind(e.source.getSourceOfDamage()) != com.divinerpgextended.perk.RangedRoles.PHASER) {
            e.ammount *= NON_PHASER;
            ((WorldServer) e.entityLiving.worldObj).func_147487_a("witchMagic", e.entityLiving.posX, e.entityLiving.posY + 1.5, e.entityLiving.posZ, 8, 0.5, 0.8, 0.5, 0.05);
        }
        Entity src = e.source.getEntity();
        if (src instanceof EntityKarot && src.getEntityData().hasKey(MIRROR_W)) {
            e.ammount *= Math.max(0.2F, Math.min(3.0F, src.getEntityData().getFloat(MIRROR_W) / MIRROR_REF));
        } else if (e.entityLiving instanceof EntityKarot && e.entityLiving.getEntityData().hasKey(MIRROR_A)) {
            e.ammount *= 1 - Math.min(0.8F, e.entityLiving.getEntityData().getInteger(MIRROR_A) * 0.04F);
        }
        if (e.entityLiving instanceof EntityKarot && e.entityLiving.getEntityData().getInteger(GAZE_LEFT) > 0 && e.source.getSourceOfDamage() != e.source.getEntity())
            e.ammount *= GAZE_DMG;
    }
}
