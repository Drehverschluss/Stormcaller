<p align="center">
  <img src="docs/images/0.3.0/00-banner.png" alt="Stormcaller (RPG Series Plus)">
</p>

# Stormcaller (RPG Series Plus)

Stormcaller (RPG Series Plus) adds Lightning as a fourth school of magic to Wizards (RPG Series): lightning spells, robes, staves, wands and a spell book, with optional Skill Tree support and jewelry through Curios API (NeoForge) or Trinkets (Fabric).

Stormcaller is an unofficial addon for [Wizards (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/wizards) by Daedelus. It is not made by or affiliated with the original author.

- Minecraft 1.21.1 for **NeoForge** and **Fabric**, with the same content on both loaders.
- Downloads on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/stormcaller-rpg-series-plus): `stormcaller-neoforge-<version>+1.21.1.jar` for NeoForge, `stormcaller-fabric-<version>+1.21.1.jar` for Fabric.
- A version for Forge 1.20.1 (bug fixes only) is in the branch [1.20.1](https://github.com/Drehverschluss/Stormcaller/tree/1.20.1).
- Install it on both client and server.

<p align="center">
  <img src="docs/images/0.3.0/07-ausruestung.png" alt="The lightning robes">
</p>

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
modpacks: `mod/stormcaller:resourcepacks/stormcaller_original_armor` on NeoForge, `stormcaller:stormcaller_original_armor`
on Fabric.

## Required

| Mod | NeoForge | Fabric |
|---|---|---|
| [Wizards (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/wizards) | ✔ | ✔ |
| [Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine) | ✔ | ✔ |
| [Spell Power Attributes](https://www.curseforge.com/minecraft/mc-mods/spell-power) | ✔ | ✔ |
| [Armor Model API](https://www.curseforge.com/minecraft/mc-mods/armor-model-api) | ✔ | ✔ |
| [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) | – | ✔ |

## Recommended

| Mod | NeoForge | Fabric | What it adds |
|---|---|---|---|
| [Better Combat](https://www.curseforge.com/minecraft/mc-mods/better-combat-by-daedelus) | ✔ | ✔ | Proper weapon mechanics |
| [RunelessRPG](https://www.curseforge.com/minecraft/mc-mods/runelessrpg) | ✔ | – | Cast with mana instead of runes |

## Optional

| Mod | NeoForge | Fabric | What it adds |
|---|---|---|---|
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | ✔ | – | Jewelry and relics (Accessories works too, through a Curios compatibility layer) |
| [Trinkets](https://www.curseforge.com/minecraft/mc-mods/trinkets) | – | ✔ | Jewelry and relics |
| [Skill Tree (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/skill-tree) | ✔ | ✔ | Stormcaller as a class in the Class Skills tab and Lightning Bolt nodes in the Weapon Skills tab |
| [Combat Roll](https://www.curseforge.com/minecraft/mc-mods/combat-roll) | ✔ | ✔ | The roll passives of the skill tree |
| [BetterEnd: New Dawn](https://www.curseforge.com/minecraft/mc-mods/betterend-neoforge) | ✔ | ✔ | The Amber Lightning Staff |

Without Curios API or Trinkets there are no rings, amulets and relics. The Fabric version runs natively on Fabric and
needs no compatibility layer.

## Configuration

Since 0.5.0 all configs are JSON files in `config/stormcaller/`, the same on both loaders: `server.json` (changes take
effect on `/reload`), `client.json` and five more files. On NeoForge the values of the old `stormcaller-server.toml` and
`stormcaller-client.toml` are taken over on the first start. Details are in the
[wiki](https://github.com/Drehverschluss/Stormcaller/wiki/Configuration).

## Links

- Wiki: https://github.com/Drehverschluss/Stormcaller/wiki
- Issues: https://github.com/Drehverschluss/Stormcaller/issues
- CurseForge: https://www.curseforge.com/minecraft/mc-mods/stormcaller-rpg-series-plus

## License

MIT, see [LICENSE](LICENSE). Credits for dependencies and integrations are in [CREDITS.md](CREDITS.md).
