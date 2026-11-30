#!/usr/bin/env python3
"""Generates the 16x16 pixel-art textures of the Electronics Mod.

Run from the project root:  python3 tools/generate_textures.py
"""
import os
import random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "electronicsmod", "textures")
BLOCK = os.path.join(ROOT, "block")
ITEM = os.path.join(ROOT, "item")
os.makedirs(BLOCK, exist_ok=True)
os.makedirs(ITEM, exist_ok=True)


def rgb(h):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255, 255)


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (c[3] if len(c) > 3 else 255,)


def new(color=None, size=16):
    return Image.new("RGBA", (size, size), rgb(color) if color is not None else (0, 0, 0, 0))


def noise(img, base, amount=0.08, seed=1, box=None):
    r = random.Random(seed)
    x0, y0, x1, y1 = box or (0, 0, img.width, img.height)
    for y in range(y0, y1):
        for x in range(x0, x1):
            img.putpixel((x, y), shade(rgb(base), 1 + r.uniform(-amount, amount)))
    return img


def rect(img, x0, y0, x1, y1, color):
    c = rgb(color) if isinstance(color, int) else color
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if 0 <= x < img.width and 0 <= y < img.height:
                img.putpixel((x, y), c)


def border(img, color, dark=0.7):
    for i in range(16):
        for p in ((i, 0), (0, i)):
            img.putpixel(p, shade(rgb(color), 1.15))
        for p in ((i, 15), (15, i)):
            img.putpixel(p, shade(rgb(color), dark))


def save(img, folder, name):
    img.save(os.path.join(folder, name + ".png"))


# ---------------------------------------------------------------- materials (block)
def metal(name, base, seed, streaks=True):
    img = noise(new(), base, 0.06, seed)
    if streaks:
        r = random.Random(seed)
        for _ in range(6):
            y = r.randrange(16)
            for x in range(16):
                img.putpixel((x, y), shade(img.getpixel((x, y)), 1.08))
    save(img, BLOCK, name)


metal("copper", 0xC8703F, 2)
metal("lead", 0xB8BCC2, 3)
metal("solder", 0xD9DDE3, 4)
metal("steel", 0x8E949C, 5)
metal("gold_band", 0xD4AF37, 6, False)
metal("silver_band", 0xE6E6E6, 7, False)
save(noise(new(), 0x1C1C1E, 0.08, 8), BLOCK, "black_plastic")
save(noise(new(), 0xE8D2A6, 0.05, 9), BLOCK, "resistor_body")
save(noise(new(), 0xF4F4F4, 0.02, 10), BLOCK, "band")  # tinted

# capacitor sleeve with minus stripe
img = noise(new(), 0x23408F, 0.05, 11)
rect(img, 0, 0, 3, 15, 0xC9CED8)
for y in (3, 8, 13):
    rect(img, 1, y, 2, y, 0x23408F)
save(img, BLOCK, "capacitor_side")
img = noise(new(), 0xB9BEC6, 0.04, 12)
for i in range(16):
    img.putpixel((i, i), rgb(0x7D828A))
    img.putpixel((15 - i, i), rgb(0x7D828A))
save(img, BLOCK, "capacitor_top")

# LEDs
LEDS = {"red": 0xFF2020, "yellow": 0xFFD020, "green": 0x30FF40, "blue": 0x3070FF, "white": 0xF0F0FF}
for name, col in LEDS.items():
    off = noise(new(), col, 0.05, 20)
    off = Image.blend(off, Image.new("RGBA", (16, 16), (40, 40, 40, 255)), 0.55)
    rect(off, 4, 4, 6, 6, shade(rgb(col), 0.9))
    save(off, BLOCK, f"led_{name}")
    on = noise(new(), col, 0.03, 21)
    rect(on, 4, 4, 9, 9, shade(rgb(col), 1.3))
    rect(on, 5, 5, 7, 7, (255, 255, 255, 255))
    save(on, BLOCK, f"led_{name}_on")

# chip / transistor top with marking
img = noise(new(), 0x1E1E20, 0.06, 30)
rect(img, 2, 2, 3, 3, 0x5A5A5E)
for x in range(5, 13, 2):
    img.putpixel((x, 8), rgb(0x8A8A90))
    img.putpixel((x, 11), rgb(0x8A8A90))
save(img, BLOCK, "chip_top")

# PCB
img = noise(new(), 0x1F6B33, 0.05, 31)
for y in (3, 12):
    rect(img, 1, y, 14, y, 0xC89B3C)
rect(img, 7, 3, 7, 12, 0xC89B3C)
for p in ((1, 3), (14, 3), (1, 12), (14, 12)):
    rect(img, p[0] - 1 if p[0] > 0 else 0, p[1] - 1, p[0] + 1, p[1] + 1, 0xD9DDE3)
save(img, BLOCK, "pcb")

# potentiometer
save(noise(new(), 0x2F56B0, 0.05, 32), BLOCK, "pot_body")
img = noise(new(), 0x404040, 0.05, 33)
rect(img, 7, 1, 8, 7, 0xE0E0E0)
save(img, BLOCK, "knob")

# fuse glass
img = new()
for y in range(16):
    for x in range(16):
        img.putpixel((x, y), (200, 230, 240, 110))
rect(img, 0, 7, 15, 8, 0xB0B4BA)
save(img, BLOCK, "fuse_glass")

# switch / relay
save(noise(new(), 0x2A2A2C, 0.06, 40), BLOCK, "switch_base")
img = noise(new(), 0x2D6FD1, 0.05, 41)
rect(img, 2, 2, 13, 3, 0xF0F0F0)
rect(img, 2, 6, 9, 6, 0xF0F0F0)
rect(img, 2, 9, 11, 9, 0xF0F0F0)
save(img, BLOCK, "relay_top")
save(noise(new(), 0x2D6FD1, 0.05, 42), BLOCK, "relay_side")

# battery
img = noise(new(), 0x2B2B2B, 0.05, 43)
rect(img, 0, 5, 15, 10, 0xE5B323)
rect(img, 2, 7, 3, 8, 0x2B2B2B)
rect(img, 5, 7, 6, 8, 0x2B2B2B)
save(img, BLOCK, "battery_side")
img = noise(new(), 0x2B2B2B, 0.05, 44)
rect(img, 3, 3, 12, 12, 0xE5B323)
for x in range(4, 12):
    img.putpixel((x, 7), rgb(0x2B2B2B))
save(img, BLOCK, "battery_top")
metal("terminal_plus", 0xC0392B, 45, False)
metal("terminal_minus", 0x2E2E2E, 46, False)

# solar cell
img = new(0x1B2F6B)
for y in range(16):
    for x in range(16):
        c = rgb(0x24418F) if (x % 5 and y % 5) else rgb(0xA8B4CC)
        img.putpixel((x, y), c)
save(img, BLOCK, "solar_top")

# lamp
for suffix, col, a in (("", 0xD8E4EA, 120), ("_on", 0xFFF2B0, 230)):
    img = new()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), rgb(col)[:3] + (a,))
    rect(img, 7, 4, 8, 11, 0xFFA020 if suffix else 0x6A6A6A)
    save(img, BLOCK, "lamp_glass" + suffix)

# buzzer
img = noise(new(), 0x1A1A1A, 0.05, 50)
rect(img, 6, 6, 9, 9, 0x050505)
save(img, BLOCK, "buzzer_top")

# panel meter display
img = noise(new(), 0x2A2A2A, 0.05, 51)
rect(img, 2, 2, 13, 13, 0x0B1A0D)
save(img, BLOCK, "panel_top")

# redstone converters
img = noise(new(), 0x6B1010, 0.06, 52)
rect(img, 5, 5, 10, 10, 0xFF3030)
save(img, BLOCK, "redstone_io")
img = noise(new(), 0x6B1010, 0.06, 53)
rect(img, 3, 7, 12, 8, 0xFF3030)
rect(img, 10, 5, 12, 10, 0xFF3030)
save(img, BLOCK, "redstone_io_out")

# ground / crossover base
img = noise(new(), 0x3A3A3A, 0.05, 54)
rect(img, 7, 2, 8, 7, 0x6BD46B)
rect(img, 3, 8, 12, 8, 0x6BD46B)
rect(img, 5, 10, 10, 10, 0x6BD46B)
rect(img, 7, 12, 8, 12, 0x6BD46B)
save(img, BLOCK, "ground_top")
save(noise(new(), 0xE0D6B8, 0.04, 55), BLOCK, "insulator")

# instruments
def case(name, seed):
    img = noise(new(), 0x5A6068, 0.04, seed)
    border(img, 0x5A6068)
    save(img, BLOCK, name)


case("instrument_side", 60)
img = noise(new(), 0x4A5058, 0.04, 61)
for x in range(2, 14, 3):
    rect(img, x, 3, x + 1, 12, 0x2A2E33)
save(img, BLOCK, "instrument_top")


def front(name, seed, screen, extra):
    img = noise(new(), 0x2F3338, 0.04, seed)
    border(img, 0x2F3338, 0.6)
    rect(img, 2, 2, 13, 7, 0x050805)
    rect(img, 3, 3, 12, 6, screen)
    extra(img)
    save(img, BLOCK, name)


def psu_extra(img):
    rect(img, 2, 11, 4, 13, 0x1A1A1A)   # minus jack (left)
    rect(img, 11, 11, 13, 13, 0xC0392B)  # plus jack (right)
    rect(img, 7, 10, 8, 11, 0xBFBFBF)


def fg_extra(img):
    for x in (3, 6, 9, 12):
        rect(img, x, 10, x, 10, 0xBFBFBF)
    rect(img, 2, 12, 4, 13, 0x1A1A1A)
    rect(img, 11, 12, 13, 13, 0xC0392B)


def scope_extra(img):
    rect(img, 2, 2, 13, 10, 0x050805)
    for x in range(3, 13):
        y = 6 + (1 if (x // 2) % 2 else -1)
        img.putpixel((x, y), rgb(0x5CFF6A))
    for x in (3, 7, 11):
        rect(img, x, 12, x + 1, 13, 0xBFBFBF)


front("power_supply_front", 62, 0x173A1B, psu_extra)
front("function_generator_front", 63, 0x0F2A3A, fg_extra)
front("oscilloscope_front", 64, 0x0B1A0D, scope_extra)

# soldering station
img = noise(new(), 0x2C3E50, 0.05, 70)
border(img, 0x2C3E50)
rect(img, 3, 3, 9, 6, 0x0A0A0A)
rect(img, 4, 4, 8, 5, 0xFF6A00)
rect(img, 11, 3, 12, 4, 0xFF2020)
save(img, BLOCK, "soldering_station_front")
case("soldering_station_side", 71)
save(noise(new(), 0xE8C547, 0.12, 72), BLOCK, "sponge")

# workbench
img = noise(new(), 0x2F7A45, 0.05, 73)
for i in range(0, 16, 4):
    rect(img, i, 0, i, 15, 0x3A8F53)
    rect(img, 0, i, 15, i, 0x3A8F53)
rect(img, 0, 0, 15, 0, 0x6B4A2B)
rect(img, 0, 15, 15, 15, 0x6B4A2B)
save(img, BLOCK, "electronics_workbench_top")
img = noise(new(), 0x9C6B3C, 0.07, 74)
border(img, 0x9C6B3C)
rect(img, 3, 4, 12, 9, 0x1F6B33)
rect(img, 5, 6, 6, 7, 0xD9DDE3)
rect(img, 9, 6, 10, 7, 0x1C1C1E)
save(img, BLOCK, "electronics_workbench_side")
save(noise(new(), 0x6B4A2B, 0.08, 75), BLOCK, "electronics_workbench_bottom")

# burnt
img = noise(new(), 0x151313, 0.25, 76)
for p in ((4, 5), (10, 9), (7, 12)):
    img.putpixel(p, rgb(0x5A2A10))
save(img, BLOCK, "burnt")

# ores
def ore(name, base, seed, dark):
    r = random.Random(seed)
    img = noise(new(), base, 0.12 if not dark else 0.08, seed)
    spots = [(3, 3), (10, 2), (6, 7), (12, 9), (2, 11), (8, 13)]
    for sx, sy in spots:
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if r.random() < 0.85:
                img.putpixel((sx + dx, sy + dy), rgb(0xC9D3D8))
        img.putpixel((sx, sy), rgb(0xF2F6F8))
    save(img, BLOCK, name)


ore("tin_ore", 0x7F7F7F, 80, False)
ore("deepslate_tin_ore", 0x46464C, 81, True)
img = noise(new(), 0xC9D3D8, 0.05, 82)
border(img, 0xC9D3D8, 0.8)
rect(img, 3, 3, 12, 12, shade(rgb(0xC9D3D8), 1.05))
save(img, BLOCK, "tin_block")

# ---------------------------------------------------------------- components added later
img = new()
for y in range(16):
    for x in range(16):
        img.putpixel((x, y), shade(rgb(0xE8752A), 1 + 0.06 * ((x * 7 + y * 3) % 5 - 2) / 2)[:3] + (235,))
save(img, BLOCK, "zener_body")
save(noise(new(), 0x3A3A40, 0.08, 90), BLOCK, "ferrite")
img = noise(new(), 0xD3B98A, 0.05, 91)
for x in range(16):
    y = 4 + (x % 8 if x % 8 < 4 else 8 - x % 8) * 2
    rect(img, x, y, x, y + 1, 0xC0391B)
border(img, 0xD3B98A, 0.75)
save(img, BLOCK, "ldr_top")
img = noise(new(), 0xB8BEC6, 0.04, 92)
for x in range(0, 16, 3):
    rect(img, x, 0, x, 15, 0x7E848C)
save(img, BLOCK, "heatsink")
save(noise(new(), 0xD02424, 0.05, 93), BLOCK, "button_red")

FONT = {
    "A": ["010", "101", "111", "101", "101"], "N": ["101", "111", "111", "111", "101"],
    "D": ["110", "101", "101", "101", "110"], "O": ["010", "101", "101", "101", "010"],
    "R": ["110", "101", "110", "101", "101"], "X": ["101", "101", "010", "101", "101"],
    "T": ["111", "010", "010", "010", "010"], "P": ["110", "101", "110", "100", "100"],
    "-": ["000", "000", "111", "000", "000"], "5": ["111", "100", "110", "001", "110"],
    "V": ["101", "101", "101", "101", "010"],
}


def label(img, text, y0, color):
    w = len(text) * 4 - 1
    x0 = (16 - w) // 2
    for i, ch in enumerate(text):
        for dy, row in enumerate(FONT[ch]):
            for dx, bit in enumerate(row):
                if bit == "1":
                    img.putpixel((x0 + i * 4 + dx, y0 + dy), rgb(color))


def chip(name, text, color=0xE6E6E6):
    img = noise(new(), 0x1E1E20, 0.06, 94)
    rect(img, 1, 1, 2, 2, 0x5A5A5E)
    label(img, text, 6, color)
    save(img, BLOCK, name)


for g in ("NOT", "AND", "OR", "NAND", "NOR", "XOR"):
    chip("gate_" + g.lower(), g, 0x9CE6FF)
chip("pnp_top", "PNP")
chip("pmos_top", "P", 0xFFB347)
chip("regulator_top", "5V", 0xFFE070)

# ---------------------------------------------------------------- items
def item(name, draw):
    img = new()
    draw(img)
    save(img, ITEM, name)


def ingot(img, c):
    for y in range(5, 12):
        x0 = 2 + (11 - y) // 2
        rect(img, x0, y, x0 + 9, y, shade(rgb(c), 0.9 + (11 - y) * 0.03))
    rect(img, 6, 5, 12, 5, shade(rgb(c), 1.25))
    rect(img, 2, 11, 11, 11, shade(rgb(c), 0.65))


item("tin_ingot", lambda i: ingot(i, 0xC9D3D8))


def nugget(img):
    rect(img, 6, 6, 9, 9, 0xC9D3D8)
    rect(img, 6, 6, 7, 7, 0xF0F4F6)
    rect(img, 9, 8, 9, 9, 0x8D979C)


item("tin_nugget", nugget)


def raw(img):
    rect(img, 4, 5, 11, 11, 0xA8B0B5)
    rect(img, 5, 4, 10, 12, 0xA8B0B5)
    rect(img, 6, 6, 8, 7, 0xD6DDE0)
    rect(img, 9, 9, 10, 10, 0x7B8287)


item("raw_tin", raw)


def solder(img):
    # spool
    rect(img, 3, 3, 12, 12, 0x2A2A2A)
    rect(img, 4, 4, 11, 11, 0xD0D4DA)
    for y in range(4, 12, 2):
        rect(img, 4, y, 11, y, 0xA9AEB5)
    rect(img, 7, 7, 8, 8, 0x2A2A2A)
    rect(img, 12, 6, 14, 6, 0xD0D4DA)
    rect(img, 14, 6, 14, 10, 0xD0D4DA)


item("solder", solder)


def blend(img):
    r = random.Random(90)
    for y in range(5, 13):
        for x in range(3, 13):
            if abs(x - 8) + abs(y - 9) < 7:
                img.putpixel((x, y), rgb(0xE3D39A) if r.random() < 0.7 else rgb(0x333333))


item("silica_blend", blend)


def silicon(img):
    rect(img, 4, 4, 11, 11, 0x5D6670)
    rect(img, 5, 4, 10, 4, 0x8A96A3)
    rect(img, 4, 5, 4, 10, 0x8A96A3)
    rect(img, 7, 7, 8, 8, 0x9FB0C2)
    rect(img, 11, 5, 11, 11, 0x3B4249)


item("silicon", silicon)


def wafer(img):
    for y in range(16):
        for x in range(16):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 42:
                c = 0x8FA3C7 if (x % 3 and y % 3) else 0x6B7FA8
                img.putpixel((x, y), rgb(c))
    rect(img, 6, 14, 9, 14, (0, 0, 0, 0))


item("silicon_wafer", wafer)


def carbon(img):
    rect(img, 2, 6, 13, 9, 0x1A1A1A)
    rect(img, 2, 6, 13, 6, 0x3A3A3A)


item("carbon_film", carbon)


def pcb_item(img):
    rect(img, 1, 3, 14, 12, 0x1F6B33)
    rect(img, 1, 3, 14, 3, 0x2F8A47)
    rect(img, 3, 6, 12, 6, 0xC89B3C)
    rect(img, 3, 9, 8, 9, 0xC89B3C)
    rect(img, 8, 6, 8, 9, 0xC89B3C)
    for p in ((3, 6), (12, 6), (3, 9)):
        img.putpixel(p, rgb(0xE0E4EA))


item("pcb", pcb_item)


def lcd(img):
    rect(img, 1, 4, 14, 11, 0x2A2A2A)
    rect(img, 2, 5, 13, 10, 0x8FBF6A)
    for x in (3, 6, 9):
        rect(img, x, 6, x + 1, 9, 0x2F4A22)


item("lcd_display", lcd)


def iron(img):
    for i in range(10):
        img.putpixel((2 + i, 13 - i), rgb(0x2E86C1) if i < 6 else rgb(0xB8BCC2))
        img.putpixel((3 + i, 13 - i), rgb(0x1F5F8B) if i < 6 else rgb(0x8E949C))
    rect(img, 12, 2, 13, 3, 0xD9DDE3)
    img.putpixel((14, 1), rgb(0xFF6A00))
    rect(img, 1, 14, 2, 15, 0x1A1A1A)


item("soldering_iron", iron)


def meter(img):
    rect(img, 3, 1, 12, 14, 0xE5B323)
    rect(img, 4, 2, 11, 13, 0x2B2B2B)
    rect(img, 5, 3, 10, 6, 0x8FBF6A)
    rect(img, 6, 4, 6, 5, 0x2F4A22)
    rect(img, 8, 4, 9, 5, 0x2F4A22)
    rect(img, 6, 8, 9, 11, 0x555555)
    rect(img, 7, 9, 8, 10, 0xBBBBBB)
    img.putpixel((5, 12), rgb(0xC0392B))
    img.putpixel((10, 12), rgb(0x111111))


item("multimeter", meter)


def screwdriver(img):
    for i in range(6):
        rect(img, 2 + i, 13 - i, 3 + i, 14 - i, 0xD32020)
    for i in range(6, 12):
        img.putpixel((2 + i, 13 - i), rgb(0xB8BCC2))
    img.putpixel((14, 1), rgb(0xE6E6E6))


item("screwdriver", screwdriver)


def coil(img):
    for y in range(4, 12):
        rect(img, 3, y, 12, y, 0xC8703F if y % 2 else 0xA5582F)
    rect(img, 2, 3, 13, 3, 0x6B4A2B)
    rect(img, 2, 12, 13, 12, 0x6B4A2B)
    rect(img, 13, 7, 15, 7, 0xC8703F)


item("copper_wire", coil)
print("textures written to", os.path.abspath(ROOT))
