#!/usr/bin/env python3
"""Generates blockstates, item models, simple block models, loot tables, recipes, tags and
world generation files for the Electronics Mod.  Run from the project root:

    python3 tools/generate_data.py

The 3D block models themselves are built in Blender (tools/blender/build_models.py).
"""
import json
import os

MOD = "electronicsmod"
RES = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", MOD)
DATA = os.path.join(RES, "data", MOD)


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def m(name):
    return f"{MOD}:block/{name}"


FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}

# id -> (model or callable, solder overlay or None)
TWO = "solder_two"
THREE = "solder_three"
FLOOR = {
    "resistor": TWO, "potentiometer": THREE, "capacitor": TWO, "fuse": TWO, "diode": TWO,
    "npn_transistor": THREE, "n_mosfet": THREE, "op_amp": THREE, "buzzer": TWO,
    "relay": None, "battery": None, "solar_cell": None, "panel_meter": None,
    "redstone_input": None, "redstone_output": None,
    "zener_diode": TWO, "inductor": TWO, "pnp_transistor": THREE, "p_mosfet": THREE,
    "voltage_regulator": THREE, "photoresistor": TWO,
}
GATES = ["not", "and", "or", "nand", "nor", "xor"]
LEDS = ["red", "yellow", "green", "blue", "white"]
INSTRUMENTS = ["power_supply", "function_generator", "oscilloscope"]
ALL_LIGHT = "|".join(str(i) for i in range(1, 16))


def facing_parts(model, extra_when=None, solder=None):
    parts = []
    for f, y in FACINGS.items():
        when = {"facing": f}
        if extra_when:
            when.update(extra_when)
        parts.append({"when": when, "apply": {"model": m(model), "y": y}})
        if solder:
            parts.append({"when": {"facing": f, "soldered": "true"}, "apply": {"model": m(solder), "y": y}})
    return parts


def blockstates():
    bs = os.path.join(ASSETS, "blockstates")
    for name, solder in FLOOR.items():
        write(os.path.join(bs, name + ".json"), {"multipart": facing_parts(name, solder=solder)})
    for c in LEDS:
        parts = facing_parts(f"led_{c}", {"light": "0"}) + facing_parts(f"led_{c}_on", {"light": ALL_LIGHT})
        parts += [p for p in facing_parts("x", solder=TWO) if "soldered" in p["when"]]
        write(os.path.join(bs, f"led_{c}.json"), {"multipart": parts})
    write(os.path.join(bs, "lamp.json"), {"multipart": facing_parts("lamp_off", {"light": "0"}) + facing_parts("lamp_on", {"light": ALL_LIGHT})})
    write(os.path.join(bs, "toggle_switch.json"), {"multipart": facing_parts("toggle_switch_off", {"powered": "false"})
                                                   + facing_parts("toggle_switch_on", {"powered": "true"})})
    write(os.path.join(bs, "push_button.json"), {"multipart": facing_parts("push_button_off", {"powered": "false"})
                                                 + facing_parts("push_button_on", {"powered": "true"})})
    for g in GATES:
        write(os.path.join(bs, f"logic_{g}.json"), {"multipart": facing_parts(f"logic_{g}", solder=TWO if g == "not" else THREE)})
    for name in INSTRUMENTS + ["soldering_station", "burnt_component"]:
        write(os.path.join(bs, name + ".json"), {"variants": {f"facing={f}": {"model": m(name), "y": y} for f, y in FACINGS.items()}})
    wire = [{"apply": {"model": m("copper_wire_dot")}}]
    for f, y in FACINGS.items():
        wire.append({"when": {f: "true"}, "apply": {"model": m("copper_wire_side"), "y": y}})
    write(os.path.join(bs, "copper_wire.json"), {"multipart": wire})
    for name in ["wire_crossover", "ground", "tin_ore", "deepslate_tin_ore", "tin_block", "electronics_workbench"]:
        write(os.path.join(bs, name + ".json"), {"variants": {"": {"model": m(name)}}})


def block_models():
    bm = os.path.join(ASSETS, "models", "block")
    for c in LEDS:
        write(os.path.join(bm, f"led_{c}.json"), {"parent": m("led_base"), "textures": {"led": m(f"led_{c}"), "particle": m(f"led_{c}")}})
        write(os.path.join(bm, f"led_{c}_on.json"), {"parent": m("led_base"), "textures": {"led": m(f"led_{c}_on"), "particle": m(f"led_{c}_on")}})
    for g in GATES:
        parent = "logic_gate_two" if g == "not" else "logic_gate_three"
        write(os.path.join(bm, f"logic_{g}.json"), {"parent": m(parent), "textures": {"label": m(f"gate_{g}")}})
    write(os.path.join(bm, "lamp_off.json"), {"parent": m("lamp_base"), "textures": {"glass": m("lamp_glass")}})
    write(os.path.join(bm, "lamp_on.json"), {"parent": m("lamp_base"), "textures": {"glass": m("lamp_glass_on")}})
    for name in ["tin_ore", "deepslate_tin_ore", "tin_block"]:
        write(os.path.join(bm, name + ".json"), {"parent": "minecraft:block/cube_all", "textures": {"all": m(name)}})
    write(os.path.join(bm, "electronics_workbench.json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": m("electronics_workbench_top"), "side": m("electronics_workbench_side"), "bottom": m("electronics_workbench_bottom")}})


SIMPLE_ITEMS = ["raw_tin", "tin_ingot", "tin_nugget", "solder", "silica_blend", "silicon", "silicon_wafer",
                "carbon_film", "pcb", "lcd_display", "multimeter", "screwdriver"]


def item_models():
    im = os.path.join(ASSETS, "models", "item")
    for name in SIMPLE_ITEMS + ["copper_wire"]:
        write(os.path.join(im, name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{name}"}})
    write(os.path.join(im, "soldering_iron.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/soldering_iron"}})
    block_items = {n: n for n in FLOOR}
    block_items.update({f"led_{c}": f"led_{c}" for c in LEDS})
    block_items.update({"lamp": "lamp_off", "toggle_switch": "toggle_switch_off", "wire_crossover": "wire_crossover",
                        "ground": "ground", "burnt_component": "burnt_component", "soldering_station": "soldering_station",
                        "electronics_workbench": "electronics_workbench", "tin_ore": "tin_ore",
                        "deepslate_tin_ore": "deepslate_tin_ore", "tin_block": "tin_block"})
    block_items.update({n: n for n in INSTRUMENTS})
    block_items.update({f"logic_{g}": f"logic_{g}" for g in GATES})
    block_items["push_button"] = "push_button_off"
    for item, model in block_items.items():
        write(os.path.join(im, item + ".json"), {"parent": m(model)})
    # 26.x: every item needs an item model definition that points to its model
    defs = os.path.join(ASSETS, "items")
    for item in SIMPLE_ITEMS + ["copper_wire", "soldering_iron"] + list(block_items):
        model = {"type": "minecraft:model", "model": f"{MOD}:item/{item}"}
        if item == "resistor":
            # tint index 1..3 = colour bands, computed from the item's value (see ClientSetup.ResistorBand)
            model["tints"] = [{"type": "minecraft:constant", "value": 16777215}] + \
                             [{"type": f"{MOD}:resistor_band", "band": b} for b in range(3)]
        write(os.path.join(defs, item + ".json"), {"model": model})


# ------------------------------------------------------------------------------ loot
BE_BLOCKS = list(FLOOR) + [f"led_{c}" for c in LEDS] + ["lamp", "toggle_switch", "push_button"] + INSTRUMENTS \
    + [f"logic_{g}" for g in GATES]
PLAIN_BLOCKS = ["copper_wire", "wire_crossover", "ground", "tin_block", "soldering_station", "electronics_workbench"]


def self_drop(name, copy=False):
    entry = {"type": "minecraft:item", "name": f"{MOD}:{name}"}
    if copy:
        entry["modifier"] = {"type": "minecraft:copy_components", "source": "block_entity", "include": [f"{MOD}:value"]}
    return {"type": "minecraft:block", "random_sequence": f"{MOD}:blocks/{name}", "pools": [{
        "rolls": 1, "entries": [entry], "condition": {"type": "minecraft:survives_explosion"}}]}


def ore_drop(name):
    return {"type": "minecraft:block", "random_sequence": f"{MOD}:blocks/{name}", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"{MOD}:{name}", "condition": "minecraft:tool/can_silk_touch"},
            {"type": "minecraft:item", "name": f"{MOD}:raw_tin", "modifier": [
                {"type": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                {"type": "minecraft:explosion_decay"}]}]}]}]}


def loot():
    lt = os.path.join(DATA, "loot_table", "blocks")
    for n in BE_BLOCKS:
        write(os.path.join(lt, n + ".json"), self_drop(n, copy=True))
    for n in PLAIN_BLOCKS:
        write(os.path.join(lt, n + ".json"), self_drop(n))
    for n in ["tin_ore", "deepslate_tin_ore"]:
        write(os.path.join(lt, n + ".json"), ore_drop(n))
    write(os.path.join(lt, "burnt_component.json"), {"type": "minecraft:block", "pools": []})


# ------------------------------------------------------------------------------ recipes
def ing(x):
    """Minecraft 26.x ingredients are plain strings: "namespace:item" or "#namespace:tag"."""
    if x.startswith("#"):
        return x
    return x if ":" in x else f"{MOD}:{x}"


def shaped(name, pattern, key, result, count=1, cat="misc"):
    write(os.path.join(DATA, "recipe", name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": cat, "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": {"id": res(result), "count": count}})


def shapeless(name, ingredients, result, count=1, cat="misc", components=None):
    r = {"id": res(result), "count": count}
    if components:
        r["components"] = components
    write(os.path.join(DATA, "recipe", name + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": cat,
        "ingredients": [ing(i) for i in ingredients], "result": r})


def res(x):
    return x if ":" in x else f"{MOD}:{x}"


def cook(name, inp, out, xp=0.7, blast=True):
    for kind, t in (("smelting", 200), ("blasting", 100)) if blast else (("smelting", 200),):
        write(os.path.join(DATA, "recipe", f"{name}_{kind}.json"), {
            "type": f"minecraft:{kind}", "category": "misc", "ingredient": ing(inp),
            "result": {"id": res(out)}, "experience": xp, "cookingtime": t})


def recipes():
    cook("tin_ingot_from_raw_tin", "raw_tin", "tin_ingot")
    cook("tin_ingot_from_tin_ore", "tin_ore", "tin_ingot")
    cook("tin_ingot_from_deepslate_tin_ore", "deepslate_tin_ore", "tin_ingot")
    cook("silicon_from_silica_blend", "silica_blend", "silicon", 0.3)
    cook("silicon_from_quartz", "minecraft:quartz", "silicon", 0.3)
    shapeless("tin_nugget", ["tin_ingot"], "tin_nugget", 9)
    shaped("tin_ingot_from_nuggets", ["NNN", "NNN", "NNN"], {"N": "tin_nugget"}, "tin_ingot")
    shaped("tin_block", ["III", "III", "III"], {"I": "tin_ingot"}, "tin_block")
    shapeless("tin_ingot_from_block", ["tin_block"], "tin_ingot", 9)

    shapeless("solder", ["tin_ingot", "tin_ingot", "minecraft:copper_ingot"], "solder", 12)
    shaped("copper_wire", ["CCC"], {"C": "minecraft:copper_ingot"}, "copper_wire", 16)
    shapeless("silica_blend", ["#minecraft:sand", "#minecraft:sand", "#minecraft:coals"], "silica_blend", 2)
    shapeless("silicon_wafer", ["silicon", "silicon", "minecraft:redstone"], "silicon_wafer", 3)
    shapeless("carbon_film", ["#minecraft:coals", "minecraft:paper"], "carbon_film", 4)
    shaped("pcb", ["WWW", "PGP"], {"W": "copper_wire", "P": "minecraft:paper", "G": "minecraft:green_dye"}, "pcb", 3)
    shaped("lcd_display", ["GGG", "RLR"], {"G": "minecraft:glass_pane", "R": "minecraft:redstone", "L": "minecraft:glowstone_dust"}, "lcd_display", 2)

    # components
    shaped("resistor", ["W", "F", "W"], {"W": "copper_wire", "F": "carbon_film"}, "resistor", 4)
    shaped("capacitor", ["PIP", "W W"], {"P": "minecraft:paper", "I": "minecraft:iron_nugget", "W": "copper_wire"}, "capacitor", 2)
    shaped("potentiometer", [" S ", "NRN"], {"S": "minecraft:stick", "N": "minecraft:iron_nugget", "R": "resistor"}, "potentiometer")
    shaped("fuse", ["WGW", " N "], {"W": "copper_wire", "G": "minecraft:glass_pane", "N": "tin_nugget"}, "fuse", 2)
    shapeless("toggle_switch", ["minecraft:lever", "copper_wire", "copper_wire"], "toggle_switch")
    shaped("relay", ["NRN", "WIW"], {"N": "minecraft:iron_nugget", "R": "minecraft:redstone", "W": "copper_wire", "I": "minecraft:iron_ingot"}, "relay")
    shapeless("diode", ["silicon_wafer", "copper_wire", "copper_wire"], "diode", 4)
    for c, dye in (("red", "red_dye"), ("yellow", "yellow_dye"), ("green", "lime_dye"), ("blue", "blue_dye"), ("white", "white_dye")):
        shapeless(f"led_{c}", ["diode", "minecraft:glowstone_dust", "minecraft:" + dye], f"led_{c}", 2)
    shaped("npn_transistor", [" S ", "WWW"], {"S": "silicon_wafer", "W": "copper_wire"}, "npn_transistor", 2)
    shaped("n_mosfet", [" S ", "WRW"], {"S": "silicon_wafer", "W": "copper_wire", "R": "minecraft:redstone"}, "n_mosfet", 2)
    shaped("op_amp", ["SRS", "WPW"], {"S": "silicon_wafer", "R": "minecraft:redstone", "W": "copper_wire", "P": "pcb"}, "op_amp")
    shaped("battery", ["NWN", "NRN", "NCN"], {"N": "minecraft:iron_nugget", "W": "copper_wire", "R": "minecraft:redstone", "C": "#minecraft:coals"}, "battery")
    shaped("solar_cell", ["GGG", "SSS", " W "], {"G": "minecraft:glass_pane", "S": "silicon_wafer", "W": "copper_wire"}, "solar_cell")
    shapeless("lamp", ["minecraft:glass_pane", "copper_wire", "minecraft:iron_nugget"], "lamp")
    shapeless("buzzer", ["minecraft:note_block", "copper_wire"], "buzzer")
    shapeless("panel_meter", ["lcd_display", "pcb", "copper_wire"], "panel_meter")
    shapeless("redstone_input", ["minecraft:redstone_torch", "copper_wire", "pcb"], "redstone_input")
    shapeless("redstone_output", ["minecraft:comparator", "copper_wire", "pcb"], "redstone_output")
    shapeless("ground", ["copper_wire", "minecraft:iron_ingot"], "ground", 2)
    shapeless("wire_crossover", ["copper_wire", "copper_wire", "minecraft:clay_ball"], "wire_crossover", 2)

    # components added later
    shapeless("zener_diode", ["diode", "minecraft:redstone"], "zener_diode")
    shaped("inductor", ["WWW", "WIW"], {"W": "copper_wire", "I": "minecraft:iron_ingot"}, "inductor", 2)
    shaped("pnp_transistor", [" S ", "WLW"], {"S": "silicon_wafer", "W": "copper_wire", "L": "minecraft:lapis_lazuli"}, "pnp_transistor", 2)
    shaped("p_mosfet", [" S ", "WQW"], {"S": "silicon_wafer", "W": "copper_wire", "Q": "minecraft:quartz"}, "p_mosfet", 2)
    shaped("voltage_regulator", ["NNN", "SRS", "WWW"], {"N": "minecraft:iron_nugget", "S": "silicon_wafer",
                                                        "R": "minecraft:redstone", "W": "copper_wire"}, "voltage_regulator")
    shapeless("photoresistor", ["carbon_film", "minecraft:glass_pane", "copper_wire", "copper_wire"], "photoresistor", 2)
    shapeless("push_button", ["minecraft:stone_button", "copper_wire", "copper_wire"], "push_button")
    # logic: everything is built from NAND gates, like in real digital electronics
    shapeless("logic_nand", ["silicon_wafer", "silicon_wafer", "minecraft:redstone_torch", "pcb"], "logic_nand", 2)
    shapeless("logic_not", ["logic_nand"], "logic_not")
    shapeless("logic_and", ["logic_nand", "logic_not"], "logic_and")
    shapeless("logic_or", ["logic_nand", "logic_nand", "logic_nand"], "logic_or")
    shapeless("logic_nor", ["logic_or", "logic_not"], "logic_nor")
    shapeless("logic_xor", ["logic_nand", "logic_nand", "logic_nand", "logic_nand"], "logic_xor")

    # instruments & tools
    shaped("power_supply", ["ILI", "PRP", "IWI"], {"I": "minecraft:iron_ingot", "L": "lcd_display", "P": "pcb",
                                                    "R": "minecraft:redstone_block", "W": "copper_wire"}, "power_supply")
    shaped("function_generator", ["ILI", "PCP", "IWI"], {"I": "minecraft:iron_ingot", "L": "lcd_display", "P": "pcb",
                                                          "C": "minecraft:clock", "W": "copper_wire"}, "function_generator")
    shaped("oscilloscope", ["ILI", "POP", "IWI"], {"I": "minecraft:iron_ingot", "L": "lcd_display", "P": "pcb",
                                                    "O": "minecraft:observer", "W": "copper_wire"}, "oscilloscope")
    shaped("multimeter", [" L ", "YPY", "W W"], {"L": "lcd_display", "Y": "minecraft:yellow_dye", "P": "pcb", "W": "copper_wire"}, "multimeter")
    shaped("soldering_iron", ["  I", " W ", "S  "], {"I": "minecraft:iron_ingot", "W": "copper_wire", "S": "minecraft:stick"}, "soldering_iron")
    shaped("soldering_station", ["PRP", "III"], {"P": "pcb", "R": "minecraft:redstone", "I": "minecraft:iron_ingot"}, "soldering_station")
    shaped("screwdriver", ["  N", " N ", "D  "], {"N": "minecraft:iron_nugget", "D": "minecraft:red_dye"}, "screwdriver")
    shaped("electronics_workbench", ["PLP", "ITI"], {"P": "pcb", "L": "lcd_display", "I": "minecraft:iron_ingot",
                                                     "T": "minecraft:crafting_table"}, "electronics_workbench")
    pages = [json.dumps({"translate": f"book.{MOD}.page{i}"}) for i in range(1, 15)]
    shapeless("electronics_handbook", ["minecraft:book", "copper_wire"], "minecraft:written_book", components={
        "minecraft:written_book_content": {"title": "Electronics Handbook", "author": "EngineGames", "pages": pages}})


# ------------------------------------------------------------------------------ tags & worldgen
def tags():
    t = os.path.join(RES, "data")
    pick = [f"{MOD}:{n}" for n in ["tin_ore", "deepslate_tin_ore", "tin_block", "power_supply", "function_generator",
                                     "oscilloscope", "soldering_station"]]
    write(os.path.join(t, "minecraft", "tags", "block", "mineable", "pickaxe.json"), {"replace": False, "values": pick})
    write(os.path.join(t, "minecraft", "tags", "block", "mineable", "axe.json"), {"replace": False, "values": [f"{MOD}:electronics_workbench"]})
    write(os.path.join(t, "minecraft", "tags", "block", "needs_stone_tool.json"), {"replace": False, "values": pick[:3]})
    write(os.path.join(t, "c", "tags", "item", "ingots", "tin.json"), {"replace": False, "values": [f"{MOD}:tin_ingot"]})
    write(os.path.join(t, "c", "tags", "item", "nuggets", "tin.json"), {"replace": False, "values": [f"{MOD}:tin_nugget"]})
    write(os.path.join(t, "c", "tags", "item", "raw_materials", "tin.json"), {"replace": False, "values": [f"{MOD}:raw_tin"]})
    write(os.path.join(t, "c", "tags", "item", "ores", "tin.json"), {"replace": False, "values": [f"{MOD}:tin_ore", f"{MOD}:deepslate_tin_ore"]})
    write(os.path.join(t, "c", "tags", "block", "ores", "tin.json"), {"replace": False, "values": [f"{MOD}:tin_ore", f"{MOD}:deepslate_tin_ore"]})


def worldgen():
    write(os.path.join(DATA, "worldgen", "feature", "tin_ore.json"), {
        "type": "minecraft:ore", "size": 9, "discard_chance_on_air_exposure": 0.0, "targets": [
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
             "state": f"{MOD}:tin_ore"},
            {"target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
             "state": f"{MOD}:deepslate_tin_ore"}]})
    write(os.path.join(DATA, "worldgen", "placed_feature", "tin_ore.json"), {
        "feature": f"{MOD}:tin_ore", "placement": [
            {"type": "minecraft:count", "count": 12},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid",
                                                          "min_inclusive": {"absolute": -32}, "max_inclusive": {"absolute": 80}}},
            {"type": "minecraft:biome"}]})
    write(os.path.join(DATA, "forge", "biome_modifier", "add_tin_ore.json"), {
        "type": "forge:add_features", "biomes": "#minecraft:is_overworld",
        "features": f"{MOD}:tin_ore", "step": "underground_ores"})


if __name__ == "__main__":
    blockstates()
    block_models()
    item_models()
    loot()
    recipes()
    tags()
    worldgen()
    print("data generated in", os.path.abspath(RES))
