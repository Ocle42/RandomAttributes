---
navigation:
  title: Config
  icon: minecraft:command_block
---

# Config

The config file is `config/Ocle_42/RandomAttributes/main.toml`.

## Main options

- **Balance preset** — Casual, Easy, Normal or Hard. Sets XP gain, attribute ranges, negative-roll
  chance and reforge costs.
- **Loot generation** — toggle and chance for loot to spawn with attributes.
- **Item XP per level** and **maximum item level**.
- **Elite mob chance** — or turn Elites off.
- Item blacklist and extra weapon / armor / axe / tool lists for modded items.
- Exclusive attribute glint (off by default).

## Experimental rebalance

An optional harder mode set in the config. It adds caps and extra penalties:

- **Magic Conflict** — an attribute that overlaps a vanilla enchantment (for example Attack Damage
  and Sharpness) is reduced in power.
- **Enchantment Burden** — vanilla enchantments slow attribute leveling.
- **Material Fatigue** — attributes are weaker as the item loses durability.
- **Cleansing Scar** — each [Cleanse](catalysts/cleanse.md) permanently removes one attribute slot.
