<p align="center">
  <img src="docs/images/0.3.0/00-banner.png" alt="Stormcaller (RPG Series Plus)">
</p>

# Stormcaller (RPG Series Plus)

Stormcaller (RPG Series Plus) adds Lightning as a fourth school of magic to Wizards (RPG Series): lightning spells, robes, staves, wands and a spell book, with optional Skill Tree support and jewelry through Curios API (Forge) or Trinkets (Fabric).

Stormcaller is an unofficial addon for [Wizards (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/wizards) by Daedelus. It is not made by or affiliated with the original author.

- Minecraft 1.20.1 for **Forge** and **Fabric** (this branch), with the same content on both loaders. The main version is for Minecraft 1.21.1 (NeoForge and Fabric), in the branch [main](https://github.com/Drehverschluss/Stormcaller/tree/main).
- Downloads on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/stormcaller-rpg-series-plus): `stormcaller-forge-<version>+1.20.1.jar` for Forge, `stormcaller-fabric-<version>+1.20.1.jar` for Fabric.
- Install it on both client and server.

<p align="center">
  <img src="docs/images/0.3.0/07-ausruestung.png" alt="The lightning robes">
</p>

## Minecraft 1.20.1

This branch is the version for Minecraft 1.20.1. It has the same content and the same values as 0.4.1 for NeoForge 1.21.1, and the same JSON configs as 0.5.0. It gets bug fixes only, new features come to the 1.21.1 versions.

What is different on 1.20.1:
- There is no RunelessRPG for 1.20.1, so the lightning spells cost Lightning Runes.
- The Amber Lightning Staff needs [BetterEnd: Before Dawn](https://www.curseforge.com/minecraft/mc-mods/betterend-forge), on both loaders.
- The Ball Lightning gives off dynamic light only on Fabric (with LambDynamicLights). There is no dynamic lights mod for Forge 1.20.1 that supports it.
- A few paths and formats for pack makers differ (datapack folders, attribute operations, pack ids).

All differences are in the [wiki](https://github.com/Drehverschluss/Stormcaller/wiki/Minecraft-1.20.1). NeoForge 1.20.1 is not supported.

## Skill tree

With [Skill Tree (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/skill-tree), Stormcaller is a class in the
Class Skills tab, right next to the eight classes of the RPG Series, and Lightning Bolt has three nodes in the Weapon
Skills tab. With More RPG Classes – Skill Tree it joins that circle too. Details are in the
[wiki](https://github.com/Drehverschluss/Stormcaller/wiki/Skill-Tree).

<p align="center">
  <img src="docs/images/0.4.0/09-skilltree-class.png" alt="Stormcaller in the Class Skills tab of Skill Tree">
</p>

## Robe look

Since 0.3.0 the robes follow the style of the Wizards robes (my own models and textures). The old look of 0.1/0.2 is
built in as the resource pack **Stormcaller_Original_Armor** (*Options → Resource Packs*, client only). Pack id for
modpacks: `mod/stormcaller:resourcepacks/stormcaller_original_armor` on Forge, `stormcaller:stormcaller_original_armor`
on Fabric.

## Required

| Mod | Forge | Fabric |
|---|---|---|
| [Wizards (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/wizards) | ✔ | ✔ |
| [Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine) | ✔ | ✔ |
| [Spell Power Attributes](https://www.curseforge.com/minecraft/mc-mods/spell-power) | ✔ | ✔ |
| [Armor Model API](https://www.curseforge.com/minecraft/mc-mods/armor-model-api) | ✔ | ✔ |
| [Runes](https://www.curseforge.com/minecraft/mc-mods/rune-crafting) – the Lightning Rune that the spells cost (Wizards lists it as optional on 1.20.1) | ✔ | ✔ |
| [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) | – | ✔ |

## Recommended

| Mod | Forge | Fabric | What it adds |
|---|---|---|---|
| [Better Combat](https://www.curseforge.com/minecraft/mc-mods/better-combat-by-daedelus) | ✔ | ✔ | Proper weapon mechanics |

## Optional

| Mod | Forge | Fabric | What it adds |
|---|---|---|---|
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | ✔ | – | Jewelry and relics |
| [Trinkets](https://www.curseforge.com/minecraft/mc-mods/trinkets) | – | ✔ | Jewelry and relics |
| [Skill Tree (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/skill-tree) | ✔ | ✔ | Stormcaller as a class in the Class Skills tab and Lightning Bolt nodes in the Weapon Skills tab |
| [Combat Roll](https://www.curseforge.com/minecraft/mc-mods/combat-roll) | ✔ | ✔ | The roll passives of the skill tree |
| [BetterEnd: Before Dawn](https://www.curseforge.com/minecraft/mc-mods/betterend-forge) | ✔ | ✔ | The Amber Lightning Staff |
| LambDynamicLights | – | ✔ | The Ball Lightning gives off light |

Without Curios API or Trinkets there are no rings, amulets and relics. The Fabric version runs natively on Fabric and
needs no compatibility layer.

## Configuration

Since 0.5.0+1.20.1 all configs are JSON files in `config/stormcaller/`, the same on both loaders and the same as on
1.21.1: `server.json` (one file for all worlds, changes take effect on `/reload`), `client.json` and five more files. On
Forge the values of the old `stormcaller-server.toml` (from `config/`, `defaultconfigs/` and the first world that still
has one) and `stormcaller-client.toml` are taken over once. Details are in the
[wiki](https://github.com/Drehverschluss/Stormcaller/wiki/Minecraft-1.20.1#config-files).

## Project layout

The build is based on the [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template) (branch 1.20.1):

- `common`: all code that is the same on both loaders and all resources (assets, data, built-in packs, mixin configs,
  the configs). It compiles against vanilla Minecraft and the RPG Series only.
- `forge`: the Forge entry point, the Forge side of the platform services, Curios, the takeover of the old TOML configs,
  `META-INF/mods.toml`. MixinExtras is bundled here as a jar-in-jar.
- `fabric`: the Fabric entry points, the Fabric side of the platform services, Trinkets, the Fabric mixins for events
  that Fabric API does not offer, `fabric.mod.json`.
- `buildSrc`: the shared Gradle scripts. `./gradlew build` builds both jars into `forge/build/libs` and
  `fabric/build/libs`; the jars target Java 17.

## Links

- Wiki: https://github.com/Drehverschluss/Stormcaller/wiki
- Issues: https://github.com/Drehverschluss/Stormcaller/issues
- CurseForge: https://www.curseforge.com/minecraft/mc-mods/stormcaller-rpg-series-plus

## License

MIT, see [LICENSE](LICENSE). Credits for dependencies and integrations are in [CREDITS.md](CREDITS.md).
