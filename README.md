# DivineRPG Extended

An add-on for [DivineRPG](https://modrinth.com/mod/divinerpg) 1.4.2.3 for Minecraft 1.7.10 (Forge 10.13.4.1614). It turns DivineRPG into a connected RPG progression: dimensions open in order, one armor set grows with you through the whole game, and bosses unlock abilities and new merchants.

## Features

- **Boss progression.** New early-game bosses (Carcinus, Snow Glacon, Frost Colossus and the Lich King) with their own lairs. Spawn ranks: DivineRPG mobs start appearing as you defeat bosses (`/drerank` shows the ranks of online players). Only players who have killed The Watcher can enter Arcana.
- **Wanderer armor.** A single armor set is tempered by every dimension (R1-R8) at the Wanderer's Anvil; DivineRPG armor sets become perk donors.
- **Iceika.** Cold, blizzards, the Frozen Throne, Rime Ore.
- **Fishing.** 12 fishing rods, baits, zones, crates, Leorna's quests, relics.
- **Arcana merchants.** They arrive as you progress and can be called with the Memory Crystal. Captain Merik reforges weapons, the War General has the Hall of Fame and orders, Lord Vatticus has a handbook and arcana research, Datticon gives furnace roles, Zelus trains pets.
- **Jack o'Man and the Livestock Merchant.** Night trading by stage, accessories made from mob heads, skills for Overworld pets, pet carrying.
- **Accessory slots**, unlocked by bosses.
- **NEI integration** (fishing, crate and merchant tabs) and a creative tab of its own.

## Installation

Put DivineRPG 1.4.2.3 into the `mods` folder next to the add-on (DivineRPG 1.4.1.5 is supported as well). NEI is optional.

The DivineRPG config must have `Vethea Inventory = false`.

## Building

Requires JDK 8.

1. Put into `libs/` (they are not in the repository - these are other authors' mods):
   - `DivineRPG-1.4.2.3.jar`
   - `NotEnoughItems-2.8.160-GTNH.jar`
   - `CodeChickenCore-1.4.22.jar`
2. Run `./gradlew build`. The jar appears in `build/libs/`.

DivineRPG with the bug fixes made in its own source (instead of the add-on's load-time patches) is in the `fixes` branch of
[Keeg4n/DivineRPG](https://github.com/Keeg4n/DivineRPG/tree/fixes); with it the add-on does not patch those bugs again. See
`docs/asm-patches.md`.

## Tests

- Unit tests (`src/test`, JUnit 4) run without the game: `./gradlew test`, also part of `./gradlew build`.
- `TransformerTargetsTest` runs every coremod patch over the real mod jars and fails when a target no longer matches
  (a rebuilt DivineRPG, a new version of another mod). It checks the jars of `-PtestJars=<jars or folders>` (separated by the
  path separator; by default `libs`), for example the mods folder of the modpack client.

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
