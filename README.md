# CyberRaces

**Current development version: 0.3.2-alpha.79** · Minecraft **1.20.1** · Forge **47.4.10** · Java **17**

Character creation, racial attributes and abilities, appearance, evolution and shared Cyber Level progression for Fractured Island / CyberSpectra Season 2. Race and class remain independent; CyberClasses owns class rules.

## Current races

| Availability | Races |
| --- | --- |
| Starting choices (10) | Human, Elf, Orc, Tiefling, Nymph, Catfolk, Dogfolk, Foxfolk, Slime, Arachnid |
| Wild NPC only (2) | Goblin, Dwarf |
| Acquired condition | Undead (Zombification) |
| Not available as new choices | Dragonborn, Fairy, Birdfolk, Halfling, Aasimar |

The old registry IDs remain for save compatibility. Dragonborn, Fairy and Birdfolk no longer naturally spawn as new Wild NPCs. Player Goblin/Dwarf selection and retired racial flight/active abilities are disabled. CyberRaces no longer requires or integrates with Icarus or Curios. Other mods may still require them independently.

The character creator provides preview and supported cosmetic adjustments. Catfolk use the adapted Figura ears and segmented tail; Slime uses its race-specific skin treatment. Supported beastfolk appearances and racial passives remain distinct from class equipment.

## Abilities and evolution

V is the default racial ability key. Current gameplay includes Orc War Cry, Tiefling Infernal Surge, Nymph Nature's Grace, Dogfolk Hunter's Nose, Foxfolk Quickstep and Arachnid Web Shot, plus acquired Undead Grave Resilience. Other available races primarily use passive mechanics. Slime has bounce/fall mechanics; Arachnid can hold a wall while sneaking. No starting race receives innate wings.

The current sleep-based evolution system permits Elf evolution at Cyber Level 30: an awakening sequence followed by the High Elf / Dark Elf choice. Escape postpones the choice. Former Dwarf, Goblin and Dragonborn evolution routes are disabled for normal players. Old evolution IDs are retained; the earlier activity/affinity-based evolution proposal and extensive lineage lists are historical, not current unlockable options.

## Cyber Level and guild registration (alpha.76)

When CyberClasses is installed, earning Cyber XP requires a saved, chosen class. Before registering at the guild, a player earns no Cyber XP from combat, advancements or quest rewards. Ordinary Minecraft XP is unaffected. Existing levels are preserved; admin level setters and Wild NPC progression are not gated.

In worlds configured for CyberNpc's introduction, race creation leads to the summoning cinematic and Pope welcome. Class registration follows at the Guild Receptionist, rather than preceding the cinematic. Standalone progression remains available without CyberClasses.

Wild NPC race selection is based on the allowed race pool and biome weighting. New natural NPCs use base races only; CyberNpc owns expedition spawning and CyberServer controls world-side progression policy.

## Ability key behaviour (0.3.2-alpha.78)

Pressing the racial ability key (V by default) is silent for races without an active key-triggered ability. No message or ability packet is sent for passive-only, retired or unknown races. Existing active abilities and cooldown feedback are unchanged; acquired Undead still uses its active ability rather than its ancestry's key behaviour. Legacy Aasimar without Iron's Spells is also silent. Passive racial effects remain unchanged.

## Undead ancestry stats (0.3.2-alpha.79)

Acquired Undead retains the original race's health, scale, movement, natural armour, knockback, luck, magic attributes, fire damage multiplier and earned evolution stat modifiers. Ancestral passives (including biome attunement, jump/fall mechanics and XP bonuses) remain active. Undead keeps its condition-specific immunity, sunlight behaviour and sole V-key ability. The generic Undead stat profile is not added on top of ancestry; it remains the fallback for legacy characters with Undead as their saved base race. Original active abilities cannot be triggered while infected. Existing evolution choice restrictions and saved identities are unchanged. Previously infected players receive the corrected attributes on login; cure still restores the living condition. Wild NPC zombie race attributes already use their original race and remain unchanged.

## Commands

The approved operator commands now share `/cadmin`. Old race and level-status commands, the old prefixes, and individual character reset commands are no longer registered. Normal race creation, evolution, and progression are unchanged.

```mcfunction
/cadmin races level addxp <player> <amount>
/cadmin races level setlevel <player> <level>
/cadmin reset
/cadmin reset <player>
```

The full character reset is destructive: it resets race, appearance, class, advancements, Cyber Level/XP and vanilla XP. It is not a general quest reset. Use a backed-up test world. Race information remains in the CyberQuest journal.

## Build locally

Install matching CyberRaces JARs on client and server. Use Java 17, Git and the included Windows launcher (pinned Gradle 8.1.1).

```powershell
cd "$HOME\CyberMods\CyberRaces"
git switch development-no-actions
git pull --ff-only
.\build-local.bat
```

First checkout: `git clone --branch development-no-actions https://github.com/Cyberspectraa/CyberRaces.git`. Do not use GitHub Actions or edit main.

## Documentation and companion mods

- [Race retirement and retained IDs](docs/RACE_RETIREMENT.md)
- [Guild XP gate](docs/GUILD_XP_LOCK.md)
- [Sleep awakening design](docs/EVOLUTION_AWAKENING.md) (older race eligibility superseded by the retirement update)
- [Race cosmetics](docs/RACE_COSMETICS.md)
- [Local build guide](docs/BUILD_LOCALLY.md)
- [Historical README and older balance notes](https://github.com/Cyberspectraa/CyberRaces/blob/9cb0e3e95c0d507212f09473afead709ccb7274c/README.md)

[CyberNpc](https://github.com/Cyberspectraa/CyberNpc/tree/development-no-actions) provides world NPCs and the intro; [CyberQuest](https://github.com/Cyberspectraa/CyberQuest/tree/development-no-actions) provides the current 13-entry race journal; [CyberClasses](https://github.com/Cyberspectraa/CyberClasses/tree/development-no-actions) provides class selection; [CyberServer](https://github.com/Cyberspectraa/CyberServer/tree/development-no-actions) owns world policy.

This is an alpha test build. Older docs may describe retired mechanics; confirm changes through a local build and Minecraft testing.
