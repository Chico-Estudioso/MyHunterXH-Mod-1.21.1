from kimono import kimono, sobre
from piel import LIGHT, azar, liso, luz, tela, tono, tonos
from ropa import bota, capa, capucha, pano
from serie import METAL

NOCHE = tonos("08090b", "15171b", "23262c", "343840", n=7)
VERDE = tonos("0a3a1c", "12662e", "1e9444", "38c060", "7af09a", n=7)
HONDO = tonos("06200f", "0b3a1a", "125a29", n=5)
ROMBO = ["....g....", "...g.g...", "..g...g..", ".g..g..g.", "g..g.g..g", ".g..g..g.", "..g...g..", "...g.g...", "....g....", "....g...."]


def pinta(s):
    ropa = tela(NOCHE, 9, 0.45, 0.5, 0.15, 0.05)
    s.paint("head", lambda p: "050507")
    s.draw("head", "north", 9, 5, ["..yo..", ".oYkyo", "oYykYo", ".ooyo.", "...r.."], {"y": luz("ffb020"), "Y": luz("fff0a0"), "o": luz("ff7a10"), "k": "1a0600", "r": luz("c83808")})
    s.paint("ascua", lambda p: "" if p.face not in ("north", "south") or p.j % 2 == p.i % 2 else luz("ff7a10" if p.i % 2 else "ffb020"))
    capucha(s, NOCHE, VERDE)
    s.paint("body *_arm", ropa)
    s.paint("*_arm", lambda p: NOCHE[2] if p.y < 14 and (p.i // 2 + p.j // 2) % 2 else None)
    s.paint("*_hombrera *_hombrera_2", tela(HONDO, 3, 0.4, 0.62, 0.2, 0.0))
    s.paint("*_hombrera *_hombrera_2", lambda p: VERDE[4 - (p.i // 2) % 2] if p.face not in ("up", "down") and p.j >= p.h - 2 else None)
    for a, f in (("right", False), ("left", True)):
        s.draw(a + "_hombrera", "north", 2, 0, ["ggggg..", "g...g..", "g.ggg.g", "g.....g"], {"g": VERDE[3]}, f)
        s.draw(a + "_hombrera", "up", 2, 3, ["gggggg", "g....g", "g.gg.g", "g.gg.g", "g....g", "gggggg"], {"g": VERDE[2]}, f)
    s.paint("*_aro_*", lambda p: VERDE[4 if p.j == 0 else 3])
    kimono(s, NOCHE, VERDE, NOCHE)
    s.paint("*_solapa", lambda p: VERDE[4 - (p.j // 2) % 2] if p.face == "north" else None)
    for side, face, x in (("right_frente", "north", 1), ("left_frente", "north", 1)):
        s.paint(side + "_*", lambda p: VERDE[3 + (p.j // 2) % 2] if p.face == "north" and (p.i < 2 or p.i >= p.w - 2) else None)
        sobre(s, side, x + 1, 0, ROMBO, {"g": VERDE[2]})
        sobre(s, side, x + 1, 10, ROMBO[:8], {"g": VERDE[2]})
    for lado, face in (("right", "east"), ("left", "west")):
        sobre(s, lado + "_lado", 2, 8, ROMBO, {"g": VERDE[1]}, face)
    sobre(s, "detras", 7, 6, ROMBO, {"g": VERDE[2]}, "south")
    s.draw("body", "north", 1, 6, ["gg..", "g.g.", "g..g", ".gg.", "..g."], {"g": VERDE[2]})
    s.draw("body", "north", 11, 6, ["..gg", ".g.g", "g..g", ".gg.", ".g.."], {"g": VERDE[2]})
    s.paint("faja faja_lazo", lambda p: NOCHE[4 if p.j % 3 == 0 else 2 if p.j % 3 == 1 else 3] if p.face not in ("up", "down") else NOCHE[3])
    s.paint("broche", lambda p: METAL[5 if p.i + p.j < 4 else 3 if p.i + p.j < 7 else 2] if p.face == "north" and 0 < p.i < p.w - 1 and 0 < p.j < p.h - 1 else METAL[1 if p.face == "north" else 2])
    s.paint("tira_*", tela(NOCHE, 12, 0.5, 0.42))
    s.paint("capa_[0-9]", lambda p: tela(VERDE, 41, 0.7, 0.36, 0.1, 0.0)(p) if p.face != "south" else tela(NOCHE, 42, 0.5, 0.5, 0.1, 0.0)(p))
    s.paint("capa_[0-9]", lambda p: VERDE[4] if p.face == "south" and min(p.i, p.w - 1 - p.i) < 2 or p.name == "capa_3" and p.face in ("north", "south") and p.j >= p.h - 2 else None)
    s.paint("*_leg", ropa)
    bota(s, NOCHE, VERDE, vuelta=VERDE)
    s.paint("*_empeine *_cana", lambda p: VERDE[3] if p.face == "north" and abs(abs(p.x) - 2.6) < 0.6 or p.face == "up" and abs(abs(p.x) - 2.6) < 0.6 else None)
    s.paint("*_suela", lambda p: VERDE[3] if p.j == 0 and p.face not in ("up", "down") else NOCHE[1])


def carita(s):
    s.paint("head", lambda p: "050507")
    s.draw("head", "north", 4, 3, [".oyo", "oyky", ".oo."], {"y": "ffd060", "o": "ff7a10", "k": "1a0600"})
