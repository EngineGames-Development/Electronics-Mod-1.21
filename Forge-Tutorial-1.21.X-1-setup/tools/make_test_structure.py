#!/usr/bin/env python3
"""Writes the GameTest structure data/electronicsmod/structure/test_floor.nbt (8x4x8, stone floor)."""
import gzip
import os
import struct


def s(name):
    b = name.encode()
    return struct.pack(">H", len(b)) + b


def tag(t, name, payload):
    return bytes([t]) + s(name) + payload


def t_int(name, v):
    return tag(3, name, struct.pack(">i", v))


def t_str(name, v):
    return tag(8, name, s(v))


def t_list(name, elem_type, items):
    return tag(9, name, bytes([elem_type]) + struct.pack(">i", len(items)) + b"".join(items))


def compound_payload(*children):
    return b"".join(children) + b"\x00"


def int_payload(v):
    return struct.pack(">i", v)


W, H, D = 8, 4, 8
palette = [compound_payload(t_str("Name", "minecraft:stone"))]
blocks = []
for x in range(W):
    for z in range(D):
        pos = t_list("pos", 3, [int_payload(x), int_payload(0), int_payload(z)])
        blocks.append(compound_payload(pos, t_int("state", 0)))
root = tag(10, "", compound_payload(
    t_int("DataVersion", 3953),
    t_list("size", 3, [int_payload(W), int_payload(H), int_payload(D)]),
    t_list("palette", 10, palette),
    t_list("blocks", 10, blocks),
    t_list("entities", 10, []),
))
out = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "data", "electronicsmod", "structure", "test_floor.nbt")
os.makedirs(os.path.dirname(out), exist_ok=True)
with gzip.open(out, "wb") as f:
    f.write(root)
print("written", os.path.abspath(out))
