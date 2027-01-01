from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import borde, liso, luz, tela, tonos


def pinta(s):
    g = viste(s, "b455ff", ("241038", "42206a", "6a3aa0", "a070d0"))
    claro = tela(tonos("8a7c98", "c8bccc", "efe8ec", n=5), 5, 0.4)
    rombo = lambda p: ((p.x + 20) / 2 + (p.y + 20) / 3) % 2 < 1  # mitad y mitad, como un bufón
    # Una mitad ríe y la otra llora
    g.mascara(["gggggggggggggggg", "gwwwwwwwwwwwwwwg", "gwwwwPwwwwwwwwwg", "gwwwPPPwwwssswwg", "gwwkkkkkwskkkkwg", "gwkkAaAkwkkAakkg", "gwwkkkkkwwkkkkwg", "gwwwPPPwwwwpwwwg", "gmwwwPwwwwwpwwmg", "gkwwwwwwwwwpwwmg", "gkkwwwwwwwkkkkmg", ".gkkkkkkkkkwwkg.", "..gmkkwwwwwwwg..", "...gggggggggg..."])
    s.paint("hat", lambda p: claro(p) if p.x < 0 and g.capucha(p) not in ("", ORO[2], ORO[3]) else g.capucha(p))
    s.paint("right_cuerno_*", g.ropa)
    s.paint("left_cuerno_*", claro)
    s.paint("*_cascabel", liso(ORO, 0.7))
    s.paint("*_cascabel", lambda p: NEGRO[1] if p.j == 2 else None, "north south east west")
    s.paint("volante", lambda p: ORO[3] if p.face not in ("up", "down") and p.j == p.h - 1 else (g.paño[4] if (p.i // 2) % 2 else MARMOL[5]) if p.face not in ("up", "down") else g.paño[2] if (p.i // 2 + p.j // 2) % 2 else MARMOL[3])
    s.paint("jacket", lambda p: None if p.y < 14 or p.face in ("up", "down", "east", "west") else ORO[3] if p.face == "north" and abs(p.x) < 0.5 and p.j % 4 == 2 else g.ropa(p) if rombo(p) else claro(p))
    s.paint("*_leg", lambda p: None if p.j < 2 or p.j > 17 or p.face in ("up", "down") else g.ropa(p) if p.left else claro(p))
    madera = liso(tonos("3a2210", "6b431e", "a06a30", "d09a50", n=6), 0.55, 0.2)
    s.paint("*_cruz *_vara", madera)
    s.paint("*_cruz *_vara", lambda p: g.luz if p.w > 4 and p.i in (0, p.w - 1) else None)
    s.paint("hilo", g.claro)
    s.paint("muneco", tela(g.paño, 3, 0.3, base=0.7))
    s.paint("muneco", lambda p: ORO[3] if p.j == 2 or p.face == "north" and p.i in (2, 3) and p.j > 2 else None, "north south east west")
    s.paint("muneco_*", liso(MARMOL, 0.6))
    s.draw("muneco_cabeza", "north", 0, 0, ["pppppp", "pwwwwp", "kkwwkk", "kkwwkk", "wPwwPw", "wkkkkw"], {"p": g.paño[3], "w": MARMOL[5], "k": NEGRO[0], "P": g.paño[5]})
    s.paint("muneco_cabeza", g.paño[3], "up south")
    g.filo("faldon_* cola_*", lambda p: g.ropa(p) if p.left else claro(p), abajo=False)
    s.paint("faldon_2 cola_2", lambda p: "" if p.face in ("north", "south") and p.j > p.h - 4 + 4 * abs((p.i / p.w * 2 + 0.5) % 1 - 0.5) * 1.6 else None)
