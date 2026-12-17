# DivineRPG Extended - rules for agents

An add-on for DivineRPG 1.4.2.3, the server's since 17.12.2026 (1.4.1.5 works too; Minecraft 1.7.10, Forge 10.13.4.1614, Java 8). It ships as a separate jar next to the server
admin's unmodified DivineRPG, so it works only through Forge events, the access transformer and its own code. Read
docs/ARCHITECTURE.md before moving code; the tests in src/test/java/com/divinerpgextended/arch keep the rules below.

## Where code goes

- Own items, blocks and entities keep their logic in their own class (onItemRightClick, onBlockActivated, onUpdate,
  attackEntityFrom, addInformation, their renderer).
- A rule over a class of DivineRPG, vanilla or another mod is a static step `Feature.onX(Event)` in the feature's class, listed in a
  rule pipeline: rules/Combat, rules/Ticks, rules/LivingTicks, rules/EntityRules, rules/PlayerActions, rules/PlayerSessions,
  rules/WorldRules, client/ClientTicks, client/ClientRender, client/Tooltips, client/ClientScreens. Put the line where it belongs in
  the order.
- One @SubscribeEvent per event type and priority, in the pipeline. Steps of a cancellable event go through `Steps.run`.
- Add a new @SubscribeEvent only when no listener exists for that event type and priority, and give the reason in the commit
  message: the server admin counts the listeners. MetricsRatchetTest pins the count; raise it in the same commit.
- Register handlers only through core/EventHub, from CommonProxy or ClientProxy.

## DivineRPG

- Never edit DivineRPG, and never make it call the add-on.
- A private or protected Divine member: add a line to the DivineRPG section of
  src/main/resources/META-INF/divinerpgextended_at.cfg, run `tools/divine_dev_jar.sh` (rebuilds libs/DivineRPG-1.4.2.3-dev.jar)
  and add the line to DivineBoundaryTest.DIVINE_AT. No reflection into Divine. A Divine field that shadows a Minecraft field has its
  SRG name in Divine's release jar: write that name, with the source name first in the comment (`field_70254_i # inGround`).
- No ASM patch on a Divine class without the owner's approval; each one is listed in docs/asm-patches.md and in DivineBoundaryTest.
- Do not re-implement pure Divine bug fixes in the add-on: report them for the admin. The six temporary bridges (asm/Bridge) are the
  owner's exception until the admin's DivineRPG has those fixes; a bridge patches only methods whose fingerprint is that of a known
  DivineRPG release (1.4.1.5: the upstream release of ~/mc/server-pack or the admin's old build; 1.4.2.3: the CurseForge release of
  ~/mc/divine-jars or the admin's build of the Magic client), never anything else.
- Replacing a Divine item's action (deny the use, do it ourselves) copies Divine's logic faithfully, on both sides where the client
  would predict otherwise.

## State

- Player data: core/PlayerData (persisted, survives death). Item NBT: core/ItemData (getters never create a tag).
- NBT keys are constants owned by their feature (`public static final String SOULS = "dreSouls";`): a "dre..." literal appears only
  in the constant declaration. A saved key is never renamed.
- Static collections only as caches. One keyed by a World, an Entity or a TileEntity is weak (WeakHashMap, MapMaker().weakKeys())
  or is cleared by a step of WorldRules.worldUnload / PlayerSessions logout (ClientProxy.worldUnload on the client).
- One concept = one enum with fields (Boss, Realm, DivineSet, TwilightWorld, Lair): put the behaviour on the enum, do not switch on
  it outside the enum.
- Saved enums never change order and only grow at the end (SavedEnumsTest, SavedWorldNumbersTest, BossOrderTest pin them). The
  same holds for network discriminators in setup/Messages, item metadata and registry names.

## Code

- Imports, never fully qualified class names in code.
- catch only around foreign or reflective code, log once (core/Dre.LOG); never an empty catch.
- Network messages are registered only in setup/Messages; a new one takes a free number.
- Client-only code lives in client/ (and @SideOnly); common code reaches it only through core/ClientSide (Dre.client), which
  ClientProxy implements.
- Packages are layers (docs/ARCHITECTURE.md, LayersTest): core < compat < audit < util, model, realm < registry < features <
  rules, nei, debug, asm < client < setup < entry. Use only your own package and lower layers; reach a higher one the other way
  round (core/ClientSide, setup making what registry holds). The feature cycle (package_cycle_max) only shrinks.
- core uses no other add-on package; compat and debug use only core; only client/ and the proxies use client/ (PackageRulesTest).
- A mechanic that breaks or places blocks, hits an area or teleports respects protected regions (claims/Protection,
  claims/TeleportGuard). Valuable item and progress actions go to audit/Audit.
- Bukkit only through compat/, BukkitEventsLib first: compat/BukkitEventsLib is the only class that names RedServer's library or the
  Bukkit API (compileOnly, never bundled; the Magic client has neither), only compat/Bukkit calls it, on its LIBRARY route, with game
  types, boolean or Object in the signatures (BukkitBoundaryTest). Reflection in compat/Bukkit is the fallback for hybrid servers
  without the library and for plugin APIs the library does not cover (the WorldGuard pvp flag, compat/HawkEye).
- Debatable balance numbers go into Config with a description.
- Comments in English, ASCII only, plain hyphen "-".

## Build and test

- JDK 8: `export JAVA_HOME=~/mc/jdk8`. libs/ and gradle/wrapper/gradle-wrapper.jar are not in git; libs/ holds
  DivineRPG-1.4.2.3-dev.jar, NotEnoughItems-2.8.160-GTNH.jar, CodeChickenCore-1.4.22.jar, Thaumcraft-1.7.10-4.2.3.5.jar,
  BukkitEventsLib-1.7.10-dev.jar and bukkit-1.7.10-R0.1.jar (the last two from `tools/bukkit_events_lib.sh`).
- The dev jar: `tools/divine_dev_jar.sh [DivineRPG clone, default ~/mc/divinerpg]` compiles clean DivineRPG 1.4.2.3 (upstream
  c2676f6ab; DIVINE_REF and DIVINE_VERSION choose another) with the AT's DivineRPG lines applied. Rerun it after every change to
  those lines.
- Build with tests: `./gradlew --no-daemon build -PtestJars=<Magic>:/root/mc/divine-jars:/root/mc/server-pack/mods:/root/mc/divfix-jars`
  (<Magic> = /mnt/c/Users/travelata/AppData/Roaming/.redserver/clients/Magic/mods with the admin's 1.4.2.3, the CurseForge 1.4.2.3,
  the modpack's mods folder with plain DivineRPG 1.4.1.5, and the folder with the DivineRPG build of the redserver fixes); the jar is
  in build/libs. -PtestJars feeds TransformerTargetsTest (default libs/): every jar with DivineRPG classes is checked on its own - the
  two Divine patches apply and verify, every DivineRPG line of the AT names a member it has, and each temporary bridge (asm/Bridge)
  patches exactly where a known release lacks its fix. Mojang's launcher meta may be unreachable: then add
  `-Dsun.net.client.defaultConnectTimeout=5000 -Dsun.net.client.defaultReadTimeout=10000`, or ForgeGradle waits forever before it
  falls back to its cached index. One class:
  `./gradlew --no-daemon test --tests '*PackageRulesTest'`.
- On the shared dev machine wrap every Gradle build and server run in `flock /tmp/dre-heavy.lock ...`.
- When MetricsRatchetTest prints "lower <key> to <n>", write <n> into src/test/resources/arch/ratchet.properties.
- Smoke on the modpack: copy ~/mc/server-pack (Forge server with the RedServer Magic mods and the pack's old DivineRPG 1.4.1.5)
  into a directory of your own without world/ and logs/, put ~/mc/divine-jars/DivineRPG-1.4.2.3.jar (the CurseForge release) in
  place of mods/DivineRPG-1.4.1.5.jar, replace mods/DivineRPG-Extended-*.jar with the built jar, set your own server-port, run
  `java -Xmx4G -jar forge-1.7.10-10.13.4.1614-1.7.10-universal.jar nogui` under the flock, wait for "Done (", send `stop`. It must
  reach Done with no exception from com.divinerpgextended in the log; the line "DivineRPG: bosses are IBossDisplayData: ...,
  temporary bridges: ..." shows what the add-on found (on 1.4.2.3 all bridged but the Vethea swap, which 1.4.2.3 has). The same
  copy with the pack's 1.4.1.5 (all bridged) or ~/mc/divfix-jars/DivineRPG-1.4.1.5-divfix.jar (all skipped) checks the other
  builds. The admin's own build (DivineRPG-1.4.2.3.jar of the Magic client, .redserver/clients/Magic/mods) is a client build: on a
  dedicated server its DivineRPG.preInit throws "This mod built for CLIENT" (net.divinerpg.Protection). Do not work around it: its
  bridges are checked on its bytecode by TransformerTargetsTest (all classes that lack a fix bridged).
- tools/cmpmetrics.py compares code metrics with Botania, original DivineRPG and the pre-fork add-on.

## Commits

- Identity exactly `Keeg4n <Keeg4n@users.noreply.github.com>`: check `git config user.name` and `git config user.email` first.
- One short English line, no trailers, one commit per feature (or a tight group). Do not push unless asked.
- Moving a package or class is a pure-move commit: only the move and the package/import lines, no other edits.
