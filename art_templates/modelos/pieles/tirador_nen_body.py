from piel import liso, luz, tela, tonos
from ropa import bota, capa
from serie import METAL, pelo

GRANATE = tonos("5c0438", "850950", "b90e4a", "d8305c", n=7)
AZUL = tonos("3d1b83", "4837c7", "6a5ce8", n=5)
ORO = tonos("d58141", "f5b554", "fff254", "fffa9c", n=6)
PELO = tonos("160c1c", "22122c", "432547", "5c3860", n=6)
NARANJA = tonos("8a4a20", "d58141", "f5b554", n=5)
VENDA = tonos("92919d", "c9ced1", "ffffff", n=5)


def pinta(s):
    s.base("tirador_nen")
    raya = lambda p: ORO[3 + (p.j == 0)] if (p.i + p.j * (1 if p.face != "south" else -1) + 1) % 7 in (4, 5) else AZUL[1 + (p.j < 2)]
    s.paint("cinta", lambda p: AZUL[2] if p.face in ("up", "down") else raya(p))
    s.paint("cinta", lambda p: s.get("head", "up", min(7, p.i), min(7, p.j)) if p.face == "up" else None)
    s.paint("cinta_nudo *_cabo_*", liso(AZUL, 0.6))
    s.paint("*_luna_*", liso(ORO, 0.6))
    s.paint("melena_*", pelo(PELO, 7, 0.5, liso=0.6))
    for n in ("left_gafa", "right_gafa"):
        s.paint(n, liso(METAL, 0.6))
        s.draw(n, "north", 0, 0, ["mTtm", "mDDm", "mmmm"], {"m": METAL[3], "T": "8ce8e0", "t": "3cb0a8", "D": "1c6c7c"}, n[0] == "l")
    s.paint("right_gafa_tubo", lambda p: (luz("9cfff0") if p.i == 0 and p.j == 0 else "2c9c9c") if p.face == "north" else METAL[1])
    capa(s, GRANATE, tonos("3c0424", "5c0438", "850950", n=5), GRANATE)
    s.paint("capa_[0-9] capa_hombros", lambda p: GRANATE[1] if p.face not in ("up", "down", "north") and (p.i % 5 == 2 and p.j % 4 < 3 or p.j % 4 == 3 and p.i % 5 in (2, 3)) else None)
    s.paint("*_venda", lambda p: VENDA[1 + (p.j % 2) * 2 + (p.i % 3 == 0)] if p.face not in ("up", "down") else VENDA[1])
    s.paint("left_venda", lambda p: AZUL[2] if p.face not in ("up", "down") and p.j in (0, 2) else None)
    s.paint("tira_*", liso(VENDA, 0.7))
    s.paint("*_rodillera", lambda p: VENDA[3 - (p.j % 2)])
    bota(s, NARANJA, tonos("3c2014", "5c3420", "7c4a30", n=5), cordon=VENDA[3])
