"""El uniforme de los rasos del Corazón Carmesí: todo morado, los ojos rojos y la sonrisa de dientes. De la insignia del pecho sale una vena encendida que baja por cada brazo."""
from piel import azar, borde, liso, luz, suave, tela, tono, tonos

MORADO = tonos("1f0a3a", "4a1688", "7a2bd0", "a65cf5", n=7)
SOMBRA = tonos("120820", "24103f", "3f1d6c", "5f3496", n=6)
CUERO = tonos("0d0814", "1e1428", "33233f", "54406a", n=6)
ROJO = tonos("4a0714", "8a1024", "c81c34", "f04a55", n=5)
VENDA = tonos("5a1326", "93203a", "c23a4c", "e0707a", n=5)
DIENTE = tonos("8a7480", "c4b4b4", "efe6dc", "fffaf0", n=5)
VENA = luz("ff3148")


def sonrisa(s):
    """Los dientes: una tira que da la vuelta a la cara y sube hacia las orejas."""
    front = s.cubes["risa"]["from"][2]

    def f(p):
        q = abs(p.x) if p.face in ("north", "up", "down") else 4.5 + p.z - front
        if p.face == "south" or p.face in ("up", "down"):
            return CUERO[1]
        line, half = 25.75 + 1.7 * (q / 9.5) ** 2, 1.75 * (1 - (q / 10.5) ** 3)
        d = p.y - line
        if abs(d) > half:
            return CUERO[2 if d > 0 else 1]
        if abs(d) < 0.26:
            return CUERO[0]
        k = p.i if p.face == "north" else int((p.z - front) * 2)
        if (k + (d < 0)) % 3 == 2:
            return DIENTE[0]
        return DIENTE[4 if d > 0.6 else 3 if d > 0 else 2]
    s.paint("risa", f)


def cabeza(s):
    s.paint("head", tela(MORADO, 3, 0.35))
    s.paint("head", lambda p: SOMBRA[1 if p.j in (4, 9) else 0] if 4 <= p.j <= 9 else None, "north")
    eye = {"k": "08030f", "r": luz("c01030"), "R": luz("ff2a40"), "W": luz("ffd0b8")}
    rows = ["rr....", "RRRr..", ".RWRRr", "..RRR."]
    s.draw("head", "north", 1, 5, rows, eye)
    s.draw("head", "north", 9, 5, rows, eye, flip=True)
    hood = tela(MORADO, 5, 0.45, base=0.5)

    def capucha(p):
        if p.face == "down":
            return ""
        if p.face == "north":
            peak = 3 - (abs(p.i - 7.5) < 2)  # acaba en punta sobre la frente
            if p.j > peak and 1 < p.i < 14:
                return ""
            if p.j == peak or p.j > peak and p.i in (1, 14):
                return SOMBRA[1]
        if p.face in ("up", "south") and p.i in (7, 8):
            return SOMBRA[2]  # la costura de en medio
        return hood(p)
    s.paint("hat", capucha)


def corazon(s, x, y):
    """La insignia: un corazón pequeño, encendido."""
    s.draw("jacket", "north", x, y, [".r.r.", "rRrRr", "rRWRr", ".rRr.", "..r.."], {"r": ROJO[1], "R": VENA, "W": luz("ffc8b0")})


def vena(s, names, side):
    """Baja por fuera del brazo haciendo eses, hasta la mano."""
    way = [3, 3, 4, 4, 3, 2, 2, 3, 4, 5, 5, 4, 3, 3, 4, 4]
    s.paint(names, lambda p: VENA if p.j < 16 and p.i == way[p.j] else ROJO[0] if p.j < 16 and p.i == way[p.j] + 1 else None, side)


def cuerpo(s):
    s.paint("body", tela(MORADO, 7, 0.55))
    s.paint("*_arm", tela(MORADO, 9, 0.6))
    s.paint("*_leg", tela(SOMBRA, 11, 0.5, base=0.6))
    vena(s, "right_arm", "east")
    vena(s, "left_arm", "west")
    quilt = liso(CUERO, 0.5)

    def chaleco(p):  # acolchado, con la cremallera roja y las sisas abiertas
        if p.face in ("up", "down"):
            return ""
        if p.y < 14:  # el cinturón
            return CUERO[3 if p.y > 13.5 else 1]
        if p.y < 15 or p.face in ("east", "west") and p.y > 20.5:
            return ""
        if p.face == "north" and p.y > 22 and abs(p.x) < 1 + (p.y - 22) * 0.9:
            return ""  # el escote
        if p.face == "north" and abs(p.x) < 0.5:
            return ROJO[2 if p.j % 2 else 1]
        a, b = (p.i + p.j) % 6, (p.i - p.j) % 6
        return CUERO[1] if a == 0 or b == 0 else CUERO[3] if a == 1 and b == 1 else quilt(p)
    s.paint("jacket", chaleco)
    s.paint("hebilla", liso(ROJO, 0.6))
    s.draw("hebilla", "north", 0, 0, [".k..k.", "kRkkRk", "kRRRRk", "kRWRRk", ".kRRk.", "..kk.."], {"k": ROJO[0], "R": VENA, "W": luz("ffc8b0")})
    s.paint("cuello", tela(SOMBRA, 13, 0.3))


def botas(s):
    s.paint("*_bota", liso(CUERO, 0.55))
    s.paint("*_bota", lambda p: ROJO[2] if p.j == p.h - 1 and p.face in ("north", "east", "west", "south") else None)
    s.paint("*_leg", lambda p: CUERO[3 if p.j == 15 else 2 if p.j % 3 else 1] if p.j >= 15 else None, "north south east west")


def dientes(y, alto=2, ancho=3):
    """Un bajo cortado como una dentadura. Dice si ese punto falta. y: a qué altura acaba."""
    def f(p):
        q = p.x if p.face in ("north", "south") else p.z
        return p.y - y < alto * abs(((q + 50) / ancho) % 1 - 0.5) * 2
    return f
