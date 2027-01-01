"""Lo que comparten los doce de la serie: el pelo, la luz suave y los materiales de sus detalles. Lo de cada uno, en su archivo."""
from piel import LIGHT, aclara, azar, borde, liso, luz, mezcla, rgb, suave, tela, tono, tonos

CUERO = tonos("2c1a10", "5a3820", "8a5c34", "b98650", n=6)
METAL = tonos("3c4048", "7a808c", "b8bec8", "f4f6fa", n=6)
ORO = tonos("6a4210", "b07c20", "e8b840", "fff0a0", n=6)
CAÑA = tonos("5c3e1c", "96692e", "c89a4c", "ecc87c", n=6)
NEGRO = tonos("08080c", "16161e", "2a2a36", "484858", n=6)
BLANCO = tonos("9a9cac", "cdd0da", "f0f2f6", "ffffff", n=6)


def sin_lado(name):
    return name.replace("right_", "").replace("left_", "")


def pelo(rampa, seed=1, base=0.55, punta=0.0, liso=0.4):
    """Mechones a lo largo: cada columna, su tono, y algo más de luz arriba. punta: lo que se aclara (o se oscurece) hacia el final de la pieza."""
    def f(p):
        v = base + LIGHT[p.face] * 0.8
        if p.face in ("up", "down"):
            if "pelo_" in p.name:
                v = base  # el escalón entre un tramo y otro del mechón, sin que se note
            return tono(rampa, v + liso * 0.7 * (azar(seed, sin_lado(p.name), p.i, p.j // 2) - 0.5))
        k = p.j / (p.h - 1 or 1)
        v += liso * (azar(seed, sin_lado(p.name), p.face, p.i, p.j // 4) - 0.5) + 0.1 * (0.5 - k)
        return tono(rampa, v + punta * (k if "punta" not in p.name else 1 - k))
    return f


def vida(s, names, k=0.12, seed=1, fuera=()):
    """Da bulto a lo que ya está pintado, sin cambiar el dibujo: pliegues suaves y sombra donde una parte tapa a otra. fuera: colores que no se tocan."""
    fuera = {rgb(c) for c in fuera}

    def f(p):
        if p.c is None or p.c[:3] in fuera:
            return None
        v = k * 2 * (suave(p.x / 2.3 + p.y * 0.15, p.y / 3.2, p.z / 2.3, seed) - 0.5)
        if p.face in ("north", "south", "east", "west"):
            if p.name == "body" and p.j == 0 and abs(p.x) < 3.9:
                v -= 0.1
            if "leg" in p.name and p.j == 0:
                v -= 0.07
            if ("arm" in p.name or "leg" in p.name) and p.face == ("east" if p.left else "west"):
                v -= 0.1
        return aclara(p.c, v)
    s.paint(names, f)


CUERPO = "body jacket *_arm *_sleeve *_leg *_pants"


def ribete(color, hilo, abajo=1, lados=0, arriba=0):
    """Una tela con el borde de otro color: abajo, a los lados o arriba, en píxeles."""
    def f(p):
        if p.face not in ("up", "down") and (p.j >= p.h - abajo or p.w > 2 and min(p.i, p.w - 1 - p.i) < lados or p.j < arriba):
            return hilo(p) if callable(hilo) else hilo
        return color(p)
    return f


def zapatilla(s, cuerpo, suela=BLANCO, puntera=BLANCO, raya=None, cordon=BLANCO):
    """Las de detalles.js: suela clara con su línea, la raya a los lados y los cordones."""
    s.paint("*_suela", liso(suela, 0.6))
    s.paint("*_zapa", liso(cuerpo, 0.55))
    if raya:
        s.paint("*_zapa", lambda p: raya if p.face in ("east", "west") and (p.i + p.j) % 5 == (1 if p.face == "east" else 2) else None)
    s.paint("*_suela", lambda p: cuerpo[2] if p.face not in ("up", "down") and p.i % 3 == 1 else None, "east west south")
    s.paint("*_puntera", liso(puntera, 0.62))
    s.paint("*_puntera", lambda p: suela[4] if p.j == p.h - 1 and p.face != "up" and (p.face == "north" or abs(p.z) > 4.5) else None, "north east west")
    if "right_lengueta" in s.cubes:
        s.paint("*_lengueta", liso(cuerpo, 0.72))
        s.paint("*_lengueta", lambda p: cordon[4] if p.j % 2 == 0 and 0 < p.i < p.w - 1 else None, "north")


def montura(s, color, cristal=None):
    s.paint("*gafa_*", color)
    if cristal:
        s.paint("*_cristal", cristal)


def eslabones(s, nombres, punta=None):
    s.paint(nombres, lambda p: METAL[4 if p.j % 2 else 1])
    if punta:
        s.paint(punta, liso(METAL, 0.7))
