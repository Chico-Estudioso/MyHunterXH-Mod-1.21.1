from piel import LIGHT, azar, liso, tela, tono, tonos
from ropa import CLARA, brazo, cara, carne, pano
from serie import METAL, pelo

NEGRO = tonos("0c0b12", "1a1822", "2a2733", "3c3848", n=7)
MORADO = tonos("35106a", "541aa4", "7830d0", "a45cf0", n=7)
GRIS = tonos("1e1c24", "2c2a34", "3e3b48", "545062", n=7)
# El dibujo de la camiseta: una máscara de zorro azul con una bufanda rosa al viento
ZORRO = ["B..........B",
         "BB........BB",
         "BbB......BbB",
         "BbbBBBBBBbbB",
         "BbbcbbbbcbbB",
         "BbWWbbbbWWbB",
         "BbWrbbbbrWbB",
         ".BbbWWWWbbB.",
         "..BWWWWWWB..",
         "RR.BWkkWB.RR",
         ".RRRBWWBRRR.",
         "...RRRRRR...",
         "....RRRR....",
         "..RRR.......",
         ".RR........."]


def pinta(s):
    piel = carne(CLARA, 0.6)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < 0 and p.y < 28 else NEGRO[2] if p.x > 0 else MORADO[2])
    negro, morado = pelo(NEGRO, 5, 0.55, liso=0.5), pelo(MORADO, 6, 0.55, liso=0.5)
    s.paint("pelo_* *_pelo_* *_rizo_* mecha_*", lambda p: negro(p) if p.x > 0.35 else morado(p))
    for n in ("mecha_1", "mecha_2", "mecha_3", "mecha_4"):
        s.paint(n, lambda p: "" if p.face in ("north", "south", "down") and p.j >= p.h - 1 - 3 * azar(4, p.name, p.i // 2) else None)
    k = {"k": "120e18", "w": "ffffff", "m": MORADO[4], "M": MORADO[2], "a": CLARA[3], "b": "8a5a4a"}
    cara(s, ["................",
             ".kkkkk....kkkkk.",
             "..kkkkk..kkkkk..",
             "..wwmmw..wmmww..",
             "..wwMMw..wMMww..",
             "..wwMMw..wMMww..",
             "................",
             ".......aa.......",
             "................",
             "......bbbb......"], k, 5)
    camisa = tela(NEGRO, 31, 0.45, 0.5, 0.15, 0.05)
    s.paint("body", camisa)
    s.paint("body", lambda p: piel(p) if p.face == "north" and p.y > 22.9 + abs(p.x) * 0.55 and abs(p.x) < 2 else None)
    s.draw("body", "north", 2, 4, ZORRO, {"B": "16306c", "b": "2456b4", "c": "4a86e0", "W": "f2f4fa", "r": "e02838", "k": "101018", "R": "ee4c86"})
    brazo(s, "*_arm", CLARA)
    s.paint("*_arm", lambda p: NEGRO[2] if p.y > 18 else None)
    s.paint("*_manga", camisa)
    s.paint("*_manga", lambda p: NEGRO[5] if p.face not in ("up", "down") and p.j in (p.h - 4, p.h - 1) else None)
    faja = tela(MORADO, 33, 0.5, 0.55)
    s.paint("*_muneca cinturon fajin*", faja)
    s.paint("*_muneca cinturon", lambda p: MORADO[1] if p.face not in ("up", "down") and p.j == p.h // 2 else None)
    pantalon = pano(GRIS, 35, 0.5, 0.5, 0.12)
    s.paint("*_leg *_pernera", pantalon)
    s.paint("*_leg", lambda p: piel(p) if p.y < 3.2 else None)
    s.paint("*_tobillo", liso(NEGRO, 0.55))
    s.paint("*_pie", piel)
    s.paint("*_pie", lambda p: CLARA[2] if p.face == "north" and p.i % 2 == 1 or p.face == "up" and p.j == p.h - 1 and p.i % 2 == 1 else None)
    acero = liso(METAL, 0.55)
    s.paint("hoja_*", lambda p: (MORADO[5] if p.face not in ("north", "south") or min(p.i, p.w - 1 - p.i) < 1 and p.w > 2 else METAL[3] if p.i < p.w / 2 else METAL[1]))
    s.paint("hoja_*_3", lambda p: METAL[4] if p.face in ("north", "south") else MORADO[5])
    s.paint("hoja_aro", lambda p: "120e18" if p.face in ("north", "south") and 1 < p.i < 4 and 1 < p.j < 4 else MORADO[4] if p.face in ("north", "south") else MORADO[3])


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....kk", "wm.aa.mw", "wM....Mw", "...aa...", "...bb..."], {"k": "120e18", "w": "ffffff", "m": MORADO[4], "M": MORADO[2], "a": CLARA[3], "b": "8a5a4a"})
