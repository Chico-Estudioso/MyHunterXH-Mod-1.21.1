from piel import LIGHT, aclara, azar, liso, mezcla, tela, tono, tonos
from ropa import OSCURA, cara, carne
from serie import CUERO, ORO, pelo, ribete

CANAS = tonos("843c60", "c0708f", "e2a2be", "f6d4e2", n=7)
AJADO = tonos("1e1e34", "32324e", "484a6a", "666a8a", n=7)
VINO = tonos("3c1624", "5c2638", "7c3a4e", "9c566a", n=7)
LANA = tonos("6b5212", "94761e", "bc9a34", "dcc060", n=7)
MAPA = tonos("a89468", "d0bc8c", "ece0b8", "fbf4da", n=6)
PARCHE = {"a": tonos("6a4630", "8c6244", n=3), "b": tonos("4c5e46", "6a7e5e", n=3)}


def parche(s, pieza, lado, x, y, w, h, cual):
    """Un remiendo, con sus puntadas claras."""
    s.draw(pieza, lado, x, y, ["".join("." if (i, j) in ((0, 0), (w - 1, h - 1)) else "h" if (i in (0, w - 1) or j in (0, h - 1)) and (i + j) % 2 else "p" for i in range(w)) for j in range(h)], {"p": PARCHE[cual][1], "h": "e4d8b8"})


def pinta(s):
    # Lo de antes, con treinta años de sol: el pelo, la casaca y la capa
    s.como("osvaldo_body", ROSA=CANAS, AZUL=AJADO, GRANATE=VINO)
    piel = carne(OSCURA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face == "north" else None)
    blanco = pelo(CANAS, 5, 0.66, liso=0.5)
    s.paint("*_mechon_* *_bigote *_bigote_punta", blanco)
    k = {"l": CANAS[4], "L": CANAS[2], "o": "2c1008", "y": "b87410", "a": OSCURA[2], "q": OSCURA[1]}
    cara(s, ["...q.qqqqqq.q...",
             "................",
             ".lllll....lllll.",
             "..LLLl....lLLL..",
             "................",
             "q.ooyo....oyoo.q",
             ".q............q.",
             "q..qq.....qq...q",
             ".......aa.......",
             "................",
             "................",
             "................",
             "......qqqq......"], k, 2)
    fieltro = tela(AJADO, 61, 0.5, 0.46, 0.2, 0.05)
    s.paint("sombrero_*", fieltro)
    s.paint("sombrero_ala", lambda p: AJADO[1] if p.face == "down" else AJADO[5] if p.face not in ("up", "down") else None)
    s.paint("sombrero_cinta", liso(ORO, 0.45, 0.2))
    parche(s, "sombrero_copa", "north", 11, 1, 5, 5, "a")
    punto = tela(LANA, 63, 0.6, 0.55, 0.15, 0.06)
    lana = lambda p: aclara(punto(p), -0.14 if (p.i + (p.j % 2)) % 3 == 0 else 0.04)
    s.paint("bufanda bufanda_cabo_*", lana)
    s.paint("bufanda_cabo_3", ribete(lana, LANA[1], abajo=4))
    s.paint("bufanda_cabo_3", lambda p: "" if p.face not in ("up", "down") and p.j >= p.h - 2 and p.i % 2 else None)
    # Remiendos en la casaca, en la falda y en la capa, que ha perdido el bajo
    parche(s, "body", "north", 11, 12, 5, 6, "a")
    parche(s, "left_arm", "north", 1, 3, 5, 5, "b")
    parche(s, "right_frente_1", "north", 1, 0, 5, 5, "b")
    parche(s, "capa_2", "south", 18, 5, 7, 7, "b")
    parche(s, "capa_3", "south", 6, 1, 7, 6, "a")
    s.paint("capa_3", lambda p: "" if p.face not in ("up", "down") and p.h - 1 - p.j < int(azar(7, p.i // 2) * 5) else None)
    papel = liso(MAPA, 0.6, 0.1)
    s.paint("mapa_*", lambda p: (MAPA[1] if (p.i + p.j) % 3 else CUERO[2]) if p.face in ("east", "west") else papel(p))
    s.paint("mapa_*", lambda p: "b04030" if p.face in ("south", "up") and p.i % 9 == 4 and p.j == 1 else None)
    s.paint("*_correa", liso(CUERO, 0.5))
    # El dragón, dormido y algo más pálido
    s.paint("dragon_*", lambda p: p.c and mezcla(p.c, "9cb4b0", 0.28))
    verde = s.get("dragon_cabeza", "north", 3, 1)[:3]
    s.draw("dragon_cabeza", "north", 0, 2, ["vvvvvvvv", "vvvvvvvv", "kkk..kkk"], {"v": verde, "k": "1c3c44"})


def carita(s):
    # El sombrero, en la capa de fuera: copa, cinta y ala
    s.paint("hat", lambda p: AJADO[2] if p.face == "up" or p.j == 0 and p.face != "down" else None if p.face == "down" or p.j > 2 else ORO[2 + p.i % 2] if p.j == 1 else AJADO[5])
    s.draw("head", "north", 0, 3, ["ll....ll", "oy....yo", "...aa...", "bbb..bbb", "b......b"], {"l": CANAS[4], "o": "2c1008", "y": "b87410", "a": OSCURA[2], "b": CANAS[5]})
