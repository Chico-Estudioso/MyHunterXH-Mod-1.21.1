import math

from piel import LIGHT, azar, liso, luz, mezcla, suave, tono, tonos
from ropa import rota
from serie import ORO

SEDA = tonos("8e88b4", "bcb6d8", "e4e0f2", "ffffff", n=9)
VACIO = "050409"
FUEGO = tonos("b83000", "f06410", "ff9428", "ffc060", n=7)
SOL = tonos("b87c00", "f0b810", "ffe02c", "fff48c", n=7)
# El ojo del pecho, los rayos y el párpado
RAYOS = ["....................",
         ".......g....g.......",
         ".......g..g.g.......",
         ".....g.g..g.g.g.....",
         "..g..gg.g.gg.gg..g..",
         "...gg.g...g..g.gg...",
         "....gg.g....g.gg....",
         "..gg............gg..",
         "...ggg........ggg...",
         "....................",
         "....................",
         "...ggg........ggg...",
         "..gg............gg..",
         "....gg.g....g.gg....",
         "...gg.g...g..g.gg...",
         "..g..gg.gg.g.gg..g..",
         ".....g.g.g..g.g.....",
         ".......g.g..g.......",
         ".......g....g.......",
         "...................."]
OJO = [".....gggggg.....",
       "..gggwwwwwwggg..",
       ".ggwwwwwwwwwwgg.",
       "ggwwwwwwwwwwwwgg",
       "ggwwwwwwwwwwwwgg",
       ".ggwwwwwwwwwwgg.",
       "..gggwwwwwwggg..",
       ".....gggggg....."]
IRIS = [".oooo.", "ooyyoo", "oykKyo", "oykkyo", "ooyyoo", ".oooo."]


def pinta(s):
    def seda(p):
        """Pliegues anchos que caen derechos, con la sombra malva."""
        u = (p.x if p.face in ("north", "south", "up", "down") else p.z) * 0.95
        ola = math.sin(u * 2.3 + 1.2 * suave(u * 0.5, p.y / 9, 0, 13)) * 0.5
        return tono(SEDA, 0.74 + LIGHT[p.face] * 0.9 + 0.22 * ola + 0.08 * (azar(3, p.name, p.face, p.i // 2, p.j // 2) - 0.5) - (0.16 if p.face not in ("up", "down") and p.j >= p.h - 1 else 0))
    liso_ = lambda p: tono(SEDA, 0.8 + LIGHT[p.face] + 0.14 * (azar(4, p.name, p.face, p.i // 2, p.j // 2) - 0.5))
    s.paint("body *_arm tunica hombros cuello *_cuello_lado *_sisa *_manga *_bolsa_* campana_* *_frente_* *_lado_[1-3] detras_*", seda)
    s.paint("capucha_* *_capucha_*", liso_)
    s.paint("*_leg", "")
    # Dentro de la capucha no hay nadie
    s.paint("head", VACIO)
    s.paint("*_capucha_lado", lambda p: "15121e" if p.face == ("east" if p.left else "west") else None)
    s.paint("capucha_atras", lambda p: VACIO if p.face == "north" else None)
    s.paint("capucha_arriba *_capucha_esquina *_capucha_hombro", lambda p: "15121e" if p.face == "down" else None)
    s.paint("*_capucha_esquina", lambda p: "15121e" if p.face == ("east" if p.left else "west") else None)
    s.paint("capucha_arriba *_capucha_lado *_capucha_esquina", lambda p: SEDA[7] if p.face == "north" and (p.i + p.j) % 3 else None)
    y, Y, o, O = luz("ffe020"), luz("fff8a0"), luz("ff8a18"), luz("ffc870")
    s.draw("head", "north", 2, 5, ["yyyyy", "yYYyy", "yyyyy"], {"y": y, "Y": Y})
    s.draw("head", "north", 9, 5, ["ooooo", "ooOOo", "ooooo"], {"o": o, "O": O})
    # La costura de oro, del cuello a los pies
    hilo = lambda p: ORO[3 + (p.j % 3 == 0)]
    s.paint("cuello tunica hombros campana_*", lambda p: hilo(p) if p.face == "north" and abs(p.x) < 0.5 else None)
    s.paint("*_frente_*", lambda p: hilo(p) if p.face == "north" and (p.i == 0 if p.name[0] == "l" else p.i == p.w - 1) else None)
    s.paint("cuello *_cuello_lado", lambda p: SEDA[8] if p.j == 0 and p.face not in ("up", "down") and abs(p.x) > 0.5 else None)
    # El ojo
    g = luz("ffc838")
    s.paint("rayos ojo iris", "")
    s.draw("rayos", "north", 0, 0, RAYOS, {"g": ORO[4]})
    s.paint("rayos", lambda p: g if p.c and p.face == "north" and azar(6, p.i, p.j) > 0.55 else None)
    s.draw("ojo", "north", 0, 0, OJO, {"g": ORO[3], "w": "fbf6ea"})
    s.paint("ojo", lambda p: ORO[2] if p.face in ("up", "down") and 4 < p.i < p.w - 5 else None)
    s.draw("iris", "north", 0, 0, IRIS, {"o": luz("e07810"), "y": luz("ffb030"), "k": "160a04", "K": luz("fff0b0")})
    s.paint("*_hombrera", liso(ORO, 0.6, 0.15))
    s.paint("*_cordon_*", lambda p: ORO[(5 if p.i == 0 else 3) - (p.j % 3 == 0)])
    s.paint("*_cordon_?_punta", lambda p: ORO[5 if p.i == 0 and p.j == 1 else 2 if p.j == 0 else 4])
    # Las manos, de fuego una y de sol la otra: la luz se va apagando hacia la muñeca
    for lado, rampa in (("right", FUEGO), ("left", SOL)):
        s.paint(f"{lado}_palma {lado}_dedo_* {lado}_pulgar", lambda p, r=rampa: (luz if azar(8, p.name, p.face, p.i, p.j) > 0.25 else str)(_hex(tono(r, 0.56 + LIGHT[p.face] * 0.8 + (0.18 if "dedo" in p.name and p.j >= p.h - 3 else 0)))))
        s.paint(f"{lado}_arm", lambda p, r=rampa: tono(r, 0.5 + LIGHT[p.face]) if p.y < 13.6 else None)
    s.paint("*_manga", lambda p: "3a3450" if p.face == "down" else None)
    s.paint("*_bolsa_*", lambda p: mezcla(seda(p), "6c6494", 0.3) if p.face == ("west" if not p.left else "east") else None)
    s.paint("*_manga *_bolsa_3", lambda p: ORO[4] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    # Por debajo está hueca, y el bajo acaba a picos
    pico = (0, 0, 1, 2, 3, 2, 1, 0)
    s.paint("campana_4", lambda p: "" if p.face == "down" or p.face != "up" and p.h - 1 - p.j < pico[(p.i + 5) // 2 % 8] and abs(p.x) > 0.5 else None)
    s.paint("*_frente_3 *_lado_3 detras_3", lambda p: "" if p.face in ("down",) or p.face != "up" and p.h - 1 - p.j < pico[(p.i + (3 if p.face in ("south", "west") else 0)) // 2 % 8] else None)
    s.paint("*_frente_3 *_lado_3 detras_3", lambda p: SEDA[2] if p.face not in ("up", "down") and p.h - 1 - p.j == pico[(p.i + (3 if p.face in ("south", "west") else 0)) // 2 % 8] else None)


def _hex(c):
    return c if isinstance(c, str) else "%02x%02x%02x" % tuple(c[:3])


def carita(s):
    s.paint("head", lambda p: VACIO if p.face == "north" else SEDA[6] if p.face != "down" else VACIO)
    s.draw("head", "north", 1, 3, ["yy..oo", "Yy..oO"], {"y": "ffe020", "Y": "fff8a0", "o": "ff8a18", "O": "ffc870"})
    s.draw("head", "north", 0, 6, ["wwwggwww", "wwwggwww"], {"w": SEDA[7], "g": ORO[3]})
