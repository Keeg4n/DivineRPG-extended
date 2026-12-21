# Architecture

DivineRPG Extended is a Forge 1.7.10 add-on for DivineRPG 1.4.2.3 (1.4.1.5 works too). It is one jar next to the DivineRPG jar of
the modpack (the server admin's build of 1.4.2.3 since 17.12.2026, of 1.4.1.5 before; the add-on never changes it). The jar holds:

- the mod `divinerpgextended` (`DivineRPGExtended`, `dependencies = "required-after:divinerpg"`);
- a coremod, `asm/DreCorePlugin` (manifest `FMLCorePlugin`, `FMLCorePluginContainsFMLMod`), with bytecode patches on Minecraft, Forge
  and other mods of the modpack, two on DivineRPG that the server admin approved (the arcana bar, the goggles interfaces) and six
  temporary bridges on DivineRPG (fixes of DivineRPG bugs, each one patched in only where DivineRPG still lacks it);
- an access transformer, `META-INF/divinerpgextended_at.cfg` (manifest `FMLAT`), for vanilla, Forge and DivineRPG members.

Everything below is about `src/main/java/com/divinerpgextended`. The short rules for whoever writes code here are in
[CLAUDE.md](../CLAUDE.md); this file explains them. The tests in `src/test/java/com/divinerpgextended/arch` keep them.

## Layers and packages

The packages are layers. A file uses its own top-level package and the layers below its own, never one above (`LayersTest`):

```
9  (root): DivineRPGExtended, CommonProxy, ClientProxy   entry: hands the FML events to the proxies, which call setup and the pipelines
8  setup                                               making the items, blocks and entities; the one list of network messages
7  client, client/*                                    everything client-only: its pipelines, renderers, screens, HUDs, tooltips, input
6  rules, nei, debug, asm                              the rule pipelines (one listener per event type and priority), NEI pages,
                                                       /dredebug, the coremod
5  feature packages                                    items, blocks, entities and the steps of their rules
4  registry                                            the made items and blocks (ModItems, ModBlocks), creative tabs, achievements
3  util, model, realm                                  small helpers, concept enums several features share, the worlds
2  audit                                               the admin audit log
1  compat                                              other mods and server plugins, reached without linking against them
0  core                                                Dre, ClientSide, Config, EventHub, Steps, Net, PlayerData, ItemData, Trace
```

A lower layer that has to reach a higher one does it the other way round: common code asks the client through the interface
`core/ClientSide`, which `ClientProxy` implements; `registry` holds the items, and `setup` makes them; a question a lower package
asks the features (claims: whose is this pet, this loot share; the Storm Sword: is the coremod's arcana patch on) is a function field
with a safe default in the asking package, and `setup/Bindings` sets the answer in preInit. `LayersTest` has no exceptions. The feature
packages are one layer and use each other; 21 of them still form one cycle of uses (each reaches every other one), and
`MetricsRatchetTest` pins that number (`package_cycle_max`): it only goes down.

### Entry

- `DivineRPGExtended` - the `@Mod`: hands preInit, init and postInit to the proxy, registers the commands in serverStarting and the
  add-on's enchantments in loadComplete (after every mod has taken its IDs).
- `CommonProxy` / `ClientProxy` - registration: `Config`, items and blocks (`setup/ItemRegistration`, `setup/BlockRegistration`), the network
  (`setup/Messages.register`), recipes, world generators (`world/Generators.register`), the rule pipelines; the client proxy adds the client
  pipelines, renderers and models and the GUI handler that makes the screens (`client/gui/ClientGuiHandler`).
- `setup/ItemRegistration`, `setup/BlockRegistration` - make and register the items, their recipes, the entities, the blocks and
  fluids, in their fixed order (the order gives ids in new worlds: new ones go at the end). The made objects are held by
  `registry/ModItems` and `registry/ModBlocks`, which name no feature class.
- `setup/Messages` - the one list of network messages with their fixed discriminators; the channel is `core/Net.CH`.
- `setup/Bindings` - the answers lower packages get from the features and the coremod (see "Layers and packages"); first in
  preInit. `setup/StartupNotes` - the startup log notes on the coremod's bridges and the admin's DivineRPG build.
- `core/ClientSide` - what common code asks of the client, called as `Dre.client`: on a dedicated server its defaults (nothing
  happens), on a client `ClientProxy`, which passes each call to its class in client/. The client steps of common pipelines
  (`playerTick` from `Ticks.playerTick` to `ClientTicks.playerTick`, `interact` from `PlayerActions.interact`, `worldUnload` from
  `WorldRules.worldUnload`), the client's player, the screens a message opens, torch particles, the Wanderer armor model and the
  tooltip line mark `TOOLTIP_KEEP`.

### core

The base every other package may use; it uses no other add-on package (`PackageRulesTest`, without exceptions).

| Class | What |
|---|---|
| `Dre` | the mod id, the log, the FML mod object (`Dre.mod`, for openGui and registerModEntity) and `Dre.client` |
| `ClientSide` | what common code asks of the client (see Entry) |
| `Config` | all balance numbers, the config file |
| `ServerBalance` | the server's balance values sent to the client for tooltips and NEI |
| `Tags` | the version, substituted by the build |
| `EventHub` | the only way handlers go on the buses: `forge(h)`, `fml(h)`, `off(h)` |
| `Steps` | `Steps.run(e, steps...)` - runs a pipeline's steps in order and stops after the one that cancels the event; `Steps.live(e)` for LivingTicks |
| `Net` | the network channel `CH` (`"dre_cold"`, historical); the messages are listed in `setup/Messages` |
| `PlayerData` | the player's persisted compound (`EntityPlayer.PERSISTED_NBT_TAG`, survives death); `peek` for reads that must not create it |
| `ItemData` | an item stack's NBT: getters never create a tag, `strip` drops an emptied one |
| `Trace` | notes for /dredebug; costs one field read while nobody traces |
| `Trades` | the one unchecked add and set of a villager trade (`MerchantRecipeList` is a raw list in 1.7.10) |

### The rule pipelines

| Class | Events (priorities) | Listeners |
|---|---|---|
| `rules/Combat` | LivingAttack (HIGH, NORMAL, LOWEST), LivingHurt (HIGH, NORMAL, LOW, LOWEST), LivingDeath (HIGH, NORMAL, LOW), LivingDrops (HIGH, NORMAL, LOWEST) | 13 |
| `rules/Ticks` | PlayerTick (NORMAL, LOWEST), WorldTick, ServerTick (FML bus) | 4 |
| `rules/LivingTicks` | LivingUpdate (HIGHEST, NORMAL) | 2 |
| `rules/EntityRules` | EntityJoinWorld (HIGHEST, NORMAL), CheckSpawn (HIGH, NORMAL), SetAttackTarget, LivingFall, LivingHeal, StruckByLightning, Explosion.Detonate, EnderTeleport (HIGH) | 10 |
| `rules/PlayerActions` | PlayerInteract (HIGH, NORMAL, LOWEST), AttackEntity (HIGHEST, LOWEST), EntityInteract (HIGHEST, HIGH, LOWEST), LivingJump, BreakSpeed (HIGH, NORMAL), BreakEvent (HIGH, NORMAL, LOWEST), HarvestDrops (NORMAL, LOWEST), PlaceEvent (HIGH, NORMAL), ItemPickup (NORMAL, LOW), PlayerUseItem Start/Tick/Finish, ArrowNock, ArrowLoose, FillBucket, PlayerDestroyItem, AnvilUpdate, AnvilRepair; ItemCrafted (FML) | 30 |
| `rules/PlayerSessions` | login, logout, respawn, dimension change (FML, two priorities each); PlayerEvent.Clone (Forge) | 9 |
| `rules/WorldRules` | WorldEvent Load/Unload, ChunkEvent Load/Unload, ChunkDataEvent Load/Save, NoteBlockEvent.Play, PopulateChunkEvent Pre/Post; `WorldRules.Generation` on the terrain bus: InitMapGen, PopulateChunkEvent.Populate, DecorateBiomeEvent.Decorate | 12 |
| `client/ClientTicks` | ClientTick | 1 |
| `client/ClientRender` | HUD overlay, player and living render Pre/Post and specials, armor model, world last, fog, RenderTick (FML), TextureStitch | 18 |
| `client/Tooltips` | ItemTooltip (HIGHEST, NORMAL, LOW, LOWEST) | 4 |
| `client/ClientScreens` | GuiScreen InitGui Post, DrawScreen Pre and Post, ActionPerformed Pre: the widgets in the inventory model frame (`AccessoryButton`, `MilestoneBadge`) | 4 |

That is 107 listeners. Three more live outside the pipelines: `client/input/MaulSwingClient` (2, mouse and keyboard),
`nei/NeiGtnh` (1, GTNH NEI only). 110 without debug/, the number `MetricsRatchetTest` pins. The 38 listeners of
`debug/` are on the buses only while someone has /dredebug on.

Handlers are registered through `EventHub` in `CommonProxy.init` and `ClientProxy.init`; `NeiGtnh` registers
its own handler through `EventHub`, and `WorldRules.Generation` goes on `MinecraftForge.TERRAIN_GEN_BUS` directly in
`CommonProxy.init`. World generators are not events: `world/Generators` registers them with FML by weight from one list.

### Feature packages

| Package | What |
|---|---|
| `accessory` | accessories built into armor sockets, the old slots window, /dreinv, Thaumcraft goggles in helmets |
| `arcana` | Arcana merchants (Vatticus, War General, Merik, Datticon's furnace roles, Zelus's pet training), Memory Crystal, pet carrier |
| `audit` | the admin audit log (logs/dre-audit.log, HawkEye when present) |
| `bestiary` | the bestiary book and its chapters |
| `block` | own blocks and tile entities (rails, Dream Water, Lethe, lair spawner, locked chests, altars, torches) |
| `boss` | the `Boss` enum, arenas, lairs and summons, boss loot and minions, boss rules over Divine bosses (Watcher, Ayeraco horde, Mortum, King of Scorchers) |
| `claims` | protected regions (`Protection`) and fast teleports into them (`TeleportGuard`) |
| `cold` | Iceika cold and blizzard, cold mobs |
| `dummy` | the training dummy |
| `easter` | easter eggs (renamed items, the sofa) |
| `entity`, `entity/mini` | own entities: bosses, projectiles, the Wanderer, mini-bosses |
| `fishing` | rods, baits, zones, fish, crates, Leorna's quests |
| `gear` | `DivineSet` (Divine armor sets), `Gear` (what a player wears) and the rules over Divine armor: set bonuses, home armor, colors and corruption, End armor |
| `halite` | halite and the dimension spirits |
| `item` | own items: lair maps, clocks and time gears, reliquary weapons, tempering, recipes |
| `magic` | arcana combat and costs, arcane potions and brewer, summons |
| `model` | concepts that several features share and that need no other add-on class: `Rod` (fishing rods and their power), `AltarEnchant` (an enchantment only the corrupt altar gives) |
| `mining` | mining rules: unbreakable blocks for the wrong tool (`MiningGuard`), pickaxe tiers, smelting |
| `portal` | portal frames, the twilight teleporter |
| `progress` | the player's progress: killed bosses (`BossProgress`, synced to the client), the progression chain (`Milestone`), when achievements are given (`AchievementChecks`), Divine mobs by rank, passes to the worlds, /dreboss, /drerank |
| `ranged` | ranged weapons: ammo, ranged roles, homing arrows, throwing stacks, Nether weapons, arrow cleanup |
| `realm` | `Realm`: the worlds and the one place that reads dimension ids |
| `registry` | `ModItems`, `ModBlocks` (the made items and blocks), `DreTab` (creative tabs), `DreAchievements` (the achievements and `give`), `GuiIds` (the ids of the add-on's screens), textures derived from Divine's |
| `station` | the Wanderer Anvil and the corruption altar (logic, containers; their screens are in client/gui) |
| `trinket` | accessory items and effects, double jump, Jack O Man |
| `util` | `DreUtil`: small shared helpers (chat lines, giving and taking items, removing recipes) |
| `vethea` | the Vethea nightmare, floors, infusion, Vethea combat |
| `wanderer` | Wanderer armor: the item, its NBT (`ArmorData`), tiers, perks and their effects, the core, the crown, dyeing, /dreflyspeed |
| `weapon` | melee weapons: roles, the add-on's enchantments, Overworld weapons, Aquatooth, ender and ice weapons, the scythe, relic effects |
| `world`, `world/twilight` | world generation (lairs, Frozen Throne, tomb, Arcana rooms), `Lair`, saved world data, spawns and torches; the twilight worlds (`TwilightWorld`, weather, Mortum, groves, reliquaries) |
| `world/gen/core` | what the generators share: `ColumnStructure` (a structure laid column by column), `GenMath`, `RegionTally`, `WhiteStone` |

### client, compat, asm, debug, nei

- `client` - everything that exists only on the client. The package itself holds the four client pipelines and the sounds;
  `client/render` renderers, models, textures and particles, `client/gui` screens and inventory widgets, `client/hud` overlays,
  `client/tooltip` tooltip lines, `client/input` keys and movement, `client/hooks` the coremod's hooks in client-only classes. Its
  classes are reached only from `ClientProxy` (which is `core/ClientSide` for common code), from `client/gui/ClientGuiHandler` and
  from each other: no common class names a client class (`PackageRulesTest`).
- `compat` - other mods and server plugins the add-on never links against at run time: `Bukkit` (claims, PvP flag, teleports on a
  hybrid server, see "Bukkit" below), `HawkEye`, `Thaumcraft`, reached through reflection and FML's registries; `BukkitEventsLib` -
  the calls into RedServer's library; `DivineFeatures` - what the admin's DivineRPG build does itself (see below); `AspectTable` -
  Thaumcraft aspects of DivineRPG and add-on items, blocks and mobs (assets/divinerpgextended/thaumcraft/aspects.txt, made by
  tools/thaum_aspects.py from the aspect sheet), which `ThaumcraftAspects`, the one class naming Thaumcraft's aspect API, registers
  in loadComplete when Thaumcraft is installed. Uses only core.
- `asm` - the coremod: `DreCorePlugin` lists 22 transformers (8 on Minecraft and Forge, 6 on other mods, 2 on DivineRPG, 6 temporary
  bridges on DivineRPG), `asm/hooks` holds the static methods the patched code calls (those called from client-only classes, the camera and the
  armor models, are client code and live in `client/hooks`), `Dump` writes the changed classes with
  `-Ddre.asm.dump=true`. `Bridge` is the bridges' shared helper: the rule (patch only methods whose fingerprint is that of a known DivineRPG
  release: 1.4.1.5 or 1.4.2.3, the upstream release or the admin's build),
  their log lines and what each one did; `BridgeTransformer` their common transformer. `docs/asm-patches.md` describes each patch;
  `TransformerTargetsTest` runs every transformer over the real jars given by `-PtestJars` and treats each jar with DivineRPG classes
  (the admin's and the CurseForge 1.4.2.3, plain 1.4.1.5, the build with the redserver fixes) as a DivineRPG of its own: both Divine
  patches must apply and verify there, every DivineRPG line of the access transformer must name a member it has, and each bridge must
  patch where a known release lacks its fix and only there.
- `debug` - /dredebug: per-player traces in chat and CSV logs (`logs/dre-debug`). Its listeners go on the buses only while someone
  has it on (`Debug.listen`); the features feed it through `core/Trace`. The state snapshots read feature state (listed exceptions).
- `nei` - NEI pages (fishing, crates, trades, anvil, brewing, infusion), classic and GTNH NEI.

## The pipeline model

A rule over somebody else's class (DivineRPG, vanilla, another mod) is a step: a static method `Feature.onX(Event)` in the class
of the feature it belongs to, called from the pipeline that owns the event. The pipeline has one listener per event type and
priority, and lists the steps in the order they apply, so the whole order of a mechanic is readable in one place:

```java
@SubscribeEvent(priority = EventPriority.LOW)
public void hurtLow(LivingHurtEvent e) {
    Steps.run(e,
        ArcanaCombat::onHurtTaken,
        ArcanePhases::onHurt,
        ...
        VetheaCombat::onHurt);
}
```

- Cancellable events run their steps through `Steps.run`: the steps go top to bottom, and once one cancels the event the rest are
  skipped, as the event bus would skip the later listeners. A step that must also see cancelled events is called directly before
  `Steps.run`, in a listener with `receiveCanceled = true` (`PlayerActions.attackEntityHighest`, `ClientRender.livingPreLowest`).
- `LivingTicks` runs on every living entity every tick, so each step names the entities it is for with one cheap check:
  `if (Steps.live(e) && player) SetPerks.onUpdate(e);`. Steps run on the server unless marked "also on the client".
- Tick pipelines call their steps directly; each step checks its own phase and side.
- A step that is client-only and belongs to a common pipeline goes through `core/ClientSide` (`Dre.client::interact`).
- A new step is one line in the right place. A new listener is needed only for an event type and priority no pipeline listens to
  yet; it goes into the pipeline class, and the commit says why (the admin counts listeners).
- Own items, blocks and entities do not need steps for themselves: their logic is in their own overrides. Example: the Wind Totem
  charges in `BlockWindTotem.onBlockActivated`; Divine's Mysterious Clock, a Divine item, is limited by the step
  `ClockGuard::onInteract` in `PlayerActions.interact`.

## The add-on and DivineRPG

DivineRPG is never edited and has no hooks into the add-on: the admin runs his own build of 1.4.2.3 and may update it. The add-on
sees Divine as a library and works through Forge events, the access transformer and its own code.

- **Compiling.** The add-on compiles against `libs/DivineRPG-1.4.2.3-dev.jar` (compileOnly; also on the test classpath). The jar is
  not in git: `tools/divine_dev_jar.sh` checks out clean 1.4.2.3 (upstream DivineRPG at c2676f6ab, stable MCP names), applies the
  DivineRPG lines of the access transformer to its sources and compiles it. Every member the add-on uses is in 1.4.1.5 as well
  (`tools/divine_refs_check.py` checks the built jar against a Divine jar). In game, FML applies the same lines
  to the real Divine classes (FMLAT in the manifest).
- **The access transformer.** A private or protected Divine member the add-on needs is a line in the DivineRPG section of
  `divinerpgextended_at.cfg`, instead of reflection. Today: the shooter fields the add-on tunes (`ItemProjectileShooter` ammo,
  uses, delay, soundName), arrow and projectile state it reads (`EntityDivineArrow`, `EntityHeatSeekingProjectile`,
  `EntityShooterBullet`), the armor it rebalances (`ItemDivineArmor` - `world/ForeignTweaks` makes Bedrock armor unbreakable and
  sets `fullReduction` and `damageReduction` of the Skeleman, Jack O'Man and Wither Reaper sets from `Config`), the arcana owner
  (`ArcanaHelper.player`), the infusion recipes it lists, the counters of Divine bosses whose AI it holds (King of Scorchers, Hive
  Queen, Ayeraco), the weapon settings of the item actions it performs itself (shooters, bows, La Vekor, throwables, the arcana
  potion), Divine's portal (`BlockModPortal` dimension and frame), the Wraith's lifetime (`EntityWraith.age`, the add-on's ghost
  summon), the Dream Pie's tooltip number (`ItemVetheanFood.food`) and, on the client, parts of Divine models it draws (the Ancient
  Golem's knocked-off limbs, the boss crowns). Model parts are package-private in Divine: `tools/divine_dev_jar.sh` handles those
  too. A Divine field that shadows a Minecraft field is named by its SRG name of Divine's release jar (`EntityDivineArrow`). A new
  line also needs the dev jar rebuilt and a line in `DivineBoundaryTest.DIVINE_AT`.
- **The coremod.** Two transformers touch Divine classes, approved by the owner: `ArcanaTransformer` (the arcana bar above 200 and
  spending by the add-on's rules) and `GogglesTransformer` (Thaumcraft interfaces on `ItemDivineArmor`). A new patch on Divine needs
  the owner's approval, a section in `docs/asm-patches.md` and its line in `DivineBoundaryTest` (which pins the transformer list and
  the Divine names in the patch code).
- **Temporary bridges.** Six more transformers carry fixes of DivineRPG bugs that the released add-on patched and that now live in
  DivineRPG's redserver-fixes branch: the infinite furnaces' sides, bosses as `IBossDisplayData`, twilight trees with the +8 shift,
  Vethea decoration only in existing chunks, no Vethea inventory swap while the nightmare is on, L'Heiva without the belt. The owner's
  decision, until the admin's DivineRPG has the fixes: each one patches a method only when its bytecode is exactly that of a known
  DivineRPG release - 1.4.1.5 or 1.4.2.3, the upstream release or the admin's own build (fingerprints recorded from those jars,
  `asm/Bridge`) - so on a DivineRPG with the fix it switches itself off and logs so. 1.4.2.3 still has five of the bugs; its swap
  setting is read by the admin's bed but not by his portal, which the swap bridge makes follow the same setting. What each bridge did ends the `DivineFeatures` startup line; the Vethea swap and L'Heiva notes (`vethea/VetheaStash`,
  `vethea/VetheaCombat`) follow it. See "Temporary bridges" in `docs/asm-patches.md`.
- **Divine handlers replaced.** DivineRPG's armor set handler (`EventArmorFullSet`: set bonuses on hurt, attack, jump and
  twilight ore drops) is taken off the Forge bus in postInit (`ArmorSets.replaceDivine` -> `EventHub.offForeign`, which reads the
  bus's handler map through the AT line `public cpw.mods.fml.common.eventhandler.EventBus listeners`); `gear/ArmorSets` applies
  every full-set bonus. When it is not found, a warning is logged and the add-on's set steps stand down, so Divine's own numbers
  apply and nothing counts twice. `DivineBoundaryTest.DIVINE_HANDLERS_OFF` lists the Divine handlers taken off.
- **What Divine posts.** Divine's `ItemModBow` posts ArrowNockEvent and ArrowLooseEvent. The Eden, Wildwood, Skythern, Apalachia and
  Iceika chunk providers do not post PopulateChunkEvent (Mortum posts Pre and Post, Vethea only Post), so population after them is an `IWorldGenerator`
  (`world/Generators`). Divine's bosses implement `IBossDisplayData` only in a build with the fix or through the boss bridge:
  `Boss.isBoss` also accepts `EntityDivineRPGBoss`, so it does not depend on either.
- **Divine builds with fixes.** The admin may take any subset of the fixes of Keeg4n/DivineRPG redserver-fixes (FIXES-REDSERVER.md
  there). `compat/DivineFeatures` finds in postInit, without reflection, what his build does itself and logs it as one line ("DivineRPG:
  bosses are IBossDisplayData: ..."): bosses as `IBossDisplayData`, Divine's Vethea inventory and L'Heiva belt settings (read from
  config/DivineRPG.cfg, never written), its own teleport guard for the Ender Scepter and the Teleportation Crystal (the add-on then
  checks only the ender pin), and, per Divine world at its first new chunk, whether its provider posts the population events; the
  line ends with what the temporary bridges did ("temporary bridges: furnace sides bridged, ..."). The startup notes about the Vethea
  swap and L'Heiva's belt follow these settings and the bridges: a build with a setting has other code where the bridge would patch,
  so its bridge is skipped and the note names the line to set.
- **Replacing a Divine action.** Denying the use of a Divine item and doing it ourselves is allowed; the replacement copies Divine's
  logic (projectile, damage, sounds, cooldown, durability) on both sides where the client would predict otherwise. Taking over a
  Divine entity's update (cancelling LivingUpdateEvent) only when no other way exists.
- **Divine bugs** are not fixed by the add-on; they are listed for the admin (`docs/redserver-magic-divine.md` compares his build
  with our fixes). The six temporary bridges are the exception, and only until his DivineRPG has those fixes.
- **No reflection into Divine members.** What stays reflective only looks at public things: `arcana/WeaponOrigin` and
  `vethea/Nightmare` list the public static item fields of Divine's item holders (`VanillaItemsWeapons`, `VetheaItems` and others),
  `vethea/NightmareHands` asks which methods an item class overrides.

## Bukkit

On a hybrid server the add-on asks the region and claim plugins before its own block placing and removal, weapon and armor effects
on players and peaceful creatures, and fast teleports (`claims/Protection`, `claims/TeleportGuard`). It never needs Bukkit to build or
run: `compat/Bukkit` chooses one route at the first question (`Bukkit.Route`) and logs it in postInit ("Claims: ..."):

| Route | When | How |
|---|---|---|
| `LIBRARY` | the Bukkit API is there and RedServer's BukkitEventsLib is loaded (`Loader.isModLoaded("BukkitEventsLib")`) | `compat/BukkitEventsLib`: `BukkitEventManager.callBlockPlaceEvent`, `callBlockBreakEvent`, `callEntityDamageByEntityEvent`, `BukkitEventFactory.newPlayerTeleportEvent` posted to the plugin manager, `BukkitEventUtils.getWorld` |
| `REFLECTION` | the Bukkit API is there, the library is not (another hybrid server) | the same trial events built by reflection in `compat/Bukkit`; the startup line is a warning that recommends the library |
| `NONE` | no Bukkit API (plain Forge, the client) | Forge's own trial place and break events (`Protection.post`), the server's pvp setting; teleports pass |

- `compat/BukkitEventsLib` is the only class that names the library or the Bukkit API; only `compat/Bukkit` calls it, only on the
  library route, and its methods take and return game types, boolean and Object. So the JVM never loads it where they are absent
  (the Magic client, plain Forge, a hybrid server without the library). `BukkitBoundaryTest` keeps this. The add-on compiles against
  the library's dev jar and the Bukkit API jar in libs/ (compileOnly, never bundled; `tools/bukkit_events_lib.sh`) and loads after the
  library when it is there (`after:BukkitEventsLib` in the @Mod and in mcmod.info, which FML reads).
- The library (package `theandrey.bukkit.event`, mod id `BukkitEventsLib`) answers true when the event was not cancelled. It needs a
  Bukkit server: on plain Forge its server init stops the server at startup, on a client it does nothing.
- What a check that cannot be made means stays with the caller: `Protection` refuses the placement, the removal or the weapon effect
  (logged once), `TeleportGuard` refuses that teleport and checks the next one again. On the reflection route a failed block place
  lookup refuses placing from then on; a library call is tried anew each time.
- The WorldGuard pvp flag (`Bukkit.noPvpAt`) and HawkEye (`compat/HawkEye`) are plugin APIs the library does not cover: reflection on
  both routes (on the library route the pvp flag takes its Bukkit world from the library).

## Saved data

Whatever reaches a save or the network is a number or a name that must not change.

| Where | How | Keys and numbers |
|---|---|---|
| player | `PlayerData.get(p)` / `peek(p)`: the persisted compound survives death and respawn | each key a constant of its feature: `BossProgress.KEY`, `Accessories.TAG` |
| item stack | `ItemData` (`ArmorData` keeps Wanderer armor under one root compound) | `ItemSoulHarvest.SOULS = "dreSouls"`, `Ammo.LOADED` |
| entity | own entities: their `writeEntityToNBT`; marks on other entities: `getEntityData()` with the feature's constant keys | constants as above |
| world | `WorldSavedData`, e.g. `LairData`, `RegionTally`, `Blizzard`, `WorldWeather`, `PortalFrames`, `DummyLimit`, `FurnaceRoles.Modules`, `VetheaFloors.Rifts`, the pending lists of `WorldGenLairs` and `WorldGenTomb` | the data name is a constant |
| enum ordinals | bit masks in player data and item metadata | `Boss` (`BossOrderTest`); `Trinket`, `Bestiary.Chapter`, `ArcanaMerchant`, `VetheaFloors.Gift`, boss eggs, halite parts, `TwilightMaterial` (`SavedEnumsTest`); `TwilightWorld`, `WorldWood`, locked chests, `Lair` (`SavedWorldNumbersTest`) |
| network | `setup/Messages` discriminators | fixed per message; a removed number is not reused |

Rules:

- A "dre..." literal appears only where its constant is declared; everything else uses the constant. `MetricsRatchetTest`
  counts the literals used as NBT keys elsewhere (`dre_nbt_key_literals`).
- A saved enum grows only at the end; its order never changes.
- One concept is one enum with fields (`Boss` carries its entity class, stage or rank, grove, trophy and spark; `Realm` is the one
  place that reads dimension ids; `DivineSet`, `TwilightWorld`, `Lair`). Behaviour goes on the enum: a switch over its constants
  elsewhere is the old way (about a dozen remain, mostly tables per `TwilightWorld`).

## Caches and cleanup

A static collection is only a cache. When its key (or element) is a World, an Entity or a TileEntity it would keep a whole world
in memory, so it is either weak or swept:

- weak: `new WeakHashMap<...>()`, `new MapMaker().weakKeys().makeMap()`, `Collections.newSetFromMap(new WeakHashMap<...>())`;
- swept: a step of `WorldRules.worldUnload` (server: `RangedRoles`, `EarlyWeapons`, `weapon/EnderGear`, `MeleeRoles`, `ArcaneHoming`,
  `AnchorSummons`, `AyeracoHorde`, `WatcherHunt`), of `ClientProxy.worldUnload` (`FrostBite.CLIENT`, `DoubleJump` carpets,
  `GuiBestiary` models) or of the logout listeners of `PlayerSessions`.

```java
public static void onWorldUnload(WorldEvent.Unload e) {
    World w = e.world;
    BLITZ_SHOTS.removeIf(b -> b.worldObj == w);
    TOTEM_SHOTS.removeIf(b -> b.worldObj == w);
    KNOCK.keySet().removeIf(v -> v.worldObj == w);
}
```

`MetricsRatchetTest` counts the ones that are neither (`unswept_world_entity_collections`).

## The rules in detail

**Own logic in its own class.** Items, blocks and entities of the add-on override their own methods (`onItemRightClick`,
`onBlockActivated`, `onUpdate`, `attackEntityFrom`, `addInformation`) and draw in their own renderer. Example: `BlockWindTotem`.

**Rules over foreign classes are pipeline steps.** Example: `ClockGuard::onInteract` limits Divine's Mysterious Clock to the
Ancient Tomb altar from `PlayerActions.interact`; a new listener only for an event type and priority without one.

**DivineRPG through events and the AT.** Example: `ForeignTweaks.jackSetsArmor` writes `ItemDivineArmor.fullReduction` directly,
made public by the line `public net.divinerpg.items.base.ItemDivineArmor fullReduction`.

**State through PlayerData and ItemData, keys as constants.** Example: `BossProgress.mask(p)` reads
`PlayerData.get(p).getInteger(KEY)`; `ItemStormBow` counts shots with `ItemData.getInt(s, SHOTS, 0)`.

**Caches weak or swept.** Example: `RangedRoles.onWorldUnload` above.

**One concept, one enum.** Example: `Boss.isBoss(e)` decides what a boss is for every rule (`LivingTicks` runs `BossArena` only
for bosses).

**catch only around foreign or reflective code, logged once.** Example: `Protection.canBuild` calls the Bukkit claim check (through
BukkitEventsLib or by reflection); when that fails it logs once (`warnedBuild`) and refuses. An empty catch is counted by `MetricsRatchetTest`
(`empty_catch`).

**Network messages only in setup/Messages.** The message class stays with its feature (`cold/ColdMessage`); `Messages.register` adds
the line `Net.CH.registerMessage(Handler.class, Message.class, NUMBER, Side.CLIENT)` with a free number.

**Client code in client/.** `ClientProxy` registers the client pipelines and renderers; common code reaches the client only
through `core/ClientSide` (`Ticks.playerTick` -> `Dre.client.playerTick` -> `ClientProxy` -> `ClientTicks.playerTick`).

**Package dependencies.** The layers above (`LayersTest`). Stricter on top of them (`PackageRulesTest`): core uses no other add-on
package; compat and debug use only core; only client/ and the two proxies use client/. Both tests list today's exceptions; the
lists only shrink.

**Imports, not fully qualified names.** Write `import net.divinerpg.utils.items.VanillaItemsOther;` and `VanillaItemsOther.crabClaw`,
not the full name in the code. `MetricsRatchetTest` counts the full names left (`fqn_names`); there are thousands from older code,
and the number only goes down.

**Protected regions.** A mechanic that breaks or places blocks, hits an area or teleports asks `claims/Protection` (`canBuild`,
`canBreak`, `spare`) or `claims/TeleportGuard` first.

## The ratchet

`MetricsRatchetTest` measures six numbers over the main sources and compares them with `src/test/resources/arch/ratchet.properties`:
fully qualified names, empty catch blocks, "dre..." NBT key literals outside constants, unswept static collections keyed by a world
or an entity, listeners outside debug/, and instanceof per 1000 lines. A number above its threshold fails the build with the places
that make it up; a number below prints "lower <key> to <n>", and the threshold follows it down. `PackageRulesTest` and
`DivineBoundaryTest` hold explicit lists instead of numbers; `BukkitBoundaryTest` keeps Bukkit and BukkitEventsLib in their one class. `tools/cmpmetrics.py` compares wider metrics with Botania, original
DivineRPG and the add-on before the fork.
