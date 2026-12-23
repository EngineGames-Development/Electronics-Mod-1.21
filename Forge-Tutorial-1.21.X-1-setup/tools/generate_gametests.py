#!/usr/bin/env python3
"""Writes data/electronicsmod/test_instance/*.json for every @GameTest in CircuitGameTests.java.

Minecraft 26.x loads game tests as data-driven test instances that point to a registered test
function. Run from the project root: python3 tools/generate_gametests.py
"""
import json
import os
import re

ROOT = os.path.join(os.path.dirname(__file__), "..")
SRC = os.path.join(ROOT, "src/main/java/de/enginegames/electronicsmod/gametest/CircuitGameTests.java")
OUT = os.path.join(ROOT, "src/main/resources/data/electronicsmod/test_instance")


def snake(name):
    out = ""
    for c in name:
        if c.isupper():
            out += ("_" if out else "") + c.lower()
        else:
            out += c
    return out


src = open(SRC, encoding="utf-8").read()
os.makedirs(OUT, exist_ok=True)
for f in os.listdir(OUT):
    if f.endswith(".json"):
        os.remove(os.path.join(OUT, f))
count = 0
for m in re.finditer(r"@GameTest\(structure = FLOOR, maxTicks = (\d+)\)\s+public static void (\w+)\(", src):
    ticks, method = int(m.group(1)), m.group(2)
    name = snake(method)
    data = {"type": "minecraft:function", "function": f"electronicsmod:{name}", "environment": "minecraft:default",
            "structure": "electronicsmod:test_floor", "max_ticks": ticks}
    with open(os.path.join(OUT, name + ".json"), "w") as fh:
        json.dump(data, fh, indent=2)
        fh.write("\n")
    count += 1
print(count, "test instances written")
