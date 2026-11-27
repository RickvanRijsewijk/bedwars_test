# Gevonden bugs

Elke bug staat in de vorm van een GitHub Issue: **wat je deed**, **wat er gebeurde** en **wat je verwachtte**.
Elk blok kan zo als Issue op GitHub gezet worden (titel = de kop, de rest = de beschrijving).

Bug 1 t/m 9 zijn gevonden bij het nalopen van de code, bug 10 bij het testen (zie het testverslag). Stand van 27-11-2026, versie 1.1.

Ernst: 🔴 hoog · 🟠 middel · 🟡 laag

| #  | Bug | Ernst |
|----|-----|-------|
| 1  | TNT die net na het einde ontploft, maakt de echte map kapot | 🔴 |
| 2  | Items blijven liggen na een potje als er geen blokken veranderd zijn | 🟠 |
| 3  | Forges op lege eilanden blijven ijzer en goud droppen | 🟠 |
| 4  | Spelers beginnen zonder zwaard | 🟠 |
| 5  | Bedden van teams zonder spelers kunnen gesloopt worden | 🟡 |
| 6  | Effecten van golden apples blijven na het potje | 🟡 |
| 7  | Iedereen spawnt met zijn gezicht naar het zuiden | 🟡 |
| 8  | Na `/reload` staat niemand in de lobby | 🟡 |
| 9  | Permissie `bedwars_test.opsword` werkt niet | 🟡 |
| 10 | Bij een val in de void staat er "died" in plaats van "fell into the void" | 🟡 |

---

## 1. 🔴 TNT die net na het einde ontploft, maakt de echte map kapot

**Wat ik deed**
1. `/forcestart solo`
2. TNT gekocht en neergezet naast een stuk van de map (niet zelf geplaatst)
3. Binnen 2,5 seconden `/endgame` getypt

**Wat er gebeurde**
De TNT ontplofte nadat het potje voorbij was. De explosie sloopte gewone blokken van de map en die vielen als items op de grond. Bij de volgende map-reset komen ze niet terug: de map blijft kapot.

**Wat ik verwachtte**
Dat TNT nooit de map kan beschadigen, ook niet vlak na het einde. Aangestoken TNT zou bij het einde van een potje weggehaald moeten worden.

**Waar in de code**
`BlockListener.java` regel 65 (`onExplode` doet niets als er geen potje loopt) en `MapResetter.reset()` (haalt alleen items weg, geen TNT).

---

## 2. 🟠 Items blijven liggen na een potje als er geen blokken veranderd zijn

**Wat ik deed**
1. `/forcestart solo`
2. Een halve minuut gewacht zonder blokken te plaatsen of te breken (diamanten en emeralds vallen op de grond)
3. `/endgame`
4. Een nieuw potje gestart

**Wat er gebeurde**
De diamanten, emeralds, ijzer en goud van het vorige potje lagen er nog. Wie er als eerste is, krijgt gratis spullen.

**Wat ik verwachtte**
Dat na elk potje alle items op de grond verdwijnen.

**Waar in de code**
`MapResetter.java` regel 40: items worden alleen weggehaald in werelden waar een blok veranderd is. Zonder blokveranderingen is die lijst leeg. Vastzittende pijlen worden ook nooit weggehaald.

---

## 3. 🟠 Forges op lege eilanden blijven ijzer en goud droppen

**Wat ik deed**
1. `/forcestart solo Red` (of een potje met 2 spelers: Red en Blue)
2. Naar het eiland van Green of Yellow gegaan, waar niemand speelt

**Wat er gebeurde**
De forge op dat lege eiland dropt het hele potje door ijzer en goud. Na een paar minuten ligt er een flinke stapel die iedereen gratis kan pakken.

**Wat ik verwachtte**
Dat een forge alleen draait op eilanden van teams die meedoen.

**Waar in de code**
`LobbyManager.java` regel 528: de forge-lus gaat langs alle 4 teams, ook als een team geen spelers heeft.

---

## 4. 🟠 Spelers beginnen zonder zwaard

**Wat ik deed**
Een potje gestart en in mijn inventory gekeken. Daarna doodgegaan en weer gerespawnd.

**Wat er gebeurde**
Ik had alleen leren armor. Geen zwaard, dus vechten met je vuisten tot je iets koopt.

**Wat ik verwachtte**
Een houten zwaard bij de start en na elke respawn, zoals gebruikelijk in Bedwars.

**Waar in de code**
`PlayerKit.equip()` (regel 22) geeft alleen armor.

> Mogelijk bewust zo gekozen. Bespreek in het team of dit een bug is of een keuze.

---

## 5. 🟡 Bedden van teams zonder spelers kunnen gesloopt worden

**Wat ik deed**
Een potje met 2 spelers (Red en Blue) en het bed van Green gesloopt, waar niemand in zit.

**Wat er gebeurde**
Iedereen kreeg "BED DESTRUCTION > Green Bed was destroyed by ...", terwijl Green niet meedoet.

**Wat ik verwachtte**
Dat bedden van lege teams bij de start weggehaald worden of niet te slopen zijn, en dat er geen bericht komt.

**Waar in de code**
`BedListener.java` regel 40: er wordt niet gekeken of het team spelers heeft.

---

## 6. 🟡 Effecten van golden apples blijven na het potje

**Wat ik deed**
1. Een golden apple gekocht en opgegeten
2. Meteen `/endgame`

**Wat er gebeurde**
In de lobby had ik nog steeds de gele extra hartjes (absorption) en regeneration.

**Wat ik verwachtte**
Dat alle effecten weg zijn als je terug in de lobby komt.

**Waar in de code**
`LobbyManager.endGame()` (regel 448) herstelt levens en honger, maar haalt geen effecten weg. Dat gebeurt alleen bij het spawnen in een potje.

---

## 7. 🟡 Iedereen spawnt met zijn gezicht naar het zuiden

**Wat ik deed**
Een potje gestart in elk team en gekeken welke kant ik op keek bij het spawnen.

**Wat er gebeurde**
Iedereen kijkt naar het zuiden. Red kijkt daardoor van de map af (de leegte in), Blue en Green kijken opzij.

**Wat ik verwachtte**
Dat je bij het spawnen naar je bed of het midden van de map kijkt.

**Waar in de code**
`config.yml` heeft geen `yaw` bij de teams, dus `GameConfig.toLocation()` (regel 96) maakt er 0 van (= zuiden).

---

## 8. 🟡 Na `/reload` staat niemand in de lobby

**Wat ik deed**
1. Op de server, `/reload` (of de plugin opnieuw geladen)
2. `/forcestart solo`

**Wat er gebeurde**
"There are no players in the lobby." Pas na opnieuw joinen kon ik een potje starten.

**Wat ik verwachtte**
Dat spelers die al online zijn na het laden van de plugin meteen in de lobby staan.

**Waar in de code**
`Bedwars_test.onEnable()` (regel 21) zet de spelers die al online zijn niet in de lobby.

---

## 9. 🟡 Permissie `bedwars_test.opsword` werkt niet

**Wat ik deed**
Een speler zonder op de permissie `bedwars_test.opsword` gegeven (bijvoorbeeld met LuckPerms) en `/opsword` laten typen.

**Wat er gebeurde**
"You must be an operator to use this command."

**Wat ik verwachtte**
Dat de permissie genoeg is, net als bij `/forcestart`.

**Waar in de code**
`OPSwordCommand.java` regel 25 kijkt alleen naar `isOp()` en negeert de permissie uit `plugin.yml`.

---

## 10. 🟡 Bij een val in de void staat er "died" in plaats van "fell into the void"

**Wat ik deed**
1. Een potje met 3 spelers gestart (`/forcestart`)
2. Het bed van een ander team gesloopt
3. Een speler van dat team van de map laten vallen (onder y 40)

**Wat er gebeurde**
In de chat kwam "TestB died. FINAL KILL!". Het uitschakelen zelf werkte wel (titel, spectator, lege inventory).

**Wat ik verwachtte**
"TestB fell into the void. FINAL KILL!", en als iemand je eraf geslagen heeft "... was knocked into the void by ...".

**Waar in de code**
`GameListener.java`: `onVoidFall` doodt de speler al tijdens de beweging naar onder y 40. Op dat moment staat de speler nog op de oude plek (boven y 40), dus in `onPlayerDeath` is `inVoid` (`victim.getLocation().getY() < VOID_Y`) nog `false`.

Gevonden in het testverslag, test 2 (27-11-2026).
