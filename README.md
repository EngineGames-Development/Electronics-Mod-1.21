# Electronics Mod (Minecraft 26.4.1, Forge 68)

Echte Elektronik in Minecraft: Widerstände, Kondensatoren, Dioden, LEDs, Transistoren, MOSFETs,
Operationsverstärker – mit **Löten**, **Multimeter**, **Labornetzteil**, **Funktionsgenerator** und **Oszilloskop**.

Jede Schaltung wird jeden Tick mit der **Knotenpotentialanalyse (MNA)** berechnet, wie in SPICE:
Ohmsches Gesetz, Kirchhoff, Kondensator-Ladekurven, Dioden-Flussspannungen, Transistor-Verstärkung
und Sättigung verhalten sich wie in echt. Wer zu viel Strom durch ein Bauteil jagt, sieht Rauch – und dann ist es verbrannt.

![Übersicht](docs/screenshots/overview.png)

| Schaltungen im Spiel | Oszilloskop |
|---|---|
| ![Schaltungen](docs/screenshots/circuits.png) | ![Oszilloskop](docs/screenshots/oscilloscope.png) |

Neue Bauteile (Zener, Spule, PNP, P-MOSFET, 7805, LDR, Taster, Logikgatter):

![Neue Bauteile](docs/screenshots/new_parts.png)

Alle 3D-Modelle wurden in Blender gebaut (`tools/blender/electronics_models.blend`):

![Blender-Modelle](docs/screenshots/blender_models.png)

## Spielen

1. Mod bauen: `cd Forge-Tutorial-1.21.X-1-setup && ./gradlew build`
2. Die Datei `build/libs/electronicsmod-0.3.0.jar` in den `mods`-Ordner einer **Forge 26.4.1 (68.0.1+)**-Installation kopieren.
   (Bauen braucht Java 25.) Die Versionen bis 0.2.0 waren für Minecraft 1.21 / Forge 51.
3. Oder direkt aus der Entwicklungsumgebung starten: `./gradlew runClient`

Fertige JARs baut auch die GitHub-CI bei jedem Push (Artefakt `electronicsmod-jar`).

Im Spiel gibt es den Kreativ-Tab **Elektronik**. Mit *Buch + Kupferdraht* craftest du das **Elektronik-Handbuch** (12 Seiten Anleitung im Spiel).

## Bauteile

| Bauteil | Anschlüsse | Simulation |
|---|---|---|
| Kupferdraht | alle Seiten | idealer Leiter |
| Drahtkreuzung | N/S und O/W getrennt | zwei isolierte Leiter |
| Masse | alle Seiten | 0-V-Bezug |
| Widerstand (1 Ω – 10 MΩ, E12) | vorne / hinten | R, belastbar 0,5 W, echter Farbcode |
| Potentiometer | vorne A, links Schleifer, hinten B | Spannungsteiler, einstellbar |
| Elko (1 nF – 10 mF) | vorne +, hinten − | Ladung über die Zeit, max. 35 V, verpolungsempfindlich |
| Diode | vorne Anode, hinten Kathode | 0,7 V Flussspannung |
| LED rot/gelb/grün/blau/weiß | vorne Anode, hinten Kathode | 1,8 – 3,1 V, Helligkeit nach Strom, brennt ab 40 mA durch |
| NPN-Transistor | vorne C, links B, hinten E | β = 150, Sperr-/Aktiv-/Sättigungsbereich |
| N-MOSFET | vorne D, links G, hinten S | Ugs(th) = 2 V, Rds(on) = 30 mΩ |
| Operationsverstärker | hinten +, links −, vorne Ausgang | Verstärkung 10⁵, ±12 V |
| Sicherung (50 mA – 10 A) | vorne / hinten | brennt bei Überstrom durch |
| Kippschalter / Relais | vorne / hinten | Relais schaltet per Redstone |
| 9-V-Batterie | vorne +, hinten − | 500 mAh, entlädt sich, wiederaufladbar |
| Solarzelle | vorne +, hinten − | bis 6 V je nach Sonnenlicht |
| Glühlampe | vorne / hinten | 12 V / 6 W, Helligkeit nach Leistung |
| Summer | vorne +, hinten − | piept, Tonhöhe nach Spannung |
| Einbau-Messgerät | vorne +, hinten − | zeigt V oder A direkt auf dem Block |
| Redstone → Spannung | alle Seiten | 1 V pro Redstone-Stufe |
| Spannung → Redstone | alle Seiten | 1 Redstone-Stufe pro Volt |
| Zener-Diode (2,7 – 15 V) | vorne Anode, hinten Kathode | Durchbruch in Sperrrichtung, Spannungsbegrenzer |
| Spule (1 mH – 10 H) | vorne / hinten | Strom ändert sich langsam (U = L · dI/dt) |
| PNP-Transistor | vorne C, links B, hinten E | Spiegelbild des NPN, schaltet die Plus-Seite |
| P-Kanal-MOSFET | vorne D, links G, hinten S | leitet bei Ugs < −2 V |
| Spannungsregler 7805 | hinten Eingang, links Masse, vorne Ausgang | 5 V aus 7–30 V, Dropout, max. 1,5 A |
| Fotowiderstand (LDR) | vorne / hinten | 1 MΩ dunkel bis 1 kΩ hell |
| Taster | vorne / hinten | schließt beim Drücken für 1 s |
| Logikgatter NOT/AND/OR/NAND/NOR/XOR | links A, hinten B, vorne Ausgang | 5-V-Logik mit Gatterlaufzeit, brauchen Masse |
| Labornetzteil | rechts +, links − (von vorne) | 0 – 30 V, Überstromschutz 5 A, Display |
| Funktionsgenerator | rechts +, links − | Rechteck/Sinus/Dreieck/Säge, 0,1 – 5 Hz |
| Oszilloskop | alle Seiten außer vorne | Kurvenanzeige mit einstellbarer Zeit- und V-Basis |

„Vorne“ ist bei flachen Bauteilen die Richtung, in die du beim Platzieren schaust. „Links“ ist von dir aus links.

## Werkzeuge

- **Lötkolben**: An der **Lötstation** aufheizen (Rechtsklick). Danach Rechtsklick auf ein Bauteil, mit **Lötzinn** im Inventar.
  Ungelötete Bauteile leiten nicht! Silberne Lötpunkte zeigen gelötete Bauteile. Schleichen + Rechtsklick entlötet.
  Der Kolben kühlt mit der Zeit ab; den Balken im Inventar beachten.
- **Multimeter**: In der Hand halten und auf einen Block schauen, dann steht der Messwert live in der Aktionsleiste.
  Rechtsklick wechselt den Modus (V, A, Ω, W). Schleichen + Rechtsklick auf einen Anschluss setzt die schwarze **COM-Sonde**;
  danach wird die Spannung zwischen COM und dem angeschauten Punkt gemessen.
- **Schraubendreher**: Stellt Netzteil-Spannung, Generator-Frequenz und Potentiometer ein. Schleichen dreht in die andere Richtung.
- **Elektronik-Werkbank**: Widerstand, Kondensator, Poti oder Sicherung einlegen und mit `<<` `<` `>` `>>` den Wert wählen.

## Rohstoffe

Zinnerz kommt in der Oberwelt vor (y −32 bis 80). Zinn + Kupfer ergibt Lötzinn. Sand + Kohle ergibt Quarzsand-Gemisch,
geschmolzen wird daraus Silizium, daraus werden Wafer für Halbleiter. Kohle + Papier ergibt die Kohleschicht für Widerstände.

## Erste Schaltung

Batterie (+ zeigt nach Osten) → 330-Ω-Widerstand → rote LED (Anode nach Westen) → Draht zurück zum Minus der Batterie.
Beide Bauteile löten. Die LED leuchtet mit I = (9 V − 1,8 V) / 330 Ω ≈ 22 mA. Ohne den Widerstand brennt sie durch.

## Konfiguration

`config/electronicsmod-common.toml`: Durchbrennen an/aus, Simulations-Unterschritte, maximale Schaltungsgröße, Batteriekapazität.

## Entwicklung

| Pfad | Inhalt |
|---|---|
| `src/main/java/.../sim` | Schaltungssimulator in reinem Java (MNA, stückweise lineare Halbleiter) |
| `src/main/java/.../circuit` | Erkennt Schaltungen in der Welt (Flood-Fill + Union-Find) und simuliert sie jeden Tick |
| `src/main/java/.../blockentity` | Logik der Bauteile |
| `tools/blender/` | **3D-Modelle in Blender**: `electronics_models.blend` enthält alle Modelle (eine Collection pro Modell) |
| `tools/generate_textures.py` | Pixel-Art-Texturen |
| `tools/generate_data.py` | Blockstates, Rezepte, Loot-Tabellen, Tags, Erzgenerierung |
| `tools/generate_lang.py` | Deutsch und Englisch, Handbuch |

Modelle neu bauen oder nach Änderungen in Blender exportieren:

```bash
blender --background --python tools/blender/build_models.py
blender tools/blender/electronics_models.blend --background --python tools/blender/export_models.py
```

Tests:

```bash
./gradlew test               # Simulator-Unit-Tests (Physik)
./gradlew runGameTestServer  # Schaltungen werden in einer echten Welt aufgebaut und geprüft
```

## Lizenz, Sicherheit, Mitmachen

- Lizenz: [MIT](LICENSE). Drittanbieter und Hinweise: [NOTICE.md](NOTICE.md)
- Sicherheitslücken bitte privat melden: [SECURITY.md](SECURITY.md)
- Mitmachen: [CONTRIBUTING.md](CONTRIBUTING.md), Änderungen: [CHANGELOG.md](CHANGELOG.md)

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
Minecraft ist eine Marke von Mojang AB / Microsoft. Die Mod enthält keinen Code und keine Assets von Minecraft;
zum Spielen wird eine eigene Kopie von Minecraft: Java Edition benötigt.
