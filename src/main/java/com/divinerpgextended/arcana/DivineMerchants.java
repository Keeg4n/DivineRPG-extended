package com.divinerpgextended.arcana;

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.divinerpg.entities.arcana.EntityCaptianMerik;
import net.divinerpg.entities.arcana.EntityDatticon;
import net.divinerpg.entities.arcana.EntityVatticus;
import net.divinerpg.entities.arcana.EntityWarGeneral;
import net.divinerpg.entities.arcana.EntityZelus;
import net.divinerpg.entities.base.EntityDivineRPGVillager;
import net.divinerpg.entities.iceika.EntityWorkshopTinkerer;
import net.divinerpg.entities.vanilla.EntityJackOMan;
import net.divinerpg.entities.vanilla.EntityLivestockMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.divinerpgextended.bestiary.Bestiary;
import com.divinerpgextended.core.EntityClicks;
import com.divinerpgextended.fishing.FishingEvents;
import com.divinerpgextended.magic.ArcanaPrices;
import com.divinerpgextended.trinket.AccessorySources;
import com.divinerpgextended.trinket.JackOMan;

/**
 * A right click on a Divine merchant (EntityDivineRPGVillager), before Divine's own interact opens the trading window. Runs on both sides:
 * the Divine trading window builds the trade list on the client itself, so the list is changed identically on both.
 * <ol>
 * <li>an Arcana merchant does not talk to one who is too early ({@link ArcanaMerchants#receives}, server);</li>
 * <li>sneaking - some merchants talk instead of trading ({@link Talk});</li>
 * <li>the add-on's trades and gates: fishing rods and Leorna's tasks, Jack's night trades, accessories, the bestiary;</li>
 * <li>the list as the window will read it: Arcana prices, extra trades, trades that never run out ({@link ArcanaPrices#adjust}).</li>
 * </ol>
 * Any of them answering - the click is the add-on's (no trading now), otherwise Divine opens the window.
 */
public final class DivineMerchants {

    private DivineMerchants() {}

    /** Merchants that talk instead of trading on sneak + right click. */
    enum Talk {
        TINKERER(EntityWorkshopTinkerer.class, server(AccessorySources::combine)), // merging accessories
        JACK(EntityJackOMan.class, server(JackOMan::talk)), // an order for the night
        LIVESTOCK(EntityLivestockMerchant.class, server(p -> PetTraining.train(p, false))), // training an overworld pet
        MERIK(EntityCaptianMerik.class, MerikForge::talk), // reforging the Divine sword in hand; without a sword he trades
        DATTICON(EntityDatticon.class, server(FurnaceRoles::datticonHelp)), // furnace help
        VATTICUS(EntityVatticus.class, server(Vatticus::talk)), // accessory lore, Arcana tasks, the handbook
        WAR_GENERAL(EntityWarGeneral.class, server(WarGeneral::talk)), // statues for the hall of fame, orders, ranks
        ZELUS(EntityZelus.class, server(p -> PetTraining.train(p, true))); // training an Arcana pet

        final Class<? extends EntityDivineRPGVillager> type;
        /** Both sides: true - the merchant talks instead of trading (the talk itself happens on the server). */
        final Predicate<EntityPlayer> talks;

        Talk(Class<? extends EntityDivineRPGVillager> type, Predicate<EntityPlayer> talks) {
            this.type = type;
            this.talks = talks;
        }

        /** Always talks; the talk is said on the server. */
        private static Predicate<EntityPlayer> server(Consumer<EntityPlayer> talk) {
            return p -> {
                if (!p.worldObj.isRemote) talk.accept(p);
                return true;
            };
        }

        static boolean talkTo(EntityDivineRPGVillager v, EntityPlayer p) {
            for (Talk t : values()) if (t.type.isInstance(v)) return t.talks.test(p);
            return false;
        }
    }

    /** EntityInteractEvent step (LOWEST: what is left of the click after every other listener is Divine's interact). */
    public static void onInteract(EntityInteractEvent e) {
        if (e.target instanceof EntityDivineRPGVillager && answers((EntityDivineRPGVillager) e.target, e.entityPlayer)) EntityClicks.answer(e);
    }

    /** true - the merchant answered the click himself, no trading now. */
    static boolean answers(EntityDivineRPGVillager v, EntityPlayer p) {
        if (!ArcanaMerchants.receives(v, p)) return true;
        if (p.isSneaking() && Talk.talkTo(v, p)) return true;
        if (!FishingEvents.beforeTrade(v, p) || !JackOMan.beforeTrade(v, p)) return true;
        AccessorySources.beforeTrade(v, p);
        if (!Bestiary.beforeTrade(v, p)) return true;
        ArcanaPrices.adjust(v, v.getRecipes(p));
        return false;
    }
}
