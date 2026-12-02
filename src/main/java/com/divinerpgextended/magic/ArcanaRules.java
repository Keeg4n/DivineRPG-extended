package com.divinerpgextended.magic;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.divinerpg.items.arcana.ItemArcanaPotion;
import net.divinerpg.utils.events.ArcanaHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import com.divinerpgextended.boss.Boss;
import com.divinerpgextended.gear.DivineSet;
import com.divinerpgextended.gear.Gear;
import com.divinerpgextended.trinket.Trinket;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * The addon's arcana rules. All arcana spends from Divine's code arrive here (ArcanaHelper.useBar is patched,
 * {@link com.divinerpgextended.asm.ArcanaTransformer}) with the name of their owner ({@link #owner}: the item in hand or the Angelic flight):
 * <ul>
 * <li>weapon price and cooldown - from the {@link #SPECS} table (Divine weapons without their own pause fired every tick);</li>
 * <li>not enough arcana - nothing is spent and the recovery delay is not reset (in Divine it was reset);</li>
 * <li>delay after a spend {@link #DELAY} ticks (Crystal of Clarity - {@link #DELAY_CLARITY}, under a potion - none);</li>
 * <li>the Angelic set spends {@link #ANGELIC} of Divine's price on flight;</li>
 * <li>full Korma set: shots 20% cheaper, +50 to the supply ({@link ArcanaReserve#max});</li>
 * <li>arcana potions give not instant arcana but the "Arcana Regeneration" effect ({@link #buff}).</li>
 * </ul>
 * Arcane damage grows with the player's stage ({@link #stage}): from x1.0 on entering Arcana to x2.2 after Lady Luna.
 */
public final class ArcanaRules {

    public static final int DELAY = 40, DELAY_CLARITY = 15;
    /** Share of the Angelic set's flight price: it was 20 arcana/s, now 6. */
    public static final float ANGELIC = 0.3F, KORMA_DISCOUNT = 0.8F, KORMA_MAX = 50.0F;
    /** Potion effect: duration (ticks) and the recovery multiplier for weak and strong. */
    public static final int BUFF_TICKS = 45 * 20, BUFF_TICKS_STRONG = 60 * 20;

    /** Price (less than 0 - as in Divine) and cooldown in ticks. */
    static final class Spec {
        final float cost;
        final int cooldown;

        Spec(float cost, int cooldown) {
            this.cost = cost;
            this.cooldown = cooldown;
        }
    }

    static final Map<String, Spec> SPECS = new HashMap<String, Spec>();
    /** Starlight staff and Starlight are one Divine class: we tell them apart by their price (25 and 5). */
    static final float STARLIGHT_STAFF = 15F, STARLIGHT = 4F;
    public static final float MAGE_STAFF = 8F;
    public static final int MAGE_STAFF_COOLDOWN = 10;

    static {
        SPECS.put("ItemMeteorMash", new Spec(30, 10));
        SPECS.put("ItemCaptainsSparkler", new Spec(8, 4));
        SPECS.put("ItemFirefly", new Spec(4, 6));
        SPECS.put("ItemMeriksMissile", new Spec(30, 10));
        SPECS.put("ItemLaVekor", new Spec(5, 8));
        SPECS.put("ItemArcaniteBlaster", new Spec(30, 20));
        SPECS.put("ItemGeneralsStaff", new Spec(20, 12));
        SPECS.put("ItemGhostbane", new Spec(60, 40));
        SPECS.put("ItemEnderScepter", new Spec(40, 10));
        SPECS.put("ItemDivineAccumulator", new Spec(40, 10));
        SPECS.put("ItemAttractor", new Spec(10, 6));
        SPECS.put("ItemReflector", new Spec(10, 6));
        SPECS.put("ItemStaffStarlight", new Spec(-1, 5));
        SPECS.put(ItemMageStaff.OWNER, new Spec(MAGE_STAFF, MAGE_STAFF_COOLDOWN));
        SPECS.put("EnderBlink", new Spec(25, 8)); // End armor void step: a short cooldown - step after step while running
    }

    /** Last spend per player and weapon ("c"/"s" + uuid + owner): in single player the client and the server thread both write it. */
    private static final Map<String, Long> LAST_USE = new java.util.concurrent.ConcurrentHashMap<String, Long>();

    private ArcanaRules() {}

    public static EntityPlayer player(ArcanaHelper h) {
        return h.player;
    }

    static String simple(String owner) {
        int i = owner.lastIndexOf('.');
        return i < 0 ? owner : owner.substring(i + 1);
    }

    /** The price of this spend by the addon's rules (before the Korma discount). */
    public static float cost(String owner, float divineCost) {
        String s = simple(owner);
        if (FLIGHT_OWNER.equals(s)) return divineCost * ANGELIC;
        if ("ItemStaffStarlight".equals(s)) return divineCost >= 20 ? STARLIGHT_STAFF : STARLIGHT;
        Spec sp = SPECS.get(s);
        return sp != null && sp.cost >= 0 ? sp.cost : divineCost;
    }

    /** Full Korma set. */
    public static boolean korma(EntityPlayer p) {
        return p != null && com.divinerpgextended.gear.Gear.wears(p, com.divinerpgextended.gear.DivineSet.KORMA);
    }

    /** Full Vemos set. */
    public static boolean vemos(EntityPlayer p) {
        return p != null && com.divinerpgextended.gear.Gear.wears(p, com.divinerpgextended.gear.DivineSet.VEMOS);
    }

    /** Divine's arcana price of the Angelic set's flight: half a point twice a tick (EventArmorTick); no Divine item costs less than 5. */
    static final float FLIGHT_COST = 0.5F;
    static final String FLIGHT_OWNER = "EventArmorTick";

    /**
     * Who spends arcana in Divine's code (ArcanaHelper.useBar, through the arcana patch): the Angelic set's flight by its price, otherwise
     * the item in the player's hand - every Divine arcana item spends in its own use (right click, hit, release), while held. The name is
     * the first class up the item's class line that the rules know, otherwise the item's own class.
     */
    public static String owner(EntityPlayer p, float divineCost) {
        if (p == null) return "";
        if (divineCost == FLIGHT_COST && Gear.wears(p, DivineSet.ANGELIC)) return FLIGHT_OWNER;
        ItemStack s = p.getHeldItem();
        return s == null ? "" : ownerOf(s.getItem().getClass());
    }

    /** The owner name of an item class: the first class up its line the rules know (price, cooldown, sword), otherwise its own. */
    static String ownerOf(Class<?> item) {
        for (Class<?> c = item; c != null && c != Item.class; c = c.getSuperclass())
            if (SPECS.containsKey(c.getSimpleName()) || swordSpend(c.getSimpleName())) return c.getSimpleName();
        return item.getSimpleName();
    }

    /** Spends the add-on made ahead of Divine code that asks for them right after (the Storm Sword's ring): player -> owner. Server only. */
    private static final Map<EntityPlayer, String> PAID = new WeakHashMap<EntityPlayer, String>();

    /** The add-on has already made p's spend for owner: Divine's own ask for it, next in the same use, is refused. Server only. */
    public static void paidAhead(EntityPlayer p, String owner) {
        PAID.put(p, owner);
    }

    /** End of the server tick: a spend made ahead that Divine did not ask for (its use was cancelled) is forgotten. */
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) PAID.clear();
    }

    /**
     * ArcanaHelper.useBar as patched ({@link com.divinerpgextended.asm.ArcanaTransformer}): every arcana spend of Divine's code, by the
     * rules of its {@link #owner}; a spend the add-on already made ahead ({@link #paidAhead}) is refused.
     */
    public static boolean divineSpend(ArcanaHelper h, float divineCost) {
        if (h == null) return false;
        EntityPlayer p = player(h);
        String owner = owner(p, divineCost);
        if (p != null && !p.worldObj.isRemote && !PAID.isEmpty() && owner.equals(PAID.get(p))) {
            PAID.remove(p);
            return false;
        }
        return useBar(h, divineCost, owner);
    }

    /** Arcana spend by the add-on's rules: Divine's code (through {@link #divineSpend}) and the add-on's own spends name their owner. */
    public static boolean useBar(ArcanaHelper h, float divineCost, String owner) {
        if (h == null) return false;
        EntityPlayer p = player(h);
        String s = simple(owner);
        boolean armor = FLIGHT_OWNER.equals(s);
        float c = cost(owner, divineCost);
        if (!armor && korma(p)) c *= KORMA_DISCOUNT;
        if (!armor) c *= ArcaneEffects.costFactor(p); // Composure
        Spec sp = SPECS.get(s);
        String key = null;
        long now = 0;
        if (sp != null && sp.cooldown > 0 && p != null) {
            key = (p.worldObj.isRemote ? "c" : "s") + p.getUniqueID() + s + ("ItemStaffStarlight".equals(s) && divineCost < 20 ? "1" : "");
            now = p.worldObj.getTotalWorldTime();
            Long last = LAST_USE.get(key);
            if (last != null && now - last < sp.cooldown && now >= last) return false;
        }
        if (h.getBarValue() < c) return false; // not enough - we do not touch the recovery delay
        int was = h.regenDelay;
        h.removeValue(c); // Divine's spend (useBar itself comes here through the patch); its pause of 50 ticks is replaced below
        h.regenDelay = flowSpend(s) && swordFlow(p) ? was : delay(p);
        if (key != null) {
            if (LAST_USE.size() > 5000) LAST_USE.clear();
            LAST_USE.put(key, now);
        }
        return true;
    }

    /** Arcana sword spend per hit: the saber and blade (per click), the Shadow Sword (per impact), the arcane hit of Storm Sword and the Livicia Sword. */
    static boolean swordSpend(String s) {
        return "ItemArcaniumSaber".equals(s) || "ItemArcaniteBlade".equals(s) || "ItemShadowSword".equals(s) || "ArcaneEdge".equals(s);
    }

    /**
     * Spends that Arcana Flow lets through without a recovery pause: Arcana sword hits and the upkeep of summons (one payment a
     * second, {@link AnchorSummons#pay}). With the pause gone, regeneration (20 a second) covers two summons, with the Korma discount
     * even more - summons stay as long as the owner keeps the flow.
     */
    static boolean flowSpend(String s) {
        return swordSpend(s) || "Summon".equals(s);
    }

    /** Full Korma set, the Arcana Flow perk or the R8 arcana Crown: Arcana sword hits and summon upkeep do not stop arcana recovery. */
    public static boolean swordFlow(EntityPlayer p) {
        return p != null && (korma(p) || com.divinerpgextended.item.ArmorData.hasEquippedPerk(p, com.divinerpgextended.perk.Perk.ARCANA_FLOW));
    }

    /** Recovery delay after a spend. */
    public static int delay(EntityPlayer p) {
        if (p == null || p.worldObj.isRemote) return DELAY;
        if (buffMult(p) > 0) return 0;
        return com.divinerpgextended.accessory.Accessories.wears(p, Trinket.CLARITY_CRYSTAL) ? DELAY_CLARITY : DELAY;
    }

    /**
     * An arcana potion is drunk even at a full bar (in the add-on it is an effect, drunk in advance); Divine refuses it at exactly 200.
     * Right click into the air, both sides (the client draws the drinking).
     */
    public static void onPotionUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        if (s != null && s.getItem() instanceof ItemArcanaPotion && !p.isUsingItem()) p.setItemInUse(s, s.getMaxItemUseDuration());
    }

    /**
     * An arcana potion drunk (server): Divine has just added its arcana (ItemArcanaPotion.onEaten, in the same call) - it is taken back and
     * the potion gives the "Arcana Regeneration" effect instead ({@link #forceRegen}).
     */
    public static void onPotionDrunk(PlayerUseItemEvent.Finish e) {
        EntityPlayer p = e.entityPlayer;
        if (p.worldObj.isRemote || e.item == null || !(e.item.getItem() instanceof ItemArcanaPotion)) return;
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h == null) return;
        float amount = ((ItemArcanaPotion) e.item.getItem()).amountToAdd;
        h.setBarValue(h.getBarValue() - amount);
        forceRegen(h, amount, POTION_OWNER);
    }

    static final String POTION_OWNER = "ItemArcanaPotion";

    /**
     * Arcana given to the bar ({@link #onPotionDrunk} passes Divine's potion amount): for an arcana potion the "Arcana Regeneration" effect
     * instead, other owners get Divine's instant arcana.
     */
    public static void forceRegen(ArcanaHelper h, float amount, String owner) {
        if (h == null) return;
        EntityPlayer p = player(h);
        if (p != null && POTION_OWNER.equals(simple(owner))) {
            if (!p.worldObj.isRemote) buff(p, amount >= 200 ? 3 : 2, amount >= 200 ? BUFF_TICKS_STRONG : BUFF_TICKS);
            return;
        }
        h.forceRegen(amount);
    }

    /** The "Clarity" effect (arcana potions): no recovery delay, recovery x mult (2 or 3). */
    public static void buff(EntityPlayer p, int mult, int ticks) {
        ArcaneEffects.apply(p, ArcaneEffect.CLARITY, Math.max(1, mult - 1), ticks);
    }

    /** Recovery multiplier under Clarity or 0 if there is no effect. */
    public static int buffMult(EntityPlayer p) {
        int l = ArcaneEffects.level(p, ArcaneEffect.CLARITY);
        return l == 0 ? 0 : l + 1;
    }

    /** Bosses after entering Arcana: each +8% to the player's arcane damage. */
    static final Boss[] STAGE = { Boss.CADILLION_EDEN, Boss.CADILLION_WILDWOOD, Boss.CADILLION_APALACHIA, Boss.CADILLION_SKYTHERN,
        Boss.TWILIGHT_DEMON, Boss.KAROT, Boss.ETERNAL_ARCHER, Boss.TWINS, Boss.SOUL_FIEND, Boss.VAMACHERON, Boss.DRAMIX,
        Boss.PARASECTA, Boss.WRECK, Boss.RAGLOK, Boss.LADY_LUNA };
    public static final float PER_BOSS = 0.08F;

    public static float stage(EntityPlayer p) {
        if (p == null) return 1.0F;
        int n = 0;
        for (Boss b : STAGE) if (com.divinerpgextended.boss.ProgressSync.has(p, b)) n++; // on the client - by the mask sent over
        return 1.0F + PER_BOSS * n;
    }

    // ---------------- defense by arcana ----------------

    /** The share of incoming arcane damage that arcana takes, and the arcana price per unit of damage. */
    public static float shieldShare(EntityPlayer p) {
        float s = com.divinerpgextended.accessory.Accessories.wears(p, Trinket.ARCANE_WARD) ? 0.75F : 0.6F;
        return vemos(p) ? s + 0.1F : s;
    }

    public static float shieldCost(EntityPlayer p) {
        return com.divinerpgextended.accessory.Accessories.wears(p, Trinket.ARCANE_WARD) ? 1.0F : 2.0F;
    }

    /** Deduct part of the arcane damage from arcana. @return the damage that will reach health */
    public static float absorb(EntityPlayer p, float amount) {
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h == null || amount <= 0) return amount;
        float per = shieldCost(p), want = amount * shieldShare(p), can = h.getBarValue() / per, took = Math.min(want, can);
        if (took <= 0) return amount;
        if (p instanceof com.divinerpgextended.dummy.DummyGhost) com.divinerpgextended.dummy.DummyGhost.setBar(h, h.getBarValue() - took * per);
        else h.setBarValue(h.getBarValue() - took * per);
        h.regenDelay = Math.max(h.regenDelay, delay(p));
        return amount - took;
    }

}
