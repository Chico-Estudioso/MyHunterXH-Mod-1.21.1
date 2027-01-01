from piel import LIGHT, azar, liso, tela, tono, tonos
from ropa import CLARA, bota, brazo, cara, carne, cinturon, guante
from serie import BLANCO, CUERO, NEGRO, ORO, pelo

RUBIO = tonos("8a5a18", "b87c24", "dca23c", "f4c860", "ffe69a", n=7)
VESTIDO = tonos("0a2a30", "103c42", "185056", "24686c", n=7)
AGUA = tonos("0c6a6a", "17938e", "35bcb2", "7ae4d8", n=6)
BOTA = tonos("4a2814", "74441f", "9c6232", "c08448", n=6)
SOL = [".......y.......",
       "..y....y....y..",
       "...y...y...y...",
       "y...y.....y...y",
       ".y....yyy....y.",
       "..y..y...y..y..",
       ".....y.y.y.....",
       "yyyyyyyyyyyyyyy"]


def pinta(s):
    piel = carne(CLARA, 0.66)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < -1 and p.y < 28 else RUBIO[3])
    s.paint("*rizo_* pelo_* *_pelo_*", pelo(RUBIO, 5, 0.6, liso=0.4))
    # Cada rizo, con su onda: una banda clara y otra oscura
    s.paint("*rizo_*", lambda p: None if p.face in ("up", "down") else RUBIO[2] if (p.j + (p.i % 6 in (2, 3))) % 5 == 4 else RUBIO[5] if (p.j + (p.i % 6 in (2, 3))) % 5 == 1 and p.i % 3 else None)
    k = {"k": "2a1508", "w": "ffffff", "b": "7a4a1c", "B": "4a2a10", "c": "b87c34", "r": "f0a090", "R": "f8b8a4", "m": "7a2020", "M": "b8403c", "n": CLARA[3]}
    cara(s, ["................",
             "..ccc......ccc..",
             ".c...c....c...c.",
             "................",
             "k.kkkk....kkkk.k",
             ".kwbBwk..kwbBwk.",
             "..wbbw....wbbw..",
             "rr.....nn.....rr",
             "RRr...........rR".replace(" ", "."),
             "...mwwwwwwwwm...",
             "....mwwwwwwm....",
             ".....mMMMMm....."], k, 4)
    traje = tela(VESTIDO, 31, 0.45, 0.55, 0.15, 0.06)
    s.paint("body", traje)
    s.paint("body", lambda p: piel(p) if p.face in ("north", "south") and p.y > 24 - (1.3 - 0.06 * p.x * p.x) and abs(p.x) < 3 else VESTIDO[1] if p.face == "north" and p.y > 22.3 and abs(p.x) < 3.4 and p.c[:3] != VESTIDO[0] and p.y > 24 - (1.9 - 0.06 * p.x * p.x) else None)
    s.paint("body", lambda p: BLANCO[4] if p.face == "north" and p.y > 19.4 and abs(abs(p.x) - (p.y - 19.2) * 0.52) < 0.28 else None)
    s.paint("body", lambda p: VESTIDO[1] if p.face == "north" and p.y < 19 and abs(abs(p.x) - 2.25) < 0.26 else None)
    s.paint("colgante", liso(BLANCO, 0.75))
    brazo(s, "*_arm", CLARA)
    s.paint("*_arm", lambda p: piel(p) if p.y < 20.5 else VESTIDO[2])
    s.paint("*_manga", traje)
    s.paint("*_manga", lambda p: VESTIDO[1] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    guante(s, "*_arm", NEGRO, 16)
    s.paint("*_guante", liso(NEGRO, 0.5))
    cinturon(s, CUERO, ORO)
    falda = tela(VESTIDO, 33, 0.9, 0.55, 0.1, 0.0, 1.5, 30)
    s.paint("*_frente_* *_lado_* detras_* enagua", falda)
    s.paint("enagua", lambda p: VESTIDO[1])
    for name, face in (("right_frente_2", "north"), ("left_frente_2", "north"), ("right_lado_2", "east"), ("left_lado_2", "west"), ("detras_2", "south")):
        w, h = s.rect(name, face)[2:4]
        for x in ((w - 15) // 2,) if w < 26 else (w // 2 - 16, w // 2 + 1):
            s.draw(name, face, x, h - 11, SOL, {"y": ORO[4]})
    s.paint("*_frente_2 *_lado_2 detras_2", lambda p: AGUA[2 + (p.i // 2) % 2] if p.face not in ("up", "down") and p.j >= p.h - 2 or p.face == "down" else ORO[3] if p.face not in ("up", "down") and p.j == p.h - 4 else None)
    brazo(s, "*_leg", CLARA)
    s.paint("*_leg", lambda p: AGUA[2 if p.y < 5.6 else 3] if 3 < p.y < 6.2 else None)
    bota(s, BOTA, NEGRO, cordon=ORO[4], vuelta=BOTA)
    s.paint("lazo_*", liso(AGUA, 0.55))
    s.paint("lazo_a lazo_b", lambda p: AGUA[1] if p.face in ("east", "west") and p.j == p.h // 2 and 1 < p.i < p.w - 2 else None)


def carita(s):
    s.draw("head", "north", 0, 3, [".cc..cc.", "k......k", ".kb..bk.", "r.n..n.r", "..wwww..", "...MM..."], {"c": "b87c34", "k": "2a1508", "b": "5a3414", "r": "f0a090", "n": CLARA[5], "w": "ffffff", "M": "b8403c"})
