#!/usr/bin/env python3
"""Dibuja las texturas del taxi, la buseta y la bicicleta y sus íconos. Sin dependencias.

    python3 -B tools/build_city_vehicles.py

Cada recorte es (u, v, ancho, alto, fondo): los mismos números que usan `BusetaModels` y `BicicletaModels`. Si cambias
una pieza en el modelo, cambia aquí su recorte. La carrocería va en grises claros porque el juego la tiñe.
"""
import struct
import zlib
from pathlib import Path

TEX = Path(__file__).resolve().parent.parent / "src/main/resources/assets/garage/textures"

BUSETA = {
    "tread": (192, 121, 4, 5, 5),
    "front_panel": (123, 101, 30, 13, 2),
    "front_header": (119, 137, 30, 4, 2),
    "rear_panel": (188, 101, 30, 13, 2),
    "rear_upper": (0, 101, 30, 17, 2),
    "belt": (58, 76, 2, 6, 16),
    "cornice": (65, 101, 2, 3, 16),
    "cornice_front": (95, 121, 2, 3, 10),
    "skirt": (25, 76, 2, 9, 14),
    "skirt_rear": (102, 101, 2, 9, 8),
    "driver_side": (210, 48, 2, 15, 10),
    "floor": (0, 48, 26, 2, 25),
    "roof": (103, 48, 28, 2, 25),
    "air_unit": (118, 76, 16, 3, 18),
    "well": (187, 76, 1, 6, 14),
    "arch": (0, 121, 1, 1, 14),
    "route_sign": (184, 137, 22, 5, 1),
    "pillar": (31, 121, 2, 13, 2),
    "headlight": (98, 147, 5, 3, 1),
    "grille": (0, 147, 14, 4, 1),
    "bumper": (31, 147, 31, 3, 2),
    "plate": (111, 147, 6, 3, 1),
    "pole": (118, 0, 3, 27, 1),
    "mirror": (61, 137, 2, 6, 2),
    "rear_window": (145, 121, 22, 10, 1),
    "taillight": (70, 137, 3, 7, 1),
    "dash": (0, 137, 26, 5, 4),
    "wheel_rim": (79, 137, 7, 7, 1),
    "handrail": (0, 0, 1, 1, 46),
    "window": (127, 0, 1, 12, 16),
    "driver_window": (95, 76, 1, 12, 10),
    "door": (95, 0, 1, 27, 10),
    "windshield": (40, 121, 26, 13, 1),
    "hub": (0, 76, 0, 12, 12),
    "seat_base": (96, 137, 6, 3, 5),
    "cushion": (211, 121, 9.6, 2, 8),
    "seat_back": (120, 121, 9.6, 10, 2),
}

BICICLETA = {
    "tread": (0, 37, 2, 8, 8),
    "paint": (38, 0, 3, 3, 18),
    "chrome": (81, 0, 3, 5, 14),
    "saddle": (36, 54, 5, 2, 5),
    "saddle_nose": (57, 54, 2.4, 1.5, 4),
    "rack": (82, 37, 6, 0.8, 10),
    "rear_light": (112, 54, 2, 2, 1),
    "chainring": (115, 37, 0.3, 5, 5),
    "pedal": (84, 54, 3, 1, 2.4),
    "chain": (21, 37, 0.2, 0.7, 13),
    "spokes": (0, 0, 0.2, 18, 18),
    "bar": (0, 64, 14, 1, 1),
    "grip": (71, 54, 2, 2, 4),
    "bell": (96, 54, 1.6, 1.6, 1.6),
    "basket": (49, 37, 9, 7, 7),
    "basket_rim": (0, 54, 9.6, 1, 7.6),
    "headlight": (104, 54, 2, 2, 1.2),
}

CLEAR = (0, 0, 0, 0)
WHITE, LIGHT, BASE, SHADE, LINE = [(v, v, min(255, v + 3), 255) for v in (252, 240, 226, 200, 164)]
INK, DARK, STEEL, CHROME = (22, 24, 28, 255), (44, 47, 54, 255), (120, 126, 136, 255), (196, 202, 210, 255)
GLASS, GLARE = (150, 196, 216, 84), (222, 240, 248, 130)
AMBER, RED, HEAD, YELLOW = (255, 176, 40, 255), (206, 36, 32, 255), (255, 246, 200, 255), (246, 200, 44, 255)
FONT = {"R": "110 101 110 101 101", "U": "101 101 101 101 111", "T": "111 010 010 010 010", "A": "010 101 111 101 101",
        "X": "101 101 010 101 101", "I": "111 010 010 010 111", "4": "101 101 111 001 001", " ": "0 0 0 0 0"}


class Canvas:
    def __init__(self, size, skins=None):
        self.size, self.skins = size, skins or {}
        self.px = [[CLEAR] * size for _ in range(size)]

    def rect(self, x, y, w, h, color):
        for j in range(y, y + h):
            for i in range(x, x + w):
                self.px[j][i] = color

    def face(self, name, side):
        """Esquina y tamaño, en píxeles enteros, de una cara: top, bottom, right (-X), front (-Z), left (+X) o back."""
        u, v, w, h, d = self.skins[name]
        w, h, d = (max(1, -int(-n // 1)) for n in (w, h, d)) if d else (0, h, 0)
        d = d or self.skins[name][4]
        x, y, fw, fh = {"top": (d, 0, w, d), "bottom": (d + w, 0, w, d), "right": (0, d, d, h), "front": (d, d, w, h),
                        "left": (d + w, d, d, h), "back": (2 * d + w, d, w, h)}[side]
        return u + x, v + y, fw, fh

    def fill(self, name, color):
        """Todo el recorte de un solo tono."""
        for side in ("top", "bottom", "right", "front", "left", "back"):
            self.rect(*self.face(name, side), color)

    def panel(self, name, base=BASE, light=LIGHT, shade=SHADE, faces=("top", "bottom", "right", "front", "left", "back")):
        """Chapa con luz arriba y sombra abajo."""
        for side in faces:
            x, y, w, h = self.face(name, side)
            self.rect(x, y, w, h, light if side == "top" else shade if side == "bottom" else base)
            if side not in ("top", "bottom") and h > 2:
                self.rect(x, y, w, 1, light)
                self.rect(x, y + h - 1, w, 1, shade)

    def draw(self, name, side, rows, colors, dx=0, dy=0):
        x, y, _, _ = self.face(name, side)
        for j, row in enumerate(rows):
            for i, key in enumerate(row):
                if key in colors:
                    self.px[y + dy + j][x + dx + i] = colors[key]

    def text(self, name, side, text, color, dx, dy):
        for letter in text:
            rows = FONT[letter].split()
            self.draw(name, side, rows, {"1": color}, dx, dy)
            dx += len(rows[0]) + 1

    def pane(self, name, side, frame=INK, border=1):
        """Cristal con marco y un reflejo en diagonal."""
        x, y, w, h = self.face(name, side)
        self.rect(x, y, w, h, frame)
        for j in range(border, h - border):
            for i in range(border, w - border):
                self.px[y + j][x + i] = GLARE if (i + j) % 11 in (3, 4) and h > 6 else GLASS

    def save(self, path):
        raw = b"".join(b"\0" + bytes(c for p in row for c in p) for row in self.px)

        def chunk(kind, data):
            return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))
        path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", self.size, self.size, 8, 6, 0, 0, 0))
                         + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def read_png(path):
    """Lee un PNG RGBA de 8 bits como los de este mod."""
    data, i, idat = path.read_bytes(), 8, b""
    while i < len(data):
        size, = struct.unpack(">I", data[i:i + 4])
        kind, body = data[i + 4:i + 8], data[i + 8:i + 8 + size]
        if kind == b"IHDR":
            width, height, depth, color = struct.unpack(">IIBB", body[:10])
            assert (depth, color) == (8, 6), path
        elif kind == b"IDAT":
            idat += body
        i += 12 + size
    raw, stride, rows, prev = zlib.decompress(idat), width * 4, [], bytes(width * 4)
    for y in range(height):
        kind, line = raw[y * (stride + 1)], bytearray(raw[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
        for x in range(stride):
            a, b, c = line[x - 4] if x > 3 else 0, prev[x], prev[x - 4] if x > 3 else 0
            p = a + b - c
            best = min((abs(p - a), 0, a), (abs(p - b), 1, b), (abs(p - c), 2, c))[2]
            line[x] = (line[x] + (0, a, b, (a + b) // 2, best)[kind]) & 255
        rows.append(line)
        prev = line
    canvas = Canvas(width)
    canvas.px = [[tuple(row[x:x + 4]) for x in range(0, stride, 4)] for row in rows]
    return canvas


def buseta():
    c = Canvas(256, BUSETA)
    # Carrocería teñible: una franja clara recorre todo el costado
    for name in ("belt", "driver_side", "front_panel", "rear_panel", "skirt", "skirt_rear", "cornice", "cornice_front",
                 "front_header", "rear_upper"):
        c.panel(name)
    for side in ("left", "right"):
        for name in ("belt", "driver_side"):
            x, y, w, _ = c.face(name, side)
            c.rect(x, y + 2, w, 2, WHITE)
            c.rect(x, y + 5, w, 1, LINE)
        for name in ("skirt", "skirt_rear"):
            x, y, w, h = c.face(name, side)
            c.rect(x, y + h - 3, w, 1, SHADE)
            c.rect(x, y, 1, h, SHADE)
        x, y, w, h = c.face("skirt", side)  # tapa de la bodega con su manija
        c.rect(x + 2, y + 2, w - 4, 1, SHADE)
        c.rect(x + w // 2 - 1, y + 4, 3, 1, LINE)
    x, y, w, h = c.face("front_panel", "front")
    c.rect(x, y + 2, w, 2, WHITE)
    c.rect(x + 7, y + 4, 16, 6, SHADE)
    x, y, w, h = c.face("rear_panel", "back")
    c.rect(x, y + 2, w, 2, WHITE)
    for j in range(5, 11, 2):  # rejilla del motor
        c.rect(x + 8, y + j, 14, 1, LINE)

    c.fill("floor", (74, 78, 84, 255))
    x, y, w, h = c.face("floor", "top")
    for i in range(x, x + w, 3):
        c.rect(i, y, 1, h, (92, 97, 104, 255))
    c.rect(x + 9, y, 8, h, (60, 63, 69, 255))  # pasillo
    c.panel("roof", (232, 235, 238, 255), (246, 248, 250, 255), (206, 210, 216, 255))
    x, y, w, h = c.face("roof", "top")
    for j in range(y + 3, y + h, 6):
        c.rect(x + 1, j, w - 2, 1, (222, 226, 231, 255))
    c.panel("air_unit", (214, 218, 223, 255), (236, 239, 242, 255), (170, 176, 184, 255))
    x, y, w, h = c.face("air_unit", "top")
    for cy in (y + 4, y + 13):  # dos ventiladores
        c.rect(x + 5, cy - 2, 6, 5, DARK)
        c.rect(x + 7, cy - 2, 2, 5, STEEL)
        c.rect(x + 5, cy, 6, 1, STEEL)

    for name in ("well", "arch", "pillar", "handrail_dark"):
        if name in c.skins:
            c.fill(name, INK)
    c.fill("well", DARK)
    c.fill("route_sign", INK)
    c.text("route_sign", "front", "RUTA 4", AMBER, 1, 0)
    c.fill("headlight", CHROME)
    c.draw("headlight", "front", ["aHHHs", "aHWHs", "sHHHs"], {"a": AMBER, "H": HEAD, "W": WHITE, "s": STEEL})
    c.fill("grille", DARK)
    c.draw("grille", "front", ["s" * 14, "." * 14, "s" * 14, "." * 14], {"s": STEEL})
    c.panel("bumper", DARK, (66, 70, 78, 255), INK)
    c.fill("plate", (250, 214, 60, 255))
    c.draw("plate", "front", ["......", ".i.ii.", "......"], {"i": INK})
    c.draw("plate", "back", ["......", ".i.ii.", "......"], {"i": INK})
    c.fill("pole", YELLOW)
    c.fill("handrail", YELLOW)
    c.fill("mirror", INK)
    c.draw("mirror", "back", ["..", "gg", "gg", "gg", "gg", ".."], {"g": (168, 200, 214, 255)})
    c.pane("rear_window", "back")
    c.pane("rear_window", "front")
    c.fill("taillight", RED)
    c.draw("taillight", "back", ["aaa", "aaa", "...", ".R.", "...", "www", "www"], {"a": AMBER, "R": (255, 92, 80, 255), "w": CHROME})

    c.panel("dash", DARK, (62, 66, 74, 255), INK)
    c.draw("dash", "back", ["." * 26, "....cc.cc" + "." * 17, "....cg.gc..r.b" + "." * 12], {"c": CHROME, "g": (90, 220, 120, 255), "r": RED, "b": AMBER})
    ring = [".iiiii.", "i.....i", "i.....i", "iiiciii", "i..i..i", "i..i..i", ".iiiii."]
    for side in ("front", "back"):
        c.draw("wheel_rim", side, ring if side == "back" else ring, {"i": INK, "c": STEEL})
    c.fill("seat_base", DARK)
    blue, deep, spark = (44, 84, 156, 255), (32, 62, 120, 255), (236, 176, 52, 255)
    c.panel("cushion", blue, blue, deep)
    c.panel("seat_back", blue, YELLOW, deep)
    for name, side in (("cushion", "top"), ("seat_back", "front"), ("seat_back", "back")):
        x, y, w, h = c.face(name, side)
        for j in range(h):
            for i in range(w):
                if (i * 3 + j * 5) % 13 == 0:
                    c.px[y + j][x + i] = spark
                elif (i + j) % 5 == 0:
                    c.px[y + j][x + i] = deep
    x, y, w, h = c.face("seat_back", "back")
    c.rect(x + 2, y, w - 4, 1, YELLOW)

    for name in ("window", "driver_window"):
        for side in ("left", "right"):
            c.pane(name, side)
            x, y, w, h = c.face(name, side)
            c.rect(x + w // 2, y + 1, 1, h - 2, INK)  # corredera
    for side in ("left", "right"):
        c.pane("door", side)
        x, y, w, h = c.face("door", side)
        c.rect(x + 4, y, 2, h, INK)
        c.rect(x + 1, y + 17, w - 2, 1, YELLOW)
        c.rect(x, y + h - 3, w, 3, DARK)
    for side in ("front", "back"):
        x, y, w, h = c.face("windshield", side)
        c.rect(x, y, w, h, (170, 210, 226, 46))
        c.rect(x, y, w, 1, INK)
        c.rect(x, y + h - 1, w, 1, INK)
        for j in range(1, h - 1):
            for i in range(w):
                if i + j in (9, 10, 24):
                    c.px[y + j][x + i] = (232, 244, 250, 96)

    c.fill("tread", (34, 35, 38, 255))
    disc(c, "hub", 6.0, lambda r, i, j: (34, 35, 38, 255) if r > 3.7 else CHROME if r > 2.9 else
         INK if 1.4 < r < 2.4 and (i + j) % 2 else STEEL if r > 1.2 else CHROME)
    c.save(TEX / "entity/buseta.png")


def disc(c, name, radius, paint):
    """Pinta un círculo en las dos caras laterales de una rueda; fuera del radio queda transparente."""
    u, v, w, h, d = c.skins[name]
    for x0 in (u, u + d + (1 if w >= 0.5 else 0)):
        for j in range(int(h)):
            for i in range(int(d)):
                dx, dy = i + 0.5 - d / 2, j + 0.5 - h / 2
                r = (dx * dx + dy * dy) ** 0.5
                color = paint(r, i, j) if r <= radius else None
                if color:
                    c.px[v + d + j][x0 + i] = color


def bicicleta():
    c = Canvas(128, BICICLETA)
    u, v, w, h, d = c.skins["paint"]
    c.rect(u, v, 2 * (w + d), h + d, BASE)
    c.rect(u + d, v, w, d, WHITE)
    c.rect(u + d + w, v, w, d, SHADE)
    u, v, w, h, d = c.skins["chrome"]
    c.rect(u, v, 2 * (w + d), h + d, CHROME)
    c.rect(u + d + w, v, w, d, STEEL)
    leather, stitch = (112, 66, 36, 255), (150, 94, 54, 255)
    for name in ("saddle", "saddle_nose", "grip"):
        u, v, w, h, d = c.skins[name]
        c.rect(u, v, int(2 * (w + d)) + 1, int(h + d) + 1, leather)
    c.rect(*c.face("saddle", "top"), stitch)
    u, v, w, h, d = c.skins["rack"]
    c.rect(u, v, 2 * (w + d), d + 1, STEEL)
    for side in ("top", "bottom"):
        x, y, w, h = c.face("rack", side)
        for i in (1, 4):
            c.rect(x + i, y + 1, 1, h - 2, CLEAR)
    c.fill("rear_light", RED)
    c.fill("headlight", CHROME)
    c.rect(*c.face("headlight", "front"), HEAD)
    c.fill("bar", CHROME)
    u, v, w, h, d = c.skins["bell"]
    c.rect(u, v, 8, 5, (232, 190, 70, 255))
    u, v, w, h, d = c.skins["pedal"]
    c.rect(u, v, 13, 5, INK)
    u, v, w, h, d = c.skins["chain"]
    c.rect(u, v, 28, 15, (70, 72, 78, 255))
    disc(c, "chainring", 2.6, lambda r, i, j: STEEL if r > 1.6 or r < 0.8 else INK)
    straw, weave, gap = (206, 164, 96, 255), (170, 126, 66, 255), (120, 84, 42, 255)
    for side in ("top", "bottom", "right", "front", "left", "back"):
        x, y, w, h = c.face("basket", side)
        for j in range(h):
            for i in range(w):
                c.px[y + j][x + i] = gap if side == "top" else (straw, weave, weave, gap)[(i % 2) + 2 * (j % 2)]
    u, v, w, h, d = c.skins["basket_rim"]
    c.rect(u, v, int(2 * (w + d)) + 2, int(h + d) + 2, straw)
    x, y, w, h = c.face("basket_rim", "top")
    c.rect(x + 1, y + 1, w - 2, h - 2, gap)
    c.rect(x + 2, y + 2, w - 4, h - 4, (92, 62, 30, 255))

    rubber, rim, spoke = (36, 36, 40, 255), (206, 210, 216, 255), (170, 176, 186, 255)
    u, v, w, h, d = c.skins["tread"]
    c.rect(u, v, 2 * (w + d), h + d, rubber)

    def spokes(r, i, j):
        if r > 7.9:
            return rubber
        if r > 6.9:
            return rim
        dx, dy = abs(i - 8.5), abs(j - 8.5)
        return spoke if min(dx, dy) < 1 or abs(dx - dy) < 0.5 else CLEAR
    disc(c, "spokes", 9.0, spokes)
    c.save(TEX / "entity/bicicleta.png")


def taxi():
    """La textura del Twingo con el damero en la puerta (donde él lleva la flor) y el letrero del techo."""
    c = read_png(TEX / "entity/twingo.png")
    c.skins = {"decal": (111, 175, 1, 10, 9), "sign": (100, 236, 18, 5, 6)}
    for side in ("top", "bottom", "right", "front", "left", "back"):
        c.rect(*c.face("decal", side), CLEAR)
    for side in ("left", "right"):
        x, y, w, h = c.face("decal", side)
        for j in range(4):
            for i in range(w):
                c.px[y + 3 + j][x + i] = INK if (i // 2 + j // 2) % 2 else (250, 250, 246, 255)
    c.fill("sign", YELLOW)
    c.rect(*c.face("sign", "bottom"), INK)
    for side in ("front", "back"):
        c.rect(*c.face("sign", side), (255, 236, 150, 255))
        c.text("sign", side, "TAXI", INK, 2, 0)
    c.save(TEX / "entity/taxi.png")


ICON = {"b": BASE, "l": WHITE, "s": SHADE, "k": INK, "d": DARK, "c": CHROME, "g": (158, 212, 244, 255), "h": (208, 236, 250, 255),
        "r": RED, "y": HEAD, "a": AMBER, "Y": YELLOW, "w": (244, 246, 248, 255), "t": (206, 164, 96, 255), "n": (112, 66, 36, 255), "q": STEEL}
ICONS = {
    "taxi": ["", "", "", "....kYYYk", "...llllllll", "...l.......l", "..l.........l", ".bbbbbbbbbbbbbb", ".bbbbbbbbbbbbbb", ".ssssssssssssss", "..ss...ss...s"],
    "taxi_trim": ["", "", "", "....kYYYk", "", "....ggkhg", "...gggkhhg", "", "r...kwkwkw...yy", "....wkwkwk", "qqq...kk...qqq", "..kkk....kkk", "..kck....kck", "..kkk....kkk"],
    "buseta": ["", "", "", "bbbbbbbbbbbbbbbb", "", "", "", "", "llllllllllllllll", "bbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbb", "ss...sssss...sss"],
    "buseta_trim": ["", "....ccccc", "wwwwwwwwwwwwwwww", "", "kgghkgghkgghkkgh", "kghgkghgkghgkkgh", "kggg" * 3 + "kkgg", "kkkkkkkkkkkkkkgg", "", "", "r..............y", "..kkk.....kkk..k", "..kck.....kck", "..kkk.....kkk"],
    "bicicleta": ["", "", "", "", "", "....b.....b", "....bbbbbbb", "...bb....bb", "..b.b...b.b", "..b..b.b...b", "......b", ""],
    "bicicleta_trim": ["", "", "..........cc", "..nnnn....cttt", "...nn.....cttt", "...........ttt", "", "..kkk......kkk", ".kc.ck....kc.ck", ".k.c.k.q..k.c.k", ".kc.ck.k..kc.ck", "..kkk......kkk"],
}


def icons():
    for name, rows in ICONS.items():
        c = Canvas(16)
        for y, row in enumerate(rows):
            for x, key in enumerate(row):
                if key in ICON:
                    c.px[y + (0 if "bici" not in name else 2)][x] = ICON[key]
        c.save(TEX / f"item/{name}.png")


if __name__ == "__main__":
    buseta()
    bicicleta()
    taxi()
    icons()
