# Testlijst bedwars_test

Loop deze lijst **na elke grote wijziging** helemaal door, voordat je naar `main` merget.
Zet per test ✅ (goed) of ❌ (fout) in de laatste kolom en schrijf bij ❌ op wat er misging.

| Datum | Versie / branch | Getest door | Resultaat |
|-------|-----------------|-------------|-----------|
|       |                 |             | __ van __ goed |

## Voorbereiding

1. Bouw de plugin (`mvn package`) en zet de jar uit `target/` in de `plugins`-map van de testserver.
2. Zorg dat de wereld **world1** geladen is en dat de bedden de juiste kleur hebben (zie `COORDINATEN.md`).
3. Geef jezelf op (`/op <naam>`).
4. Alleen testen? Gebruik `/forcestart solo <team>` (testmodus, eindigt pas met `/endgame`).
   Tests met **(2 spelers)** heb je een tweede account of een teamgenoot voor nodig.

---

## 1. Lobby en start

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 1.1 | Join de server terwijl er geen potje loopt | Je staat bij de spawn in adventure mode, bericht "Welcome to the **Bedwars** lobby!" (grijs, Bedwars geel) | |
| 1.2 | **(2 spelers)** Tweede speler joint | Aftellen start: "The game starts in **30** seconds!", daarna bij 20, 10, 5, 4, 3, 2, 1 | |
| 1.3 | **(2 spelers)** Eén speler verlaat de server tijdens het aftellen | Rood: "Not enough players. Countdown stopped." | |
| 1.4 | **(2 spelers)** Laat het aftellen aflopen | "**BEDWARS >** The game has begun! ..." en ieder krijgt "You are on team *Teamnaam*!" | |
| 1.5 | Kijk na de start rond | Je staat op je eigen eiland, survival mode, leren armor in teamkleur | |
| 1.6 | Alleen online: `/forcestart` | Rood: "You need at least 2 players ... Use /forcestart solo to test alone." | |
| 1.7 | `/forcestart solo Blue` | Groen "Test game started.", iedereen in team Blue, "**TEST MODE >** The game won't end by itself..." | |
| 1.8 | `/forcestart` terwijl er een potje loopt | Rood: "A game is already running." | |
| 1.9 | `/forcestart solo Paars` | Rood: "Unknown team 'Paars'. Use Red, Blue, Green or Yellow." | |
| 1.10 | **(3+ spelers)** Start een potje met 3 spelers | Iedere speler zit in een ander team (Red, Blue, Green) | |
| 1.11 | **(5 spelers)** Start een potje met 5 spelers | Eén team heeft 2 spelers, de andere teams 1 | |
| 1.12 | Kijk bij de shopplekken voordat een potje start | Er staan nog geen villagers | |
| 1.13 | Typ `forcestart solo` in de serverconsole (terwijl er minstens 1 speler online is) | Werkt hetzelfde als in de game: "Test game started." | |

## 2. Scoreboard en tablijst

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 2.1 | Kijk rechts in beeld tijdens een potje | Scoreboard "BED WARS" met elk meespelend team, ✔ en "1 alive" | |
| 2.2 | Druk op Tab | Je naam staat er als "[B] naam" in de teamkleur | |

## 3. Generators

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 3.1 | Sta bij de forge van je eiland | Ongeveer elke 5 seconden 1 ijzer en 1 goud | |
| 3.2 | Kijk bij een diamant-generator (diamond block) | Meteen bij de start een diamant, daarna elke 15 seconden | |
| 3.3 | Kijk bij een emerald-generator in het midden | Meteen bij de start een emerald, daarna elke 30 seconden | |
| 3.4 | Wacht 5 minuten | "**GENERATORS >** Diamond generators are now **Tier II** (every 10s)!" | |
| 3.5 | Wacht 6 minuten | "**GENERATORS >** Emerald generators are now **Tier II** (every 20s)!" | |

## 4. Shop

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 4.1 | Kijk naast je spawn | Villager "Item Shop" (goud) staat stil en geeft geen geluid | |
| 4.2 | Sla de villager | Hij krijgt geen schade | |
| 4.3 | Rechtsklik de villager | Het shopmenu opent met 8 tabbladen bovenaan | |
| 4.4 | Koop wol met genoeg ijzer | Groen "You purchased Wool!", 16 wol in je teamkleur, 4 ijzer weg | |
| 4.5 | Koop iets zonder genoeg geld | Rood "You need *X Iron* more!", niets gekocht | |
| 4.6 | Koop Chainmail Armor, ga dood en respawn | Je hebt na respawn nog steeds chainmail broek en schoenen | |
| 4.7 | Koop Chainmail Armor nog een keer | Rood "You already have this!" | |
| 4.8 | Koop Sharpened Swords (4 diamant) | Hele team krijgt "*naam* purchased **Sharpened Swords I** for your team!", zwaarden krijgen Sharpness I | |
| 4.9 | Koop Reinforced Armor | Armor van het hele team krijgt Protection | |
| 4.10 | Koop Faster Forge | De forge dropt sneller (elke 3,5 s) | |
| 4.11 | Vergelijk prijzen met `PRIJSLIJST.md` | Alle prijzen kloppen | |
| 4.12 | Klik op de tabbladen bovenaan | Klikgeluid en het groene glas schuift onder het gekozen tabblad | |
| 4.13 | Kijk naar de tekst onder een item | Geel "Click to purchase!" als je genoeg hebt, rood "You don't have enough Iron!" als je te weinig hebt | |
| 4.14 | Koop Iron Armor terwijl je Chainmail hebt, en daarna Chainmail nog een keer | Iron Armor lukt; Chainmail geeft rood "You already have this!" | |
| 4.15 | Koop na Sharpened Swords een nieuw zwaard | Het nieuwe zwaard heeft meteen Sharpness I | |
| 4.16 | Kijk na het kopen van Sharpened Swords naar dat item | Er staat "(max)" achter de naam en "Unlocked" eronder | |
| 4.17 | Koop iets met een volle inventory | Het item valt naast je op de grond | |
| 4.18 | Sleep of shift-klik items naar het shopmenu | Lukt niet | |
| 4.19 | Rechtsklik de villager terwijl je spectator bent (tijdens het respawnen) | De shop gaat niet open | |
| 4.20 | Gebruik gekochte zwaarden, gereedschap en bogen een tijdje | Ze gaan nooit kapot (geen duurzaamheidsbalk) | |

## 5. Blokken en TNT

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 5.1 | Breek een blok van de map | Lukt niet, rood in de actiebalk: "You can only break blocks placed by players!" | |
| 5.2 | Plaats wol en breek die weer | Lukt allebei | |
| 5.3 | Plaats TNT | TNT gaat meteen aan en ontploft na 2,5 seconden | |
| 5.4 | Laat TNT ontploffen naast map-blokken en eigen blokken | Alleen de door spelers geplaatste blokken gaan kapot | |

## 6. Bedden

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 6.1 | Breek je eigen bed | Lukt niet, rood "You can't break your own bed!" | |
| 6.2 | Breek het bed van een ander team (in testmodus: kies een ander team bij `/forcestart solo`) | Iedereen ziet "**BED DESTRUCTION >** *Kleur* Bed was destroyed by *naam*!" | |
| 6.3 | **(2 spelers)** Speler van dat team kijkt mee | Titel "BED DESTROYED!" + "You will no longer respawn!" en wither-geluid | |
| 6.4 | Kijk naar het scoreboard | Bij dat team staat nu ✘ | |
| 6.5 | Probeer een bed te breken in de lobby (geen potje bezig) | Lukt niet | |

## 7. Doodgaan en respawnen

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 7.1 | Ga dood terwijl je bed er nog staat | Titel "YOU DIED!" met "Respawning in 5...", je bent tijdelijk spectator | |
| 7.2 | Wacht 5 seconden | "RESPAWNED!", je staat op je spawn met volle levens en je armor | |
| 7.3 | Ga dood met ijzer/goud op zak (zonder killer) | Je spullen houd je, maar je ijzer, goud, diamant en emerald ben je kwijt | |
| 7.4 | **(2 spelers)** Laat je doden door een andere speler | Chat: "*naam* was killed by *naam*." en de killer krijgt je metalen ("+3 Iron ...") | |
| 7.5 | Spring van de map (onder y 40) | Je gaat dood: "*naam* fell into the void." | |
| 7.6 | **(2 spelers)** Laat je de void in slaan | "*naam* was knocked into the void by *naam*." | |
| 7.7 | **(3 spelers, met 2 eindigt het potje meteen)** Ga dood **zonder bed** | Chat eindigt met "**FINAL KILL!**", titel "ELIMINATED!", rood bericht, je wordt spectator met lege inventory | |
| 7.8 | Ga dood met een zwaard en gereedschap (bed staat nog) | Na het respawnen heb je ze nog | |
| 7.9 | **(2 spelers)** Laat je slaan, wacht ruim 10 seconden en spring dan in de void | "*naam* fell into the void." zonder killer | |
| 7.10 | **(2 spelers)** Laat je doodschieten met een pijl | De schutter krijgt de kill en je metalen | |
| 7.11 | **(2 spelers)** Ga dood door TNT van een ander | "*naam* was killed by *naam*." | |
| 7.12 | Kijk na een final kill naar het scoreboard | Het aantal "alive" bij dat team is 1 lager | |

## 8. Gevecht en armor

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 8.1 | **(2 spelers, zelfde team)** Sla je teamgenoot | Geen schade | |
| 8.2 | Probeer je armor uit te doen in je inventory | Lukt niet | |
| 8.3 | Rechtsklik met een armor-item in je hand | Er gebeurt niets (armor wisselt niet) | |
| 8.4 | Typ in de chat | Je bericht staat er als "[Red] naam: bericht" in de teamkleur | |
| 8.5 | **(2 spelers, zelfde team)** Schiet je teamgenoot met een pijl | Geen schade | |
| 8.6 | **(2 spelers, zelfde team)** Laat TNT van je teamgenoot naast je ontploffen | Geen schade | |

## 9. Verlaten en terugkomen

| #   | Stap | Verwacht | ✅/❌ |
|-----|------|----------|------|
| 9.1 | **(2 spelers, anders eindigt het potje meteen)** Verlaat de server terwijl je bed er nog staat | Iedereen ziet "*naam* left the game. They can rejoin while their bed stands." | |
| 9.2 | Join opnieuw | "Welcome back! You are on team *Team*." en je staat weer op je eiland | |
| 9.3 | **(2 spelers)** Verlaat de server, laat de ander je bed slopen en join opnieuw | Rood "Your bed was destroyed while you were away..." en je bent spectator | |
| 9.4 | **(2 spelers)** Nieuwe speler joint tijdens een potje | "A game is in progress. You are spectating until it ends." | |
| 9.5 | **(2 spelers)** Beide spelers verlaten de server tijdens een potje | Het potje eindigt zonder winnaar (zie je bij het opnieuw joinen: je bent in de lobby) | |
| 9.6 | **(2 spelers)** Verlaat de server tijdens het aftellen van 5 seconden na doodgaan en join opnieuw | Je staat gewoon weer op je eiland en kunt verder spelen | |

## 10. Einde van het potje

| #    | Stap | Verwacht | ✅/❌ |
|------|------|----------|------|
| 10.1 | **(2 spelers)** Schakel het andere team uit | "**GAME OVER >** Team *Team* has won the game!" en titel "TEAM ... WINS!" | |
| 10.2 | `/endgame` tijdens een potje | Groen "Game ended." en "**GAME OVER >** The game has ended without a winner." | |
| 10.3 | `/endgame` zonder potje | Rood "There is no game running." | |
| 10.4 | Kijk na het einde rond | Iedereen in de lobby in adventure mode, inventory leeg, scoreboard weg | |
| 10.5 | Kijk naar de map | Geplaatste blokken zijn weg, gesloopte bedden staan er weer, geen items op de grond | |
| 10.6 | Kijk bij de shops | De villagers zijn weg | |
| 10.7 | Testmodus: breek alle andere bedden | Het potje gaat gewoon door (eindigt alleen met `/endgame`) | |
| 10.8 | **(2 spelers)** Laat een potje eindigen terwijl er 2 of meer spelers online zijn | Het aftellen van 30 seconden begint vanzelf opnieuw | |
| 10.9 | Laat het potje eindigen (`/endgame`) terwijl een speler net dood is | Die speler respawnt gewoon in de lobby | |
| 10.10 | Stop de server tijdens een potje en start hem weer | De map is teruggezet en er staan geen villagers meer | |

## 11. Commando's en overig

| #    | Stap | Verwacht | ✅/❌ |
|------|------|----------|------|
| 11.1 | `/fly` (als op), daarna nog een keer | Groen "Flight mode enabled." / "Flight mode disabled." | |
| 11.2 | `/opsword` als op | Groen "You have been given an OP Sword!", zwaard met Sharpness X, Fire Aspect II, Knockback II, Looting III | |
| 11.3 | **(2 spelers)** `/opsword` of `/forcestart` als niet-op | Rood "You don't have permission to use this command." | |
| 11.4 | Speel een tijdje | Er verschijnen geen advancements (rechtsboven of in de chat) | |
| 11.5 | Lees alle berichten van deze lijst terug | Alles in het Engels, info grijs, fouten rood, gelukt groen, grote gebeurtenissen als "LABEL >" | |
| 11.6 | Typ `/forcestart s` en druk op Tab, daarna `/forcestart solo ` en Tab | Eerst wordt het `solo`, daarna zie je de teamnamen | |
| 11.7 | **(2 spelers)** `/endgame` als niet-op | Rood "You don't have permission to use this command." | |
