from piel import LIGHT, azar, liso, luz, mezcla, tela, tono, tonos
from ropa import CLARA, MORENA, bota, cara, carne, pano, traje
from serie import BLANCO, NEGRO, pelo

PIEL = tonos("9a5a38", "c8875c", "e8b088", "f6cca6", "ffe0c4", n=7)
ORO = tonos("5c3608", "94600e", "c98e18", "eeb92c", "ffdc62", "fff4b4", n=8)
BRILLO = tonos("8a6420", "d0a040", "f6dc8c", "fff8dc", n=6)
VERDE = tonos("0c4a20", "15803a", "2cb85a", "66e68c", n=6)
PELO = tonos("08080a", "15161a", "26282e", "3c4048", n=7)
NARANJA = tonos("9a2c06", "d84a0c", "ff6a1c", "ff9a50", n=6)


def abanico(p):
    """Las escamas de la tela: medios círculos montados unos sobre otros, de cinco en cinco."""
    if p.face in ("up", "down"):
        return False
    row = p.j // 4
    return ("..####..", ".#....#.", "#..##..#", "#.#..#.#")[p.j % 4][(p.i + (row % 2) * 4) % 8] == "#"


def pinta(s):
    piel = carne(PIEL)
    s.paint("head", lambda p: piel(p) if p.face in ("north", "down") or p.face in ("east", "west") and p.z < -0.6 and p.y < 28.6 else PELO[3])
    base = pelo(PELO, 7, 0.5, liso=0.35)
    mecha = lambda p: pelo(VERDE, 8, 0.55, liso=0.3)(p)
    s.paint("pelo_* *_pelo_*", base)
    s.paint("pelo_alto", lambda p: mecha(p) if int(abs(p.x) * 2 + 0.5) % 5 in (2, 3) else None)
    s.paint("right_pelo_1* left_pelo_1* pelo_2*", lambda p: mecha(p) if p.i * 3 // max(p.w, 1) == 1 else None)
    s.paint("*_oreja", piel)
    k = {"k": "0c0c10", "w": "fbfff8", "g": "1c9a48", "G": "0c5a28", "a": PIEL[2], "b": PIEL[3], "m": "3a1210", "y": ORO[6], "Y": ORO[7], "o": ORO[4], "d": PIEL[1], "l": PIEL[6]}
    cara(s, ["................",
             "................",
             ".kk..........kk.",
             "..kkkk....kkkk..",
             "...akkk..kkka...",
             "..wwgGk..kGgww..",
             "..awgga..aggwa..",
             ".......bb.......",
             ".......aa...m...",
             "..d.......mYm...",
             "..mmmmmmmYyYm...",
             "...mYyYyYoyom...",
             "....mmoyommm....",
             "......mmm......."], k)
    f = pano(ORO, 21, 0.4, 0.22, 0.04)
    escamas = lambda p: mezcla(f(p), "ffe98c", 0.42) if abanico(p) else f(p)
    traje(s, escamas, BRILLO, BLANCO, NARANJA, None, 9)
    s.paint("chaleco", liso(ORO, 0.45))
    s.paint("chaleco", lambda p: BRILLO[5] if p.face == "north" and p.i in (2, 3) and p.j % 2 == 0 else None)
    s.draw("body", "north", 7, 18, ["yY", "oy"], k)
    s.paint("panuelo", liso(NARANJA, 0.62))
    s.paint("panuelo", lambda p: "" if p.face in ("north", "south") and p.j == 0 and p.i in (0, 3) else None)
    s.paint("*_bolsillo", liso(BRILLO, 0.45))
    s.paint("*_faldon", escamas)
    s.paint("*_faldon", lambda p: ORO[1] if p.face not in ("up", "down") and p.j == p.h - 1 else None)
    s.paint("*_arm", lambda p: piel(p) if p.y < 14.2 else BLANCO[3] if p.y < 15 else None)
    s.paint("*_puno", liso(BLANCO, 0.62))
    s.paint("*_gemelo", liso(ORO, 0.8))
    # El pantalón, del mismo oro, con la raya planchada
    s.paint("*_leg", pano(ORO, 23, 0.46, 0.55, 0.1))
    s.paint("*_leg", lambda p: BRILLO[4] if p.face == "north" and p.i == p.w // 2 else None)
    bota(s, ORO, tonos("3a2206", "5c3a0c", "84581a", n=5), cordon=BRILLO[5])
    s.paint("*_leg", lambda p: ORO[3] if p.y > 2.9 and p.y < 3.6 else None)


def carita(s):
    s.draw("head", "north", 0, 3, ["kk....kk", ".kkaakk.", ".wgaagw.", "...bb...", ".mYyYym.", "..mmmm.."], {"k": "0c0c10", "w": "fbfff8", "g": "1c9a48", "a": PIEL[3], "b": PIEL[2], "m": "3a1210", "y": ORO[5], "Y": ORO[7]})
