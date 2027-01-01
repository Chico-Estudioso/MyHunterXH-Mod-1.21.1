from piel import LIGHT, azar, liso, luz, suave, tela, tono, tonos
from ropa import CLARA, brazo, cara, carne, pano
from serie import BLANCO, METAL, pelo, zapatilla

CASTANO = tonos("30170c", "58301c", "824a2e", "a86a44", n=7)
MARINO = tonos("0c1026", "161c3c", "222a56", "38427a", n=7)
VAQUERO = tonos("1c2c48", "2e4870", "48689a", "7090c0", n=7)
ROJA = tonos("6c0c10", "a81a1c", "d83430", "f86c58", n=7)
VERDE = tonos("0c4a14", "1c8024", "34b83a", "78e860", n=7)
AZUL = tonos("10207c", "1c3cc0", "3060f0", "70a0ff", n=7)
ROJO = tonos("780810", "b81420", "ec2c34", "ff7468", n=7)
# A rayas, en este orden
RAYAS = (ROJO, AZUL)


def pinta(s):
    piel = carne(CLARA, 0.56)
    bicho = lambda p: tono(VERDE, 0.5 + LIGHT[p.face] + 0.2 * (suave(p.x / 1.4, p.y / 1.4, p.z / 1.4, 7) - 0.5))

    def rayas(ancho=2.4, sesgo=0.7, borde=False):
        """Franjas en diagonal: roja, azul y verde. borde=False, sin la verde."""
        def f(p):
            u = (p.y + sesgo * (p.x + p.z)) / ancho
            n, r = int(u // 1), u % 1
            return tono(VERDE, 0.6 + LIGHT[p.face]) if borde and n % 3 == 2 else tono(RAYAS[n % 3 % 2], 0.54 + LIGHT[p.face] + (0.16 if r > 0.75 else 0))
        return f
    mitad = lambda p: piel(p) if p.x > 0 else bicho(p)
    s.paint("head", lambda p: mitad(p) if p.x < 0 or p.face in ("north", "down") or p.face == "east" and p.z < 0.5 and p.y < 24 else CASTANO[2])
    s.paint("oreja", piel)
    s.paint("pelo_* rizo_*", pelo(CASTANO, 5, 0.58, liso=0.3))
    # La mitad de mantis: la frente a rayas y, en la cara, el verde
    s.paint("head", lambda p: rayas(2.6, 1)(p) if p.x < 0 and (p.y > 24.4 or p.face in ("up", "south")) else None)
    s.paint("cresta", rayas(2.6, 1))
    s.paint("cuenca mandibula", bicho)
    s.paint("cuenca", lambda p: VERDE[1] if p.face == "north" and min(p.i, p.w - 1 - p.i, p.j, p.h - 1 - p.j) == 1 else None)
    k = {"k": CASTANO[0], "w": "ffffff", "b": "9a5a28", "B": "3a1c0c", "f": "d8906c", "a": CLARA[3], "m": "8a4438", "v": VERDE[1], "V": VERDE[5]}
    cara(s, ["..kk....",
             "...kkk..",
             "........",
             ".kkkkk..",
             ".wwbbB..",
             ".wwbBB..",
             ".wwbbB..",
             "f.f....a",
             ".f.f.mmmvv",
             "....m.....v"], k, 4)
    # El ojo compuesto: panales de luz
    c1, c2, c3 = luz("18c8e0"), luz("7cf4ff"), luz("0c84b0")
    s.paint("ojo", lambda p: c3 if (p.i + 2 * (p.j // 2 % 2)) % 4 == 0 and p.j % 2 == 0 else c2 if suave(p.x * 0.8, p.y * 0.8, p.z * 0.8, 31) > 0.56 else c1)
    s.paint("ojo", lambda p: "0c2c34" if p.face == "south" else None)
    s.draw("ojo", "north", 1, 1, ["ww", "w."], {"w": luz("ffffff")})
    s.paint("antena_*", lambda p: tono(RAYAS[(ord(p.name[-1]) + (p.j >= p.h // 2)) % 2], 0.58 + LIGHT[p.face]))
    # El cuerpo: por delante se parte en la cremallera
    lana = tela(MARINO, 31, 0.5, 0.55, 0.15, 0.05)
    s.paint("body", lambda p: lana(p) if p.x > 0 else bicho(p))
    s.paint("sudadera capucha_* right_manga", lana)
    s.paint("elastico right_puno", lambda p: MARINO[1 if p.i % 2 else 3] if p.face not in ("up", "down") else MARINO[2])
    s.paint("bolsillo", lambda p: MARINO[1] if p.face == "north" and (p.j == 0 or p.i == p.w - 1) else lana(p))
    s.paint("capucha_cuello", lambda p: MARINO[1] if p.face == "up" or p.face != "down" and p.j == p.h - 1 else None)
    s.paint("cordon", lambda p: BLANCO[3] if p.j >= p.h - 2 else ROJA[4])
    s.paint("cremallera", lambda p: METAL[5 if (p.j + p.i) % 2 else 2] if p.face == "north" else METAL[2])
    s.draw("cremallera", "north", 0, 1, ["ww", "ww", "ww", "gg"], {"w": METAL[5], "g": METAL[1]})
    s.paint("right_arm dedo", piel)
    s.paint("right_arm", lambda p: lana(p) if p.y > 11 else None)
    s.paint("torax", lambda p: (VERDE[1] if p.j % 4 == 3 else None) or bicho(p))
    s.paint("torax", lambda p: rayas(2.4, 0.9)(p) if p.y > 16.4 else None)
    s.paint("vientre", rayas(1.9, 0.12))
    s.paint("vientre_punta", lambda p: VERDE[1] if p.j % 3 == 2 and p.face not in ("up", "down") else bicho(p))
    # Las patas de bicho: las de quien juega, debajo, no se ven
    s.paint("left_arm left_leg", "")
    s.paint("hombro_mantis coxa garra_femur gancho_tibia pata_femur pata_tibia", rayas(2.2, 0.35))
    s.paint("gancho_codo gancho_punta gancho_diente_* pata_rodilla pata_pie pata_dedo_*", bicho)
    s.paint("gancho_diente_* gancho_punta", lambda p: VERDE[6] if p.face == "north" or p.j == p.h - 1 else None)
    s.paint("garra_femur", lambda p: VERDE[5] if p.face == "down" else None)
    # Las alas: franjas, nervios y la punta verde
    largo = lambda p: [5, 2, 1, 0, 0, 0, 1, 2, 4, 7]

    def ala(p):
        if p.face not in ("north", "south"):
            return ""
        i, r = (p.i if p.face == "north" else p.w - 1 - p.i), p.h - 1 - p.j
        q = largo(p)[min(9, i * 10 // p.w)]
        if r < q or p.j < 3 and i < 3 - p.j:
            return ""
        if r < q + 1 or i == p.w // 2 and p.j > 6:
            return VERDE[2]
        if r < 8:
            return tono(VERDE, 0.5 + 0.2 * (azar(4, i, p.j) - 0.5))
        n = (p.j + i) // 6
        return tono(RAYAS[n % 2], 0.5 + (0.14 if (p.j + i) % 6 == 0 else 0) + 0.1 * (azar(5, i, p.j) - 0.5))
    s.paint("ala_grande ala_chica", ala)
    s.paint("ala_raiz", bicho)
    vaquero = pano(VAQUERO, 35, 0.5, 0.5, 0.14)
    s.paint("right_leg", vaquero)
    s.paint("right_vuelta", lambda p: VAQUERO[6 if p.j % 2 else 5] if p.face not in ("up", "down") else VAQUERO[4])
    zapatilla(s, ROJA)


def carita(s):
    # Plano no puede tener garra ni pata de insecto: el brazo y la pierna, a franjas
    f = lambda p: (VERDE[3] if (p.j + p.i) % 3 == 0 else RAYAS[(p.j + p.i) // 3 % 2][4 if p.face == "north" else 3])
    s.paint("left_sleeve left_pants", "")
    s.paint("left_arm left_leg", f)
    s.paint("left_arm", lambda p: VERDE[4] if p.j >= p.h - 3 else None)
    s.paint("left_leg", lambda p: VERDE[4] if p.j >= p.h - 2 else None)
    s.draw("head", "north", 0, 2, ["....rbrb", "kkk.vccc", "wbB.vcCc", "f...vccv", "...mvvvv"], {"k": CASTANO[0], "w": "ffffff", "b": "9a5a28", "B": "3a1c0c", "f": "d8906c", "m": "8a4438", "v": VERDE[3], "c": "18c8e0", "C": "7cf4ff", "r": ROJO[3], "b": AZUL[3]})
    s.draw("head", "north", 0, 4, ["wnB"], {"w": "ffffff", "n": "9a5a28", "B": "3a1c0c"})
