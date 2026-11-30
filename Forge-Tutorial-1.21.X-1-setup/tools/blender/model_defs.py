"""Model definitions for the Electronics Mod, in Minecraft pixel coordinates (0..16).

Every model is built in Blender by build_models.py (one collection per model). Each box is
  (from, to, texture, options)
options: tint=<int>, faces={"up": "tex", ...} per-face override, hide=["down", ...]
All floor components face NORTH (front = z 0), the left side is WEST (x 0).
"""

T = "electronicsmod:block/"


def box(f, t, tex, **opt):
    return {"from": list(f), "to": list(t), "tex": tex, **opt}


def lead_front(z1=6):
    return box((7, 0, 0), (9, 1, z1), "lead", hide=["down"])


def lead_back(z0=10):
    return box((7, 0, z0), (9, 1, 16), "lead", hide=["down"])


def lead_left(x1=6):
    return box((0, 0, 7), (x1, 1, 9), "lead", hide=["down"])


def leads_two():
    return [box((7, 0, 0), (9, 1, 16), "lead", hide=["down"])]


def leads_three(front=5, left=5, back=11):
    return [lead_front(front), lead_left(left), lead_back(back)]


def arms_four(tex="copper", w=(7, 9)):
    a, b = w
    return [box((a, 0, 0), (b, 1, 16), tex, hide=["down"]), box((0, 0, a), (16, 1, b), tex, hide=["down"])]


FLOOR_DISPLAY = True

MODELS = {}


def model(name, textures, boxes, display="floor", particle=None):
    MODELS[name] = {"textures": textures, "boxes": boxes, "display": display,
                    "particle": particle or next(iter(textures.values()))}


# --- wiring ---------------------------------------------------------------------------
model("copper_wire_dot", {"copper": T + "copper"}, [box((6.5, 0, 6.5), (9.5, 1, 9.5), "copper", hide=["down"])])
model("copper_wire_side", {"copper": T + "copper"}, [box((7, 0, 0), (9, 1, 7), "copper", hide=["down"])], display=None)
model("wire_crossover", {"copper": T + "copper", "insulator": T + "insulator"}, [
    box((7, 0, 0), (9, 1, 16), "copper", hide=["down"]),
    box((6, 1, 6), (10, 2, 10), "insulator"),
    box((0, 0, 7), (4, 1, 9), "copper", hide=["down"]),
    box((4, 0, 7), (5, 3, 9), "copper", hide=["down"]),
    box((5, 2, 7), (11, 3, 9), "copper"),
    box((11, 0, 7), (12, 3, 9), "copper", hide=["down"]),
    box((12, 0, 7), (16, 1, 9), "copper", hide=["down"]),
])
model("ground", {"base": T + "black_plastic", "top": T + "ground_top", "copper": T + "copper"},
      arms_four() + [box((3, 0, 3), (13, 2, 13), "base", faces={"up": "top"})])

# --- passive ---------------------------------------------------------------------------
model("resistor", {"body": T + "resistor_body", "band": T + "band", "gold": T + "gold_band", "lead": T + "lead"},
      leads_two() + [
          box((5.5, 0, 4), (10.5, 4, 12), "body"),
          box((5.3, 0, 5), (10.7, 4.2, 6), "band", tint=1),
          box((5.3, 0, 6.7), (10.7, 4.2, 7.7), "band", tint=2),
          box((5.3, 0, 8.4), (10.7, 4.2, 9.4), "band", tint=3),
          box((5.3, 0, 10.2), (10.7, 4.2, 11.2), "gold"),
      ])
model("potentiometer", {"body": T + "pot_body", "knob": T + "knob", "lead": T + "lead", "steel": T + "steel"},
      leads_three(4, 4, 12) + [
          box((3.5, 0, 3.5), (12.5, 4, 12.5), "body"),
          box((5, 4, 5), (11, 5, 11), "steel"),
          box((6, 5, 6), (10, 9, 10), "knob"),
      ])
model("capacitor", {"side": T + "capacitor_side", "top": T + "capacitor_top", "lead": T + "lead"}, [
    lead_front(6), lead_back(10),
    box((5, 0, 5), (11, 9, 11), "side", faces={"up": "top"}),
])
model("fuse", {"glass": T + "fuse_glass", "steel": T + "steel", "lead": T + "lead"}, leads_two() + [
    box((6, 0, 3), (10, 4, 5.5), "steel"),
    box((6, 0, 10.5), (10, 4, 13), "steel"),
    box((6.5, 0.5, 5.5), (9.5, 3.5, 10.5), "glass"),
    box((7.75, 1.75, 5.5), (8.25, 2.25, 10.5), "lead"),
])
for state, z in (("off", 5), ("on", 9)):
    model("toggle_switch_" + state, {"base": T + "switch_base", "steel": T + "steel", "lead": T + "lead", "knob": T + "knob"},
          leads_two() + [
              box((4, 0, 4), (12, 3, 12), "base"),
              box((6, 3, 6), (10, 4, 10), "steel"),
              box((7, 4, z), (9, 8, z + 2), "steel"),
              box((6.5, 8, z - 0.5), (9.5, 9, z + 2.5), "knob"),
          ])
model("relay", {"side": T + "relay_side", "top": T + "relay_top", "lead": T + "lead"},
      leads_two() + [box((3, 0, 3), (13, 7, 13), "side", faces={"up": "top"})])

# --- semiconductors --------------------------------------------------------------------
model("diode", {"body": T + "black_plastic", "band": T + "silver_band", "lead": T + "lead"}, leads_two() + [
    box((6, 0, 5), (10, 3, 11), "body"),
    box((5.8, 0, 9), (10.2, 3.2, 10), "band"),
])
model("led_base", {"led": T + "led_red", "lead": T + "lead", "steel": T + "steel"}, [
    lead_front(6), box((7, 0, 10), (9, 1, 16), "steel", hide=["down"]),
    box((5, 0, 5), (11, 1.5, 11), "led"),
    box((5.5, 1.5, 5.5), (10.5, 5, 10.5), "led"),
    box((6.5, 5, 6.5), (9.5, 6, 9.5), "led"),
])
model("npn_transistor", {"body": T + "black_plastic", "top": T + "chip_top", "lead": T + "lead"},
      leads_three(5, 5, 11) + [
          box((5, 0, 5), (11, 6, 10), "body", faces={"up": "top"}),
          box((5.5, 0, 10), (10.5, 5.5, 11), "body"),
      ])
model("n_mosfet", {"body": T + "black_plastic", "top": T + "chip_top", "steel": T + "steel", "lead": T + "lead"},
      leads_three(4, 4, 13) + [
          box((4, 0, 4), (12, 3.5, 10.5), "body", faces={"up": "top"}),
          box((4, 0, 10.5), (12, 1, 13.5), "steel"),
          box((7, 1, 11.5), (9, 1.2, 12.5), "body"),
      ])
model("op_amp", {"body": T + "black_plastic", "top": T + "chip_top", "lead": T + "lead", "steel": T + "steel"},
      leads_three(4, 4, 12) + [
          box((4.5, 0.5, 4), (11.5, 3, 12), "body", faces={"up": "top"}),
      ] + [box((x0, 0, z), (x1, 2, z + 1), "steel") for z in (5, 7, 9, 11) for x0, x1 in ((3.5, 4.5), (11.5, 12.5))])

# --- sources & loads -------------------------------------------------------------------
model("battery", {"side": T + "battery_side", "top": T + "battery_top", "plus": T + "terminal_plus",
                  "minus": T + "terminal_minus", "lead": T + "lead"}, [
    box((7, 0, 0), (9, 1, 3), "lead", hide=["down"]),
    box((7, 0, 13), (9, 1, 16), "lead", hide=["down"]),
    box((4, 0, 3), (12, 5, 13), "side", faces={"up": "top"}),
    box((6, 1, 2), (8, 4, 3), "plus"),
    box((8.5, 1, 13), (10.5, 4, 14), "minus"),
])
model("solar_cell", {"top": T + "solar_top", "steel": T + "steel"}, [
    box((0, 0, 0), (16, 2, 16), "steel", faces={"up": "top"}),
])
model("lamp_base", {"glass": T + "lamp_glass", "steel": T + "steel", "lead": T + "lead"}, leads_two() + [
    box((5, 0, 5), (11, 3, 11), "steel"),
    box((5.5, 3, 5.5), (10.5, 9, 10.5), "glass"),
    box((6.5, 9, 6.5), (9.5, 10, 9.5), "glass"),
])
model("buzzer", {"body": T + "black_plastic", "top": T + "buzzer_top", "lead": T + "lead"}, leads_two() + [
    box((4, 0, 4), (12, 5, 12), "body", faces={"up": "top"}),
])
model("panel_meter", {"body": T + "black_plastic", "top": T + "panel_top", "lead": T + "lead"}, leads_two() + [
    box((2, 0, 2), (14, 3, 14), "body", faces={"up": "top"}),
])
for name, top in (("redstone_input", "redstone_io"), ("redstone_output", "redstone_io_out")):
    model(name, {"body": T + "black_plastic", "top": T + top, "copper": T + "copper"},
          arms_four() + [box((4, 0, 4), (12, 3, 12), "body", faces={"up": "top"})])

model("solder_two", {"solder": T + "solder"}, [
    box((6.5, 0, 0.5), (9.5, 1.5, 2.5), "solder"),
    box((6.5, 0, 13.5), (9.5, 1.5, 15.5), "solder"),
], display=None)
model("solder_three", {"solder": T + "solder"}, [
    box((6.5, 0, 0.5), (9.5, 1.5, 2.5), "solder"),
    box((0.5, 0, 6.5), (2.5, 1.5, 9.5), "solder"),
    box((6.5, 0, 13.5), (9.5, 1.5, 15.5), "solder"),
], display=None)


# --- instruments (full blocks, front = north) -------------------------------------------
def instrument(name, front_tex, extra):
    tex = {"front": T + front_tex, "side": T + "instrument_side", "top": T + "instrument_top",
           "plus": T + "terminal_plus", "minus": T + "terminal_minus", "knob": T + "knob"}
    model(name, tex, [box((0, 0, 0), (16, 16, 16), "side", faces={"north": "front", "up": "top", "down": "top"})] + extra,
          display="block", particle=tex["side"])


instrument("power_supply", "power_supply_front", [
    box((2.5, 2.5, -1.5), (4.5, 4.5, 0), "plus"),
    box((11.5, 2.5, -1.5), (13.5, 4.5, 0), "minus"),
    box((7, 4.5, -1), (9, 6.5, 0), "knob"),
    box((-1, 6, 6), (0, 9, 9), "plus"),
    box((16, 6, 6), (17, 9, 9), "minus"),
])
instrument("function_generator", "function_generator_front", [
    box((2.5, 2, -1.5), (4.5, 4, 0), "plus"),
    box((11.5, 2, -1.5), (13.5, 4, 0), "minus"),
    box((-1, 6, 6), (0, 9, 9), "plus"),
    box((16, 6, 6), (17, 9, 9), "minus"),
])
instrument("oscilloscope", "oscilloscope_front", [
    box((3, 2, -1), (5, 4, 0), "knob"),
    box((7, 2, -1), (9, 4, 0), "knob"),
    box((11, 2, -1), (13, 4, 0), "knob"),
    box((6.5, 6, 16), (9.5, 9, 17.5), "plus"),
])

model("soldering_station", {"front": T + "soldering_station_front", "side": T + "soldering_station_side",
                            "steel": T + "steel", "sponge": T + "sponge", "iron": T + "black_plastic"}, [
    box((1, 0, 1), (15, 5, 15), "side", faces={"north": "front"}),
    box((3, 5, 8), (8, 6, 13), "sponge"),
    box((10, 5, 9), (12, 9, 11), "steel"),
    box((9.5, 8, 8.5), (12.5, 12, 11.5), "steel"),
    box((10.5, 11, 9.5), (11.5, 15, 10.5), "iron"),
], display="block")
model("burnt_component", {"burnt": T + "burnt"}, [
    box((3, 0, 3), (13, 2.5, 13), "burnt"),
    box((5, 2.5, 5), (11, 4, 10), "burnt"),
    box((7, 0, 0), (9, 0.5, 16), "burnt", hide=["down"]),
])

# --- components added later --------------------------------------------------------------
model("zener_diode", {"body": T + "zener_body", "band": T + "black_plastic", "lead": T + "lead"}, leads_two() + [
    box((6, 0, 5), (10, 3, 11), "body"),
    box((5.8, 0, 9), (10.2, 3.2, 10), "band"),
])
model("inductor", {"core": T + "ferrite", "copper": T + "copper", "lead": T + "lead"}, leads_two() + [
    box((6.5, 0.5, 3), (9.5, 3.5, 13), "core"),
] + [box((5.5, 0, z), (10.5, 4.5, z + 1), "copper") for z in (4, 5.5, 7, 8.5, 10, 11.5)])
model("pnp_transistor", {"body": T + "black_plastic", "top": T + "pnp_top", "lead": T + "lead"},
      leads_three(5, 5, 11) + [
          box((5, 0, 5), (11, 6, 10), "body", faces={"up": "top"}),
          box((5.5, 0, 10), (10.5, 5.5, 11), "body"),
      ])
model("p_mosfet", {"body": T + "black_plastic", "top": T + "pmos_top", "steel": T + "steel", "lead": T + "lead"},
      leads_three(4, 4, 13) + [
          box((4, 0, 4), (12, 3.5, 10.5), "body", faces={"up": "top"}),
          box((4, 0, 10.5), (12, 1, 13.5), "steel"),
          box((7, 1, 11.5), (9, 1.2, 12.5), "body"),
      ])
model("voltage_regulator", {"body": T + "black_plastic", "top": T + "regulator_top", "sink": T + "heatsink",
                            "lead": T + "lead"}, leads_three(4, 4, 13) + [
    box((4, 0, 4), (12, 3.5, 9.5), "body", faces={"up": "top"}),
    box((3, 0, 9.5), (13, 7, 10.5), "sink"),
] + [box((x, 0, 10.5), (x + 1, 7, 13), "sink") for x in (3, 5, 7, 9, 11, 12)])
model("photoresistor", {"top": T + "ldr_top", "side": T + "insulator", "lead": T + "lead"}, leads_two() + [
    box((5, 0, 5), (11, 1.5, 11), "side", faces={"up": "top"}),
])
for state, h in (("off", 6), ("on", 4.2)):
    model("push_button_" + state, {"base": T + "switch_base", "cap": T + "button_red", "lead": T + "lead",
                                    "steel": T + "steel"}, leads_two() + [
        box((4, 0, 4), (12, 3, 12), "base"),
        box((5, 3, 5), (11, 3.5, 11), "steel"),
        box((5.5, 3.5, 5.5), (10.5, h, 10.5), "cap"),
    ])


def gate_model(name, three):
    leads = leads_three(3.5, 3.5, 12.5) if three else [lead_front(3.5), lead_back(12.5)]
    model(name, {"body": T + "black_plastic", "label": T + "gate_and", "lead": T + "lead", "steel": T + "steel"},
          leads + [box((4.5, 0.5, 3.5), (11.5, 3, 12.5), "body", faces={"up": "label"})]
          + [box((x0, 0, z), (x1, 2, z + 0.8), "steel") for z in (4, 5.25, 6.5, 7.75, 9, 10.25, 11.5)
             for x0, x1 in ((3.7, 4.5), (11.5, 12.3))])


gate_model("logic_gate_three", True)
gate_model("logic_gate_two", False)
