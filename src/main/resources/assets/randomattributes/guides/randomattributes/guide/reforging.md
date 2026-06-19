---
navigation:
  title: Reforging
  icon: minecraft:smithing_table
---

# Reforging

Open a smithing table and place three items:

1. **<ItemLink id="reforge_template" />** in the template slot.
2. The gear to change (weapon, tool, or armor) in the base slot.
3. A catalyst in the addition slot.

The table shows a preview. Taking the result out applies the new attributes and costs experience
levels. The cost rises with each reforge of the same item, up to a cap set in the config.

## Slots

Each item has a number of attribute slots based on its material: higher tiers and stronger armor
have more. Reforging fills and re-rolls those slots.

## Rules

- An attribute only rolls on gear it applies to: mining stats do not roll on a sword, melee stats do
  not roll on a pickaxe.
- Rolls can be negative. The chance and size of negatives are set by the Balance preset in the
  config.

## Catalysts

The catalyst decides what a reforge does.

- [Re-roll Catalysts](catalysts/reroll.md) — re-roll the attributes, weighted toward a theme.
- [Effect Catalysts](catalysts/effects.md) — special effects: cleanse, curse, add slots, and more.
