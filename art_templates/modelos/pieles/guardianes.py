"""Los Guardianes de Pórpora: piedra de la isla, mármol y oro, y por las grietas la luz de su tipo de Nen. viste() pone lo común; lo de cada uno, en su archivo."""
from piel import azar, borde, liso, luz, rgb, suave, tela, tono, tonos

PIEDRA = tonos("2a2036", "4a3a5c", "675480", "85719e", "a795be", n=8)
MARMOL = tonos("85789a", "b9afc6", "e2dce6", "fbf8f4", n=6)
ORO = tonos("5a3310", "9c641c", "d99f34", "ffdc70", "fff4c0", n=6)
NEGRO = tonos("07040c", "140d1e", "241930", n=3)


class viste:
    def __init__(self, s, acento, paño, grietas=True):
        self.s, self.luz, self.claro = s, luz(acento), luz(tuple(round(v + (255 - v) * 0.6) for v in rgb(acento)))
        self.paño = tonos(*paño, n=7)
        self.ropa = tela(self.paño, 21, 0.6)
        s.paint("head", self.piedra)
        s.paint("body *_arm *_leg", self.talla if grietas else self.piedra)
        if "hat" in s.cubes:
            s.paint("hat", self.capucha)
        s.paint("jacket", self.sobreveste)
        s.paint("gola", self.oro_y_piedra)
        s.paint("*_brazal", liso(ORO, 0.52))
        s.paint("*_brazal", lambda p: self.luz if p.j in (2, 3) and p.i % 5 in (2, 3) else ORO[1] if p.j in (1, 4) else None, "north south east west")
        s.paint("*_bota", liso(MARMOL, 0.5))
        s.paint("*_bota", lambda p: ORO[3] if p.j == 0 else ORO[2] if p.j == p.h - 1 else None, "north south east west")
        s.paint("sello", liso(ORO, 0.6))
        s.draw("sello", "north", 0, 0, ["..gg..", ".gAAg.", "gAaaAg", "gAaaAg", ".gAAg.", "..gg.."], {"g": ORO[1], "A": self.luz, "a": self.claro})

    def piedra(self, p):
        v = 0.5 + {"up": 0.16, "down": -0.3, "south": -0.04}.get(p.face, 0) + 0.5 * (suave(p.x / 2.4, p.y / 2.4, p.z / 2.4, 4) - 0.5)
        if azar("mota", p.name, p.face, p.i, p.j) > 0.955:
            return PIEDRA[7]
        return tono(PIEDRA, v - (0.14 if borde(p) < 1 and p.face not in ("up", "down") else 0))

    def talla(self, p):
        """Piedra tallada: las juntas de la estatua y, de vez en cuando, una grieta por la que se ve la luz."""
        if p.face not in ("up", "down"):
            d = abs(suave(p.x / 3.1 + 9, p.y / 3.6, p.z / 3.1, 8) - 0.5)
            if d < 0.035 and suave(p.x / 5, p.y / 5 + 3, p.z / 5, 12) > 0.5:
                return self.claro if d < 0.01 else self.luz
            if "arm" in p.name and p.j == 11 or "leg" in p.name and p.j == 12:
                return PIEDRA[0]
            if "arm" in p.name and p.j == 12 or "leg" in p.name and p.j == 13:
                return PIEDRA[5]
        return self.piedra(p)

    def capucha(self, p):
        if p.face == "down" or p.face == "north" and p.j > 2 and 1 < p.i < 14:
            return ""
        if p.face == "north" and (p.j == 2 or p.i in (1, 14)):
            return ORO[3 if p.i % 3 else 2]
        if p.face in ("east", "west", "south") and p.j == 15:
            return ORO[2]
        return self.ropa(p)

    def sobreveste(self, p):
        """La túnica corta, con una banda en medio y el cinturón."""
        if p.face in ("up", "down"):
            return ""
        if p.y < 14:
            return ORO[3 if p.y > 13.5 else 1 if p.y < 12.5 else 2]
        if p.face in ("east", "west") and p.y > 21:
            return ""
        if abs(p.x) < 2 and p.face in ("north", "south"):
            if abs(p.x) > 1.5:
                return ORO[3]
            return MARMOL[4 if (p.j + (p.i % 2)) % 4 else 2]
        return self.ropa(p)

    def oro_y_piedra(self, p):
        if p.face in ("up", "down"):
            return PIEDRA[2]
        return ORO[4] if p.j == 0 else ORO[2] if p.j == p.h - 1 else self.luz if p.i % 6 in (2, 3) and p.j == 1 else PIEDRA[3]

    def filo(self, names, color=None, abajo=True, lados=True):
        """Un paño con ribete de oro."""
        color = color or self.ropa

        def f(p):
            if p.face in ("north", "south", "east", "west") and p.w > 2:
                if lados and p.i in (0, p.w - 1) or abajo and p.j >= p.h - 1:
                    return ORO[3 if p.face in ("north", "east") else 2]
                if lados and p.i in (1, p.w - 2):
                    return self.paño[1]
            return color(p)
        self.s.paint(names, f)

    def mascara(self, filas, extra=None):
        """La cara: mármol con un ribete de oro. filas: lo que se dibuja encima, 16 × 14."""
        s = self.s

        def f(p):
            if p.face != "north":
                return ORO[2 if p.face != "up" else 4]
            k = 0.78 - 0.045 * abs(p.i - 7.5) - 0.02 * max(0, p.j - 8) + 0.16 * (suave(p.x / 2, p.y / 2, 0, 31) - 0.5)
            return tono(MARMOL, k)
        s.paint("mascara", f)
        s.draw("mascara", "north", 0, 0, filas, {"k": NEGRO[0], "K": NEGRO[2], "s": MARMOL[1], "m": MARMOL[2], "w": MARMOL[5], "g": ORO[3], "o": ORO[1], "A": self.luz, "a": self.claro, "p": self.paño[3], "P": self.paño[5], **(extra or {})})
