---
navigation:
  parent: loot.md
  title: Reforge Template
  icon: reforge_template
item_ids:
  - randomattributes:reforge_template
---

# Reforge Template

<Row>
  <ItemImage id="reforge_template" scale="2" />
</Row>

The Reforge Template is required for [reforging](../reforging.md). It is found in structure chests,
and the chance depends on the structure — rarer, more dangerous structures are more likely to hold
one. Village, mineshaft, end city, shipwreck and ocean ruin chests do not contain it.

| Structure | Chance |
|---|---|
| Dungeon, Igloo | 2% |
| Desert Pyramid, Jungle Temple, Ruined Portal | 3% |
| Buried Treasure, Pillager Outpost | 4% |
| Stronghold (corridor, crossing), Nether Fortress | 5% |
| Bastion Remnant (bridge, other) | 6% |
| Bastion Remnant (hoglin stable) | 7% |
| Stronghold Library | 8% |
| Bastion Remnant (treasure), Woodland Mansion | 10% |
| Ancient City | 12% |

With Just Enough Resources installed, look up the template in JEI and press **R** to list every
structure it drops from with its exact chance.

These chances are data-driven and can be tuned by a datapack, KubeJS or CraftTweaker — override
`data/randomattributes/loot_modifiers/randomize_loot.json`. Each entry maps a loot table to a chance;
set `default_chest_chance` to give every other chest a baseline chance.

## Duplicating

One template can be copied with diamonds and a lapis block:

<RecipeFor id="reforge_template" fallbackText="" />
