from piel import LIGHT, aclara, azar, liso, suave, tono, tonos
from ropa import MORENA, brazo, cara, carne, dados, pano, torso
from serie import NEGRO, pelo

NOCHE = tonos("08080c", "16161c", "262630", "3c3c48", n=7)
GRIS = tonos("4c5060", "747a8c", "9ea4b4", "c2c8d4", n=7)
CALZON = tonos("060608", "101014", "1c1c22", "2c2c34", n=7)
VERDE = tonos("0c7a14", "28c030", "70f060", n=5)
TINTA, RELLENO = "7a4c2e", "d0a070"


def pinta(s):
    piel = carne(MORENA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else NOCHE[1])
    s.paint("*_oreja", piel)
    s.paint("pelo_* *_pelo_* onda_* *_onda_*", pelo(NOCHE, 5, 0.55, liso=0.5))
    s.paint("*_ceja", liso(NOCHE, 0.3))
    k = {"w": "fbfbff", "g": "2ec040", "G": "0c5c1c", "l": "1c100a", "a": MORENA[2], "t": "ffffff", "T": "d0d4dc", "m": "5a2018", "s": MORENA[2]}
    cara(s, ["..llll....llll..",
             "..wwgG....Ggww..",
             "...wgG....Ggw...",
             ".......aa.......",
             "..s....aa....s..",
             ".mm..........mm.",
             "..mmmmmmmmmmmm..",
             "..mtTtTttTtTtm..",
             "...mmttttttmm...",
             ".....mmmmmm....."], k, 6)
    torso(s, MORENA, 0.9)
    s.paint("pecho", lambda p: aclara(piel(p), -0.16 if p.face == "north" and (p.j >= p.h - 1 or abs(p.x) < 0.5) else 0.03))
    brazo(s, "*_arm *_leg bruto_* left_palma left_dedo_* left_pulgar", MORENA, 1.2)
    # Los músculos del brazo enorme
    s.paint("bruto_*", lambda p: aclara(piel(p), 0.34 * (suave(p.x / 1.6, p.y / 2.6, p.z / 1.6, 23) - 0.5)) if p.face not in ("up", "down") else None)
    s.paint("left_dedo_* left_pulgar", lambda p: VERDE[2 if p.face in ("north", "up") else 1] if p.j >= p.h - 3 and p.face not in ("up", "south") or p.face == "down" else None)
    # El gris, con las venas moradas
    gris = lambda p: tono(GRIS, 0.5 + LIGHT[p.face] * 0.8 + 0.3 * (suave(p.x / 1.5, p.y / 2, p.z / 1.5, 9) - 0.5))
    vena = lambda p: "6a5c94" if p.face not in ("up", "down") and abs(suave(p.x * 0.9, p.y / 2.2, p.z * 0.9, 17) - 0.5) < 0.035 else None
    s.paint("right_arm right_palma right_dedo_* right_pulgar", gris)
    s.paint("right_arm right_palma", vena)
    s.paint("right_costura", lambda p: piel(p) if p.y > 22.6 else gris(p))
    s.paint("right_costura", lambda p: ("7c1c24" if p.i % 3 else "3a0c10") if p.face not in ("up", "down") and p.j in (3, 4) and (p.j == 3 or p.i % 3 == 0) or p.face not in ("up", "down") and p.j == 2 and p.i % 3 == 0 else None)
    # Los dados: dos grandes en el pecho y los demás repartidos
    dados(s, "pecho", "north", [(0, 1, 2), (9, 1, 2)], TINTA, RELLENO)
    dados(s, "body", "north", [(0, 12, 1), (12, 12, 1)], TINTA, RELLENO)
    dados(s, "body", "south", [(2, 4, 2), (10, 9, 1), (3, 15, 1)], TINTA, RELLENO)
    dados(s, "bruto_hombro", "north", [(1, 3, 1), (8, 1, 1)], TINTA, RELLENO)
    dados(s, "bruto_hombro", "west", [(3, 2, 2)], TINTA, RELLENO)
    dados(s, "bruto_ante", "north", [(4, 2, 1)], TINTA, RELLENO)
    dados(s, "bruto_ante", "west", [(3, 2, 1)], TINTA, RELLENO)
    for leg, x in (("right_leg", 0), ("left_leg", 2)):
        dados(s, leg, "north", [(x, 9, 1), (2 - x, 15, 1)], TINTA, RELLENO)
        dados(s, leg, "south", [(2 - x, 10, 1)], TINTA, RELLENO)
        dados(s, leg, "east" if leg[0] == "r" else "west", [(1, 12, 1)], TINTA, RELLENO)
    corto = pano(CALZON, 31, 0.5, 0.4, 0.1)
    s.paint("cinturilla *_calzon", corto)
    s.paint("cinturilla", lambda p: CALZON[5] if p.face not in ("up", "down") and p.j < 1 else None)
    s.paint("*_leg", lambda p: CALZON[2] if p.y > 8 else None)
    s.paint("body", lambda p: CALZON[2] if p.y < 13 else None)
    s.paint("*_pie", piel)
    s.paint("*_pie", lambda p: MORENA[1] if p.face == "north" and p.i % 2 == 1 or p.face == "up" and p.j == p.h - 1 and p.i % 2 == 1 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["ll....ll", "wg....gw", "...aa...", "m......m", "mtTttTtm"], {"w": "fbfbff", "g": "1c9c30", "l": "16161c", "a": MORENA[2], "t": "ffffff", "T": "d0d4dc", "m": "5a2018"})
