# Item Magnet Mod (Fabric 26.3)

Ein Item-Magnet, der Items auf dem Boden zum Spieler zieht. Port der Forge-1.21.11-Version (1.3.0) auf Fabric für Minecraft 26.3.

- Mod-ID: `itemmagnetmod`, Version 2.0.0, Lizenz MIT
- Muss auf Server **und** Client installiert sein (neues Item)
- Benötigt Fabric API

## Benutzung

- **Rechtsklick** schaltet den Magneten an/aus (Sound + Meldung über der Hotbar). Ist er an, glänzt er wie verzaubert.
- Er wirkt in der **Haupt- oder Nebenhand** (per Config auch im ganzen Inventar).
- **Schleichen** pausiert ihn, damit man Items wegwerfen kann. Frisch weggeworfene Items werden ohnehin erst nach der normalen Aufheb-Verzögerung angezogen.
- Kreativ-Tab: Werkzeuge & Hilfsmittel
- Befehl: `/give @s itemmagnetmod:item_magnet`

## Rezept

``` text
R . R
I . I
I I I
```

R = Redstone, I = Eisenbarren

## Config (`config/itemmagnetmod.json`)

Wird beim ersten Start angelegt. Auf dem Server zählt die Server-Config.

| Option | Standard | Bedeutung |
| --- | --- | --- |
| `range` | 6.0 | Reichweite in Blöcken (1–32) |
| `strength` | 0.35 | Zuggeschwindigkeit in Blöcken pro Tick (0.05–2) |
| `onlyInHand` | true | nur in Haupt-/Nebenhand wirksam |
| `pauseWhileSneaking` | true | beim Schleichen pausieren |
| `particles` | true | Partikel an angezogenen Items |
| `maxItemsPerTick` | 32 | Obergrenze pro Tick |

## Bauen (Windows, PowerShell)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jdk-25.0.5.1+2"
.\gradlew.bat build
```

Die Jar liegt danach in `build\libs\itemmagnetmod-2.0.0.jar`.

## Änderungen gegenüber der Forge-Version

- Rechtsklick-Schalter (`use()`) mit Sound und Statusmeldung – vorher ließ sich der Magnet nicht einschalten
- Wirkung hängt jetzt wirklich von der Hand ab (`EquipmentSlot` in `inventoryTick`)
- Crafting-Rezept
- Config für Reichweite, Stärke usw. statt der unbenutzten MDK-Vorlage
- Zustand als eigene Data Component `itemmagnetmod:magnet_active` statt `CUSTOM_DATA`
- Partikel gedrosselt (alle 4 Ticks, max. 8 Items)
- Fest eingebaute Chat-Begrüßung entfernt
