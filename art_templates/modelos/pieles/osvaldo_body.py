from piel import LIGHT, aclara, azar, liso, tela, tono, tonos
from ropa import OSCURA, bota, capa, cara, carne, cinturon, guante, pano
from serie import BLANCO, CUERO, NEGRO, ORO, pelo

ROSA = tonos("7c0c44", "c01868", "ee2c88", "ff6cb0", n=7)
AZUL = tonos("14122c", "221f46", "322e62", "484484", n=7)
GRANATE = tonos("3c0820", "640f34", "8c1a46", "b02c58", n=7)
FORRO = tonos("5c0818", "a01028", "d41c38", n=6)
COBRE = tonos("5c1c0c", "98381a", "cc5c2c", "f09050", n=7)
TEAL = tonos("0c5c5c", "1c8c8c", "38bcb8", "7ce4dc", n=7)
CREMA = tonos("b8b08c", "e8e0c0", "fffbe8", n=5)
GREBA = tonos("0e0c10", "1e1a20", "302a32", "463e48", n=7)
VOLUTA = [".oo....oo.", "o..o..o..o", "o.oo..oo.o", "..o.oo.o..", ".o..oo..o.", "o..o..o..o", "oooo..oooo"]


def pinta(s):
    piel = carne(OSCURA, 0.64)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 29 else ROSA[2])
    s.paint("*_oreja", piel)
    s.paint("pelo_* *_pelo_* punta_* *_punta_*", pelo(ROSA, 5, 0.56, 0.16, liso=0.5))
    s.paint("pendiente", lambda p: "" if p.face in ("east", "west") and p.i in (1, 2) and 1 < p.j < p.h - 1 else ORO[4 if p.j < 3 else 3])
    k = {"l": "2c1008", "w": "fbf4e8", "y": "f0a418", "Y": "a04c08", "a": OSCURA[2], "m": "6a2018", "t": "ffffff", "s": "e0a07c"}
    cara(s, ["..........ss....",
             ".lllll...l.sll..",
             "...lll....llsl..",
             "................",
             "..lyYw....wYyl..",
             "..wyYw....wYyw..",
             "................",
             ".......aa.......",
             "................",
             "....m......m....",
             ".....mttttm.....",
             "......mmmm......"], k, 3)
    casaca = pano(AZUL, 31, 0.5, 0.52, 0.12)
    s.paint("body *_arm *_manga cuello *_lapela", casaca)
    s.paint("body", lambda p: piel(p) if p.face == "north" and p.y > 21 + abs(p.x) * 1.5 else None)
    hilo = lambda p: ORO[2 + (p.i + p.j) % 2]
    s.paint("cuello", lambda p: hilo(p) if p.j == 0 and p.face not in ("up", "down") else piel(p) if p.face in ("north", "up") and abs(p.x) < 1.2 else None)
    s.paint("*_lapela", lambda p: hilo(p) if p.face == "north" and (p.j == p.h - 1 or (p.i == 0 if p.left else p.i == p.w - 1)) else None)
    s.paint("*_manga", lambda p: hilo(p) if p.j >= p.h - 1 and p.face not in ("up", "down") else None)
    # Los cuatro botones
    for x in (4, 10):
        for y in (9, 14):
            s.draw("body", "north", x, y, ["yY", "Yo"], {"y": ORO[5] if len(ORO) > 5 else ORO[4], "Y": ORO[3], "o": ORO[1]})
    s.paint("bandolera", liso(CUERO, 0.55))
    s.paint("bandolera", lambda p: ORO[3] if p.face == "north" and p.i in (7, 8, 9) and not (p.i == 8 and p.j == 1) else None)
    cinturon(s, CUERO, ORO)
    s.paint("bolsa", liso(CUERO, 0.5, 0.15))
    s.paint("bolsa_tapa", liso(CUERO, 0.7, 0.1))
    s.paint("bolsa_tapa", lambda p: ORO[4] if p.face == "north" and p.i in (3, 4) and p.j >= 2 else CUERO[1] if p.face == "north" and p.j == p.h - 1 else None)
    falda = tela(AZUL, 33, 0.6, 0.5, 0.1, 0.0)
    s.paint("*_frente_* *_lado_* detras_*", falda)
    s.paint("*_frente_2 *_lado_2 detras_2", lambda p: hilo(p) if p.face not in ("up", "down") and p.j == p.h - 1 else "7068a8" if p.face not in ("up", "down") and VOLUTA[max(0, p.j + 2) % 7][p.i % 10] == "o" and p.j > 0 else None)
    s.paint("*_frente_*", lambda p: hilo(p) if p.face == "north" and (p.i == 0 if p.left else p.i == p.w - 1) else None)
    capa(s, GRANATE, FORRO, None)
    s.paint("capa_[1-3] capa_hombros", lambda p: hilo(p) if p.face in ("north", "south") and p.name != "capa_hombros" and min(p.i, p.w - 1 - p.i) < 1 or p.name == "capa_3" and p.j == p.h - 1 and p.face in ("north", "south") else None)
    s.paint("capa_3", lambda p: ORO[3] if p.face == "south" and 4 <= p.j < 11 and VOLUTA[p.j - 4][p.i % 10] == "o" else None)
    s.paint("capa_hombros", lambda p: GRANATE[1] if p.j == p.h - 1 and p.face not in ("up", "down") else None)
    s.paint("broche*", liso(ORO, 0.6, 0.25))
    s.draw("broche", "north", 1, 1, ["o..o", ".rk.", "...o", "oo.."], {"o": ORO[1], "r": "e03020", "k": "3a1408"})
    # El brazal, a escamas
    s.paint("right_brazal", lambda p: tono(COBRE, 0.55 + LIGHT[p.face] + (-0.3 if (p.j % 3 == 2) or (p.i + 2 * (p.j // 3 % 2)) % 4 == 0 else 0.1 if p.j % 3 == 0 else 0)))
    guante(s, "*_arm", NEGRO, 14.6)
    s.paint("right_arm", lambda p: OSCURA[4] if p.y < 12.9 and p.z < -0.6 else None)
    s.paint("left_arm", lambda p: OSCURA[4] if p.y < 12.9 and p.z < -0.6 else None)
    s.paint("left_puno", liso(CUERO, 0.55))
    s.paint("left_puno", lambda p: hilo(p) if p.face not in ("up", "down") and p.j in (0, p.h - 1) else None)
    s.paint("*_leg", pano(GREBA, 37, 0.5, 0.62, 0.1))
    bota(s, GREBA, NEGRO, vuelta=CUERO)
    s.paint("*_cana *_empeine", lambda p: CUERO[3] if p.face == "north" and abs(abs(p.x) - 2.6) < 0.5 else None)
    s.paint("*_vuelta", lambda p: hilo(p) if p.face not in ("up", "down") and p.j in (0, p.h - 1) else None)
    s.paint("*_hebilla", lambda p: ORO[4] if p.face != "north" or not (p.i in (1, 2) and p.j in (1, 2)) else CUERO[1])
    # El dragón
    bicho = lambda p: tono(TEAL, 0.55 + LIGHT[p.face] + 0.16 * (azar(9, p.name, p.face, p.i // 2, p.j // 2) - 0.5))
    s.paint("dragon_*", bicho)
    s.paint("dragon_cuerpo", lambda p: CREMA[2 if p.j % 2 else 3] if p.face == "north" and 1 <= p.i < p.w - 1 else None)
    s.paint("dragon_hocico", lambda p: ("3a1020" if p.j == 1 and 0 < p.i < p.w - 1 else "ee5c78" if p.j == 2 and 1 < p.i < p.w - 2 else CREMA[3] if p.j > 1 else None) if p.face == "north" else None)
    s.draw("dragon_cabeza", "north", 0, 2, ["wk....kw", "kk....kk", "kw....wk"], {"w": "ffffff", "k": "20204c"})
    s.paint("dragon_cuerno_*", liso(ORO, 0.66))
    s.paint("dragon_aleta_*", lambda p: TEAL[5] if p.face in ("north", "south") and (p.i + p.j) % 2 else None)
    # El ala: los huesos, la membrana y el borde a picos
    largo = [1, 0, 0, 1, 2, 2, 4, 3, 5, 5, 7, 6]
    s.paint("dragon_ala", lambda p: "" if p.face not in ("north", "south") else None)
    s.paint("dragon_ala", lambda p: (lambda i: "" if p.j < largo[i] * 0.5 or p.j > 11 - (i % 4) - i // 3 else TEAL[2] if p.j < largo[i] * 0.5 + 1 or i % 4 == 0 else TEAL[5])(p.i if p.face == "south" else p.w - 1 - p.i), "north south")


def carita(s):
    s.draw("head", "north", 0, 3, ["ll....ls", "yw....wy", "...aa...", ".m....m.", "..mttm.."], {"l": "2c1008", "w": "fbf4e8", "y": "d88410", "a": OSCURA[2], "m": "6a2018", "t": "ffffff", "s": "e0a07c"})
