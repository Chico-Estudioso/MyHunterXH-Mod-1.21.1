"""Las plantillas: siete formas de las que sale cualquier objeto. Cada una devuelve una Cosa a medio hacer; en objetos.py se le pone lo suyo.

    placa    fina y con cara: tarjeta, teléfono, carpeta          libro    tapas, lomo y hojas
    disco    redondo a escalones: moneda, brújula                 rollo    papel entre dos palos
    mango    se agarra por abajo: llave, cuchillo                 cuerda   tramos y nudos, cuelga
    bola     ojo, fruta, orbe                                     suelto   Cosa() a secas, con su agarre: portátil, copa, túnica

Cómo se coge lo dice el agarre (AGARRES), que son las posturas de la pestaña Display de Blockbench.
"""
from taller import Cosa


def pose(rot, at, size):
    return {"rotation": list(rot), "translation": list(at), "scale": [size] * 3 if isinstance(size, (int, float)) else list(size)}


def grip(third, first, ground=0.5, fixed=1.0, face=180):
    """third y first: (giro, sitio, tamaño) con la mano derecha. La izquierda la saca Minecraft al revés."""
    return {"thirdperson_righthand": pose(*third), "firstperson_righthand": pose(*first), "ground": pose((0, 0, 0), (0, 3, 0), ground), "fixed": pose((0, face, 0), (0, 0, 0), fixed), "head": pose((0, 180, 0), (0, 13, 7), 1)}


AGARRES = {
    # Se mira: la cara hacia quien lo lleva.
    "leer": grip(((62, 0, 0), (0, 3.4, 1.2), 0.55), ((-14, -20, 4), (-1.2, 4.2, 0.6), 0.52)),
    # Va tumbado en la palma, y se ve por encima.
    "palma": grip(((82, 0, 0), (0, 2.6, 1.0), 0.55), ((14, -24, 0), (-1.6, 3.4, 0.4), 0.52)),
    # Se empuña: lo de arriba apunta hacia delante.
    "empuñar": grip(((18, 90, 0), (0, 4.6, 1.2), 0.80), ((-22, -72, 8), (0.6, 4.4, -0.4), 0.68)),
    # De pie sobre la mano.
    "copa": grip(((75, 0, 0), (0, 2.4, 2.6), 0.55), ((4, -20, 0), (-1.4, 4.6, 0.4), 0.55)),
    # Cuelga de los dedos.
    "colgar": grip(((90, 0, 0), (0, -1.4, 0.6), 0.70), ((0, -24, 6), (-1.2, 3.0, 0.6), 0.62)),
}


def held(o, how, **change):
    o.display = {k: dict(v) for k, v in AGARRES[how].items()}
    for k, v in change.items():
        o.display[{"first": "firstperson_righthand", "third": "thirdperson_righthand"}.get(k, k)] = pose(*v)
    return o


def placa(name, w, h, d, mat, how="leer", round_=0.0, **k):
    """Una losa. round_: lo que se le come a las esquinas."""
    o = held(Cosa(name, **k), how)
    if round_:
        o.box("cuerpo", (0, 0, 0), (w, h - 2 * round_, d), mat)
        o.box("cantos", (0, 0, 0), (w - 2 * round_, h, d - 0.12), mat, hide="east west")
    else:
        o.box("cuerpo", (0, 0, 0), (w, h, d), mat)
    return o


def libro(name, w, h, d, mat, how="leer", pages="paper", corners=None, bands=None, **k):
    """Tapas, lomo a la izquierda y hojas metidas. corners: material de las esquinas; bands: el de los nervios del lomo."""
    o = held(Cosa(name, **k), how)
    z = d / 2 - 0.35
    o.box("tapa", (0, 0, z), (w, h, 0.7), mat)
    o.box("contra", (0, 0, -z), (w, h, 0.7), mat)
    o.box("lomo", (-w / 2 + 0.3, 0, 0), (0.9, h, d - 0.1), mat, tone=-0.4, hide="east")
    o.box("lomo_curvo", (-w / 2 - 0.3, 0, 0), (0.6, h - 0.5, d - 1.3), mat, tone=-0.1, hide="east")
    o.box("hojas", (0.1, 0, 0), (w - 0.9, h - 0.9, d - 1.4), pages, hide="west south north")
    for f in ("east", "up", "down"):
        o.draw("hojas", f, lambda px, f=f: leaves(px, f))
    if bands:
        for n, y in enumerate((h * 0.32, 0, -h * 0.32)):
            o.box(f"nervio_{n}", (-w / 2 + 0.1, y, 0), (1.7, 0.8, d + 0.3), bands, hide="east")
    if corners:
        for n, (x, y) in enumerate(((1, 1), (1, -1), (-1, 1), (-1, -1))):
            o.box(f"esquina_{n}", (x * (w / 2 - 0.9), y * (h / 2 - 0.9), 0), (2.2, 2.2, d + 0.3), corners, tone=0.2)
    return o


def leaves(px, face):
    """El canto de las hojas: una raya más oscura cada dos."""
    if face == "east":
        px[:, ::2, :3] = (px[:, ::2, :3] * 0.80).astype("uint8")
    else:
        px[::2, :, :3] = (px[::2, :, :3] * 0.80).astype("uint8")


def redondo(o, name, r, thick, mat, at=(0, 0, 0), rot=None, around=None, **k):
    """Un disco a escalones, como los dibujaría Minecraft. Cada capa, un pelo más fina que la otra: si no, parpadean."""
    for n, (a, b) in enumerate(((1, 0.42), (0.88, 0.68), (0.68, 0.88), (0.42, 1))):
        o.box(f"{name}_{n}", at, (2 * r * a, 2 * r * b, thick - 0.05 * n), mat, rot=rot, around=around or at, **k)
    return o


def aro(o, name, r, wide, thick, mat, at=(0, 0, 0), turn=0, **k):
    """Un aro de ocho tramos. turn=22.5: girado medio tramo, para que dos aros no salgan calcados."""
    long = 0.828 * r + 0.1
    for n, (x, y) in enumerate(((0, 1), (1, 0), (0, -1), (-1, 0))):
        spot, size = (at[0] + x * (r - wide / 2), at[1] + y * (r - wide / 2), at[2]), (long, wide) if y else (wide, long)
        o.box(f"{name}_{n}", spot, (*size, thick), mat, rot=("z", turn) if turn else None, around=at, **k)
        o.box(f"{name}_{n}b", spot, (*size, thick - 0.08), mat, rot=("z", -turn if turn else 45), around=at, **k)
    return o


def disco(name, r, thick, mat, how="leer", rim=None, **k):
    o = held(Cosa(name, **k), how)
    redondo(o, "disco", r - 0.3, thick, mat)
    return aro(o, "aro", r, 1.2, thick + 0.8, rim or mat)


def rollo(name, w, h, mat, wood, how="leer", **k):
    """Una hoja entre dos palos; el de abajo, más gordo: aún le queda papel."""
    o = held(Cosa(name, **k), how)
    o.box("hoja", (0, 0, 0), (w, h, 0.4), mat)
    for n, (y, r) in enumerate(((h / 2 + 0.5, 1.7), (-h / 2 - 0.7, 2.3))):
        o.box(f"rollo_{n}", (0, y, 0), (w + 0.4, r, r), mat, hide="east west")
        o.box(f"rollo_{n}b", (0, y, 0), (w + 0.3, r, r), mat, rot=("x", 45), hide="east west", tone=-0.2)
        for s in (-1, 1):
            o.box(f"tope_{n}{'ab'[s > 0]}", (s * (w / 2 + 0.7), y, 0), (1.0, r + 0.7, r + 0.7), wood)
            o.box(f"pomo_{n}{'ab'[s > 0]}", (s * (w / 2 + 1.6), y, 0), (0.9, 1.0, 1.0), "gold")
    return o


def mango(name, grip_mat, metal, how="empuñar", long=4.8, **k):
    """Puño, guarda y pomo; lo que lleve encima, a partir de y = 0."""
    o = held(Cosa(name, **k), how)
    o.box("puño", (0, -0.9 - long / 2, 0), (1.5, long, 1.4), grip_mat)
    o.box("guarda", (0, -0.4, 0), (4.4, 1.0, 1.8), metal)
    o.box("guarda_b", (0, -0.75, 0), (2.4, 0.9, 2.0), metal, tone=-0.5)
    o.box("pomo", (0, -1.4 - long, 0), (2.0, 1.4, 2.0), metal, rot=("y", 45))
    return o


def cuerda(o, name, points, thick, mat="rope"):
    """Tramos rectos entre puntos (x, y): cada uno, a 0, 45 o 90 grados."""
    import math
    for n, ((ax, ay), (bx, by)) in enumerate(zip(points, points[1:])):
        long, turn = math.hypot(bx - ax, by - ay) + thick * 0.5, round(math.degrees(math.atan2(by - ay, bx - ax)) / 45) * 45 % 180
        mid, flat = ((ax + bx) / 2, (ay + by) / 2, 0), turn in (0, 45, 135)
        o.box(f"{name}_{n}", mid, (long, thick, thick) if flat else (thick, long, thick), mat, rot=("z", {45: 45, 135: -45}[turn]) if turn % 90 else None, tone=0.1 * (n % 2))
    return o


def bola(name, r, mat, how="leer", **k):
    """Una esfera a escalones: siete cajas y ya no parece un dado."""
    o = held(Cosa(name, **k), how)
    a = 2 * r
    o.box("bola", (0, 0, 0), (a * 0.74,) * 3, mat)
    for n, (big, mid) in enumerate(((1.0, 0.48), (0.86, 0.86))):
        for axis in range(3):
            size = [a * mid] * 3
            size[axis] = a * big if n == 0 else a * 0.50
            o.box(f"bola_{'xyz'[axis]}{n}", (0, 0, 0), tuple(size), mat)
    return o


def estrella(o, name, at, unit, d, mat="gold", **k):
    """Una estrella de cinco puntas, a escalones. unit: lo que mide cada escalón; en total, nueve de ancho y nueve de alto."""
    for n, (x, y, w, h) in enumerate(((0, 3.5, 1, 2), (0, 2, 3, 1), (0, 1, 9, 1), (0, 0, 7, 1), (0, -1.5, 5, 2), (-2.3, -3, 2.4, 1), (2.3, -3, 2.4, 1), (-3.0, -4, 1.6, 1), (3.0, -4, 1.6, 1))):
        o.box(f"{name}_{n}", (at[0] + x * unit, at[1] + y * unit, at[2]), (w * unit, h * unit, d - 0.02 * n), mat, **k)
    return o
