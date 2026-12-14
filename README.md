# bedwars_test

Een Bedwars-minigame als plugin voor een Minecraft **Paper**-server (1.21.8).
Vier teams spelen elk op hun eigen eiland, verzamelen metalen, kopen spullen in de shop en proberen
elkaars bed te slopen. Zonder bed kom je niet meer terug als je doodgaat. Het laatste team dat overblijft, wint.

Gemaakt als schoolproject door Rick, Jasper en Mika.

---

## Wat zit erin

- **Lobby en start**: vanaf 2 spelers begint een aftelling van 30 seconden, daarna worden spelers over de teams verdeeld
- **4 teams**: Red, Blue, Green en Yellow, elk met een eigen eiland, bed, spawn en shop
- **Generators**: ijzer en goud uit de forge op je eiland, diamant tussen de eilanden en emerald in het midden. Diamant en emerald gaan na een tijdje sneller (tiers)
- **Shop**: villager op elk eiland met blokken, zwaarden, gereedschap, armor, bogen, TNT, golden apples en team-upgrades (zie [`PRIJSLIJST.md`](PRIJSLIJST.md))
- **Bedden**: je eigen bed kun je niet slopen; is je bed weg, dan ben je bij je volgende dood uitgeschakeld
- **Doodgaan**: 5 seconden wachten en dan respawnen; je killer krijgt je metalen; in de void vallen (onder y 40) is ook dood
- **Blokbescherming**: je kunt alleen blokken breken die spelers geplaatst hebben; na het potje wordt de map teruggezet
- **Scoreboard**: per team of het bed er nog staat en hoeveel spelers nog leven
- **Testmodus**: `/forcestart solo` om alleen te testen

## Wat heb je nodig

| Wat | Versie |
|-----|--------|
| Java | 21 |
| Maven | 3 (zit ook in IntelliJ IDEA) |
| Server | Paper 1.21.8 |
| Map | de wereld **world1** (zie [`COORDINATEN.md`](COORDINATEN.md)) |

## Bouwen

In IntelliJ: open het Maven-paneel rechts → `bedwars_test` → **Lifecycle** → dubbelklik **package**.

Of in een terminal in de projectmap:

```bash
mvn package
```

De plugin staat daarna in `target/bedwars_test-1.1.jar`.
(`original-bedwars_test-1.1.jar` heb je niet nodig.)

## Op een server zetten

1. Zet `bedwars_test-1.1.jar` in de map `plugins` van je Paper-server.
2. Zet de map **world1** in de servermap en zorg dat die geladen wordt, bijvoorbeeld met `level-name=world1` in `server.properties`.
3. Start de server. De plugin maakt dan `plugins/bedwars_test/config.yml` aan.
4. Geef jezelf op (`op <naam>` in de console) om de commando's te kunnen gebruiken.

## Commando's

Alle commando's zijn standaard alleen voor ops.

| Commando | Wat het doet | Permissie |
|----------|--------------|-----------|
| `/forcestart` | Start meteen een potje (minstens 2 spelers) | `bedwars.forcestart` |
| `/forcestart solo [team]` | Testmodus: werkt met 1 speler, iedereen in het gekozen team, eindigt alleen met `/endgame` | `bedwars.forcestart` |
| `/endgame` | Stopt het potje zonder winnaar | `bedwars.endgame` |
| `/fly` | Vliegen aan of uit | `bedwars_test.fly` |
| `/opsword` | Geeft een OP-zwaard (alleen voor ontwikkelaars) | `bedwars_test.opsword` |

## Configuratie

In `plugins/bedwars_test/config.yml` staan:

- `world`: de wereld waarin gespeeld wordt (standaard `world1`)
- `teams`: de spawnplek per team
- `generators`: welke items de diamant- en emerald-generators droppen, waar ze staan en hoe snel (tiers)
- `shops`: waar de shop-villagers komen

Pas je de config aan, herstart dan de server. Is de config van een oude versie (`config-version` lager dan 2),
dan wordt hij bij het opstarten hernoemd naar `config-old.yml` en komt er een nieuwe voor in de plaats.

De forges (ijzer en goud) en de bedkleuren staan niet in de config maar in `GameTeam.java`.

## Projectstructuur

```
src/main/java/nl/endor4ever/bedwars_test/
├── Bedwars_test.java      Startpunt van de plugin: registreert listeners en commando's
├── LobbyManager.java      Het hart van het spel: lobby, aftellen, teams, respawnen, winnen en het einde
├── GameTeam.java          De 4 teams met kleur, bed, wol en standaardplekken
├── GameConfig.java        Leest config.yml in
├── GeneratorManager.java  Diamant- en emerald-generators met tiers
├── GameListener.java      Schade, doodgaan, void, armor vastzetten en teamchat
├── BedListener.java       Bed slopen
├── BlockListener.java     Blokbescherming en TNT
├── MapResetter.java       Zet de map terug na een potje
├── GameScoreboard.java    Scoreboard en tablijst
├── PlayerKit.java         Armor geven, upgrades toepassen, metalen afpakken
├── ArmorTier.java         Leather, chainmail, iron en diamond armor
├── TeamUpgrades.java      Sharpness, Protection en Faster Forge
├── Messages.java          Eén stijl en kleuren voor alle berichten
├── AdvancementListener.java  Zet advancements uit
├── commands/              /forcestart, /endgame, /fly en /opsword
└── shop/                  Het shopmenu, de villagers en alle items met prijzen

src/main/resources/
├── plugin.yml             Naam, versie en commando's van de plugin
└── config.yml             Standaardconfig
```

## Berichten

Alle berichten zijn in het Engels en gaan via `Messages.java`, zodat ze dezelfde stijl hebben:
info grijs (belangrijke woorden geel), gelukt groen, fouten rood en grote gebeurtenissen als
**LABEL >** tekst. Maak nieuwe berichten dus ook met `Messages`.

## Testen

Loop na elke grote wijziging [`TESTLIJST.md`](TESTLIJST.md) door, voordat je naar `main` merget.
Gevonden bugs staan in [`BUGS.md`](BUGS.md) en worden als GitHub Issue gemeld.

## Samenwerken met Git

- Iedereen werkt op een eigen branch (`Rick`, `Jasper`, `Mika`, ...).
- Klaar? Doe de testlijst, push je branch en maak een pull request naar `main`.
- Zet geen bestanden uit `target/` in je commits.

## Documentatie

| Document | Waar |
|----------|------|
| Coördinaten van de map | [`COORDINATEN.md`](COORDINATEN.md) |
| Prijslijst van de shop | [`PRIJSLIJST.md`](PRIJSLIJST.md) |
| Testlijst | [`TESTLIJST.md`](TESTLIJST.md) |
| Gevonden bugs | [`BUGS.md`](BUGS.md) |
| IDE-document | `IDE DOCUMENT.docx` (map `Docs`, buiten de repo) |
| Codeconventies | `Code_Conventions.docx` (map `Docs`, buiten de repo) |
