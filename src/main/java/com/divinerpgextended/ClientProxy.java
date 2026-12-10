package com.divinerpgextended;

import java.util.Random;

import net.divinerpg.client.render.EntityResourceLocation;
import net.divinerpg.client.render.entity.twilight.model.ModelCori;
import net.divinerpg.client.render.entity.twilight.model.ModelDenseDemon;
import net.divinerpg.client.render.entity.twilight.model.ModelSamek;
import net.divinerpg.client.render.entity.twilight.model.ModelTwilightGolem;
import net.divinerpg.client.render.entity.vanilla.model.ModelAyeraco;
import net.divinerpg.client.render.entity.vanilla.model.ModelCrab;
import net.divinerpg.client.render.entity.vanilla.model.ModelGlacon;
import net.divinerpg.client.render.entity.vanilla.model.ModelLiopleurodon;
import net.divinerpg.client.render.entity.vanilla.model.ModelScorcher;
import net.divinerpg.client.render.entity.vanilla.model.ModelShark;
import net.divinerpg.client.render.entity.vanilla.model.ModelWatcher;
import net.divinerpg.client.render.entity.vethea.model.Helio;
import net.divinerpg.utils.blocks.TwilightBlocks;
import net.divinerpg.utils.items.IceikaItems;
import net.divinerpg.utils.items.TwilightItemsOther;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderSnowMan;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.divinerpgextended.block.BlockSkyRail;
import com.divinerpgextended.client.ClientRender;
import com.divinerpgextended.client.ClientScreens;
import com.divinerpgextended.client.ClientTicks;
import com.divinerpgextended.client.DivineSoundCategories;
import com.divinerpgextended.client.HevSounds;
import com.divinerpgextended.client.Tooltips;
import com.divinerpgextended.client.gui.ClientGuiHandler;
import com.divinerpgextended.client.gui.GuiBestiary;
import com.divinerpgextended.client.gui.GuiMemoryCrystal;
import com.divinerpgextended.client.input.AmmoLoadKey;
import com.divinerpgextended.client.input.MaulSwingClient;
import com.divinerpgextended.client.render.BossCrown;
import com.divinerpgextended.client.render.BowRender;
import com.divinerpgextended.client.render.DerivedTexturePack;
import com.divinerpgextended.client.render.EasterClient;
import com.divinerpgextended.client.render.ModelBlizzardSpruce;
import com.divinerpgextended.client.render.ModelSummonEye;
import com.divinerpgextended.client.render.ModelSummonFrost;
import com.divinerpgextended.client.render.ModelWandererArmor;
import com.divinerpgextended.client.render.RenderAncientDramcryx;
import com.divinerpgextended.client.render.RenderAncientGolem;
import com.divinerpgextended.client.render.RenderBoulder;
import com.divinerpgextended.client.render.RenderCharon;
import com.divinerpgextended.client.render.RenderDreHook;
import com.divinerpgextended.client.render.RenderFrostColossus;
import com.divinerpgextended.client.render.RenderGondola;
import com.divinerpgextended.client.render.RenderGreatCadillion;
import com.divinerpgextended.client.render.RenderLichKing;
import com.divinerpgextended.client.render.RenderLockedChest;
import com.divinerpgextended.client.render.RenderScaledBoss;
import com.divinerpgextended.client.render.RenderSkyCart;
import com.divinerpgextended.client.render.RenderSkyRail;
import com.divinerpgextended.client.render.RenderSummonSlime;
import com.divinerpgextended.client.render.RenderTomahawk;
import com.divinerpgextended.client.render.RenderTrainingDummy;
import com.divinerpgextended.client.render.RenderWanderer;
import com.divinerpgextended.client.render.RenderWandererAnvil;
import com.divinerpgextended.client.render.RenderWarriorKing;
import com.divinerpgextended.client.render.RenderWindLord;
import com.divinerpgextended.client.render.TorchFX;
import com.divinerpgextended.core.ClientSide;
import com.divinerpgextended.core.Dre;
import com.divinerpgextended.core.EventHub;
import com.divinerpgextended.dummy.EntityTrainingDummy;
import com.divinerpgextended.entity.EntityAncientDramcryx;
import com.divinerpgextended.entity.EntityAncientGolem;
import com.divinerpgextended.entity.EntityBoulder;
import com.divinerpgextended.entity.EntityCarcinus;
import com.divinerpgextended.entity.EntityCharon;
import com.divinerpgextended.entity.EntityFrostCharge;
import com.divinerpgextended.entity.EntityFrostColossus;
import com.divinerpgextended.entity.EntityGondola;
import com.divinerpgextended.entity.EntityGreatCadillion;
import com.divinerpgextended.entity.EntityIcicle;
import com.divinerpgextended.entity.EntityLairCrab;
import com.divinerpgextended.entity.EntityLichKing;
import com.divinerpgextended.entity.EntityLiopleurodonBoss;
import com.divinerpgextended.entity.EntityLostSoul;
import com.divinerpgextended.entity.EntityRockfall;
import com.divinerpgextended.entity.EntityShadowBolt;
import com.divinerpgextended.entity.EntitySkyCart;
import com.divinerpgextended.entity.EntitySnowGlacon;
import com.divinerpgextended.entity.EntityTomahawk;
import com.divinerpgextended.entity.EntityWanderer;
import com.divinerpgextended.entity.EntityWarriorKing;
import com.divinerpgextended.entity.EntityWatcherEye;
import com.divinerpgextended.entity.EntityWaterJet;
import com.divinerpgextended.entity.EntityWindLord;
import com.divinerpgextended.entity.mini.EntityBlizzardSnowman;
import com.divinerpgextended.entity.mini.EntityBlizzardSpruce;
import com.divinerpgextended.entity.mini.EntityMourner;
import com.divinerpgextended.entity.mini.EntityNoonCori;
import com.divinerpgextended.entity.mini.EntityOldVerek;
import com.divinerpgextended.entity.mini.EntitySkyGrabber;
import com.divinerpgextended.entity.mini.EntitySleepwalker;
import com.divinerpgextended.entity.mini.EntitySnowClump;
import com.divinerpgextended.entity.mini.EntityStonebreaker;
import com.divinerpgextended.fishing.EntityDreHook;
import com.divinerpgextended.magic.EntityFrostShard;
import com.divinerpgextended.magic.EntitySummonAyeraco;
import com.divinerpgextended.magic.EntitySummonCrab;
import com.divinerpgextended.magic.EntitySummonEye;
import com.divinerpgextended.magic.EntitySummonFrost;
import com.divinerpgextended.magic.EntitySummonScorcher;
import com.divinerpgextended.magic.EntitySummonShark;
import com.divinerpgextended.magic.EntitySummonSlime;
import com.divinerpgextended.registry.DreTab;
import com.divinerpgextended.registry.ModItems;
import com.divinerpgextended.trinket.DoubleJump;
import com.divinerpgextended.weapon.FrostBite;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.network.IGuiHandler;

public class ClientProxy extends CommonProxy implements ClientSide {

    // FML makes it at the mod's construction, before any of its events
    public ClientProxy() {
        Dre.client = this;
    }

    @Override
    public void preInit(cpw.mods.fml.common.event.FMLPreInitializationEvent event) {
        super.preInit(event);
        HevSounds.addPack(Minecraft.getMinecraft().mcDataDir); // Half-Life sounds, if installed
        DerivedTexturePack.install(); // textures from the DivineRPG textures are assembled here, they are not in the jar
    }

    @Override
    public EntityPlayer player() {
        return Minecraft.getMinecraft().thePlayer;
    }

    @Override
    protected IGuiHandler guiHandler() {
        return new ClientGuiHandler();
    }

    @Override
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        super.postInit(event);
        EasterClient.postInit(); // after Divine: wrappers of its renders
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        EventHub.fml(new ClientTicks()); // the client's timed rules, in order
        EasterClient.init();
        DivineSoundCategories.register(); // Divine mob voices under the creature volume sliders
        RenderWandererAnvil.register();
        RenderLockedChest.register();
        MaulSwingClient maulSwing = new MaulSwingClient(); // maul cooldown
        EventHub.forge(maulSwing); // mouse
        EventHub.fml(maulSwing); // keyboard
        MinecraftForgeClient.registerItemRenderer(ModItems.tsunami, new BowRender());
        MinecraftForgeClient.registerItemRenderer(ModItems.stormBow, new BowRender());
        DreTab.sort(); // creative tabs - client only
        ClientRender render = new ClientRender(); // everything hooked into drawing, in order
        EventHub.forge(render);
        EventHub.fml(render); // the frame tick
        EventHub.forge(new ClientScreens()); // widgets in screens of others: inventory
        EventHub.forge(new Tooltips()); // every tooltip line, in order
        // DebugClient is on the buses only while the server has /dredebug on for this player (Debug.StateHandler)
        RenderingRegistry.registerEntityRenderingHandler(EntityWanderer.class, new RenderWanderer());
        RenderingRegistry.registerEntityRenderingHandler(EntityTrainingDummy.class, new RenderTrainingDummy());
        RenderingRegistry.registerEntityRenderingHandler(EntityCharon.class, new RenderCharon());
        RenderingRegistry.registerEntityRenderingHandler(EntityGondola.class, new RenderGondola());
        RenderingRegistry.registerEntityRenderingHandler(EntityShadowBolt.class,
            new RenderSnowball(Items.ender_eye));
        // mini-bosses: enlarged and tinted models of the mobs of their own world
        RenderingRegistry.registerEntityRenderingHandler(EntityNoonCori.class,
            new RenderScaledBoss(new ModelCori(), 1.6F, EntityResourceLocation.edenCori, 1.0F, 0.85F, 0.45F));
        RenderingRegistry.registerEntityRenderingHandler(EntityOldVerek.class,
            new RenderScaledBoss(new ModelSamek(), 1.6F, EntityResourceLocation.varek, 0.7F, 0.8F, 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(EntityStonebreaker.class,
            new RenderScaledBoss(new ModelTwilightGolem(), 1.3F, EntityResourceLocation.apalachiaGolem, 0.85F, 0.8F, 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySkyGrabber.class,
            new RenderScaledBoss(new ModelCori(), 1.8F, EntityResourceLocation.skythernCori, 0.75F, 0.85F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntityMourner.class,
            new RenderScaledBoss(new ModelDenseDemon(), 1.3F, EntityResourceLocation.mortumDemon, 0.65F, 0.55F, 0.75F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySleepwalker.class,
            new RenderScaledBoss(new Helio(), 1.2F, EntityResourceLocation.HELIO, 0.85F, 0.8F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntityBlizzardSpruce.class,
            new RenderScaledBoss(new ModelBlizzardSpruce(), 1.25F, new ResourceLocation("divinerpgextended", "textures/entity/blizzard_spruce.png"), 1.0F, 1.0F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntityBlizzardSnowman.class, new RenderSnowMan());
        RenderingRegistry.registerEntityRenderingHandler(EntitySnowClump.class, new RenderSnowball(Items.snowball));
        RenderingRegistry.registerEntityRenderingHandler(EntityLostSoul.class,
            new RenderSnowball(TwilightItemsOther.mortumSoul));
        RenderingRegistry.registerEntityRenderingHandler(EntityGreatCadillion.class, new RenderGreatCadillion());
        // Servant Eye of the Watcher: a shrunken Divine Watcher model, crimson
        RenderingRegistry.registerEntityRenderingHandler(EntityWatcherEye.class,
            new RenderScaledBoss(new ModelWatcher(), 1.3F,
                new ResourceLocation("divinerpg", "textures/mobs/watcher.png"), 1.0F, 0.55F, 0.55F));
        RenderingRegistry.registerEntityRenderingHandler(EntityAncientGolem.class, new RenderAncientGolem());
        RenderingRegistry.registerEntityRenderingHandler(EntityAncientDramcryx.class, new RenderAncientDramcryx());
        RenderingRegistry.registerEntityRenderingHandler(EntityWarriorKing.class, new RenderWarriorKing());
        RenderingRegistry.registerEntityRenderingHandler(EntityWindLord.class, new RenderWindLord());
        RenderingRegistry.registerEntityRenderingHandler(EntityBoulder.class, new RenderBoulder(TwilightBlocks.wildwoodDirt));
        RenderingRegistry.registerEntityRenderingHandler(EntityRockfall.class, new RenderBoulder(TwilightBlocks.twilightStone));
        RenderingRegistry.registerEntityRenderingHandler(EntitySkyCart.class, new RenderSkyCart());
        RenderingRegistry.registerEntityRenderingHandler(EntityTomahawk.class, new RenderTomahawk());
        // Liopleurodon boss: the Divine model is larger, with a crown; anchor summons use the Divine crab and shark models
        ModelLiopleurodon liopleurodon = new ModelLiopleurodon();
        RenderingRegistry.registerEntityRenderingHandler(EntityLiopleurodonBoss.class,
            new RenderScaledBoss(liopleurodon, 1.5F,
                new ResourceLocation("divinerpg", "textures/mobs/liopleurodon.png"), 0.85F, 0.95F, 1.0F)
                    // the model draws its parts turned by 180 (the head is at +z): the crown too, the gem toward the snout
                    .crown(new BossCrown(liopleurodon.head, 6F, 0F, 6.5F, 6F, 0x40C8FF).modelYaw(180F).turn(180F)));
        RenderingRegistry.registerEntityRenderingHandler(EntityWaterJet.class, new Render() {

            @Override
            public void doRender(Entity e, double x, double y, double z, float yaw, float pt) {} // visible by the splashes

            @Override
            protected ResourceLocation getEntityTexture(Entity e) {
                return null;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonCrab.class,
            new RenderScaledBoss(new ModelCrab(), 0.8F, EntityResourceLocation.crab, 1.0F, 0.9F, 0.9F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonShark.class,
            new RenderScaledBoss(new ModelShark(), 0.6F,
                new ResourceLocation("divinerpg", "textures/mobs/shark.png"), 0.8F, 0.9F, 1.0F));
        // the slime of the slime sword is a vanilla slime; the eye of the cyclops rod is our own veined eye
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonSlime.class, new RenderSummonSlime());
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonEye.class,
            new RenderScaledBoss(new ModelSummonEye(), 1.0F,
                new ResourceLocation("divinerpgextended", "textures/entity/summon_eye.png"), 1.0F, 1.0F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonScorcher.class,
            new RenderScaledBoss(new ModelScorcher(), 0.6F, EntityResourceLocation.scorcher, 1.0F, 1.0F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonFrost.class,
            new RenderScaledBoss(new ModelSummonFrost(), 0.8F,
                new ResourceLocation("divinerpgextended", "textures/entity/summon_frost.png"), 1.0F, 1.0F, 1.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntityFrostShard.class, new RenderSnowball(IceikaItems.iceShards));
        // the small Ayeraco goes through the five horde colors
        final ResourceLocation[] ayeraco = { EntityResourceLocation.ayeraco_Purple, EntityResourceLocation.ayeraco_Blue,
            EntityResourceLocation.ayeraco_Green, EntityResourceLocation.ayeraco_Yellow, EntityResourceLocation.ayeraco_Red };
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonAyeraco.class,
            new RenderScaledBoss(new ModelAyeraco(), 0.45F, ayeraco[0], 1.0F, 1.0F, 1.0F) {
                @Override
                protected ResourceLocation getEntityTexture(Entity e) {
                    return ayeraco[EntitySummonAyeraco.hue(e, 0)];
                }
            });
        BlockSkyRail.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new RenderSkyRail());
        RenderingRegistry.registerEntityRenderingHandler(EntityDreHook.class,
            new RenderDreHook());
        // Carcinus is a King Crab enlarged 4 times
        ModelCrab carcinus = new ModelCrab();
        RenderingRegistry.registerEntityRenderingHandler(EntityCarcinus.class,
            new RenderScaledBoss(carcinus, 4.0F, EntityResourceLocation.crab, 1.0F, 0.85F, 0.8F) // kingCrab.png is 64x64 - not for the crab model (64x32), it got stretched
                .crown(new BossCrown(carcinus.RearEnd, 1F, -4F, 0F, 5F, 0x4AB0FF))); // crown on the shell: to tell it apart from the entourage
        // Snow Glacon is a Glacon, enlarged and with a cold tint
        ModelGlacon glacon = new ModelGlacon();
        RenderingRegistry.registerEntityRenderingHandler(EntitySnowGlacon.class,
            new RenderScaledBoss(glacon, 2.2F, EntityResourceLocation.glacon, 0.8F, 0.9F, 1.0F)
                .crown(new BossCrown(glacon.head, 0F, -4F, -0.5F, 5F, 0xA8E8FF))); // crown on the head
        RenderingRegistry.registerEntityRenderingHandler(EntityFrostCharge.class,
            new RenderSnowball(IceikaItems.snowflake));
        RenderingRegistry.registerEntityRenderingHandler(EntityFrostColossus.class, new RenderFrostColossus());
        RenderingRegistry.registerEntityRenderingHandler(EntityLichKing.class, new RenderLichKing());
        RenderingRegistry.registerEntityRenderingHandler(EntityIcicle.class,
            new RenderSnowball(Item.getItemFromBlock(Blocks.ice)));
        // burrow crabs are Divine crabs with a sandy tint, the king is twice as large
        RenderingRegistry.registerEntityRenderingHandler(EntityLairCrab.class,
            new RenderScaledBoss(new ModelCrab(), 1.0F, EntityResourceLocation.crab, 1.0F, 0.85F, 0.65F));
        RenderingRegistry.registerEntityRenderingHandler(EntityLairCrab.King.class,
            new RenderScaledBoss(new ModelCrab(), 2.0F, EntityResourceLocation.crab, 1.0F, 0.85F, 0.65F));
    }

    @Override
    public void playerTick(cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent e) {
        ClientTicks.playerTick(e);
    }

    @Override
    public void interact(PlayerInteractEvent e) {
        AmmoLoadKey.onInteract(e);
    }

    @Override
    public void worldUnload(WorldEvent.Unload e) {
        FrostBite.CLIENT.clear(); // entity IDs start over: an old one would put ice on another mob
        DoubleJump.forgetCarpets();
        GuiBestiary.forgetModels();
    }

    @Override
    public void openMemoryCrystal(int met, int unlocked) {
        GuiMemoryCrystal.open(met, unlocked);
    }

    @Override
    public void openBestiary(NBTTagCompound kills, int claimed) {
        GuiBestiary.open(kills, claimed);
    }

    @Override
    public void torchParticles(World w, String key, double x, double y, double z, Random r) {
        TorchFX.spawn(w, key, x, y, z, r);
    }

    @Override
    public void lureBubbles(World w, double x, double y, double z, Random r) {
        TorchFX.bubbles(w, x, y, z, r);
    }

    @Override
    public ModelBiped wandererArmorModel(int tier, int armorType, int color) {
        return ModelWandererArmor.forMob(tier, armorType, color);
    }
}
