# Coördinaten van de map (world1)

Blokcoördinaten zoals F3 ze laat zien. De plugin zet spelers, villagers en drops zelf midden op het blok (+0,5).
Gecontroleerd in een kopie van de map (27-11-2026): op elke plek staat het verwachte blok, alleen zijn in die kopie alle bedden nog rood.
Zet ze in world1 in de kleur die hieronder staat, anders herkent de plugin de teams niet.

## Per team

| Team   | Richting | Bed (voet → hoofd)          | Spawn         | Forge (ijzer + goud) | Shop (config.yml) | 2e shopplek (alleen in notities) |
|--------|----------|-----------------------------|---------------|----------------------|-------------------|----------------------------------|
| Red    | zuid +z  | 0, 67, 66 → 0, 67, 67       | 0, 66, 79     | 0, 65, 82            | 6, 66, 79         | -6, 66, 79                       |
| Blue   | oost +x  | 66, 67, 0 → 67, 67, 0       | 79, 66, 0     | 82, 65, 0            | 79, 66, 6         | 79, 66, -6                       |
| Green  | west -x  | -66, 67, 0 → -67, 67, 0     | -79, 66, 0    | -82, 65, 0           | -79, 66, 6        | -79, 66, -6                      |
| Yellow | noord -z | 0, 67, -66 → 0, 67, -67     | 0, 66, -79    | 0, 65, -82           | 6, 66, -79        | -6, 66, -79                      |

Bedkleur die de plugin verwacht: Red = `RED_BED`, Blue = `LIGHT_BLUE_BED`, Green = `LIME_BED`, Yellow = `YELLOW_BED`.

## Generators in het midden

| Generator | Locaties                                                    | Blok eronder    |
|-----------|-------------------------------------------------------------|-----------------|
| Diamond   | 31, 67, 29 · -29, 67, 31 · -31, 67, -29 · 29, 67, -31       | diamond_block   |
| Emerald   | 8, 71, 12 · -7, 71, -11                                     | emerald_block   |

## Waar dit in de code staat

- `src/main/resources/config.yml`: spawns, diamond/emerald-generators en shops
- `GameTeam.java`: standaard spawn, forge en shop per team (als de config ze niet geeft) en de bedkleuren
