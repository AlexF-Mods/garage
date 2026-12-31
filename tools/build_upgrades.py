#!/usr/bin/env python3
"""Genera los iconos, modelos y recetas de las mejoras de vehículo. Uso: python3 tools/build_upgrades.py"""
import json
import math
import pathlib
import struct
import zlib

RES = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"

# Una letra por color; '.' es transparente. Luz arriba a la izquierda y contorno de 1 px.
PALETTE = {
    "o": "1d1b22", "O": "3a3742",
    "w": "f2f4f6", "l": "c9ced6", "g": "9aa1ad", "d": "6c7280", "D": "4a4f5b",
    "R": "e8564a", "r": "c22f2f", "m": "8c1d26", "y": "f5cf4e", "Y": "c08a22",
    "k": "2c2a31", "K": "45424d", "q": "5d5a66",
    "B": "c98a4b", "b": "a2652f", "n": "74431f", "N": "4d2b15", "c": "3f7fc4", "C": "6fa8e2",
}

ICONS = {
    # Bloque de motor: tapa roja con bujías, aletas y polea
    "motor_reforzado": [
        "................",
        "....yo..yo......",
        "...olo.olo.oo...",
        "..oooooooooolo..",
        ".oRRRRRRRRRodo..",
        ".oRrrrrrrrmolo..",
        ".oommmmmmmoodoo.",
        ".owllllllgdoolgo",
        ".oDDDDDDDDDogkdo",
        ".owllllllgdolkdo",
        ".oDDDDDDDDDodgdo",
        ".owllllllgdooDo.",
        ".oDDDDDDDDDooo..",
        "..olggggddo.....",
        "..oooooooooo....",
        "................",
    ],
    # Bidón rojo con asa, boquilla y refuerzo en X
    "tanque_grande": [
        "................",
        "..ooo..oooooo...",
        ".oyYYooRRRRRmo..",
        "..ooRoomooormo..",
        "..oRRRRRRRRrrmo.",
        "..oRrrrrrrrrrmo.",
        "..oRmrrrrrrmrmo.",
        "..oRrmrrrrmrrmo.",
        "..oRrrmrrmrrrmo.",
        "..oRrrrmmrrrrmo.",
        "..oRrrmrrmrrrmo.",
        "..oRrmrrrrmrrmo.",
        "..oRmrrrrrrmrmo.",
        "..oRrrrrrrrrrmo.",
        "..ommmmmmmmmmmo.",
        "...ooooooooooo..",
    ],
    # Maletas amarradas sobre una parrilla de techo
    "baul_ampliado": [
        "................",
        "....ooo.........",
        "..ooonooo.......",
        ".oCCyCCCyco.....",
        ".oCcYcccYco.....",
        ".occYcccYcoooo..",
        "oooooooooooonoo.",
        "oBBByBBBBByBBBno",
        "oBbbYbbbbbYbbbno",
        "oBbwYwbbbwYwbbno",
        "oBbbYbbbbbYbbbno",
        "onnnnnnnnnnnnnNo",
        "oooooooooooooooo",
        "olgggggggggggggo",
        "odoodoooodooodoo",
        ".oo.oo..oo..oo..",
    ],
}


def tire():
    """Llanta de ocho tacos con rin metálico, centrada en el lienzo."""
    rows = []
    for y in range(16):
        row = ""
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            light = -(dx + dy) / max(r, 0.1)  # 1.41 hacia la luz, -1.41 en contra
            knob = math.cos(8 * math.atan2(dy, dx)) > -0.2
            if r > (7.95 if knob else 7.1):
                row += "."
            elif r > 6.6:
                row += "q" if knob and light > 0.7 else "o"
            elif r > 4.6:
                row += "K" if light > 0.8 else "k"
            elif r > 3.9:
                row += "o"
            elif r > 1.6:
                row += "w" if light > 1.2 else "l" if light > 0.3 else "g" if light > -0.8 else "d"
            else:
                row += "y" if light > 0 else "Y"
        rows.append(row)
    return rows


ICONS["llantas_taco"] = tire()

RECIPES = {
    "motor_reforzado": (["IRI", "BFB", "IDI"], {
        "I": "minecraft:iron_block", "R": "minecraft:redstone_block", "B": "minecraft:blaze_rod",
        "F": "minecraft:blast_furnace", "D": "minecraft:diamond"}),
    "tanque_grande": (["III", "BCB", "III"], {
        "I": "minecraft:iron_ingot", "B": "minecraft:bucket", "C": "minecraft:copper_block"}),
    "baul_ampliado": (["LCL", "CIC", "LCL"], {
        "L": "minecraft:leather", "C": "minecraft:chest", "I": "minecraft:iron_block"}),
    "llantas_taco": (["KSK", "SIS", "KSK"], {
        "K": "minecraft:dried_kelp_block", "S": "minecraft:slime_ball", "I": "minecraft:iron_block"}),
}


def png(path, rows):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))
    raw = b""
    for row in rows:
        raw += b"\0"
        for key in row:
            raw += b"\0\0\0\0" if key == "." else bytes.fromhex(PALETTE[key]) + b"\xff"
    header = struct.pack(">IIBBBBB", len(rows[0]), len(rows), 8, 6, 0, 0, 0)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def save(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent="\t", ensure_ascii=False) + "\n", encoding="utf-8")


for name, rows in ICONS.items():
    assert len(rows) == 16 and all(len(row) == 16 for row in rows), (name, [len(row) for row in rows])
    png(RES / f"assets/garage/textures/item/{name}.png", rows)
    save(RES / f"assets/garage/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"garage:item/{name}"}})
    save(RES / f"assets/garage/models/item/{name}.json",
         {"parent": "minecraft:item/generated", "textures": {"layer0": f"garage:item/{name}"}})
    pattern, key = RECIPES[name]
    save(RES / f"data/garage/recipe/{name}.json",
         {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern, "key": key,
          "result": {"id": f"garage:{name}", "count": 1}})
