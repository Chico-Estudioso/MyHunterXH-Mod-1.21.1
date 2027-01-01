from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import borde, liso, luz, tela, tonos


def pinta(s):
    g = viste(s, "ff62b8", ("3a1030", "6e2456", "a84484", "e08ac0"))
    velo = tela(tonos("9a88a8", "cfc0d4", "f0e6f0", "ffffff", n=6), 9, 0.5, base=0.6)
    g.mascara(["gggggggggggggggg", "gwwwwwwwwwwwwwwg", "gwgwgwgAAgwgwgwg", "gwwPwwPwwPwwPwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwwwwwwwwwg", "gwwwwwwsswwwwwwg", "gmwwwwwwwwwwwwmg", "gmmwwwwppwwwwmmg", ".gmmwwwPPwwwmmg.", "..gsmmmmmmmmsg..", "...gggggggggg..."])
    s.paint("venda", g.ropa)
    s.paint("venda", lambda p: ORO[3] if p.j in (0, p.h - 1) else None, "north south east west")
    for x in (3, 11):  # dos lágrimas de luz bajan de la venda
        s.draw("mascara", "north", x, 8, ["A", "A", "a"], {"A": g.luz, "a": g.claro})
    s.paint("mitra mitra_2 mitra_3", liso(MARMOL, 0.55))
    s.paint("mitra mitra_2", lambda p: ORO[3] if p.j in (0, p.h - 1) or p.i in (0, p.w - 1) else g.paño[3] if (p.i + p.j) % 6 == 0 else None, "north south east west")
    s.paint("mitra_3", liso(ORO, 0.7))
    s.paint("ojo", liso(ORO, 0.55))
    s.draw("ojo", "north", 0, 0, ["....gggggg....", "..ggAAAAAAgg..", ".gAAawwwwaAAg.", "gAAawwkkwwaAAg", "gAawwkkkkwwaAg", "gAawwkkkkwwaAg", "gAAawwkkwwaAAg", ".gAAawwwwaAAg.", "..ggAAAAAAgg..", "....gggggg...."], {"g": ORO[2], "A": g.luz, "a": g.claro, "w": luz("fff4fb"), "k": luz("7a1050")})
    for face in ("north", "up", "down", "east", "west", "south"):
        s.paint("ojo", lambda p: "" if p.face == "north" and (abs(p.i - 6.5) / 7.2) ** 2 + (abs(p.j - 4.5) / 5.4) ** 2 > 1.02 else None, face)
    s.paint("ojo", lambda p: "" if abs(p.i - p.w / 2 + 0.5) > p.w * 0.25 else None, "up down")
    s.paint("ojo", lambda p: "" if not 3 <= p.j <= 6 else None, "east west")
    s.paint("hombros", g.ropa)
    s.paint("hombros", lambda p: ORO[3] if p.j == p.h - 1 else ORO[1] if p.j == p.h - 2 else None, "north south east west")
    g.filo("*_velo_* velo_*", velo, abajo=False, lados=False)
    s.paint("*_velo_3 velo_3", lambda p: ORO[3] if p.j == p.h - 1 else g.luz if p.j == p.h - 3 and p.i % 3 == 1 else None, "north south east west")
    s.paint("*_manga", velo)
    s.paint("*_manga", lambda p: NEGRO[1] if p.face == "down" and borde(p) > 0 else ORO[3] if p.face not in ("up", "down") and p.j == p.h - 1 else g.paño[4] if p.face not in ("up", "down") and p.j in (p.h - 3, p.h - 4) else None)
    g.filo("delante_* detras_* *_lado_*", abajo=False)
    s.paint("delante_2 detras_2 *_lado_2", lambda p: ORO[3] if p.j == p.h - 1 else g.luz if p.j == p.h - 3 and p.i % 3 == 1 else None, "north south east west")
    s.paint("delante_1 delante_2", lambda p: MARMOL[4 if p.j % 4 else 2] if 5 < p.i < 10 else ORO[2] if p.i in (5, 10) else None, "north")
    s.paint("*_arm", lambda p: g.claro if 2 < p.i < 5 and 2 < p.j < 5 else g.luz if 1 < p.i < 6 and 1 < p.j < 6 else PIEDRA[1], "down")  # un ojo en cada palma
