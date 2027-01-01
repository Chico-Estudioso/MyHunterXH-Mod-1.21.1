from piel import LIGHT, azar, liso, luz, tono, tonos
from ropa import MORENA, brazo, cara, carne, tiras, torso
from serie import CUERO, ORO, pelo

RAYO = tonos("b06c08", "e8a010", "ffd028", "fff088", n=7)
CASTAÑO = tonos("2a160a", "44260f", "643a18", n=6)
TIRA = tonos("2a140a", "44220f", "6a3418", "8e4c24", n=6)
CHISPA = ["..yyy.", ".yyy..", ".yy...", "yyyyy.", "..yyy.", "..yy..", ".yy...", ".y....", "y....."]


def pinta(s):
    piel = carne(MORENA, 0.62)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0.5 and p.y < 28.6 else CASTAÑO[3])
    castaño = pelo(CASTAÑO, 5, 0.55, liso=0.6)
    s.paint("pelo_* *_pelo_*", lambda p: RAYO[3] if azar(6, p.face, p.i // 3) > 0.66 and p.name != "pelo_frente" else castaño(p))
    # Cada relámpago, con un canto claro y otro en sombra; las puntas brillan un poco
    s.paint("rayo_* *_rayo_* *_mecha oro_*", lambda p: tono(RAYO, 0.62 + LIGHT[p.face] + (0.25 if p.j < 2 else -0.12 if p.j >= p.h - 2 else 0) + 0.12 * (azar(8, p.name, p.face, p.i // 2, p.j // 2) - 0.5)))
    s.paint("rayo_?_5 rayo_?_4 *_rayo_?_4", lambda p: luz(RAYO[6]) if p.name.endswith("5") or "_rayo" in p.name else luz(RAYO[5]) if p.j < 2 else None)
    s.paint("frente_rayo", "")
    s.draw("frente_rayo", "north", 0, 0, ["..yyyy", ".yyy..", "yyyyy.", "..yy..", ".yy...", ".y...."], {"y": RAYO[5]})
    k = {"k": "24120a", "w": "ffffff", "b": "1c86e0", "B": "0c3c84", "r": "e02420", "R": "7c0c10", "a": MORENA[3], "s": "8a5834", "S": "a06c44", "t": "f6f2ea", "m": "5a2a1a"}
    cara(s, ["kkkk........kkkk",
             ".kkkkk....kkkkk.",
             "...kkk....kkk...",
             "..wwbbw..wrrww..",
             "..wwBbw..wRrww..",
             "..aaaa....aaaa..",
             ".......aa.......",
             "S..............S",
             "sS.m........m.Ss",
             "ssSmttttttttmSss",
             "sssSmttttttmSsss"], k, 5)
    torso(s, MORENA, 0.8)
    s.paint("body", lambda p: MORENA[1] if p.face == "north" and p.j == 8 and p.i in (3, 12) else None)
    brazo(s, "*_arm *_leg", MORENA)
    s.paint("cinturon", liso(CUERO, 0.38, 0.1))
    s.paint("cinturon", lambda p: ORO[3] if p.face not in ("up", "down") and p.j in (0, p.h - 1) and p.i % 4 == 0 else CUERO[1] if p.face not in ("up", "down") and p.j in (1, p.h - 2) else None)
    s.paint("hebilla_rayo", "")
    s.draw("hebilla_rayo", "north", 1, 0, CHISPA, {"y": ORO[4]})
    s.draw("hebilla_rayo", "north", 1, 0, ["..y...", ".y....", ".y....", "y.....", "..y..."], {"y": ORO[5]})
    tiras(s, "*_frente_* *_lado_* detras_*", TIRA, ORO)
    s.paint("pantalon *_pernera", liso(CASTAÑO, 0.4, 0.1))
    s.paint("*_leg", lambda p: CASTAÑO[2] if p.y > 7.4 else None)
    s.paint("*_pie", piel)
    s.paint("*_pie", lambda p: MORENA[2] if p.face == "north" and p.i % 2 == 1 or p.face == "up" and p.j == p.h - 1 and p.i % 2 == 1 else None)
    # Polvo en los pies: lleva todo el día detrás de ti
    s.paint("*_pie *_leg", lambda p: "b89468" if p.y < 2.2 and azar(5, p.name, p.face, p.i, p.j) > 0.62 + 0.14 * p.y else None)


def carita(s):
    s.draw("head", "north", 0, 2, ["kk....kk", ".kk..kk.", ".wb..rw.", "...aa...", "stttttts", "ssmmmmss"], {"k": "24120a", "w": "ffffff", "b": "1c86e0", "r": "e02420", "a": MORENA[3], "s": "8a5834", "t": "f6f2ea", "m": "5a2a1a"})
