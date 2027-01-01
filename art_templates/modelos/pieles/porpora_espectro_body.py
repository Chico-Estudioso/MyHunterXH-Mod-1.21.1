from guardianes import MARMOL, NEGRO, ORO, PIEDRA, viste
from piel import azar, borde, luz, suave, tela, tono, tonos


def pinta(s):
    g = viste(s, "ff3a34", ("1c0e18", "3a1a2a", "5e2c3e", "8a4a58"))
    s.paint("head", NEGRO[0])  # dentro no hay nadie
    # Media máscara: al otro lado, el hueco y una luz
    g.mascara(["", "", "", "", "", "", "", "", "", "", "", "", "", ""])
    edge = [9, 9, 8, 8, 9, 8, 7, 7, 8, 9, 8, 8, 9, 9]
    s.paint("mascara", lambda p: "" if p.i > edge[p.j] else None, "north")
    s.paint("mascara", lambda p: "" if p.x < -0.5 or p.face == "west" else None, "up down west")
    s.paint("mascara", lambda p: NEGRO[0] if p.x > -0.5 else "", "south")
    s.draw("mascara", "north", 0, 0, [".gggggggg", "gwwwwwwwwg", "gwwwwwwwg", "gskkkkswg", "gkkAAkkwwg", "gkAaaAkwg", "gskAAksg", "gwskksmg", "gwwwwwmmg", "gmwwwwwsmg", "gmmwwkkkg", ".gmmwwwwg", "..gsmmmmmg", "...ggggggg"], {"g": ORO[2], "w": MARMOL[4], "m": MARMOL[2], "s": MARMOL[1], "k": NEGRO[0], "A": g.luz, "a": g.claro})
    s.draw("head", "north", 10, 4, ["..r..", ".rAr.", "rAaAr", ".rAr.", "..r.."], {"r": luz("7a1014"), "A": g.luz, "a": g.claro})
    trapo = tela(g.paño, 7, 0.9, base=0.5, ancho=2, largo=7)

    def capucha(p):
        if p.face == "north":
            hole = ((p.i - 9.5) / 8.2) ** 2 + ((p.j - 10.5) / 9.2) ** 2
            if hole < 0.86:
                return ""
            return ORO[3] if hole < 1.08 else trapo(p)
        if p.face == "down":
            return ""
        return trapo(p)
    s.paint("capucha", capucha)
    s.paint("punta hombros", trapo)
    s.paint("hombros", lambda p: ORO[2 + p.i % 2] if p.face not in ("up", "down") and p.j == p.h - 1 else None)

    def jiron(low, deep, end):
        """Tela rota: el bajo, comido en tiras; y agujeros sueltos."""
        def f(p):
            if p.face in ("up", "down") and p.w > 2 and p.h < 3 or p.face == "down":
                return ""
            q = p.x if p.h > 2 and p.face in ("north", "south") else p.z
            strip = azar("tira", p.name[:5], int((q + 40) / 1.5))
            if end(p) and p.y - p.y0 < low + deep * strip:
                return ""
            if end(p) and p.y - p.y0 < low + deep * strip + 0.5:
                return g.paño[0]
            if suave(q / 1.3 + 7, p.y / 1.8, 3, 17) > 0.86:
                return ""
            return trapo(p)
        return f
    s.paint("delante_* *_lado_*", jiron(0, 4, lambda p: p.name.endswith("_2")))
    s.paint("detras_*", jiron(0, 5, lambda p: p.name.endswith("_3")))
    s.paint("*_manga", jiron(0, 4, lambda p: True))
    # De los codos para abajo, pura luz
    s.paint("*_arm", lambda p: g.claro if p.j > 21 else g.luz if p.j > 17 or p.j > 14 and (p.i + p.j) % 2 else None, "north south east west")
    s.paint("*_arm", g.claro, "down")
