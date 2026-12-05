# Credits

## Stormcaller

Stormcaller (RPG Series Plus) by Drehverschluss, licensed under the [MIT License](LICENSE). The license text is also in
the root of the mod jar.

Stormcaller is an unofficial addon for **Wizards (RPG Series) by Daedelus**. It is not made by or affiliated with the
original author.

## Assets

All textures, models and icons in the jar are my own work: the robe models and textures of all four robes (the default
look and the original look in the built-in resource pack), the item icons, the Stormbringer Staff model, the spell,
effect and skill icons, the background of the separate skill tab and the mod logo. The storm cloud, the Storm Elemental and the
lightning effects are drawn by code and have no textures from other mods.

Models, textures and sounds of other mods are **only referenced by their id and not bundled**:

- `wizards:item/medium_staff`: parent model of the four staff item models (the flat staff in the hand, like the Wizards
  staves). The texture is my own.
- `wizards:wizard_robes_equip`: equip sound of the robes (falls back to the leather sound without it).
- Spell Engine: particles (`spell_engine:magic_spark`, `spell_engine:lightning_arc_a`, …), sounds
  (`spell_engine:generic_lightning_casting`, `spell_engine:generic_lightning_release`) and cast animations, used by id
  in the spell files.
- `runes:lightning_stone`: the Lightning Rune of Runes, used as the spell cost and as the result of the rune recipes.
- Vanilla Minecraft sounds (thunder, lightning impact) and the vanilla smithing slot icons.

The spell files are my own, written in the format of Spell Engine. No code, models, textures, sounds or data files of
the RPG Series mods are copied.

## Ideas

- The layout of the Stormcaller branch (28 nodes, 13 points, one path, two modifiers per spell) follows the class
  branches of More RPG Classes – Skill Tree by Fichte. Only structure and scale were used, no files.
- The Wizard Merchant offers are added to the merchant's pools the way Elemental Wizards (RPG Series Plus) by Fichte
  does it. No code of it is used.

## Mods Stormcaller works with (not bundled)

Stormcaller contains no code, textures, models, sounds or translations of these mods. It is compiled against the APIs
listed below and otherwise only refers to their ids (items, spells, tags, sounds, models, `forge:mod_loaded` and
`fabric:load_conditions` conditions). Unless a line says otherwise, a mod is used the same way on Forge and on Fabric.

- [Wizards (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/wizards) by Daedelus (All Rights Reserved):
  required. Its items (Wizard Robe, Wizard Staff), the Wizard Merchant, tags, a model and a sound are used by id. Not
  bundled.
- [Spell Engine](https://www.curseforge.com/minecraft/mc-mods/spell-engine) by Daedelus (GPL-3.0): required. Compiled
  against its API; spells, items, equipment sets and loot run on it. Not bundled.
- Tiny Config by Daedelus (CC0-1.0): comes with Spell Engine; five of the JSON configs (`equipment.json`, `effects.json`,
  `summoned_entities.json`, `trinkets.json`, `tweaks.json`) use it. `server.json` and `client.json` are written by
  Stormcaller's own code. Not bundled.
- [Spell Power Attributes](https://www.curseforge.com/minecraft/mc-mods/spell-power) by Daedelus (GPL-3.0): required.
  The lightning school, its attribute and damage type. Compiled against it, not bundled.
- [Armor Model API](https://www.curseforge.com/minecraft/mc-mods/armor-model-api) by Daedelus (MIT): required. Draws the
  robe models. Compiled against it, not bundled.
- [Runes](https://www.curseforge.com/minecraft/mc-mods/rune-crafting) by Daedelus (All Rights Reserved): required. On
  1.21.1 it comes with Wizards; on 1.20.1 (Forge and Fabric) install it yourself, Wizards lists it as optional there.
  The Lightning Rune and the rune crafting recipe type are used by id. Not bundled.
- [Skill Tree (RPG Series)](https://www.curseforge.com/minecraft/mc-mods/skill-tree) by Daedelus (All Rights Reserved):
  optional. Compiled against it for the respec. When its Class Skills and Weapon Skills tabs load, Stormcaller adds its
  own nodes to them (the Stormcaller class branch and three Lightning Bolt nodes) and reads the tabs only to find a free
  place. Not bundled.
- Pufferfish's Skills by Pufferfish (All Rights Reserved according to its mod file): optional, comes with Skill Tree.
  The separate skill tab is a datapack for it; compiled against its API for the class lock and for moving nodes between
  tabs. Stormcaller has mixins in Pufferfish's Skills that add its nodes to the Class Skills and Weapon Skills tabs while
  they load (only at runtime, in memory). Not bundled.
- More RPG Classes – Skill Tree by Fichte (All Rights Reserved): optional, tested with 1.3.1 (1.20.1: 1.3.0 with More RPG Library 2.7.3, Forge and Fabric). It brings its own versions
  of the Class Skills and Weapon Skills tabs; Stormcaller adds its nodes to them the same way. Not bundled.
- No files of Skill Tree, More RPG Classes – Skill Tree or Pufferfish's Skills are copied or bundled:
  the class branch, the Lightning Bolt nodes, their spell files and the layout files (`class_branch.json`,
  `weapon_branch.json`) are my own. Their nodes, tabs and ids are only read while the game runs.
- [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) by C4 (LGPL-3.0-or-later): optional, Forge only.
  Compiled against its API for the jewelry and relics. Not bundled.
- Accessories by Blodhgarm, chyzman, Dr.Zeal and its Curios compatibility layer (MIT): optional on NeoForge 1.21.1, no
  direct use; not tested on 1.20.1. Not bundled.
- [Trinkets](https://www.curseforge.com/minecraft/mc-mods/trinkets) by Emi and C4 (MIT): optional, Fabric only. Compiled
  against its API for the jewelry and relics. The slots come from Spell Engine's built-in Trinkets data; Stormcaller has
  no slot data of its own. Not bundled.
- [Combat Roll](https://www.curseforge.com/minecraft/mc-mods/combat-roll) by Daedelus (GPL-3.0): optional. Two passives
  of the Stormcaller branch use Spell Engine's roll trigger, which Combat Roll fires. Not bundled.
- [BetterEnd: Before Dawn](https://www.curseforge.com/minecraft/mc-mods/betterend-forge), the 1.20.1 port of Better
  End by quiqueck, paulevs and others (MIT, CC BY-NC-SA 4.0 for some assets): optional, on Forge and Fabric (tested Forge
  20.0.13 and 20.0.14, Fabric 20.0.14, with BCLib and WunderLib: Before Dawn). Its Amber Gem and Aeternium Ingot are used
  by id in one recipe, the Amber Gem also as repair material. Not bundled. On 1.21.1 the same items come from
  [BetterEnd: New Dawn](https://www.curseforge.com/minecraft/mc-mods/betterend-neoforge) with the same mod id.
- [Better Combat](https://www.curseforge.com/minecraft/mc-mods/better-combat-by-daedelus) by Daedelus (All Rights
  Reserved): recommended. The weapon files refer to its presets `bettercombat:wand` and `bettercombat:staff`. Not
  bundled.
- [RunelessRPG](https://www.curseforge.com/minecraft/mc-mods/runelessrpg) by Drehverschluss (MIT): recommended, NeoForge
  1.21.1 only (there is no version for 1.20.1). No direct use; it gives the lightning spells mana costs by their tier. Not
  bundled.
- Other ids that are only used in optional tag entries: `#c:bosses`, `#mrpg_lib:stun_immune` (More RPG Library),
  `#wizards:armor_type/generic_robes`, `#rpg_series:*` loot tags.

## Loaders, libraries and build (not bundled)

- [Minecraft Forge](https://minecraftforge.net) (LGPL-2.1): the loader of the Forge version. Stormcaller uses the
  [NightConfig](https://github.com/TheElectronWill/night-config) library that comes with Forge (LGPL-3.0) only to read
  the old TOML configs of 0.4.1+1.20.1 once. Not bundled.
- [Fabric Loader](https://fabricmc.net) by FabricMC (Apache-2.0): the loader of the Fabric version. Not bundled.
- [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) by FabricMC (Apache-2.0): required for the Fabric
  version. Compiled against it for events, networking and built-in packs. Not bundled.
- [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template) by Jared (jaredlll08) and contributors
  (CC0-1.0): the Gradle setup with the modules `common`, `forge` and `fabric` is based on it (branch 1.20.1). Only the
  build scripts come from it; nothing of it is in the jars.

## Bundled library

- [MixinExtras](https://github.com/LlamaLad7/MixinExtras) by LlamaLad7 (MIT): bundled in the Forge 1.20.1 jar (as a
  jar-in-jar, `mixinextras-forge` 0.5.5), because Forge 1.20.1 does not bring it. Stormcaller's mixins use it. The
  Fabric version uses the copy that comes with Fabric Loader, the 1.21.1 versions the one of NeoForge or Fabric Loader.

## License

Stormcaller is licensed under the [MIT License](LICENSE).
