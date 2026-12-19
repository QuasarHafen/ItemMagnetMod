# Item Magnet Mod (Forge)

Ein Magnet, der Items im Umkreis von 6 Blöcken zum Spieler zieht, solange er in der Haupt- oder Nebenhand gehalten wird.

## Unterstützte Versionen

| Minecraft | Fabric API | Forge |
|---|---|---|
| 26.1.x (gebaut gegen 26.1.2) | 0.155.5+26.1.2 | 26.1.2-64.1.7 |
| 26.2 | 0.161.2+26.2 | 26.2-65.1.10 |
| 26.3 | 0.170.0+26.3 | 26.3-66.1.13 |
| 26.4.x (gebaut gegen 26.4.1) | 0.170.0+26.4.1 | 26.4.1-68.0.1 |

Fabric Loader 0.20.1, Loom 1.20.2, Gradle 9.9.4. Fabric-Code im Branch `fabric`, Forge-Code im Branch `forge`.
Die Versionen stehen in `versions/<mc>.properties`.

## Bauen

Eine Version: `.\gradlew.bat build -Pmc=26.4` (ohne `-Pmc` wird 26.3 gebaut)

Alle Versionen: `.\build-all.ps1` – die Jars landen in `dist\`.

GitHub Actions baut bei jedem Push alle Versionen; die Jars gibt es unter **Actions → Build → Artifacts**.
