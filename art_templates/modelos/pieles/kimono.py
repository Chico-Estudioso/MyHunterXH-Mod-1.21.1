"""La pintura de D.kimono(), D.kunais() y D.sandalia() (detalles.js): de quien lleve kimono. Lo de cada uno (colores, flores) se pinta después, encima.

    from kimono import kimono, kunais, sandalia, sobre
    kimono(s, MALVA, MORADO, FAJA)            tela, ribete y faja: tres rampas de tonos
    sobre(s, 'right_frente', 2, 3, DIBUJO, TINTA)      un dibujo que baja por un paño aunque sean varios tramos, en píxeles desde su esquina de arriba
"""
from piel import LIGHT, azar, liso, luz, tela, tono, tonos
from serie import METAL

INTERIOR = tonos("a8a2b4", "d8d4e0", "f4f2f8", n=5)
MANGO = tonos("180820", "34124a", "58247a", n=5)


def kimono(s, paño, ribete, faja, cuerda=None, interior=INTERIOR, seed=31):
    k = s.scale
    ropa = tela(paño, seed, 0.55, 0.52, 0.12, 0.05)
    hilo = lambda p: ribete[len(ribete) // 2 + (1 if p.face == "north" else 0)]
    s.paint("cadera *_frente_* *_lado_* detras_*", ropa)
    # El ribete: abajo del todo y por el canto del paño que monta encima
    last = max(int(n.rsplit("_", 1)[1]) for n in s.cubes if n.startswith("detras_"))
    s.paint(f"*_frente_{last} *_lado_{last} detras_{last}", lambda p: hilo(p) if p.j >= p.h - k and p.face not in ("up", "down") or p.face == "down" else None)
    s.paint("left_frente_*", lambda p: hilo(p) if p.face == "north" and p.i < k or p.face == "east" else None)
    if "right_manga" in s.cubes:
        s.paint("*_manga *_bolsa_*", ropa)
        bag = max(int(n.rsplit("_", 1)[1]) for n in s.cubes if n.startswith("right_bolsa_"))
        s.paint(f"*_bolsa_{bag}", lambda p: hilo(p) if p.face == "down" or p.face != "up" and p.j >= p.h - k else None)
        s.paint("*_manga", lambda p: ribete[0] if p.face == "down" else hilo(p) if p.face != "up" and p.j >= p.h - k // 2 - (k == 1) else None)
    # El cuello: el ribete por dentro, que es lo que cruza el pecho
    s.paint("*_solapa cuello", ropa)
    s.paint("right_solapa", lambda p: hilo(p) if p.face in ("north", "south") and p.i >= p.w - k or p.face == "west" else None)
    s.paint("left_solapa", lambda p: hilo(p) if p.face in ("north", "south") and p.i < k or p.face == "east" else None)
    s.paint("cuello", lambda p: hilo(p) if p.face == "up" or p.face != "down" and p.j < k else None)
    # La faja, a tiras, y la cuerda trenzada
    s.paint("faja", lambda p: tono(faja, 0.5 + LIGHT[p.face] + (0.16 if p.j % (2 * k) < 1 else -0.08 if p.j % (2 * k) == 2 * k - 1 else 0) + 0.12 * (azar(seed, p.face, p.i // 2, p.j // k) - 0.5)))
    if "faja_lazo" in s.cubes:
        s.paint("faja_lazo", liso(faja, 0.6))
        s.paint("faja_lazo", lambda p: faja[1] if p.j in (p.h // 2, p.h // 2 - 1) and p.face not in ("up", "down") else None)
    if "faja_cuerda" in s.cubes:
        c = cuerda or paño
        s.paint("faja_cuerda", lambda p: c[len(c) - 2 if (p.i + p.j) % 4 < 2 else len(c) // 2 - 1] if p.face not in ("up", "down") else c[2])


def abanico(s, papel, borde, varilla=MANGO, dibujo=None):
    """D.abanico(): papel por fuera, con su ribete, y la madera de las varillas junto a la mano. dibujo(p): lo que se pinte encima del papel."""
    def f(p):
        k = p.j / p.h
        c = borde[3] if p.j < s.scale or k > 0.55 and k < 0.62 else varilla[2 + (p.i % 2)] if k >= 0.62 else papel[len(papel) // 2 + (int(p.name[-1]) % 2)]
        return (dibujo and k < 0.55 and p.j >= s.scale and dibujo(p)) or c
    s.paint("abanico_*", f)
    s.paint("abanico_*", lambda p: "" if p.face in ("north", "south") and p.j >= p.h * 0.62 and p.w > 2 and p.i in (0, p.w - 1) else None)


def katana(s, puño, vaina=MANGO, guarda=None):
    s.paint("katana_mango", lambda p: puño[3 if (p.i // s.scale + p.j) % 2 else 1])
    s.paint("katana_guarda", liso(guarda or METAL, 0.5))
    s.paint("katana_hoja katana_punta", lambda p: METAL[{"up": 2, "down": 5}.get(p.face, 4 if p.j < p.h / 2 else 5)])
    if "vaina" in s.cubes:
        s.paint("vaina", liso(vaina, 0.5))
        s.paint("vaina", lambda p: vaina[-1] if p.j == p.h - 1 or p.j == 3 * s.scale else None)
        s.paint("vaina_boca", liso(guarda or METAL, 0.45))


def pecho(s, interior=INTERIOR, piel="e8b48c"):
    """Lo que asoma por el escote: la tela de dentro y, en medio, el cuello."""
    k = s.scale
    s.paint("body", lambda p: None if p.face != "north" or p.j >= 4 * k else interior[3] if abs(p.x) >= 1.1 - 0.25 * p.j / k and p.j < 3 * k and abs(p.x) < 3 else piel if p.j < 3 * k - 1 and abs(p.x) < 1.1 - 0.25 * p.j / k else None)


def sobre(s, tira, x, y, rows, ink, face="north", flip=False):
    """Un dibujo sobre un paño de varios tramos: cada uno coge su trozo. Se centra a lo ancho, que no todos miden igual."""
    names = sorted(n for n in s.cubes if n.startswith(tira + "_") and n.rsplit("_", 1)[1].isdigit()) or [tira]
    wide, down = s.rect(names[0], face)[2], 0
    for n in names:
        w, h = s.rect(n, face)[2:4]
        s.draw(n, face, x + (w - wide) // 2, y - down, rows, ink, flip)
        down += h


# Uno de tres de ancho y doce de alto: la anilla, el mango y la hoja. A 32 píxeles por bloque
KUNAI = ["aAa", "A.a", "aaa", ".m.", ".M.", ".m.", ".m.", "gwG", "gwG", "gwG", ".G.", ".g."]


def kunais(s, names, correa=MANGO):
    ink = {"a": METAL[2], "A": METAL[4], "m": MANGO[1], "M": MANGO[3], "g": METAL[1], "G": METAL[3], "w": METAL[5]}
    for n in s.pick(names):
        if n.endswith("_correa"):
            s.paint(n, liso(correa, 0.9))
            continue
        s.paint(n, "")
        for face in ("north", "south", "east", "west"):
            w = s.rect(n, face)[2]
            if w < 4:
                continue  # el canto de la lámina
            paso = 5 if w % 5 < 2 and w >= 10 and w % 4 == 0 and w > 12 else 4
            how = w // paso
            for i in range(how):
                s.draw(n, face, i * paso + (w - how * paso + paso - 3) // 2, 0, KUNAI, ink)


def kunai(s, name):
    s.paint(f"{name}_anilla", lambda p: "" if p.face in ("north", "south") and 0 < p.i < p.w - 1 and 0 < p.j < p.h - 1 else METAL[4 if p.j < 2 else 2])
    s.paint(f"{name}_mango", lambda p: MANGO[3 if p.j % 2 else 1])
    s.paint(f"{name}_hoja {name}_punta", lambda p: METAL[{"east": 5, "west": 1, "up": 4, "down": 1}.get(p.face, 4 if p.i < p.w // 2 else 2)])


def sandalia(s, suela, correa, tabi=INTERIOR):
    k = s.scale
    s.paint("*_suela", liso(suela, 0.55))
    s.paint("*_tabi", liso(tabi, 0.62))
    # Las tiras, en uve, desde el dedo
    s.paint("*_tabi", lambda p: correa[2] if p.face == "up" and p.z < -0.4 and abs(abs(abs(p.x) - 2) - (p.z + 3) * 0.75) < 0.55 else correa[2] if p.face in ("east", "west") and p.j >= p.h - 1 and p.z > -1.6 else None)
