package com.divinerpgextended.weapon;

import java.util.function.BooleanSupplier;

import net.divinerpg.items.arcana.ItemStormSword;
import net.divinerpg.items.vanilla.ItemSerenadeStriker;
import net.divinerpg.libs.DivineRPGAchievements;
import net.divinerpg.utils.Util;
import net.divinerpg.utils.events.ArcanaHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.divinerpgextended.util.DreUtil;
import com.divinerpgextended.entity.EntitySafeLightning;
import com.divinerpgextended.magic.ArcanaRules;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * DivineRPG weapons strike with the add-on's {@link EntitySafeLightning} (spares the caster, drops and experience, puts out its own fire),
 * on the server; the client's own flash stays Divine's.
 * <ul>
 * <li>Strike Serenade: its use is denied and its strike is fired here ({@link #serenade});</li>
 * <li>Storm Sword: right click or a hit runs its special effect here ({@link #stormSword}) just before Divine's, and the arcana spend
 * Divine asks for right after is refused ({@link ArcanaRules#paidAhead}) - so Divine strikes nothing, its blocking and hit go on as
 * usual. That refusal works through the arcana patch; without it Divine's sword stays as it is.</li>
 * </ul>
 */
public final class WeaponLightning {

    /** Divine's arcana price of the Storm Sword's special effect (ItemStormSword.canUseSpecialEffect). */
    static final float STORM_ARCANA = 20;
    static final String STORM_OWNER = "ItemStormSword";
    /** The coremod made Divine's arcana spend refusable (asm/hooks/ArcanaHooks.useBarPatched, set by setup/Bindings). */
    public static BooleanSupplier arcanaSpendRefusable = () -> false;

    private WeaponLightning() {}

    /** Right click into the air (server): the Strike Serenade's strike, the Storm Sword's ring. */
    public static void onUse(PlayerInteractEvent e) {
        if (e.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || e.world.isRemote || e.useItem == Event.Result.DENY) return;
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        if (s == null) return;
        if (s.getItem() instanceof ItemSerenadeStriker) {
            e.useItem = Event.Result.DENY;
            serenade(s, e.world, p);
            DreUtil.usedUp(p, s);
        } else if (s.getItem() instanceof ItemStormSword) {
            stormSword(e.world, p);
        }
    }

    /** A hit with the Storm Sword (server, the last step before Divine's onLeftClickEntity): its ring. */
    public static void onAttack(AttackEntityEvent e) {
        EntityPlayer p = e.entityPlayer;
        ItemStack s = p.getHeldItem();
        if (!p.worldObj.isRemote && s != null && s.getItem() instanceof ItemStormSword) stormSword(p.worldObj, p);
    }

    /** ItemSerenadeStriker.onItemRightClick: three bolts on the block looked at within 100 blocks, one charge. */
    static void serenade(ItemStack s, World w, EntityPlayer p) {
        MovingObjectPosition t = Util.rayTrace(p, 100);
        if (t == null || t.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        int x = t.blockX, y = t.blockY, z = t.blockZ;
        // Divine's distance check, int products and all
        if (Math.abs(Math.sqrt(p.posX * p.posX + p.posY * p.posY + p.posZ * p.posZ) - Math.sqrt(x * x + y * y + z * z)) >= 100) return;
        for (int i = 0; i < 3; i++) w.spawnEntityInWorld(new EntitySafeLightning(w, x, y, z, p));
        if (!p.capabilities.isCreativeMode) s.damageItem(1, p);
    }

    /** ItemStormSword's special effect: arcana, then a ring of bolts around the player; Divine's own effect right after is refused. */
    static void stormSword(World w, EntityPlayer p) {
        if (!arcanaSpendRefusable.getAsBoolean()) return; // Divine's spend could not be refused: its sword stays as it is
        ArcanaHelper h = ArcanaHelper.getProperties(p);
        if (h != null && ArcanaRules.useBar(h, STORM_ARCANA, STORM_OWNER)) {
            for (int r = 2; r < 5; r += 2) {
                for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 8.0D) {
                    int dx = (int) Math.round(Math.sin(angle) * r), dz = (int) Math.round(Math.cos(angle) * r);
                    if (Math.sqrt(dx * dx + dz * dz) > 3) w.spawnEntityInWorld(new EntitySafeLightning(w, p.posX + dx, p.posY, p.posZ + dz, p));
                }
            }
            p.triggerAchievement(DivineRPGAchievements.allHellLoose);
        }
        ArcanaRules.paidAhead(p, STORM_OWNER);
    }
}
