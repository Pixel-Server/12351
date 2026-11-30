# KB Menu (Knockback Displacement)

Fabric-Client-Mod fuer Minecraft **1.21.11** (Java 21).

## Was sie macht
Du zielst auf einen Gegner und drueckst die gebundene Taste. Die Mod dreht die Kamera kurz nach
**rechts, links oder hinten**, schlaegt danach das Ziel und dreht sofort zurueck auf deine alte Blickrichtung.

## Einstellungen: `/kbmenu`
- Macro an/aus
- Richtung: Rechts, Links oder Hinten
- Verzoegerung zwischen Wegdrehen und Schlag (1 bis 3 Ticks)
- Taste binden: Button klicken, dann Taste oder Maustaste druecken (Maus-Seitentasten gehen auch).
  ESC bricht ab, Entf loescht die Belegung. Linke und rechte Maustaste sind ausgeschlossen.

Die Werte stehen in `config/kbmenu.json`.

## Jar bauen (GitHub)
1. Neues GitHub-Repository anlegen und alle Dateien dieses Ordners hochladen.
2. Im Tab **Actions** laeuft der Workflow `build` automatisch.
3. Beim fertigen Lauf unter **Artifacts** die Datei `kbmenu-jar` herunterladen.
4. Die `.jar` in den `mods`-Ordner legen (zusammen mit Fabric Loader und Fabric API fuer 1.21.11).

Lokal: `gradle build` (Gradle 9.2+, Java 21), die Jar liegt dann in `build/libs/`.
