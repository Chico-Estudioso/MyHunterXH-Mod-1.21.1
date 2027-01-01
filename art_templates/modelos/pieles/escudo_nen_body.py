from piel import LIGHT, azar, liso, mezcla, suave, tela, tono, tonos
from ropa import MORENA, brazo, capa, cara, carne, tiras
from serie import CUERO

BRONCE = tonos("5a3a14", "8c6024", "c0903c", "e6be64", "fff0b0", n=7)
VERDE = tonos("042c30", "08484c", "0e6a6c", "1c9090", n=7)
TIRA = tonos("24120a", "3c2214", "583420", "74482e", n=6)
LIENZO = tonos("c8b484", "dcca9c", "eee0b8", n=5)
ARCO = ["2fb878", "1f9ec4", "2a62d8", "5a34b8", "9a2ea8", "d82a6c", "f0563a", "ff9420", "ffc83c"]
DEDOS = [((8, 23), (3, 18)), ((10, 17), (7, 9)), ((13, 16), (13, 6)), ((16, 17), (18.5, 8.5)), ((18.5, 20), (22.5, 13.5))]


def mano(x, y):
    """La mano pintada: la palma, cinco dedos y los goterones. Devuelve el color o nada."""
    def lejos(a, b):
        (x1, y1), (x2, y2) = a, b
        t = max(0, min(1, ((x - x1) * (x2 - x1) + (y - y1) * (y2 - y1)) / ((x2 - x1) ** 2 + (y2 - y1) ** 2)))
        return ((x - x1 - t * (x2 - x1)) ** 2 + (y - y1 - t * (y2 - y1)) ** 2) ** 0.5
    palma = ((x - 13) / 6.3) ** 2 + ((y - 22.5) / 5.4) ** 2 < 1 and abs(y - 20.6 + (x - 13) * 0.16) > 0.45
    gota = any(x == gx and 26 < y < gy for gx, gy in ((9, 31), (13, 34), (14, 29), (17, 31)))
    if not (palma or gota or any(lejos(a, b) < 1.75 for a, b in DEDOS)) or azar(91, x, y) > 0.95:
        return None
    k = (x - 3) / 19 * 8 + (y - 21) * 0.12 * (y > 20) + 1.3 * (azar(92, x // 2, y // 2) - 0.5)
    c = ARCO[max(0, min(8, int(round(k))))]
    return mezcla(c, "ffffff" if azar(93, x, y) > 0.5 else "000000", 0.1)


def pinta(s):
    piel = carne(MORENA)
    s.paint("head", piel)
    k = {"k": "20120a", "w": "f6f2ea", "b": "2c1810", "B": "120806", "a": MORENA[2], "g": "3a2416", "G": "2a180e", "m": "6a3426"}
    cara(s, ["..kkkk....kkkk..",
             "...kkkk..kkkk...",
             "...wwbB..Bbww...",
             "...wwbB..Bbww...",
             "....aaa..aaa....",
             ".......aa.......",
             "....gggggggg....",
             "...ggGggggGgg...",
             "...gg.mmmm.gg...",
             "...ggggGGgggg...",
             "....gggggggg...."], k, 5)
    bronce = lambda p: tono(BRONCE, 0.52 + LIGHT[p.face] * 1.2 + 0.28 * (azar(7, p.name, p.face, p.i // 2, p.j // 2) - 0.5) + (0.2 if p.j == 0 and p.face not in ("up", "down") else -0.2 if p.j == p.h - 1 and p.face not in ("up", "down") else 0))
    s.paint("yelmo_* *_yelmo_* cresta hombrera_* *_greba", bronce)
    # El laurel de la frente
    s.draw("yelmo_frente", "north", 2, 0, ["..l..l....l..l..", ".l.ll.l..l.ll.l.", "l.ll.l.ll.l.ll.l", "...l..l..l..l..."], {"l": BRONCE[6]})
    s.paint("penacho_*", lambda p: tono(VERDE, 0.55 + LIGHT[p.face] + 0.7 * (azar(11, p.name, p.face, p.i, p.j // 3) - 0.5)))
    s.paint("hombrera_*", lambda p: BRONCE[6] if p.face not in ("up", "down") and p.j == p.h - 2 and p.i % 4 == 1 else BRONCE[0] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    peto = tela(TIRA, 21, 0.4, 0.55)
    s.paint("body", lambda p: piel(p) if p.y > 21.6 else peto(p))
    s.paint("body", lambda p: BRONCE[4] if 21.4 < p.y < 22 and p.face not in ("up", "down") or p.y < 21 and p.face in ("north", "south") and p.i % 5 == 2 and p.j % 4 == 2 else None)
    s.paint("*_tirante", liso(TIRA, 0.5))
    s.paint("*_tirante", lambda p: BRONCE[5] if p.face == "north" and p.i in (1, 2) and p.j in (5, 6) else None)
    brazo(s, "*_arm *_leg", MORENA, 1.1)
    s.paint("left_arm", lambda p: TIRA[3 if p.j % 2 else 2] if 20 < p.y < 21 or 17 < p.y < 18 else None)
    s.paint("*_brazal", liso(TIRA, 0.5, 0.15))
    s.paint("*_brazal", lambda p: BRONCE[4] if p.face not in ("up", "down") and p.j in (0, p.h - 1) else None)
    s.paint("cinturon", liso(TIRA, 0.6))
    s.paint("cinturon", lambda p: BRONCE[5] if p.face not in ("up", "down") and p.i % 4 in (1, 2) and p.j in (1, 2) else None)
    tiras(s, "*_frente_* *_lado_* detras_*", TIRA, BRONCE)
    s.paint("*_faldon", tela(VERDE, 25, 0.6, 0.5))
    s.paint("*_faldon", lambda p: BRONCE[3 + p.i % 2] if p.face not in ("up", "down") and p.j >= p.h - 2 else None)
    capa(s, VERDE, VERDE, BRONCE)
    s.paint("*_correa", liso(TIRA, 0.5))
    s.paint("*_suela", liso(TIRA, 0.4))
    # Las tiras de la sandalia, con la piel entre una y otra
    s.paint("*_tabi", lambda p: TIRA[3] if p.face == "up" and p.j % 4 in (1, 2) or p.face not in ("up", "down") and (p.i + p.j) % 4 < 2 else piel(p))
    s.paint("*_leg", lambda p: TIRA[3] if 3 < p.y < 3.6 or 5 < p.y < 5.6 else None)
    # El escudo: lienzo por delante, madera con dos correas por detrás y marco de bronce con sus clavos
    s.paint("escudo", lambda p: tono(LIENZO, 0.6 + 0.5 * (suave(p.i / 4, p.j / 4, 0, 3) - 0.5) + 0.25 * (azar(95, p.i // 2, p.j // 2) - 0.5)) if p.face == "north" else tono(CUERO, 0.35 + (0.12 if p.i // 4 % 2 else 0) - (0.2 if p.i % 4 == 0 else 0)) if p.face == "south" else BRONCE[2])
    s.paint("escudo", lambda p: mano(p.i, p.j) if p.face == "north" else CUERO[0] if p.face == "south" and p.j in (12, 13, 24, 25) else None)
    s.paint("escudo", lambda p: "" if p.face in ("north", "south") and min(p.i, p.w - 1 - p.i) + min(p.j, p.h - 1 - p.j) < 2 else None)
    s.paint("marco_*", bronce)
    s.paint("marco_[1-4]", lambda p: BRONCE[1] if p.face == "north" and (p.i + p.j) % 4 == 0 else None)
    s.paint("marco_[5-8]", lambda p: BRONCE[6] if p.face == "north" and 0 < p.i < 3 and 0 < p.j < 3 else None)


def carita(s):
    s.paint("head", lambda p: BRONCE[3 + (p.i // 2 + p.j // 2) % 2] if p.face != "down" and (p.face != "north" or p.y > 29 or abs(p.x) > 3) else None)
    s.paint("head", lambda p: VERDE[3] if p.face in ("up", "south") and abs(p.x) < 1 else None)
    s.draw("head", "north", 0, 2, ["ooohhooo", "okk..kko", "owb..bwo", "o..aa..o", "oggggggo", "ogmmmmgo"], {"o": BRONCE[3], "h": BRONCE[6], "k": "20120a", "w": "f6f2ea", "b": "2c1810", "a": MORENA[2], "g": "3a2416", "m": "6a3426"})
