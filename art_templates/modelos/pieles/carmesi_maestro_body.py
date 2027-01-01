from piel import LIGHT, azar, liso, tela, tono, tonos
from ropa import MORENA, bota, cara, carne, pano, traje
from serie import BLANCO, ORO, pelo

GRANA = tonos("3a060a", "640e14", "941a20", "c02c30", n=7)
VINO = tonos("2a0408", "460a10", "66121a", n=6)
CREMA = tonos("9c8c74", "c8b89c", "e8dcc4", "fbf4e4", n=7)
CANA = tonos("9a9aa2", "c4c4ca", "e6e6ea", "ffffff", n=7)
HUESO = tonos("b09464", "dcc698", "f6ead0", n=5)
GARRA = tonos("4a0608", "7c1014", "b02428", "d84c44", n=7)


def pinta(s):
    piel = carne(MORENA, 0.64)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0 else CANA[3])
    canas = pelo(CANA, 5, 0.6, liso=0.5)
    s.paint("pelo_* *_pelo_* *_ceja *_bigote *_bigote_punta perilla", canas)
    s.paint("*_oreja", piel)
    s.paint("*_cuerno_*", lambda p: tono(GARRA, 0.45 + LIGHT[p.face] + 0.2 * (azar(7, p.name, p.face, p.i // 2, p.j // 2) - 0.5) - (0.2 if p.j % 3 == 2 and p.face not in ("up", "down") else 0)) if p.name[-1] in "123" else tono(HUESO, 0.6 + LIGHT[p.face]))
    s.paint("*_cuerno_3", lambda p: HUESO[1] if p.face not in ("up", "down") and p.j < 2 else None)
    k = {"w": "fbf4e4", "y": "e8a81c", "Y": "7a4c08", "l": "4a2818", "a": MORENA[3], "A": MORENA[2], "r": "d8805c", "t": "fbf4e4", "m": "6a2420", "h": CANA[4]}
    cara(s, ["................",
             "....aaaaaaaa....",
             "................",
             "................",
             "..llll....llll..",
             ".lwyYwl..lwYywl.",
             "A..aa......aa..A",
             ".A.....rr.....A.",
             "..r....rr....r..",
             "................",
             "....mttttttm....",
             ".....mttttm....."], k, 2)
    frac = pano(GRANA, 31, 0.5, 0.5, 0.16)
    traje(s, frac, VINO, CREMA, boton=None, cierre=12)
    chaleco = pano(CREMA, 33, 0.3, 0.72, 0.08)
    s.paint("body", lambda p: chaleco(p) if p.face == "north" and abs(p.x) < 3.2 else None)
    s.paint("body", lambda p: ORO[4 if p.j % 2 else 2] if p.face == "north" and -0.5 < p.x < 0.5 and p.j % 4 < 2 and p.j > 9 else None)
    # La cadena del reloj
    s.draw("body", "north", 3, 15, ["y........y", ".y......y.", "..yy..yy..", "....yy...."], {"y": ORO[3]})
    s.paint("chaleco_pico", chaleco)
    s.paint("chaleco_pico", lambda p: "" if p.face in ("north", "south") and p.j > 1 and abs(abs(p.i - 4.5) - 2.5) > 1.6 - (p.j - 2) * 0.6 else None)
    blanco = CREMA[6]
    s.paint("*_frac *_cadera *_cola_*", frac)
    s.paint("*_frac", lambda p: blanco if p.face == "north" and (p.i == 0 if p.left else p.i == p.w - 1) else ORO[4 if p.i % 2 else 3] if p.face == "north" and p.j in (15, 16, 19, 20) and (p.i in (1, 2)) else None)
    s.paint("*_lapela", lambda p: blanco if p.face == "north" and (p.i == 0 if not p.left else p.i == p.w - 1) or p.face == "north" and p.j == p.h - 1 else None)
    s.paint("*_cadera", lambda p: blanco if p.face in ("east", "west") and (p.i == p.w - 1 if p.face == "east" else p.i == 0) else None)
    s.paint("*_cola_*", lambda p: blanco if p.face in ("north", "south") and (p.i == 0 or p.i == p.w - 1) or p.name.endswith("3") and p.face in ("north", "south") and p.j == p.h - 1 else None)
    s.paint("left_lapela", None)
    s.draw("left_frac", "north", 0, 4, ["..w.", ".www", "wwww"], {"w": "ffffff"})
    s.paint("cuello", liso(CREMA, 0.8))
    s.paint("panuelo", tela(VINO, 35, 0.8, 0.8, 0.2, 0.1, 1.2, 9))
    s.paint("panuelo", lambda p: "" if p.face in ("north", "south") and p.j >= p.h - 2 and abs(p.i - 2.5) > 1 + (p.h - 1 - p.j) else None)
    s.paint("broche", liso(ORO, 0.75))
    s.paint("*_puno", liso(CREMA, 0.78))
    s.paint("*_arm", lambda p: ORO[4] if p.face == ("west" if p.left else "east") and p.j in (15, 17) and p.w - 4 < p.i < p.w - 1 else None)
    # La garra, escamada
    s.paint("right_palma right_dedo_* right_pulgar", lambda p: tono(GARRA, 0.5 + LIGHT[p.face] + (0.16 if (p.i + p.j) % 3 == 0 else -0.12 if (p.i + p.j) % 3 == 1 else 0)))
    s.paint("right_arm", lambda p: GARRA[2] if p.y < 13.6 else None)
    s.paint("garra_*", liso(HUESO, 0.7))
    s.paint("left_arm", lambda p: BLANCO[3 + (p.i // 2 + p.j // 2) % 2] if p.y < 13.6 else None)
    s.paint("left_guante", liso(BLANCO, 0.72))
    s.paint("left_guante", lambda p: BLANCO[2] if p.face == "west" and p.i % 2 == 1 else None)
    s.paint("baston", liso(GRANA, 0.45, 0.1))
    s.paint("baston_*", liso(ORO, 0.62))
    s.paint("*_leg *_bajo", pano(CREMA, 37, 0.4, 0.62, 0.12))
    bota(s, GRANA, VINO)
    s.paint("*_empeine", lambda p: CREMA[5] if p.face in ("up", "east", "west") and -2.2 < p.z < -0.4 or p.face == "north" and p.j == 0 else None)


def carita(s):
    s.draw("head", "north", 0, 0, ["..hhhh..", "........", ".hh..hh.", ".wy..yw.", "...rr...", "hhhhhhhh", ".h.mm.h.", "...hh..."], {"h": CANA[5], "w": "fbf4e4", "y": "c88814", "r": "d8805c", "m": "6a2420"})
    s.paint("head", lambda p: GARRA[3] if p.face == "up" and 1.8 < abs(p.x) < 4 and -3.5 < p.z < -0.5 else None)
