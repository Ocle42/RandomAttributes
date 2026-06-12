# Changelog

## 2.0.0 — Awakening

Gameplay overhaul. Gear now grows with the player instead of being rerolled at a station.

### Added
- Awakening: items level up through use and unlock new attributes, weighted by how the item
  is actually used (deeds: combat, ranged, mining, defense).
- Redemption: negative rolls heal toward zero with levels and eventually turn positive.
- Attunement: items at max level get a permanent bonus to all attributes and a glow.
- Reforging: click an attribute in the detail screen (default `V`) to reroll that slot for
  experience levels; each reforge costs a bit more, up to a configurable cap.
- Detail screen with a spinning item model, per-attribute descriptions and live updates.
- Rebindable keys for the tooltip expand and the detail screen.
- New attributes: Bulwark and Adrenaline.
- Auto-Smelt and Luck now also apply to mob drops.

### Changed
- Attribute pools are strictly split by equipment class: weapons, ranged, tools, multitools,
  shields and armor each have their own pool.
- Removed quality tiers; slot count comes from the material and rolls share one flat range.
- Items from any source (loot, trades) can roll attributes, gated by a strict equipment
  classifier — ordinary items, food and blocks are never affected.

### Removed
- Reforge Station, Blacksmith Hammer, catalysts and the hammer mini-game.
- Dodge Chance, Cooldown Reduction, Trade Discount and Item Magnet attributes.
- Modonomicon and JEI integrations; the mod no longer registers items or blocks.
