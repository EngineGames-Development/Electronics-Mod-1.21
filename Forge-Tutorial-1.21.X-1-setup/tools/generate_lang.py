#!/usr/bin/env python3
"""Writes en_us.json and de_de.json.  Run from the project root: python3 tools/generate_lang.py"""
import json
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "electronicsmod", "lang")
M = "electronicsmod"

# key: (english, german)
L = {}


def add(key, en, de):
    L[key] = (en, de)


def block(id_, en, de, desc_en, desc_de, pins_en="", pins_de=""):
    add(f"block.{M}.{id_}", en, de)
    add(f"block.{M}.{id_}.desc", desc_en, desc_de)
    add(f"block.{M}.{id_}.pins", pins_en or "Pins: front / back", pins_de or "Anschlüsse: vorne / hinten")


def item(id_, en, de, desc_en=None, desc_de=None):
    add(f"item.{M}.{id_}", en, de)
    if desc_en:
        add(f"item.{M}.{id_}.desc", desc_en, desc_de)


add(f"itemGroup.{M}", "Electronics", "Elektronik")
add(f"container.{M}.electronics_workbench", "Electronics Workbench", "Elektronik-Werkbank")
add(f"gui.{M}.insert_component", "Insert a component", "Bauteil einlegen")

# --- blocks
add(f"block.{M}.tin_ore", "Tin Ore", "Zinnerz")
add(f"block.{M}.deepslate_tin_ore", "Deepslate Tin Ore", "Tiefenschiefer-Zinnerz")
add(f"block.{M}.tin_block", "Block of Tin", "Zinnblock")
add(f"block.{M}.soldering_station", "Soldering Station", "Lötstation")
add(f"block.{M}.electronics_workbench", "Electronics Workbench", "Elektronik-Werkbank")
add(f"block.{M}.burnt_component", "Burnt Component", "Verbranntes Bauteil")
block("copper_wire", "Copper Wire", "Kupferdraht", "Ideal conductor. Connects to every neighbouring pin.",
      "Idealer Leiter. Verbindet sich mit allen benachbarten Anschlüssen.", "Pins: all sides", "Anschlüsse: alle Seiten")
block("wire_crossover", "Wire Crossover", "Drahtkreuzung", "North-south and east-west are insulated from each other.",
      "Nord-Süd und Ost-West sind voneinander isoliert.", "N/S = conductor 1, E/W = conductor 2", "N/S = Leiter 1, O/W = Leiter 2")
block("ground", "Ground", "Masse", "0 V reference potential of the circuit.", "0-V-Bezugspotential der Schaltung.",
      "Pins: all sides", "Anschlüsse: alle Seiten")
block("resistor", "Resistor", "Widerstand", "Limits current: U = R · I. Rated 0.5 W.", "Begrenzt den Strom: U = R · I. Belastbar bis 0,5 W.")
block("potentiometer", "Potentiometer", "Potentiometer", "Adjustable voltage divider. Right click / screwdriver to turn.",
      "Einstellbarer Spannungsteiler. Rechtsklick / Schraubendreher zum Drehen.",
      "Front: A, left: wiper, back: B", "Vorne: A, links: Schleifer, hinten: B")
block("capacitor", "Electrolytic Capacitor", "Elektrolytkondensator", "Stores charge: Q = C · U. Polarised, max 35 V!",
      "Speichert Ladung: Q = C · U. Gepolt, max. 35 V!", "Front: +, back: −", "Vorne: +, hinten: −")
block("fuse", "Fuse", "Sicherung", "Blows when the current exceeds its rating.", "Brennt durch, wenn der Nennstrom überschritten wird.")
block("toggle_switch", "Toggle Switch", "Kippschalter", "Right click to open / close.", "Rechtsklick zum Öffnen / Schließen.")
block("relay", "Relay", "Relais", "Closes while it receives a redstone signal.", "Schließt, solange es ein Redstone-Signal bekommt.")
block("diode", "Diode", "Diode", "Conducts only from anode to cathode (0.7 V).", "Leitet nur von Anode zu Kathode (0,7 V).",
      "Front: anode, back: cathode (silver band)", "Vorne: Anode, hinten: Kathode (Silberring)")
for c, en, de, vf in (("red", "Red", "Rote", "1.8"), ("yellow", "Yellow", "Gelbe", "2.0"), ("green", "Green", "Grüne", "2.1"),
                      ("blue", "Blue", "Blaue", "3.0"), ("white", "White", "Weiße", "3.1")):
    block(f"led_{c}", f"{en} LED", f"{de} LED", f"Light emitting diode, Uf = {vf} V, 20 mA. Use a series resistor!",
          f"Leuchtdiode, Uf = {vf.replace('.', ',')} V, 20 mA. Vorwiderstand nicht vergessen!",
          "Front: anode (+), back: cathode (−)", "Vorne: Anode (+), hinten: Kathode (−)")
block("npn_transistor", "NPN Transistor", "NPN-Transistor", "Amplifies: Ic = β · Ib (β = 150). Works as a switch.",
      "Verstärkt: Ic = β · Ib (β = 150). Funktioniert als Schalter.",
      "Front: collector, left: base, back: emitter", "Vorne: Kollektor, links: Basis, hinten: Emitter")
block("n_mosfet", "N-Channel MOSFET", "N-Kanal-MOSFET", "Voltage controlled switch, Ugs(th) = 2 V, Rds(on) = 30 mΩ.",
      "Spannungsgesteuerter Schalter, Ugs(th) = 2 V, Rds(on) = 30 mΩ.",
      "Front: drain, left: gate, back: source", "Vorne: Drain, links: Gate, hinten: Source")
block("op_amp", "Operational Amplifier", "Operationsverstärker", "Gain 100000, internal ±12 V supply. Output against ground.",
      "Verstärkung 100000, interne ±12-V-Versorgung. Ausgang gegen Masse.",
      "Back: + input, left: − input, front: output", "Hinten: +Eingang, links: −Eingang, vorne: Ausgang")
block("battery", "9V Battery", "9-V-Batterie", "500 mAh, inner resistance 1.5 Ω. Rechargeable.",
      "500 mAh, Innenwiderstand 1,5 Ω. Wiederaufladbar.", "Front: +, back: −", "Vorne: +, hinten: −")
block("solar_cell", "Solar Cell", "Solarzelle", "Up to 6 V in full sunlight.", "Bis zu 6 V bei voller Sonne.",
      "Front: +, back: −", "Vorne: +, hinten: −")
block("lamp", "Light Bulb", "Glühlampe", "12 V / 6 W. Brightness depends on the power.", "12 V / 6 W. Helligkeit hängt von der Leistung ab.")
block("buzzer", "Buzzer", "Summer", "Beeps when current flows. Pitch follows the voltage.",
      "Piept, wenn Strom fließt. Tonhöhe folgt der Spannung.", "Front: +, back: −", "Vorne: +, hinten: −")
block("panel_meter", "Panel Meter", "Einbau-Messgerät", "Shows voltage or current on its display. Right click: switch V/A.",
      "Zeigt Spannung oder Strom an. Rechtsklick: V/A umschalten.", "Front: +, back: −", "Vorne: +, hinten: −")
block("redstone_input", "Redstone to Voltage", "Redstone-Spannungswandler", "Outputs 1 V per redstone level (0–15 V) against ground.",
      "Gibt 1 V pro Redstone-Stufe (0–15 V) gegen Masse aus.", "Pins: all sides", "Anschlüsse: alle Seiten")
block("redstone_output", "Voltage to Redstone", "Spannungs-Redstone-Wandler", "Emits 1 redstone level per volt (high impedance).",
      "Gibt 1 Redstone-Stufe pro Volt aus (hochohmig).", "Pins: all sides", "Anschlüsse: alle Seiten")
block("power_supply", "Lab Power Supply", "Labornetzteil", "0–30 V, 5 A over current protection. Screwdriver: voltage, right click: on/off.",
      "0–30 V, 5 A Überstromschutz. Schraubendreher: Spannung, Rechtsklick: Ein/Aus.",
      "Right side (seen from front): +, left side: −", "Rechte Seite (von vorne): +, linke Seite: −")
block("function_generator", "Function Generator", "Funktionsgenerator",
      "Right click: waveform, sneak + right click: amplitude, screwdriver: frequency.",
      "Rechtsklick: Signalform, Schleichen + Rechtsklick: Amplitude, Schraubendreher: Frequenz.",
      "Right side (seen from front): +, left side: −", "Rechte Seite (von vorne): +, linke Seite: −")
block("oscilloscope", "Oscilloscope", "Oszilloskop", "Plots the voltage of its probe over time. Right click to open.",
      "Zeichnet die Spannung am Tastkopf über die Zeit auf. Rechtsklick zum Öffnen.",
      "Probe: every side except the front", "Tastkopf: alle Seiten außer vorne")

block("zener_diode", "Zener Diode", "Zener-Diode", "Breaks down in reverse at its zener voltage – a simple voltage limiter.",
      "Bricht in Sperrrichtung bei der Zenerspannung durch – ein einfacher Spannungsbegrenzer.",
      "Front: anode, back: cathode (black band)", "Vorne: Anode, hinten: Kathode (schwarzer Ring)")
block("inductor", "Inductor", "Spule", "Stores energy in its magnetic field: U = L · dI/dt. The current changes slowly.",
      "Speichert Energie im Magnetfeld: U = L · dI/dt. Der Strom ändert sich nur langsam.")
block("pnp_transistor", "PNP Transistor", "PNP-Transistor", "Mirror image of the NPN: conducts when the base is pulled below the emitter.",
      "Spiegelbild des NPN: leitet, wenn die Basis unter den Emitter gezogen wird.",
      "Front: collector, left: base, back: emitter", "Vorne: Kollektor, links: Basis, hinten: Emitter")
block("p_mosfet", "P-Channel MOSFET", "P-Kanal-MOSFET", "Turns on when the gate is at least 2 V below the source. Ideal high-side switch.",
      "Schaltet ein, wenn das Gate mindestens 2 V unter der Source liegt. Idealer High-Side-Schalter.",
      "Front: drain, left: gate, back: source", "Vorne: Drain, links: Gate, hinten: Source")
block("voltage_regulator", "Voltage Regulator 7805", "Spannungsregler 7805", "Turns 7–30 V into stable 5 V. Needs 2 V headroom, max 1.5 A.",
      "Macht aus 7–30 V stabile 5 V. Braucht 2 V Reserve, max. 1,5 A.",
      "Back: input, left: ground, front: output", "Hinten: Eingang, links: Masse, vorne: Ausgang")
block("photoresistor", "Photoresistor (LDR)", "Fotowiderstand (LDR)", "About 1 MΩ in the dark, 1 kΩ in bright light.",
      "Etwa 1 MΩ im Dunkeln, 1 kΩ bei hellem Licht.")
block("push_button", "Push Button", "Taster", "Closes for one second when pressed.", "Schließt beim Drücken für eine Sekunde.")
for g, en, de in (("not", "NOT Gate", "NICHT-Gatter (NOT)"), ("and", "AND Gate", "UND-Gatter (AND)"), ("or", "OR Gate", "ODER-Gatter (OR)"),
                  ("nand", "NAND Gate", "NAND-Gatter"), ("nor", "NOR Gate", "NOR-Gatter"), ("xor", "XOR Gate", "XOR-Gatter")):
    two = g == "not"
    block(f"logic_{g}", en, de, "5 V logic with internal supply. Input above 2.5 V = 1. Needs a ground block in the circuit.",
          "5-V-Logik mit interner Versorgung. Eingang über 2,5 V = 1. Braucht einen Masse-Block in der Schaltung.",
          "Back: input, front: output" if two else "Left: input A, back: input B, front: output",
          "Hinten: Eingang, vorne: Ausgang" if two else "Links: Eingang A, hinten: Eingang B, vorne: Ausgang")

# --- items
item("raw_tin", "Raw Tin", "Rohzinn")
item("tin_ingot", "Tin Ingot", "Zinnbarren")
item("tin_nugget", "Tin Nugget", "Zinnklumpen")
item("solder", "Solder Wire", "Lötzinn")
item("silica_blend", "Silica Blend", "Quarzsand-Gemisch")
item("silicon", "Silicon", "Silizium")
item("silicon_wafer", "Silicon Wafer", "Silizium-Wafer")
item("carbon_film", "Carbon Film", "Kohleschicht")
item("pcb", "Printed Circuit Board", "Leiterplatte")
item("lcd_display", "LCD Display", "LCD-Anzeige")
item("soldering_iron", "Soldering Iron", "Lötkolben",
     "Heat at the soldering station. Right click a component with solder in your inventory. Sneak: desolder.",
     "An der Lötstation aufheizen. Rechtsklick auf ein Bauteil, Lötzinn im Inventar. Schleichen: entlöten.")
item("multimeter", "Digital Multimeter", "Digitalmultimeter",
     "Look at a block for a live reading. Right click: mode. Sneak + right click block: set COM probe.",
     "Auf einen Block schauen für Live-Messwert. Rechtsklick: Modus. Schleichen + Rechtsklick auf Block: COM-Sonde setzen.")
item("screwdriver", "Screwdriver", "Schraubendreher",
     "Adjusts instruments and potentiometers. Sneak to turn the other way.",
     "Stellt Geräte und Potentiometer ein. Schleichen dreht in die andere Richtung.")

# --- terminals
for k, en, de in (("pin", "pin", "Anschluss"), ("plus", "+", "+"), ("minus", "−", "−"), ("anode", "anode", "Anode"),
                  ("cathode", "cathode", "Kathode"), ("collector", "collector", "Kollektor"), ("base", "base", "Basis"),
                  ("emitter", "emitter", "Emitter"), ("drain", "drain", "Drain"), ("gate", "gate", "Gate"),
                  ("source", "source", "Source"), ("output", "output", "Ausgang"), ("inverting", "− input", "−Eingang"),
                  ("non_inverting", "+ input", "+Eingang"),
                  ("input_a", "input A", "Eingang A"), ("input_b", "input B", "Eingang B"), ("pot_a", "A", "A"), ("wiper", "wiper", "Schleifer"),
                  ("pot_b", "B", "B"), ("probe", "probe", "Tastkopf"), ("input", "input", "Eingang"), ("wire", "wire", "Draht"),
                  ("node", "node", "Knoten"), ("ground", "ground", "Masse"), ("north_south", "N/S conductor", "N/S-Leiter"),
                  ("east_west", "E/W conductor", "O/W-Leiter")):
    add(f"terminal.{M}.{k}", en, de)

# --- info lines
add(f"info.{M}.rated_power", "rated %s", "belastbar %s")
add(f"info.{M}.wiper", "wiper at %s%%", "Schleifer bei %s%%")
add(f"info.{M}.charge", "charged to %s (%s)", "geladen auf %s (%s)")
add(f"info.{M}.fuse_rating", "rating %s", "Nennstrom %s")
add(f"info.{M}.conducting", "conducting", "leitend")
add(f"info.{M}.blocking", "blocking", "sperrend")
add(f"info.{M}.led_vf", "Uf %s @ %s", "Uf %s bei %s")
add(f"info.{M}.bjt_mode.off", "cut-off", "gesperrt")
add(f"info.{M}.bjt_mode.active", "active (amplifying)", "aktiv (verstärkt)")
add(f"info.{M}.bjt_mode.saturated", "saturated (switched on)", "gesättigt (durchgeschaltet)")
add(f"info.{M}.mosfet_on", "channel on", "Kanal leitend")
add(f"info.{M}.mosfet_off", "channel off", "Kanal gesperrt")
add(f"info.{M}.opamp_mode.linear", "linear", "linear")
add(f"info.{M}.opamp_mode.high", "saturated +", "Übersteuert +")
add(f"info.{M}.opamp_mode.low", "saturated −", "Übersteuert −")
add(f"info.{M}.battery", "charge %s%%, %s", "Ladung %s%%, %s")
add(f"info.{M}.solar", "light %s, %s", "Licht %s, %s")
add(f"info.{M}.psu", "set %s, limit %s, %s", "Soll %s, Limit %s, %s")
add(f"info.{M}.ocp", "OVERCURRENT", "ÜBERSTROM")
add(f"info.{M}.on", "on", "an")
add(f"info.{M}.off", "off", "aus")
add(f"info.{M}.redstone_in", "redstone %s → %s", "Redstone %s → %s")
add(f"info.{M}.redstone_out", "redstone output %s", "Redstone-Ausgang %s")

add(f"info.{M}.zener_mode.off", "blocking (Uz %s)", "sperrend (Uz %s)")
add(f"info.{M}.zener_mode.forward", "forward conducting (Uz %s)", "leitend in Flussrichtung (Uz %s)")
add(f"info.{M}.zener_mode.breakdown", "zener breakdown at %s", "Zener-Durchbruch bei %s")
add(f"info.{M}.regulator_mode.off", "off (input too low)", "aus (Eingang zu niedrig)")
add(f"info.{M}.regulator_mode.dropout", "dropout – input too low for 5 V", "Dropout – Eingang zu niedrig für 5 V")
add(f"info.{M}.regulator_mode.regulating", "regulating 5 V", "regelt 5 V")
add(f"info.{M}.gate", "%s in %s → out %s", "%s Eingang %s → Ausgang %s")
add(f"info.{M}.inductor", "current %s, energy %s", "Strom %s, Energie %s")
add(f"info.{M}.ldr", "light %s → %s", "Licht %s → %s")

# --- messages
add(f"message.{M}.pot_position", "Potentiometer: %s%% (A–W %s, W–B %s)", "Potentiometer: %s%% (A–S %s, S–B %s)")
add(f"message.{M}.psu_on", "Power supply ON (%s)", "Netzteil EIN (%s)")
add(f"message.{M}.psu_off", "Power supply OFF (%s)", "Netzteil AUS (%s)")
add(f"message.{M}.psu_voltage", "Output voltage: %s", "Ausgangsspannung: %s")
add(f"message.{M}.fg_status", "%s, %s, %s", "%s, %s, %s")
add(f"message.{M}.meter_ammeter", "Panel meter: ammeter (A)", "Messgerät: Amperemeter (A)")
add(f"message.{M}.meter_voltmeter", "Panel meter: voltmeter (V)", "Messgerät: Voltmeter (V)")
add(f"message.{M}.not_adjustable", "Nothing to adjust here.", "Hier gibt es nichts einzustellen.")
add(f"message.{M}.iron_heated", "Soldering iron heated to %s °C", "Lötkolben auf %s °C aufgeheizt")
add(f"message.{M}.iron_cold", "Iron too cold (%s °C, needs %s °C) – heat it at the soldering station!",
    "Lötkolben zu kalt (%s °C, benötigt %s °C) – an der Lötstation aufheizen!")
add(f"message.{M}.desoldered", "Joint desoldered.", "Lötstelle entlötet.")
add(f"message.{M}.already_soldered", "Already soldered. Sneak to desolder.", "Schon gelötet. Schleichen zum Entlöten.")
add(f"message.{M}.no_solder", "You need solder wire in your inventory!", "Du brauchst Lötzinn im Inventar!")
add(f"message.{M}.soldered", "Soldered! The component is now connected.", "Gelötet! Das Bauteil ist jetzt angeschlossen.")
add(f"message.{M}.meter_mode", "Mode: %s", "Modus: %s")
add(f"message.{M}.probe_removed", "COM probe removed – measuring against ground.", "COM-Sonde entfernt – Messung gegen Masse.")
add(f"message.{M}.probe_set", "COM probe set at %s", "COM-Sonde gesetzt an %s")

for k, en, de in (("square", "Square", "Rechteck"), ("sine", "Sine", "Sinus"), ("triangle", "Triangle", "Dreieck"),
                  ("sawtooth", "Sawtooth", "Sägezahn")):
    add(f"wave.{M}.{k}", en, de)

for k, en, de in (("voltage", "Voltage", "Spannung"), ("current", "Current", "Strom"), ("resistance", "Resistance", "Widerstand"),
                  ("power", "Power", "Leistung"), ("no_circuit", "no circuit", "kein Stromkreis"),
                  ("too_large", "circuit too large", "Schaltung zu groß"),
                  ("probe_other_circuit", "COM probe is in another circuit", "COM-Sonde in anderem Stromkreis"),
                  ("vs_probe", "%s vs COM", "%s gegen COM"), ("across", "across", "über Bauteil"),
                  ("vs_ground", "%s vs ground", "%s gegen Masse"), ("unsoldered", "NOT SOLDERED", "NICHT GELÖTET"),
                  ("overheating", "OVERHEATING!", "ÜBERHITZT!")):
    add(f"meter.{M}.{k}", en, de)

add(f"tooltip.{M}.color_code", "Colour code: %s %s %s %s", "Farbcode: %s %s %s %s")
add(f"tooltip.{M}.charge", "Charge: %s%%", "Ladung: %s%%")
add(f"tooltip.{M}.programmable", "Change the value at the Electronics Workbench", "Wert an der Elektronik-Werkbank ändern")
add(f"tooltip.{M}.temperature", "Tip temperature: %s °C", "Spitzentemperatur: %s °C")
add(f"tooltip.{M}.meter_mode", "Mode: %s", "Modus: %s")
add(f"tooltip.{M}.probe_at", "COM probe at %s", "COM-Sonde bei %s")

for k, en, de in (("black", "black", "schwarz"), ("brown", "brown", "braun"), ("red", "red", "rot"), ("orange", "orange", "orange"),
                  ("yellow", "yellow", "gelb"), ("green", "green", "grün"), ("blue", "blue", "blau"), ("violet", "violet", "violett"),
                  ("grey", "grey", "grau"), ("white", "white", "weiß"), ("gold", "gold", "gold"), ("silver", "silver", "silber")):
    add(f"color.{M}.{k}", en, de)

# --- handbook (12 pages)
BOOK = [
    ("§lElectronics§r\n\nBuild real circuits! Every part is simulated with nodal analysis: Ohm's law, Kirchhoff's laws, capacitors, diodes and transistors behave like the real thing.",
     "§lElektronik§r\n\nBaue echte Schaltungen! Jedes Bauteil wird mit Knotenanalyse simuliert: Ohmsches Gesetz, Kirchhoff, Kondensatoren, Dioden und Transistoren verhalten sich wie in echt."),
    ("§lMaterials§r\nMine tin ore, smelt it. Tin + copper = solder wire. Sand + coal = silica blend, smelt to silicon, craft wafers. Coal + paper = carbon film.",
     "§lMaterial§r\nBaue Zinnerz ab und schmelze es. Zinn + Kupfer = Lötzinn. Sand + Kohle = Quarzsand-Gemisch, zu Silizium schmelzen, Wafer herstellen. Kohle + Papier = Kohleschicht."),
    ("§lWires§r\nPlace copper wire on the floor. It connects to every pin next to it. To cross two wires use the wire crossover. Circuits are flat: they connect only sideways.",
     "§lDrähte§r\nLege Kupferdraht auf den Boden. Er verbindet sich mit jedem Anschluss daneben. Zum Kreuzen nimm die Drahtkreuzung. Schaltungen sind flach: nur seitliche Verbindungen."),
    ("§lSoldering§r\nComponents must be soldered! Heat the soldering iron at the soldering station (right click), then right click the part with solder in your inventory. Silver joints = soldered.",
     "§lLöten§r\nBauteile müssen gelötet werden! Heize den Lötkolben an der Lötstation auf (Rechtsklick), dann Rechtsklick auf das Bauteil, mit Lötzinn im Inventar. Silberne Punkte = gelötet."),
    ("§lValues§r\nPut resistors, capacitors, potentiometers or fuses into the Electronics Workbench and use the arrows to pick a value (E12 series). Resistors show the real colour code.",
     "§lWerte§r\nLege Widerstände, Kondensatoren, Potis oder Sicherungen in die Elektronik-Werkbank und wähle mit den Pfeilen den Wert (E12-Reihe). Widerstände zeigen den echten Farbcode."),
    ("§lMultimeter§r\nHold it and look at a block: live reading in the action bar. Right click = mode (V, A, Ω, W). Sneak + right click a pin = COM probe: voltage is then measured between COM and the pin you look at.",
     "§lMultimeter§r\nIn der Hand halten und auf einen Block schauen: Live-Wert in der Aktionsleiste. Rechtsklick = Modus (V, A, Ω, W). Schleichen + Rechtsklick auf Anschluss = COM-Sonde: Spannung zwischen COM und Blickpunkt."),
    ("§lFirst circuit§r\nBattery (+ front) → wire → 330 Ω resistor → red LED (anode front) → wire back to battery −. Solder both parts. I = (9 V − 1.8 V) / 330 Ω ≈ 22 mA.",
     "§lErste Schaltung§r\nBatterie (+ vorne) → Draht → 330-Ω-Widerstand → rote LED (Anode vorne) → Draht zurück zum Batterie-Minus. Beide löten. I = (9 V − 1,8 V) / 330 Ω ≈ 22 mA."),
    ("§lBurnout§r\nWithout a resistor the LED burns out! Resistors handle 0.5 W, LEDs 40 mA, capacitors 35 V and they hate reverse polarity. Smoke = warning. Fuses protect your circuit.",
     "§lDurchbrennen§r\nOhne Widerstand brennt die LED durch! Widerstände halten 0,5 W, LEDs 40 mA, Kondensatoren 35 V und hassen Verpolung. Rauch = Warnung. Sicherungen schützen."),
    ("§lTransistors§r\nNPN: front collector, left base, back emitter. A small base current switches a big collector current (β = 150). MOSFET: gate above 2 V turns it on. Op-amp: back +, left −, front out.",
     "§lTransistoren§r\nNPN: vorne Kollektor, links Basis, hinten Emitter. Kleiner Basisstrom schaltet großen Kollektorstrom (β = 150). MOSFET: Gate über 2 V schaltet ein. OPV: hinten +, links −, vorne Ausgang."),
    ("§lInstruments§r\nLab power supply: screwdriver sets 0–30 V, right click on/off, trips at 5 A. Function generator: square, sine, triangle, saw. Oscilloscope: right click to see the waveform.",
     "§lMessgeräte§r\nLabornetzteil: Schraubendreher stellt 0–30 V ein, Rechtsklick Ein/Aus, Abschaltung bei 5 A. Funktionsgenerator: Rechteck, Sinus, Dreieck, Säge. Oszilloskop: Rechtsklick zeigt die Kurve."),
    ("§lRedstone§r\nRedstone to Voltage outputs 1 V per signal level. Voltage to Redstone emits 1 level per volt. Relays close on redstone. Ground blocks set the 0 V reference.",
     "§lRedstone§r\nRedstone-Spannungswandler gibt 1 V pro Signalstufe aus. Spannungs-Redstone-Wandler gibt 1 Stufe pro Volt aus. Relais schließen bei Redstone. Masse-Blöcke setzen 0 V."),
    ("§lIdeas§r\n• RC timer: 10 kΩ + 1000 µF\n• Transistor switch for a lamp\n• Op-amp comparator\n• Blinking LED with the function generator\n• Solar night light\n\nHave fun!",
     "§lIdeen§r\n• RC-Timer: 10 kΩ + 1000 µF\n• Transistor schaltet Lampe\n• OPV als Komparator\n• Blinkende LED mit Funktionsgenerator\n• Solar-Nachtlicht\n\nViel Spaß!"),
]
BOOK += [
    ("§lLogic§r\nGates use 5 V logic: above 2.5 V is 1. Put a ground block in the circuit! Inputs left/back, output front. Every gate is crafted from NAND gates – just like real chips. Three NOT gates in a loop blink.",
     "§lLogik§r\nGatter nutzen 5-V-Logik: über 2,5 V ist 1. Setze einen Masse-Block in die Schaltung! Eingänge links/hinten, Ausgang vorne. Alle Gatter werden aus NAND-Gattern gebaut – wie echte Chips. Drei NOT im Kreis blinken."),
    ("§lMore parts§r\nZener: voltage limiter. Coil: slow current change. PNP / P-MOSFET: switch the plus side. 7805: stable 5 V from 7–30 V. LDR: resistance falls with light. Push button: closes for 1 s.",
     "§lMehr Bauteile§r\nZener: Spannungsbegrenzer. Spule: langsame Stromänderung. PNP / P-MOSFET: schalten die Plus-Seite. 7805: stabile 5 V aus 7–30 V. LDR: Widerstand sinkt mit Licht. Taster: schließt für 1 s."),
]
for i, (en, de) in enumerate(BOOK, 1):
    add(f"book.{M}.page{i}", en, de)

os.makedirs(OUT, exist_ok=True)
for idx, code in ((0, "en_us"), (1, "de_de")):
    with open(os.path.join(OUT, code + ".json"), "w", encoding="utf-8") as f:
        json.dump({k: v[idx] for k, v in L.items()}, f, indent=2, ensure_ascii=False)
        f.write("\n")
print(len(L), "keys")
