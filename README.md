# Magic Bracelets (Fabric, Minecraft 1.21.1)

NOT COMPILED OR TESTED. The source passed a syntax check only, and there is no jar in this ZIP.

## Build
Local: install JDK 21 and Gradle 8.10, then run `gradle build`. The jar is in `build/libs/`
(use the one without `-sources`).
GitHub: push this folder to a repository; the Actions tab builds it and offers the jar as a download.

Put the jar and Fabric API in your `mods` folder.

## Play
- Get items from the "Magic Bracelets" creative tab, or craft them.
- Wear a bracelet: drag it to the new slot above the off hand (survival inventory),
  or right click while holding it (works in creative too).
- Cast: R (change it under Controls).
- Mana: 100, refills 5 per second. A potion gives 70. Creative casts are free and hide the bar.

| Spell  | Mana | Effect |
|--------|------|--------|
| Nature | 20 | Roots under the looked-at mob or player (24 blocks), 4 hearts and a heavy slow |
| Fire   | 25 | 4 hearts and 5 s of burning, or sets the ground alight |
| Water  | 25 | Throws the target up, then about 5 s of drowning |
| Sand   | 30 | Packs the target in sand so they suffocate (the sand stays) |

## Recipes
- Bracelet: 7 gold ingots in a ring (top: G X G, middle: G _ G, bottom: G G G).
  X = oak sapling (nature), blaze powder (fire), prismarine shard (water), sand (sand).
- Mana potion: glowstone dust top middle; lapis, glass bottle, lapis across the middle;
  lapis bottom middle.

## Test list
1. Game starts, bracelet slot shows in the inventory.
2. Bracelet shows on your wrist (first person with an empty hand, and F5).
3. Each spell hits a mob. Test PvP with a second player in survival.
4. Die with keepInventory on and off; rejoin the world.
