"""La pintura de las piezas de calle (detalles.js) y del cuerpo: piel, torso, cara, botas, traje, capa, capucha. Lo de cada uno se pinta después, encima.

    from ropa import bota, cara, carne, cinturon, torso
    s.paint('head *_arm', carne(PIEL))           piel: una rampa de siete tonos
    torso(s, PIEL)                               el pecho al aire, con sus músculos, por delante y por detrás
    cara(s, FILAS, TINTA)                        la cara, a 16 × 16: desde la fila 3, que por encima suele haber pelo
    bota(s, CUERO, SUELA, cordon='d8b060')       D.bota(): con cordones, con puntera de otro color o con hebilla
"""
import math

from piel import LIGHT, aclara, azar, liso, mezcla, suave, tela, tono, tonos
from serie import BLANCO, CUERO, METAL, NEGRO, ORO

CLARA = tonos("a8694a", "d3946c", "efbf98", "fbdcbe", "ffeedb", n=7)
MORENA = tonos("7c4a2c", "a86c44", "cf935f", "e9b582", "f8d2a4", n=7)
OSCURA = tonos("4a2616", "6e3c24", "95563a", "b5714e", "cf8e68", n=7)
VENDA = tonos("8c8272", "bcb29c", "e0d8c2", "f6f0e0", n=6)


def carne(rampa, base=0.56, seed=5):
    """Piel: un tono por cara y manchas muy suaves, que siguen de una pieza a otra."""
    def f(p):
        return tono(rampa, base + {"up": 0.1, "down": -0.3, "south": -0.04}.get(p.face, 0) + 0.22 * (suave(p.x / 2, p.y / 2.4, p.z / 2, seed) - 0.5) + 0.05 * ((p.i // 2 + p.j // 2) % 2))
    return f


def pano(rampa, seed=1, base=0.52, pliegue=0.45, cuadro=0.05):
    """Tela con pliegues y el dibujo de cuadritos de dos píxeles de las skins."""
    f = tela(rampa, seed, pliegue, base, 0.12, 0.05)
    return lambda p: mezcla(f(p), rampa[-1] if (p.i // 2 + p.j // 2) % 2 else rampa[0], cuadro)


PECHO = ["................", "..aaaa....aaaa..", ".....aa..aa.....", ".lll........lll.", ".lllll.aa.lllll.", ".lllll.aa.lllll.", "a.llll.aa.llll.a", "aa.....bb.....aa", ".abbbbb..bbbbba.",
         "..a...lbbl...a..", "..a.lllaalll.a..", "..a.lllaalll.a..", "...aaaabbaaaa...", "..a.lllaalll.a..", "..a.lllaalll.a..", "...aaaabbaaaa...", "..a.lllaalll.a..", "..a..llaall..a..",
         "...a...bb...a...", "...a...aa...a...", "....a......a....", "....a......a....", ".....a....a.....", "......a..a......"]
ESPALDA = ["................", "......aaaa......", "..aaa..aa..aaa..", ".a..la.aa.al..a.", ".a.lla.aa.all.a.", ".a.lla.aa.all.a.", "..aaa..aa..aaa..", ".......aa.......", "..ll...aa...ll..", "..ll...aa...ll..",
           "..l....aa....l..", ".......aa.......", ".a.....aa.....a.", ".a.....aa.....a.", "..a....aa....a..", ".......aa.......", "..ll...aa...ll..", "...l...aa...l...", "......a..a......", ".....a....a....."]


def torso(s, rampa, marca=1.0, filas=24):
    """El pecho al aire. marca: cuánto se notan los músculos."""
    f, w = carne(rampa), s.rect("body", "north")[2]
    s.paint("body", f)
    for face, rows in (("north", PECHO), ("south", ESPALDA)):
        def g(p, rows=rows):
            i = p.i - (w - 16) // 2
            k = rows[p.j][i] if p.j < min(len(rows), filas) and 0 <= i < 16 else "."
            return aclara(f(p), {".": 0, "a": -0.1, "b": -0.2, "l": 0.05}[k] * marca)
        s.paint("body", g, face)


def brazo(s, names, rampa, marca=1.0):
    """Brazos y piernas al aire: el hombro y el músculo con luz, y el pliegue del codo o de la rodilla en sombra."""
    f = carne(rampa)

    def g(p):
        k = p.j / p.h
        v = 0.05 if 0.1 < k < 0.34 and 0.2 < p.i / p.w < 0.8 else -0.1 if 0.4 < k < 0.46 else 0
        return aclara(f(p), v * marca - (0.08 if p.face == ("east" if p.left else "west") else 0)) if p.face not in ("up", "down") else f(p)
    s.paint(names, g)


def cara(s, rows, ink, y=3, face="north"):
    s.draw("head", face, 0, y, rows, ink)


def dedos(s, names, rampa):
    s.paint(names, carne(rampa, 0.6))


def bota(s, cuero, suela=NEGRO, cordon=None, puntera=None, hebilla=None, vuelta=None):
    k = s.scale
    s.paint("*_suela", liso(suela, 0.5))
    s.paint("*_suela", lambda p: suela[1] if p.face not in ("up", "down") and p.j == p.h - 1 and p.i % 3 == 1 else None)
    s.paint("*_empeine", liso(cuero, 0.55, 0.12))
    if "right_cana" in s.cubes:
        s.paint("*_cana", liso(cuero, 0.52, 0.12))
    if "right_vuelta" in s.cubes:
        s.paint("*_vuelta", liso(vuelta or cuero, 0.66))
    if puntera:
        s.paint("*_empeine", lambda p: tono(puntera, 0.55 + LIGHT[p.face]) if p.z < -2.6 else None)
    s.paint("*_empeine", lambda p: cuero[1] if p.face in ("east", "west") and abs(p.z + 2.3) < 0.26 else None)
    if cordon:
        s.paint("*_empeine", lambda p: cordon if p.face == "up" and p.j % 3 == 1 and 0.28 < p.i / p.w < 0.72 else None)
        if "right_cana" in s.cubes:
            s.paint("*_cana", lambda p: cuero[1] if p.face == "north" and 0.28 < p.i / p.w < 0.72 else None)
            s.paint("*_cana", lambda p: cordon if p.face == "north" and p.j % (k + 1) == 0 and 0.25 < p.i / p.w < 0.75 else None)
    if hebilla:
        s.paint("*_empeine", lambda p: hebilla if p.face == "up" and 0.3 < p.i / p.w < 0.7 and p.h * 0.45 < p.j < p.h * 0.75 and (p.i in (round(p.w * 0.3), round(p.w * 0.7) - 1) or p.j in (int(p.h * 0.45) + 1, int(p.h * 0.75))) else None)
    # La pierna que queda dentro, del color de la bota, por si asoma
    top = max(c["from"][1] + c["size"][1] for n, c in s.cubes.items() if n in ("right_cana", "right_empeine", "right_vuelta"))
    s.paint("*_leg", lambda p: cuero[2] if p.y < top - 0.3 else None)


def cinturon(s, cuero=CUERO, hebilla=ORO, agujeros=True):
    s.paint("cinturon", liso(cuero, 0.5))
    if agujeros:
        s.paint("cinturon", lambda p: cuero[0] if p.face == "north" and p.j == p.h // 2 and p.i % 4 == 1 and abs(p.x) > 2 else None)
    if "hebilla" in s.cubes:
        s.paint("hebilla", liso(hebilla, 0.66))
        s.paint("hebilla", lambda p: cuero[1] if p.face == "north" and 0 < p.i < p.w - 1 and 0 < p.j < p.h - 1 and not (p.j == p.h // 2 and p.i > p.w // 2) else None)


def traje(s, pano_, solapa, camisa=BLANCO, corbata=None, boton=ORO, cierre=7, seed=21):
    """La chaqueta cerrada sobre la camisa: el escote en uve, los botones, los bolsillos y las solapas de D.solapas(). cierre: a qué altura se cierra, en unidades desde el cuello."""
    k = s.scale
    f = pano_ if callable(pano_) else pano(pano_, seed)
    s.paint("body *_arm", f)

    def uve(p):
        y = p.j / k
        return camisa[3 if p.i % 4 else 2] if p.face == "north" and y < cierre and abs(p.x) < 3 * (1 - y / cierre) + 0.1 else None
    s.paint("body", uve)
    if "right_lapela" in s.cubes:
        s.paint("*_lapela", liso(solapa, 0.62))
        s.paint("*_lapela", lambda p: solapa[1] if p.face == "north" and p.j == round(p.h * 0.34) and (p.i < p.w // 2) != p.left else None)
    if corbata:
        s.paint("corbata*", liso(corbata, 0.55))
        s.paint("corbata", lambda p: corbata[len(corbata) - 2] if p.face == "north" and (p.i + p.j) % 5 == 0 else "" if p.face in ("north", "south") and p.j == p.h - 1 and p.i in (0, p.w - 1) else None)
    if boton:
        s.paint("body", lambda p: boton[4 if p.i % 2 else 3] if p.face == "north" and abs(p.x + 0.0) < 0.5 and p.j / k >= cierre and int(p.j / k - cierre) % 3 == 0 and p.j % k == 0 else None)


def capa(s, fuera, dentro, borde=None, ancho=1, seed=41):
    """D.capa(): por fuera un color, por dentro otro y, si lleva, el ribete de abajo y de los lados."""
    k, last = s.scale, max(int(n.rsplit("_", 1)[1]) for n in s.cubes if n.startswith("capa_") and n[5:].isdigit())
    f, g = tela(fuera, seed, 0.6, 0.52, 0.1, 0.0), tela(dentro, seed + 1, 0.6, 0.5, 0.1, 0.0)
    s.paint("capa_[0-9]", lambda p: g(p) if p.face == "north" else f(p))
    for n in ("capa_hombros", "capa_cuello"):
        if n in s.cubes:
            s.paint(n, f)
    if borde:
        w = k * ancho
        s.paint("capa_[0-9]", lambda p: borde[2 + (p.i + p.j) % 2] if p.face in ("north", "south") and (min(p.i, p.w - 1 - p.i) < w or p.name.endswith(str(last)) and p.j >= p.h - w) or p.face in ("east", "west") or p.face == "down" and p.name.endswith(str(last)) else None)
        if "capa_hombros" in s.cubes:
            s.paint("capa_hombros", lambda p: borde[2 + (p.i + p.j) % 2] if p.face not in ("up", "down") and p.j >= p.h - k else None)


def capucha(s, tela_, borde, dentro="040406", seed=51):
    f = tela(tela_, seed, 0.5, 0.5, 0.15, 0.06)
    s.paint("capucha_* *_capucha_*", f)
    s.paint("*_capucha_lado", lambda p: dentro if p.face == ("east" if p.left else "west") else None)
    s.paint("capucha_atras", lambda p: dentro if p.face == "north" else None)
    s.paint("*_capucha_esquina", lambda p: dentro if p.face in ("south", "down") or p.face == ("east" if p.left else "west") else None)
    # El canto de delante, que es lo que enmarca la cara
    s.paint("capucha_arriba *_capucha_lado *_capucha_esquina", lambda p: borde[3 + (p.i // 2 + p.j // 2) % 2] if p.face == "north" else None)
    s.paint("capucha_arriba", lambda p: borde[4] if p.face == "up" and p.j < 1 else None)
    s.paint("*_capucha_lado", lambda p: borde[3] if p.face == ("west" if p.left else "east") and p.z < -4.8 else None)


def guante(s, names, cuero, hasta, puno=None):
    """La mano y lo que suba el guante, pintados en el brazo. hasta: la altura a la que acaba."""
    f = liso(cuero, 0.5, 0.15)
    s.paint(names, lambda p: f(p) if p.y < hasta else None)
    if puno:
        s.paint(names, lambda p: puno if hasta - 0.6 < p.y < hasta and p.face not in ("up", "down") else None)


def rota(s, names, filas=3, seed=1, faces="north south east west"):
    """Deja el borde de abajo hecho jirones: cada dos columnas, un largo distinto."""
    s.paint(names, lambda p: "" if p.h - 1 - p.j < int(azar(seed, p.name, p.face, p.i // 2) * (filas + 1)) else None, faces)


def tiras(s, names, cuero, remate, ancho=4, clavo=True, seed=45):
    """Falda de tiras de cuero, de las de gladiador: cada tira con su remate de metal y su clavo. names: los paños de D.falda()."""
    last = max(int(n.rsplit("_", 1)[1]) for n in s.cubes if n.startswith("detras_"))

    def f(p):
        if p.face in ("up", "down"):
            return cuero[1]
        col, i = p.i // ancho, p.i % ancho
        if i == ancho - 1:
            return cuero[0]
        v = cuero[2 + int(azar(seed, p.name.rsplit("_", 1)[0], p.face, col) * 3)]
        if not p.name.endswith(f"_{last}"):
            return v
        up = p.h - 1 - p.j
        return remate[2 + (i == 0)] if up == 0 else remate[4] if clavo and up in (2, 3) and i == 1 else v
    s.paint(names, f)
    s.paint(names, lambda p: "" if p.name.endswith(f"_{last}") and p.face in ("north", "south", "east", "west") and p.i % ancho == ancho - 1 and p.j >= p.h - 4 else None)


def puntas(s, names, desde, hasta=1, seed=1, ancho=2):
    """El pelo liso, cortado en mechones: cada dos columnas acaba a una altura, entre desde y hasta, en partes de la pieza."""
    s.paint(names, lambda p: "" if p.face == "down" or p.j >= p.h * (desde + (hasta - desde) * azar(seed, p.name, p.face, p.i // ancho)) else None, "north south east west down")


def grieta(p, ancho=3.2, seed=61):
    """Lo lejos que queda la junta más cercana, en unidades: 0, encima. La piedra está partida en trozos que siguen de una cara a otra."""
    q, out = [p.x / ancho, p.y / ancho, p.z / ancho], []
    cell = [int(v // 1) for v in q]
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                c = (cell[0] + dx, cell[1] + dy, cell[2] + dz)
                out.append(sum((a - b - azar(seed, k, *c)) ** 2 for k, (a, b) in enumerate(zip(q, c))) ** 0.5)
    out.sort()
    return (out[1] - out[0]) * ancho


def lava(roca, fuego, ancho=3.2, seed=61, luz_=0.5):
    """Piedra con lava en las juntas, que brilla. fuego: del rojo al amarillo. luz_: lo gordo de la grieta."""
    from piel import luz

    def f(p):
        g = grieta(p, ancho, seed)
        if g < luz_:
            return luz(fuego[-1 if g < luz_ * 0.45 else -2])
        if g < luz_ * 1.7:
            return fuego[1]
        return tono(roca, 0.45 + LIGHT[p.face] * 1.3 + 0.35 * (azar(seed, p.name, p.face, p.i // 2, p.j // 2) - 0.5))
    return f


def llama(s, names, fuego):
    """De abajo arriba, del amarillo al rojo, y con la punta rota."""
    from piel import luz

    def f(p):
        last = p.name.rsplit("_", 1)[1]
        k = 1 - p.j / p.h + (int(last) - 1) * 0.7 + 0.5 * (azar(p.name, p.face, p.i // 2, p.j // 2) - 0.5)
        if p.face not in ("up", "down") and p.j < 3 * azar(p.name, p.face, p.i // 2):
            return ""
        return luz(fuego[max(0, min(len(fuego) - 1, int((1.25 - k * 0.75) * len(fuego))))])
    s.paint(names, f)


def llamarada(s, names, fuego, alto, gordo=3.0, seed=71):
    """Una llama dibujada en la tela, que sube en eses desde el bajo: amarilla por dentro y roja por fuera. alto: hasta qué altura llega."""
    def f(p):
        if p.face in ("up", "down") or p.y > alto:
            return None
        k, u = p.y / alto, (p.i + 0.5) / s.scale - p.w / s.scale / 2
        lado = -1 if p.left else 1
        d = min(abs(u * lado - 1.1 * math.sin(p.y * 1.1 + 0.6)) / (gordo * (1 - k) ** 0.8 + 0.25), abs(u * lado + 1.4 - 0.7 * math.sin(p.y * 1.5)) / (gordo * 0.8 * max(0.0, 1 - 1.9 * k) + 0.05))
        d += 0.25 * (azar(seed, p.face, p.i, p.j // 2) - 0.5)
        return None if d > 1 else fuego[1] if d > 0.74 else fuego[3] if d > 0.42 else fuego[5]
    s.paint(names, f)


def dados(s, part, face, sitios, tinta, relleno):
    """Dados tatuados. sitios: [(columna, fila, tamaño)]; tamaño: 1, el pequeño, de 6 × 7 píxeles, o 2, el grande, de 9 × 9."""
    for x, y, n in sitios:
        s.draw(part, face, x, y, DADO[n], {"k": tinta, "p": relleno, "P": mezcla(relleno, "ffffff", 0.22), "d": mezcla(tinta, "000000", 0.5)})


DADO = {1: ["..kk..", "kkPPkk", "kPkkPk", "kppkpk", "kdpkdk", "kkpkkk", "..kk.."],
        2: ["....k....", "..kkPkk..", "kkPPdPPkk", "kpkkPkkPk", "kpppkPPdk", "kpdpkPPPk", "kpppkdPPk", "kkppkPPkk", "..kkkkk..", "....k...."]}
