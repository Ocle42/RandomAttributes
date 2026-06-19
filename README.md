# Random Attributes

Forge mod for Minecraft 1.20.1. Armor, tools and weapons gain a small set of random attributes and
grow stronger through use. Found gear comes pre-rolled; everything else is shaped at a smithing
table with a Reforge Template and a handful of catalysts.

## How it works

- **Attributes** — each item carries a few attributes drawn from a pool that fits its type:
  weapons, ranged weapons, tools, axes, shields and armor each roll their own stats, so mining
  perks never land on a sword and combat perks never land on a pickaxe.
- **Slots** come from the material: sturdier tiers and tougher armor hold more attributes. Empty
  slots can be filled later by reforging.
- **Leveling** — items gather experience as you use them and level up; the level and progress show
  in the tooltip, so a favourite tool is worth keeping over a fresh one.
- **Loot** — eligible gear found in chests or dropped by mobs can spawn already rolled, scaling
  with distance from spawn.

## Reforging

Combine the **Reforge Template**, the item and a catalyst in a smithing table. Each catalyst steers
the result, and every reforge costs experience levels — the price climbs with each use up to a
configurable cap.

- **Lapis Block** — a plain reforge across all attribute types.
- **Magma Cream**, **Ghast Tear**, **Phantom Membrane**, **Emerald**, **Amethyst Shard**,
  **Redstone Block**, **Prismarine Shard** — bias the roll toward combat, defense, agility,
  utility, magic, mining or aquatic stats.
- **Dragon's Breath** — awakens an extra attribute slot.
- **Echo Shard** — fills only the empty slots, with a chance to shatter the item.
- **Iron Block** — cleanses every attribute and resets the reforge cost.
- **Fermented Spider Eye** — a cursed sacrifice: one powerful positive attribute paired with a
  negative one.
- **Nether Star** — rerolls existing values, with a small chance to grant an exclusive attribute.

The Reforge Template is found in structure chests. With Just Enough Resources installed, it lists
the structures it drops from and at what chance.

## Controls

The reveal key is rebindable under Options → Controls → Random Attributes.

- **Show item attributes** (default `Left Shift`) — hold to expand the full attribute list in the
  tooltip.

## Configuration

`config/Ocle_42/RandomAttributes/main.toml`

- Balance preset (Casual / Easy / Normal / Hard) tuning XP gain, attribute ranges and reforge costs.
- Item XP per level and the maximum item level.
- Loot generation toggle and chance, plus distance scaling.
- Blacklist and extra weapon / armor / axe / tool lists for modded items.
- Optional extras: elite mobs, material fatigue and an experimental rebalance.

## Compatibility

- **JEI** — reforge recipes and catalyst descriptions.
- **Just Enough Resources** (optional) — structure sources for the Reforge Template.
- An in-game guide (Modonomicon) covers the catalysts and mechanics.

## Building

Requires Java 17.

```
./gradlew build
```

The jar is written to `build/libs`.

## License

All Rights Reserved. See `LICENSE.txt`.
