# DivineRPG Extended

An add-on for [DivineRPG](https://modrinth.com/mod/divinerpg) 1.4.2.3 (1.4.1.5 works too) for Minecraft 1.7.10 (Forge 10.13.4.1614). It turns DivineRPG into a connected RPG progression: dimensions open in order, one armor set grows with you through the whole game, and bosses unlock abilities and new merchants.

## Features

- **Boss progression.** New early-game bosses (Carcinus, Snow Glacon, Frost Colossus and the Lich King) with their own lairs. Spawn ranks: DivineRPG mobs start appearing as you defeat bosses (`/drerank` shows the ranks of online players). Only players who have killed The Watcher can enter Arcana.
- **Wanderer armor.** A single armor set is tempered by every dimension (R1-R8) at the Wanderer's Anvil; DivineRPG armor sets become perk donors.
- **Iceika.** Cold, blizzards, the Frozen Throne, Rime Ore.
- **Fishing.** 12 fishing rods, baits, zones, crates, Leorna's quests, relics.
- **Arcana merchants.** They arrive as you progress and can be called with the Memory Crystal. Captain Merik reforges weapons, the War General has the Hall of Fame and orders, Lord Vatticus has a handbook and arcana research, Datticon gives furnace roles, Zelus trains pets.
- **Jack o'Man and the Livestock Merchant.** Night trading by stage, accessories made from mob heads, skills for Overworld pets, pet carrying.
- **Accessory slots**, unlocked by bosses.
- **NEI integration** (fishing, crate and merchant tabs) and a creative tab of its own.
- **Thaumcraft aspects** for DivineRPG and add-on items, blocks and mobs: each world has its own elements, rarer things give more; mobs can be scanned with the Thaumometer.

## Installation

Put the add-on into the `mods` folder next to DivineRPG 1.4.2.3 (the RedServer Magic modpack has it since 17.12.2026) or 1.4.1.5:
the plain release or a build with fixes (below). The add-on does not change the DivineRPG jar. NEI is optional.

DivineRPG bug fixes belong to DivineRPG: they are commits of the `redserver-fixes` branch of
[Keeg4n/DivineRPG](https://github.com/Keeg4n/DivineRPG/tree/redserver-fixes), described one by one in `FIXES-REDSERVER.md` there;
a server may build DivineRPG with any of them. Until the server's DivineRPG has them, six of those fixes come with the add-on
as temporary bridges: infinite furnaces with hoppers and pipes, Divine bosses as bosses for other mods, twilight trees with the +8
shift, Vethea decoration that does not generate neighbour chunks, no Vethea inventory swap while the add-on's nightmare is on, L'Heiva
without the Band of Heiva Hunting. A bridge patches DivineRPG at load time only where its code is still exactly that of a known
release (1.4.1.5 or 1.4.2.3: the upstream release or the RedServer admin's build of it), so it switches itself off on a DivineRPG that
has the fix. DivineRPG 1.4.2.3 still has five of the six bugs with the same code; for the inventory swap it has a setting (below),
which the admin's build of 1.4.2.3 reads at the Nightmare Bed but not at the Vethea portal: there the bridge makes the portal follow
the same setting. At startup the add-on logs what the installed DivineRPG does itself and what each bridge did (the line "DivineRPG:
bosses are IBossDisplayData: ..., temporary bridges: ...").

DivineRPG 1.4.2.3 has the first of these settings in `config/DivineRPG.cfg`, a build with those fixes has both; the add-on asks to
turn them off, and while one is on, the server log names the exact line to change:

- `B:"Enable Vethea-exclusive inventory system"=false` in the `vethea inventory` section: otherwise DivineRPG swaps the inventory at
  the Nightmare Bed and the Vethea portal (asked while the add-on's Vethea nightmare is on, `vetheaNightmare` in its config);
- `B:"Require Band of Heiva Hunting to hurt L Heiva"=false` in the `vethea mobs` section: the add-on's Vethea rules expect L'Heiva to
  be beaten without the Band of Heiva Hunting.

Plain DivineRPG 1.4.1.5 has neither setting, 1.4.2.3 has none for L'Heiva: there the add-on's temporary bridges keep the inventory
at the Nightmare Bed and the Vethea portal while the nightmare is on (1.4.1.5), and let any player hurt L'Heiva.

## Server requirements

- Forge 10.13.4.1614 with DivineRPG 1.4.2.3 or 1.4.1.5. On plain Forge the add-on checks its own block placing and removal with Forge's trial
  events (for claim mods) and weapon effects on players only against the server's pvp setting; fast teleports are not checked.
- On a hybrid server with Bukkit plugins (Thermos, Cauldron, KCauldron, Crucible) the region and claim plugins (WorldGuard,
  GriefPrevention...) are asked with trial Bukkit events before the add-on places or removes blocks itself, applies weapon and armor
  effects to players and peaceful creatures, or teleports a player (Ender armor, Ender Scepter, Teleportation Crystal). A check that
  cannot be made refuses the action. Install [BukkitEventsLib](https://github.com/RedServer/BukkitEventsLib/tree/mc-1.7.10)
  (RedServer, branch `mc-1.7.10`) on such a server: the add-on posts those events through it. Without it the add-on reaches Bukkit by
  reflection and logs a warning that recommends the library. The add-on does not bundle the library, and clients do not need it.
  The library itself needs a Bukkit server: on plain Forge it stops the server at startup.
- The WorldGuard pvp flag and HawkEye (the audit log, below) are plugins' own APIs the library does not cover: the add-on reads them
  by reflection either way.
- The startup line `Claims: ...` says which way is used: `via BukkitEventsLib`, `via reflection` or `no Bukkit`.

## Building

Requires JDK 8.

1. Put into `libs/` (they are not in the repository - these are other authors' mods):
   - `DivineRPG-1.4.2.3-dev.jar` - built by `tools/divine_dev_jar.sh [DivineRPG clone, default ~/mc/divinerpg]` from a clone of
     DivineRPG (Keeg4n/DivineRPG with the upstream branches; the script takes the add-on's Gradle wrapper jar where the clone has
     none): clean DivineRPG 1.4.2.3 (upstream commit c2676f6ab; `DIVINE_REF` and `DIVINE_VERSION` choose another) compiled with the
     DivineRPG lines of the add-on's access transformer applied, so the add-on compiles against the members it sees in game. Run it
     again after changing those lines;
   - `NotEnoughItems-2.8.160-GTNH.jar`, `CodeChickenCore-1.4.22.jar`, `Thaumcraft-1.7.10-4.2.3.5.jar` (to compile the integrations);
   - `BukkitEventsLib-1.7.10-dev.jar` and `bukkit-1.7.10-R0.1.jar` - built by `tools/bukkit_events_lib.sh [clone, default
     ~/mc/bukkit-events-lib]`: it clones RedServer/BukkitEventsLib (tag `v1.7.10-1.7`) when needed, builds it from source and copies
     its MCP-named dev jar and the Bukkit API jar it ships. They are only compiled against; the server jar of the library stays in the
     clone's `build/libs/BukkitEventsLib-1.7.10.jar`.
2. Run `./gradlew build`. The jar appears in `build/libs/`.

Only these jars belong in `libs/`: ForgeGradle puts every jar of `libs/` on the compile classpath, and an IDE resolves a class from
the first jar that has it, so another DivineRPG jar there (for example a DivineRPG of another version) hides the access-transformed
classes of the dev jar.

## Opening in an IDE

After the libs above are in place:

- IntelliJ IDEA: open `build.gradle` as a project (Gradle JVM: JDK 8). `./gradlew setupDecompWorkspace` once beforehand attaches
  the Minecraft sources.
- Eclipse: run `./gradlew setupDecompWorkspace eclipse`, then File > Import > Existing Projects into Workspace, the repository
  folder.

The project compiles in the IDE with no errors and no warnings at the IDE's default settings (the Eclipse compiler with the
generated `.classpath` is how this is checked).

## Tests

- Unit tests (`src/test`, JUnit 4) run without the game: `./gradlew test`, also part of `./gradlew build`.
- `TransformerTargetsTest` runs every coremod patch over the real mod jars and fails when a target no longer matches
  (a rebuilt DivineRPG, a new version of another mod). It checks the jars of `-PtestJars=<jars or folders>` (separated by the
  path separator; by default `libs`), for example the mods folder of the modpack. Every jar with DivineRPG classes is checked as a
  DivineRPG of its own: both DivineRPG patches must apply, every DivineRPG line of the access transformer must name a member it
  has, and each temporary bridge must patch where a known release lacks its fix and leave it alone where it has it. To check the
  DivineRPG builds, pass each: the Magic client's mods folder (the admin's 1.4.2.3), the CurseForge 1.4.2.3, the 1.4.1.5 jars and the
  jar built from the `redserver-fixes` branch (`./gradlew build` there):
  `./gradlew build -PtestJars=<Magic>/mods:<DivineRPG-1.4.2.3.jar>:<DivineRPG-1.4.1.5.jar>:<folder with the fixes build>`.

## Versions

Built jars are attached to the [GitHub Releases](https://github.com/Keeg4n/DivineRPG-extended/releases) page; every release is tagged `vX.Y.Z`.

## Commands

| Command | What it does |
|---|---|
| `/drerank` | Divine ranks (0-3) of all online players and the boss that opens the next rank (available to everyone) |
| `/dreboss list\|grant\|revoke <boss\|all> [player]` | view, grant or revoke killed bosses (admins) |
| `/dreinv <player>` | a player's accessories: editable while online, view-only while offline (admins) |
| `/dreblizzard start\|stop` | start or stop the Iceika blizzard, the Wildwood downpour and the Apalachia rockfall (admins) |
| `/dredebug [on\|off\|status]`, `/dredebug <chat\|file\|mobs> <on\|off>` | personal debugging: step-by-step damage, effects, healing and mechanic triggers in chat; actions, keys and state snapshots as CSV in `logs/dre-debug` (admins) |

## License

An unofficial add-on for DivineRPG: it contains no DivineRPG code or assets. You may play it, run it on servers, include it in modpacks and make your own add-ons; you may not re-host it, publish modified versions or copy its code or assets into other projects. Full text: [LICENSE.md](LICENSE.md).

## Sound credits

The note block instruments (`assets/divinerpgextended/sounds/note`): the hypersaw, the bass guitar and both electric guitar sounds (the power chord and the palm mute) are recorded by the author of the add-on; the low bass (Mortum planks) is the same bass recording played an octave lower (`tools/note_octave_down.py`). The synth pluck, the crystal bell and the music box are made from CC0 (public domain) recordings on Freesound, pitched, trimmed and leveled: synth pluck - "Pluck_Single_A_DRY_PSS560.aif" by Crabflag; crystal bell - "Crystal Bell - Bb5" by bassimat; music box - "Hand Crank Music Box [G5 Note]" by moodyfingers. Being CC0, these three sounds are not covered by the restrictions of LICENSE.md.

## Audit log for admins

Actions that logging plugins cannot see (they happen in the mod's own storages and mechanics, not in blocks) are written to `logs/dre-audit.log`: accessories (who, whose, what it was and what it became, including edits through `/dreinv`), pet carrying, merchant trades and services (Jack, the workshop master, Merik, the General, Vatticus, Zelus, furnace modules), Leorna's quests, dream gifts, item returns and the Vethea guard. If HawkEye is installed on the server, the same actions go there as OTHER records with the action `DRE ...`: `/hawk search p:Player`. It can be turned off in the config, section `audit`.
