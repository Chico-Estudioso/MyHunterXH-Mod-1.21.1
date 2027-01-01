#!/usr/bin/env python3
"""La gente de las tramas de las profesiones: una skin de 64x64 por persona. Desde la raíz del repositorio:

    python3 art_templates/plots/generar.py             # escribe las texturas
    python3 art_templates/plots/generar.py lamina.png  # y además un dibujo de todas, o de las que se digan detrás

El nombre de cada una es el de plot/Cast. Se pueden repintar a mano.
"""
import importlib.util, os, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('buscados', os.path.join(HERE, '..', 'bounty', 'generar.py'))
b = importlib.util.module_from_spec(spec)
spec.loader.exec_module(b)
g, Skin, ramp, SIDES = b.g, b.Skin, b.ramp, b.SIDES
HEAD, HAT, BODY, COAT, ARM, SLEEVE, LEG, SKIRT = b.HEAD, b.HAT, b.BODY, b.COAT, b.ARM, b.SLEEVE, b.LEG, b.SKIRT
BRASS, IRON, SOOT, WHITE, DARK, SHOE, belt = b.BRASS, b.IRON, b.SOOT, b.WHITE, b.DARK, b.SHOE, b.belt
TEXTURES = 'src/main/resources/assets/myhunterxh/textures/entity/personaje'

PALE, TAN, BROWN, DEEP = ramp('9c6b52 b27f63 c69377 d7a88c e5bca2 f0d0ba'), ramp('8a5a3e a06c4b b87f5a cb946c dba882 e8bd9a'), ramp('56362a 6a4535 805643 966853 ac7c66 c1927c'), ramp('3d251c 4d3024 5f3d2e 714b39 845a46 976b55')
GREY = ramp('55565c 6c6d74 85868d 9fa0a6 b9bac0 d3d4d9')


def someone(name, skin, hair, eye, long=False, front=2):
    s = Skin('personaje/' + name)
    s.wrap(HEAD, skin, low=2, high=4)
    s.hair(hair, front, 7 if long else 4, 8 if long else 6)
    s.face(skin, eye, hair[1], (max(0, skin[1][0] - 10), max(0, skin[1][1] - 34), max(0, skin[1][2] - 26)))
    s.wrap(ARM, skin, low=2, high=3)
    return s


# El otro lado. Quien sale en una trama lleva cada brazo y cada pierna con su dibujo (personaje.geo.json), con el reparto de una skin de jugador.
SIDE = {'arm': (ARM, b.g.part(32, 48, 4, 12, 4)), 'sleeve': (SLEEVE, b.g.part(48, 48, 4, 12, 4)), 'leg': (LEG, b.g.part(16, 48, 4, 12, 4)), 'skirt': (SKIRT, b.g.part(0, 48, 4, 12, 4))}


def finish(s):
    """Copia el lado derecho al izquierdo, y encima, lo que vaya en un solo brazo."""
    for right, left in SIDE.values():
        for face in right:
            x, y, w, h = right[face]
            s.im.paste(s.im.crop((x, y, x + w, y + h)), left[face][:2])
    for limb, kind, pal, y0, y1, low, high, hand in getattr(s, 'single', []):
        s.wrap(SIDE[kind][limb == 'left'], pal, y0, y1, low, high, 'd' if hand else '')
    return s


def standing(s, back, k):
    """De pie, con cada brazo y cada pierna suyos. De frente, su derecha queda a la izquierda."""
    out = Image.new('RGBA', (16 * k, 32 * k), (0, 0, 0, 0))
    ends = (1, 0) if back else (0, 1)
    spots = [(HEAD, 4, 0), (HAT, 4, 0), (BODY, 4, 8), (COAT, 4, 8)]
    for kind, y, near, far in (('leg', 20, 4, 8), ('skirt', 20, 4, 8), ('arm', 8, 0, 12), ('sleeve', 8, 0, 12)):
        spots += [(SIDE[kind][ends[0]], near, y), (SIDE[kind][ends[1]], far, y)]
    for box_, px, py in spots:
        x, y, w, h = box_['b' if back else 'f']
        piece = s.im.crop((x, y, x + w, y + h)).resize((w * k, h * k), 0)
        out.paste(piece, (px * k, py * k), piece)
    return out


def wrinkles(s, skin):
    """Los años: ojeras y las arrugas de la boca."""
    for x in (1, 6): s.dot(HEAD['f'], x, 5, skin[1])
    for x in (2, 5): s.dot(HEAD['f'], x, 6, skin[1])


def vesna():
    """Gabardina color vino, trenza gris y una moneda en el cinturón."""
    s = someone('vesna', TAN, GREY, (70, 92, 84), True)
    wrinkles(s, TAN)
    s.dot(HEAD['f'], 6, 3, TAN[4]); s.dot(HEAD['f'], 6, 6, TAN[0])                       # una cicatriz le parte la ceja
    coat = ramp('3a1019 501624 691f30 852c3f a03f51 bb5a69')
    s.wrap(BODY, coat, low=2, high=4); s.wrap(ARM, coat, 0, 10, 2, 4); s.wrap(ARM, coat, 9, 10, 0, 1, '')
    for y in range(4):
        for x in range(3 + y // 3, 5): s.dot(BODY['f'], x, y, WHITE[2 + (x + y) % 2])
    for y in range(4, 12): s.dot(BODY['f'], 4, y, coat[0])
    for y in range(5): s.dot(BODY['f'], 2 + y // 3, y, coat[5]); s.dot(BODY['f'], 5, y, coat[5])
    belt(s, 7, SHOE, BRASS[5])
    s.dot(BODY['f'], 6, 8, BRASS[5]); s.dot(BODY['f'], 6, 9, BRASS[3])                   # la moneda
    s.wrap(COAT, coat, 0, 2, 3, 5, '')
    s.wrap(SKIRT, coat, 0, 10, 1, 3, '')
    for y in range(10): s.dot(SKIRT['f'], 0, y, coat[0])
    s.wrap(LEG, DARK, 0, 7, 1, 3); s.wrap(LEG, SHOE, 7, 12, 1, 3, 'd')
    s.fill(HAT['b'], GREY, 3, 4, 5, 8, 1, 4)                                             # la trenza, hasta media espalda
    for y in range(7): s.dot(COAT['b'], 3, y, GREY[4 if y % 2 else 2]); s.dot(COAT['b'], 4, y, GREY[2 if y % 2 else 4])
    s.dot(COAT['b'], 3, 7, coat[5]); s.dot(COAT['b'], 4, 7, coat[5])
    for x in range(8): s.dot(HAT['t'], x, 4, GREY[1] if x in (3, 4) else GREY[3])
    return s


def elio():
    """Rebeca de punto, gafas y tinta en los dedos."""
    s = someone('elio', PALE, ramp('8d8a84 a5a29b bcb9b2 d0cec7 e2e0da f0efea'), (74, 88, 110), front=1)
    wrinkles(s, PALE)
    s.fill(HEAD['t'], PALE, 2, 2, 6, 7, 3, 5)                                             # la coronilla, ya sin pelo
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, (208, 206, 199))
    glass = (46, 40, 38)
    for x in range(8): s.dot(HAT['f'], x, 3, glass) if x in (1, 2, 5, 6) else None
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, glass)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 5, glass)
    for face in 'rl': s.fill(HAT[face], SOOT, 0 if face == 'l' else 3, 4, 5 if face == 'l' else 8, 5, 0, 1)
    knit = ramp('5a4a24 73602f 8d783d a7904e bea763 d3be7e')
    s.wrap(BODY, knit, low=2, high=4); s.wrap(ARM, knit, 0, 10, 2, 4)
    for box_ in (BODY, ARM):
        for face in SIDES:
            for y in range(0, 10):
                for x in range(box_[face][2]):
                    if (x + y) % 2 == 0: s.dot(box_[face], x, y, knit[2 if y % 4 < 2 else 4])
    for y in range(6):
        for x in range(2 + y // 2, 6 - y // 2): s.dot(BODY['f'], x, y, WHITE[4])
    s.dot(BODY['f'], 3, 1, (46, 74, 120)); s.dot(BODY['f'], 4, 1, (62, 96, 150)); s.dot(BODY['f'], 3, 2, (62, 96, 150))
    for y in (7, 9): s.dot(BODY['f'], 4, y, SHOE[1])
    s.dot(BODY['f'], 6, 4, (52, 68, 150)); s.dot(BODY['f'], 6, 3, BRASS[4])               # la pluma, en el bolsillo
    for face in SIDES:
        s.dot(ARM[face], 1, 11, (38, 40, 70)); s.dot(ARM[face], 2, 10, (58, 60, 96))      # tinta
    s.wrap(LEG, ramp('3a352e 4b453c 5d564b 70685b'), 0, 10, 1, 3); s.wrap(LEG, ramp('5a2a22 75382d 90493a'), 10, 12, 0, 2, 'd')
    return s


def bruna():
    """Delantal blanco, pañuelo de lunares y los brazos remangados."""
    s = someone('bruna', BROWN, ramp('1d1512 2b1f19 3a2a21 4a372b 5c4637 6f5645'), (54, 38, 26), True)
    dress, scarf = ramp('1f3f5c 29527a 346695 447dae 5c95c4 7db0d8'), ramp('8f1f1f b22c2a cf4038 e35c50 f07c6e')
    s.wrap(HAT, scarf, 0, 2, 2, 4, 't'); s.fill(HAT['b'], scarf, 2, 2, 6, 5, 1, 3)
    for face in SIDES:
        for x in range(1, 8, 3): s.dot(HAT[face], x, 1, WHITE[4])
    for x, y in ((1, 2), (4, 1), (6, 4), (2, 6)): s.dot(HAT['t'], x, y, WHITE[4])
    s.wrap(BODY, dress, low=2, high=4); s.wrap(ARM, dress, 0, 4, 2, 4); s.wrap(ARM, WHITE, 3, 4, 2, 3, '')
    s.fill(BODY['f'], WHITE, 1, 3, 7, 12, 2, 5)
    for x in (1, 6): s.fill(BODY['f'], WHITE, x, 0, x + 1, 3, 3, 4)
    for face in 'rlb': s.fill(BODY[face], WHITE, 0, 7, 99, 8, 2, 3)
    s.fill(COAT['b'], WHITE, 2, 7, 6, 11, 2, 4)
    for x, y in ((2, 8), (5, 6), (3, 10)): s.dot(BODY['f'], x, y, (206, 140, 70))          # manchas de sopa
    s.wrap(LEG, dress, 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    s.wrap(SKIRT, dress, 0, 9, 1, 3, ''); s.fill(SKIRT['f'], WHITE, 0, 0, 4, 7, 2, 4)
    return s


def teo():
    """Impermeable amarillo y un sombrero que ha visto mucha lluvia."""
    s = someone('teo', PALE, ramp('3d1f10 57301a 744327 915936 ae7248 c98d60'), (60, 96, 70))
    for x in range(2, 6): s.dot(HEAD['f'], x, 5 + (x in (2, 5)), (116, 67, 39))            # bigote
    rain = ramp('8a6408 ac7f0e cd9c18 e6b82c f5d052 fce58c')
    s.wrap(BODY, rain, low=2, high=4); s.wrap(ARM, rain, 0, 10, 2, 4); s.wrap(ARM, rain, 9, 10, 1, 2, '')
    for y in range(12): s.dot(BODY['f'], 4, y, rain[0])
    for y in (1, 4, 7, 10): s.dot(BODY['f'], 5, y, SHOE[1])
    s.wrap(COAT, rain, 0, 2, 1, 3, '')
    s.wrap(SKIRT, rain, 0, 6, 1, 3, '')
    s.wrap(LEG, ramp('2b3a4a 38495c 475a70'), 0, 8, 0, 2); s.wrap(LEG, ramp('1f4a2c 2b6440 3a7f53 4d9a69'), 7, 12, 1, 3, 'd')
    hat = ramp('5c4a12 766018 907724 a98e35 bfa54e')
    s.wrap(HAT, hat, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], hat, 0, 2, 99, 3, 0, 1); s.fill(HAT[face], hat, 0, 3, 99, 4, 3, 4)
    for x, y in ((2, 2), (5, 5), (6, 2)): s.dot(HAT['t'], x, y, hat[0])
    return s


def aldana():
    """Uniforme azul de correos, gorra y la bolsa cruzada."""
    s = someone('aldana', DEEP, ramp('0f0d0f 1a171a 262226 332e33 413b41'), (52, 40, 32), True)
    blue, bag = ramp('16264a 1f3464 2b4580 3b5a9c 5072b4 6d8cc8'), ramp('4a2f1a 624024 7c5331 966841 b08056')
    s.wrap(BODY, blue, low=2, high=4); s.wrap(ARM, blue, 0, 10, 2, 4); s.wrap(ARM, BRASS, 9, 10, 3, 4, '')
    s.fill(BODY['f'], WHITE, 3, 0, 5, 2, 3, 4)
    for y in (3, 5, 8, 10): s.dot(BODY['f'], 4, y, BRASS[4])
    for i in range(10):                                                                    # la correa, cruzada por los dos lados
        s.dot(COAT['f'], 7 - i * 7 // 9, i, bag[3]); s.dot(COAT['b'], i * 7 // 9, i, bag[3])
    s.fill(COAT['r'], bag, 0, 6, 4, 12, 1, 4); s.fill(COAT['f'], bag, 0, 8, 2, 12, 1, 3); s.fill(COAT['b'], bag, 6, 8, 8, 12, 1, 3)
    s.dot(COAT['r'], 1, 8, BRASS[4]); s.dot(COAT['r'], 2, 5, WHITE[4]); s.dot(COAT['r'], 1, 5, WHITE[3])
    s.wrap(LEG, blue, 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd'); s.dot(LEG['f'], 1, 11, SHOE[5])
    s.wrap(HAT, blue, 0, 2, 2, 4, 't')
    for face in SIDES: s.fill(HAT[face], BRASS, 0, 2, 99, 3, 2, 3)
    s.fill(HAT['f'], SOOT, 1, 3, 7, 4, 0, 1); s.dot(HAT['f'], 3, 1, BRASS[5]); s.dot(HAT['f'], 4, 1, BRASS[4])
    return s


def mensajero():
    """Capa gris con capucha y una bolsa roja que se ve desde lejos."""
    s = someone('mensajero', TAN, ramp('2a1d14 3a281c 4c3626 604632'), (66, 60, 52))
    cloth, red = ramp('2f3136 3e4147 4f535a 62676f 777c85 8f949d'), ramp('6e1216 93191d b92626 d63b36 ea5c51')
    for face in 'rlb': s.fill(HAT[face], cloth, low=1, high=3)
    s.fill(HAT['t'], cloth, low=2, high=3)
    for x in range(8): s.dot(HAT['f'], x, 0, cloth[3])
    for y in range(8): s.dot(HAT['f'], 0, y, cloth[2]); s.dot(HAT['f'], 7, y, cloth[2])
    s.wrap(BODY, cloth, low=1, high=3); s.wrap(ARM, cloth, 0, 10, 1, 3)
    s.wrap(COAT, cloth, 0, 3, 2, 4, '')
    belt(s, 8, SHOE, BRASS[3])
    for i in range(8): s.dot(COAT['f'], i, i, red[1])
    s.fill(COAT['b'], red, 1, 3, 7, 10, 1, 4); s.fill(COAT['b'], red, 1, 5, 7, 6, 0, 1); s.dot(COAT['b'], 3, 6, BRASS[5]); s.dot(COAT['b'], 4, 6, BRASS[4])
    s.fill(COAT['l'], red, 0, 6, 4, 11, 1, 3)
    s.wrap(LEG, ramp('3a352e 4b453c 5d564b'), 0, 8, 1, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    s.wrap(SKIRT, cloth, 0, 5, 0, 2, '')
    return s


def printer(name, skin, hair, eye, boss):
    """La Imprenta: chaleco manchado y los dedos negros. Quien manda lleva visera verde."""
    s = someone(name, skin, hair, eye)
    ink, vest, shirt = ramp('08080c 101018 191924'), ramp('2a2233 382e44 493d58 5b4d6d 6f6084') if boss else ramp('3a3128 4a3f33 5c4f41 6e6050'), ramp('a79f8e bcb4a2 cfc8b7 e0dacb')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 6, 1, 3); s.wrap(ARM, ink, 9, 12, 0, 2, 'd')
    for face in SIDES: s.dot(ARM[face], 1, 8, ink[1]); s.dot(ARM[face], 2, 7, ink[2])
    for face in SIDES:
        w = BODY[face][2]
        s.fill(BODY[face], vest, 0, 0, 3 if face == 'f' else w, 10, 1, 4)
        if face == 'f': s.fill(BODY[face], vest, 5, 0, 8, 10, 1, 4)
    for x, y in ((1, 5), (2, 6), (6, 3), (5, 8), (3, 7), (4, 9)): s.dot(BODY['f'], x, y, ink[1])
    belt(s, 10, SHOE, BRASS[3])
    s.wrap(LEG, DARK, 0, 10, 1, 3); s.wrap(LEG, SHOE, 10, 12, 1, 3, 'd')
    if boss:
        green = ramp('0f4a30 17683f 238a53 3cae70')
        for face in SIDES: s.fill(HAT[face], SHOE, 0, 1, 99, 2, 1, 2)
        s.fill(HAT['f'], green, 0, 2, 8, 4, 1, 3)
        s.dot(BODY['f'], 3, 1, (189, 43, 42)); s.dot(BODY['f'], 4, 1, (150, 26, 28)); s.dot(BODY['f'], 4, 2, (189, 43, 42)); s.dot(BODY['f'], 3, 3, (150, 26, 28))
        s.dot(HEAD['f'], 2, 6, ink[1]); s.dot(HEAD['f'], 5, 6, ink[1])
    else:
        band = ramp('3f3f46 55555e 6c6c76')
        s.fill(COAT['f'], band, 0, 0, 8, 1, 1, 2)
        for face in SIDES: s.fill(HAT[face], band, 0, 5, 99, 8, 0, 2)                      # un pañuelo tapándole la boca
        s.dot(HAT['f'], 3, 6, ink[1]); s.dot(HAT['f'], 4, 7, ink[1])
    return s


def tinta(): return printer('tinta', PALE, ramp('0c0b10 17151d 221f2a 2e2a38'), (96, 60, 130), True)
def impresor(): return printer('impresor', TAN, ramp('4a3a22 5f4c2e 75603c'), (70, 60, 50), False)


# ── Los de los expedientes del Cazador (dossier/Rogue) ───────────────────────

def pell():
    """Todo partido en dos: medio abrigo negro y medio blanco, y un ojo de cada color."""
    s = someone('pell', PALE, ramp('17151c 23202a 322e3c 45404f'), (60, 120, 190), front=2)
    white, black = ramp('8f8a80 aca79b c6c1b5 dcd8cd efece4'), ramp('121118 1b1a23 282632 373444 484458')
    s.dot(HEAD['f'], 5, 4, (190, 90, 50)); s.dot(HEAD['f'], 6, 4, (190, 90, 50))
    for face in 'ft': s.fill(HAT[face], white, 4, 0, 8, 2 if face == 'f' else 8, 2, 4)
    s.fill(HAT['l'], white, 0, 0, 8, 4, 2, 4); s.fill(HAT['b'], white, 0, 0, 4, 5, 2, 4)
    for box_, top, end in ((BODY, 0, 12), (COAT, 0, 3), (SKIRT, 0, 9)):
        for face in SIDES:
            w = box_[face][2]
            if box_ is SKIRT: s.fill(SKIRT[face], black if face in 'rf' else white, 0, top, w, end, 1, 3); continue
            half = w // 2
            if face == 'f': s.fill(box_[face], black, 0, top, half, end, 1, 4); s.fill(box_[face], white, half, top, w, end, 1, 4)
            elif face == 'b': s.fill(box_[face], white, 0, top, half, end, 1, 4); s.fill(box_[face], black, half, top, w, end, 1, 4)
            else: s.fill(box_[face], black if face == 'r' else white, 0, top, w, end, 1, 4)
    for y in (2, 5, 8): s.dot(BODY['f'], 3, y, BRASS[5]); s.dot(BODY['f'], 4, y, BRASS[3])
    s.wrap(ARM, black, 0, 10, 1, 3); s.wrap(ARM, WHITE, 9, 10, 3, 4, '')
    s.wrap(LEG, DARK, 0, 9, 1, 3); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def oscos():
    """De negro hasta los pies, capucha y un farol sin luz en la cintura."""
    s = someone('oscos', PALE, ramp('0b0a0f 15131b 211e2a 2e2a3a'), (214, 160, 60), True)
    cloth, inner = ramp('0d0c12 16141d 211e2b 2d293a 3b364b'), ramp('3a1f3f 4f2b56 66396e')
    for face in 'rlb': s.fill(HAT[face], cloth, low=1, high=4)
    s.fill(HAT['t'], cloth, low=2, high=4)
    for x in range(8): s.dot(HAT['f'], x, 0, cloth[4]); s.dot(HAT['f'], x, 1, cloth[2]) if x in (0, 1, 6, 7) else None
    for y in range(8): s.dot(HAT['f'], 0, y, cloth[3]); s.dot(HAT['f'], 7, y, cloth[3])
    s.wrap(BODY, cloth, low=1, high=4); s.wrap(ARM, cloth, 0, 11, 1, 4); s.wrap(COAT, cloth, 0, 4, 2, 4, '')
    for y in range(4, 12): s.dot(BODY['f'], 3, y, inner[1]); s.dot(BODY['f'], 4, y, inner[2])
    belt(s, 7, SOOT, IRON[3])
    s.fill(COAT['r'], IRON, 1, 7, 3, 11, 1, 3); s.dot(COAT['r'], 1, 9, (40, 34, 30)); s.dot(COAT['r'], 2, 9, (54, 46, 40)); s.dot(COAT['f'], 0, 8, IRON[3])
    s.wrap(LEG, cloth, 0, 12, 0, 2, 'd'); s.wrap(SKIRT, cloth, 0, 12, 1, 3, '')
    for y in range(12): s.dot(SKIRT['f'], 3, y, inner[0])
    for face in SIDES: s.dot(ARM[face], 1, 10, (150, 110, 86))
    return s


def haze():
    """Abrigo rojo de viaje, bufanda blanca y siete llaves cruzadas al pecho."""
    s = someone('haze', TAN, ramp('6b6f78 858a94 a1a6b0 bfc4cd dde0e6'), (90, 60, 50))
    s.fill(HEAD['f'], ramp('6b6f78 858a94 a1a6b0'), 1, 6, 7, 8, 0, 2); s.dot(HEAD['f'], 3, 6, (150, 90, 74)); s.dot(HEAD['f'], 4, 6, (150, 90, 74))
    coat = ramp('3d0d0f 5a1517 781f20 96302c b2473d')
    s.wrap(BODY, coat, low=1, high=4); s.wrap(ARM, coat, 0, 10, 1, 4); s.wrap(ARM, BRASS, 9, 10, 2, 4, '')
    for y in range(12): s.dot(BODY['f'], 4, y, coat[0])
    s.wrap(COAT, WHITE, 0, 2, 2, 4, ''); s.fill(COAT['b'], WHITE, 2, 2, 4, 7, 2, 4)
    for i in range(8):
        s.dot(COAT['f'], 7 - i, 2 + i, SHOE[3])
        if i % 2 == 0: s.dot(COAT['f'], 7 - i, 3 + i, BRASS[5]); s.dot(COAT['f'], max(0, 6 - i), 3 + i, BRASS[3])
    for i in range(8): s.dot(COAT['b'], i, 2 + i, SHOE[3])
    s.wrap(SKIRT, coat, 0, 10, 0, 3, ''); s.wrap(LEG, DARK, 0, 7, 1, 3); s.wrap(LEG, SHOE, 7, 12, 1, 4, 'd')
    s.dot(HAT['f'], 5, 3, BRASS[4]); s.dot(HAT['f'], 6, 3, BRASS[5]); s.dot(HAT['f'], 7, 4, BRASS[4]); s.dot(HAT['f'], 5, 5, BRASS[3]); s.dot(HAT['f'], 6, 5, BRASS[4])
    return s


def varela(name, scarf, front, moustache):
    """Los tres con el mismo chaleco y la misma nariz. Se distinguen por el pañuelo."""
    s = someone(name, TAN, ramp('1c1410 2c201a 3f2e25 543f33'), (70, 52, 40), front=front)
    vest = ramp('2b1f3a 3b2c4f 4d3b66 614b7f 785f99')
    for x in range(3, 5): s.dot(HEAD['f'], x, 5, TAN[4])
    if moustache:
        for x in range(2, 6): s.dot(HEAD['f'], x, 6, (44, 32, 26))
    s.wrap(BODY, WHITE, low=1, high=3); s.wrap(ARM, WHITE, 0, 5, 1, 3)
    for face in SIDES:
        w = BODY[face][2]
        if face == 'f': s.fill(BODY[face], vest, 0, 0, 3, 10, 1, 4); s.fill(BODY[face], vest, 5, 0, 8, 10, 1, 4)
        else: s.fill(BODY[face], vest, 0, 0, w, 10, 1, 4)
    s.wrap(COAT, scarf, 0, 2, 1, 4, ''); s.fill(COAT['f'], scarf, 5, 2, 7, 5, 1, 3)
    belt(s, 10, SHOE, IRON[4])
    s.wrap(LEG, ramp('2e2a24 3e3931 504a40'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    for face in SIDES: s.dot(ARM[face], 1, 7, scarf[2]); s.dot(ARM[face], 2, 7, scarf[2])
    return s


def bruno(): return varela('bruno', ramp('6e1216 93191d b92626 d63b36 ea5c51'), 1, True)
def blas(): return varela('blas', ramp('17502c 20693a 2f854c 47a266 6bbf86'), 2, False)
def benito(): return varela('benito', ramp('173f6b 205388 2f6ba8 4886c4 6ea4da'), 3, False)


def roen():
    """Como tallada: túnica blanca de una pieza, brazos al aire y pulseras de oro."""
    s = someone('roen', PALE, ramp('a9a39a c1bcb2 d6d2c9 e8e5de f5f3ee'), (120, 96, 40), front=1)
    stone = ramp('9b968c b3aea3 cac5bb ddd9d0 ecebe4')
    for x in range(8): s.dot(HAT['f'], x, 1, BRASS[4 if x % 2 else 3])
    for face in 'rlb':
        for x in range(8): s.dot(HAT[face], x, 1, BRASS[3])
    s.wrap(BODY, stone, low=1, high=4)
    for y in range(8): s.dot(BODY['f'], min(7, y), y, stone[0]); s.dot(BODY['f'], min(7, y + 1), y, stone[4])
    s.fill(BODY['f'], PALE, 5, 0, 8, 2, 2, 4); s.dot(BODY['f'], 4, 1, BRASS[5])
    belt(s, 8, BRASS, BRASS[5])
    for face in SIDES:
        for x in range(4):
            for y in (3, 9): s.dot(ARM[face], x, y, BRASS[4 if x % 2 else 3])
    s.wrap(LEG, stone, 0, 11, 0, 3); s.wrap(SKIRT, stone, 0, 11, 1, 4, '')
    for y in range(11): s.dot(SKIRT['f'], 1, y, stone[0]); s.dot(SKIRT['b'], 2, y, stone[0])
    s.wrap(LEG, BRASS, 11, 12, 2, 3, 'd')
    return s


def merk():
    """Traje de raya, cadena de oro y el libro de cuentas a la espalda."""
    s = someone('merk', TAN, ramp('3a322a 4a4036 5a4f44'), (150, 60, 90), front=0)
    s.wrap(HEAD, TAN, 0, 3, 3, 5, 't')                                                    # calvo, menos los lados
    for face in 'rlb': s.fill(HEAD[face], ramp('3a322a 4a4036 5a4f44'), 0, 3, 8, 5, 0, 2)
    wrinkles(s, TAN)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 3, BRASS[4]); s.dot(HAT['f'], x, 5, BRASS[3])
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, BRASS[4])
    suit = ramp('2b1622 3c2030 4f2c40 633a51 7a4b65')
    s.wrap(BODY, suit, low=1, high=3); s.wrap(ARM, suit, 0, 10, 1, 3); s.wrap(ARM, WHITE, 9, 10, 3, 4, '')
    for box_ in (BODY, ARM):
        for face in SIDES:
            for x in range(1, box_[face][2], 3):
                for y in range(0, 10 if box_ is ARM else 12): s.dot(box_[face], x, y, suit[4])
    for y in range(5):
        for x in range(3, 5): s.dot(BODY['f'], x, y, WHITE[3])
    for y in range(1, 6): s.dot(BODY['f'], 3 + y % 2, y, (150, 40, 80))
    for x in range(1, 7): s.dot(BODY['f'], x, 8 + (x in (2, 3, 4, 5)), BRASS[5 if x % 2 else 3])
    s.fill(COAT['b'], ramp('2a1a12 3d271b 523626'), 1, 3, 7, 11, 0, 2); s.dot(COAT['b'], 6, 7, BRASS[5]); s.dot(COAT['b'], 6, 6, BRASS[3])
    for y in range(4, 10): s.dot(COAT['b'], 1, y, WHITE[4])
    s.wrap(LEG, suit, 0, 10, 0, 2); s.wrap(LEG, SHOE, 10, 12, 1, 4, 'd')
    return s


def testigo():
    """Quien salió vivo: la cabeza y un brazo vendados."""
    s = someone('testigo', BROWN, ramp('2a1a12 3b261b 4e3426 644634'), (60, 80, 60))
    shirt = ramp('4a5a3a 5c6f48 708658 869c6c')
    for face in SIDES: s.fill(HAT[face], WHITE, 0, 1, 99, 3, 2, 4)
    s.dot(HAT['f'], 5, 2, (150, 40, 36)); s.dot(HAT['f'], 6, 1, (120, 28, 28))
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 6, 1, 3); s.wrap(ARM, WHITE, 6, 10, 2, 4, '')
    for x, y in ((2, 4), (6, 7), (5, 2)): s.dot(BODY['f'], x, y, shirt[0])
    belt(s, 9, SHOE, IRON[3])
    s.wrap(LEG, ramp('4a3f30 5d503e 71624e'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def maton():
    """Uno de los que trabajan para otro: pañuelo a la cabeza y chaleco de cuero."""
    s = someone('maton', TAN, ramp('2a1d14 3a281c 4c3626'), (60, 50, 44))
    red, hide = ramp('5a2416 7a3320 9a452c b85c3c'), ramp('2e2018 40301f 55402b 6b5239 83694b')
    s.wrap(HAT, red, 0, 2, 1, 3, 't'); s.fill(HAT['b'], red, 5, 2, 7, 5, 0, 2)
    for x in range(2, 6): s.dot(HEAD['f'], x, 7, (58, 42, 32))
    s.wrap(BODY, hide, low=1, high=4)
    for y in range(9): s.dot(BODY['f'], 3, y, TAN[3]); s.dot(BODY['f'], 4, y, TAN[2])
    belt(s, 9, SOOT, IRON[4])
    s.wrap(ARM, SOOT, 8, 11, 1, 3)
    for face in SIDES: s.dot(ARM[face], 1, 9, IRON[4])
    s.wrap(LEG, DARK, 0, 8, 1, 3); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


# ── «La fase que quitaron», la de Cazador, y los siete de su foto ────────────

BRUSH = ramp('3a2a1c 4c3826 604832 775b40 8f7052 a98867')
RED = ramp('4a1a0c 6b2812 8d391b ac4e28 c96a3c e08a58')
SNOW = ramp('a8a7a3 c0bfba d5d4cf e6e5e1 f2f1ee fbfbf9')


def one_arm(s, limb, kind, pal, y0, y1, low=1, high=3, hand=False):
    """En un solo brazo. Se pinta al final, cuando ya están los dos (finish). Con hand le tapa también la mano."""
    s.single = getattr(s, 'single', []) + [(limb, kind, pal, y0, y1, low, high, hand)]


def abel(name='abel', young=False):
    """Capa verde y un solo guante. En la foto, sin capa y con el pelo castaño."""
    hair = BRUSH if young else ramp('4a453e 645e55 7f786e 9a9388 b5aea3 cdc7bd')
    s = someone(name, TAN, hair, (78, 116, 74))
    green, shirt = ramp('16301c 214528 2e5c36 3e7647 53905c 6faa76'), ramp('6a5a42 85735a a08d72 b9a78b d0c0a6')
    if not young:
        wrinkles(s, TAN)
        for x in range(1, 7): s.dot(HEAD['f'], x, 7, hair[3] if x % 2 else hair[2])           # barba de días
        for x in (2, 5): s.dot(HEAD['f'], x, 6, hair[2])
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 8, 1, 3)
    for y in range(4): s.dot(BODY['f'], 3 + y % 2, y, SHOE[3])
    belt(s, 9, SHOE, IRON[4])
    s.wrap(LEG, ramp('33291f 45382b 584939 6d5b49'), 0, 7, 1, 3); s.wrap(LEG, SHOE, 7, 12, 1, 4, 'd')
    if young:
        for face in SIDES: s.fill(BODY[face], green, 0, 0, 2 if face == 'f' else 99, 8, 1, 3)
        s.fill(BODY['f'], green, 6, 0, 8, 8, 1, 3)
    else:
        s.wrap(COAT, green, 0, 3, 2, 5, '')
        s.fill(COAT['b'], green, 0, 0, 8, 12, 1, 4)
        for face in 'rl': s.fill(COAT[face], green, 0, 0, 4, 10, 1, 3)
        for y in range(3, 11): s.dot(COAT['f'], 0, y, green[2]); s.dot(COAT['f'], 7, y, green[3])
        s.dot(COAT['f'], 3, 2, BRASS[5]); s.dot(COAT['f'], 4, 2, BRASS[3])                    # el broche
        s.fill(SKIRT['b'], green, 0, 0, 4, 6, 0, 3)
        for x in range(4): s.dot(SKIRT['b'], x, 6, green[1]) if x % 2 else None               # el bajo, comido
    one_arm(s, 'right', 'arm', SHOE, 8, 12, 1, 4, True)
    return s


def abel_joven(): return abel('abel_joven', True)


def nadir():
    """Impecable: la ropa del aspirante, sin una mancha, y la chapa del 201."""
    s = someone('nadir', BROWN, ramp('0e0c0f 19161b 252128 332e37 443e49'), (104, 78, 44), front=1)
    suit = ramp('1b2c46 27405f 34567c 446d99 5a87b3 7aa3ca')
    s.wrap(BODY, suit, low=2, high=4); s.wrap(ARM, suit, 0, 10, 2, 4); s.wrap(ARM, SNOW, 9, 10, 3, 5, '')
    for y in range(12): s.dot(BODY['f'], 4, y, suit[0])
    for y in (3, 6, 9): s.dot(BODY['f'], 5, y, SNOW[5])
    s.wrap(COAT, suit, 0, 1, 4, 6, '')
    s.fill(COAT['f'], SNOW, 1, 3, 3, 5, 4, 6); s.dot(COAT['f'], 1, 4, (32, 34, 44)); s.dot(COAT['f'], 2, 3, (32, 34, 44))   # la chapa
    belt(s, 10, SNOW, BRASS[4])
    s.wrap(LEG, ramp('1a1c24 262934 343845 454a5a'), 0, 8, 1, 3); s.wrap(LEG, SHOE, 8, 12, 2, 5, 'd')
    for y in (5, 6): s.dot(HEAD['f'], 6, y, BROWN[4])
    return s


def ruth():
    """Prismáticos al cuello, chaleco de bolsillos y una trenza corta."""
    s = someone('ruth', PALE, ramp('6b4a1c 8a6228 a87c38 c4984e dab46c'), (60, 96, 110), True)
    vest, shirt = ramp('3a3f28 4d5436 626a46 798258 919b6e'), ramp('8a7a62 a39279 bbab91 d0c2a9')
    s.wrap(BODY, vest, low=1, high=4); s.wrap(ARM, shirt, 0, 7, 1, 3)
    for x, y in ((0, 6), (5, 6), (0, 9), (5, 9)): s.fill(BODY['f'], vest, x, y, x + 3, y + 2, 3, 5); s.dot(BODY['f'], x + 1, y, vest[0])
    for y in range(4): s.dot(COAT['f'], 1 + y // 2, y, SHOE[2]); s.dot(COAT['f'], 6 - y // 2, y, SHOE[2])
    s.fill(COAT['f'], SOOT, 1, 4, 4, 6, 1, 3); s.fill(COAT['f'], SOOT, 4, 4, 7, 6, 1, 3)       # los prismáticos
    for x in (2, 5): s.dot(COAT['f'], x, 5, (120, 170, 200)); s.dot(COAT['f'], x, 4, IRON[4])
    s.wrap(LEG, ramp('4a3b28 5f4d36 756046'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    s.fill(HAT['b'], ramp('6b4a1c 8a6228 a87c38 c4984e'), 3, 4, 5, 8, 1, 3)
    s.wrap(HAT, vest, 1, 2, 1, 3, '')
    return s


def kasimir():
    """Halconero: guante de cuero hasta el codo y una pluma en la cinta."""
    s = someone('kasimir', TAN, ramp('17110e 251b16 36281f 4a382c'), (150, 104, 40), front=3)
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, (54, 40, 31))
    s.dot(HEAD['f'], 3, 6, (140, 84, 64)); s.dot(HEAD['f'], 4, 6, (140, 84, 64)); s.dot(HEAD['f'], 2, 6, (54, 40, 31)); s.dot(HEAD['f'], 5, 6, (54, 40, 31))
    fur, coat = ramp('6b5238 85694a a0825f ba9c78'), ramp('3b2517 503322 66432e 7d553c 946a4e')
    s.wrap(BODY, coat, low=1, high=4); s.wrap(ARM, coat, 0, 9, 1, 3); s.wrap(COAT, fur, 0, 3, 0, 4, '')
    for y in range(3, 12): s.dot(BODY['f'], 4, y, coat[0])
    belt(s, 8, SOOT, BRASS[4])
    s.wrap(LEG, ramp('2c2a26 3b3833 4c4841'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    for face in SIDES: s.fill(HAT[face], SHOE, 0, 2, 99, 3, 2, 4)
    for y in range(3): s.dot(HAT['r'], 5, y, SNOW[4 - y]); s.dot(HAT['r'], 6, y, SNOW[2])
    one_arm(s, 'left', 'sleeve', ramp('5a3a1c 754d28 906337 a97b4a c29562'), 5, 12, 1, 4, True)
    return s


def lia():
    """Del color de la piedra: capa gris con manchas de musgo. A diez pasos no se la ve."""
    s = someone('lia', PALE, ramp('4e4a46 645f5a 7b7670 938d87'), (110, 116, 104), True)
    stone, moss = ramp('4c4c4a 5f5f5c 74746f 8a8a84 a09f98 b5b4ac'), ramp('4b5a38 5d6e46 718356')
    for face in 'rlb': s.fill(HAT[face], stone, low=1, high=4)
    s.fill(HAT['t'], stone, low=2, high=5)
    for x in range(8): s.dot(HAT['f'], x, 0, stone[4])
    for y in range(8): s.dot(HAT['f'], 0, y, stone[3]); s.dot(HAT['f'], 7, y, stone[2])
    s.wrap(BODY, stone, low=1, high=4); s.wrap(ARM, stone, 0, 10, 1, 4); s.wrap(COAT, stone, 0, 4, 2, 5, '')
    s.wrap(LEG, stone, 0, 12, 0, 3, 'd'); s.wrap(SKIRT, stone, 0, 9, 1, 4, '')
    for face, x, y in (('f', 1, 6), ('f', 6, 9), ('b', 3, 5), ('b', 6, 8), ('r', 1, 7), ('l', 2, 9)):
        for dx, dy in ((0, 0), (1, 0), (0, 1)): s.dot(BODY[face], x + dx, y + dy, moss[(x + dx + dy) % 3])
    for x, y in ((2, 3), (5, 5), (6, 2)): s.dot(HAT['t'], x, y, moss[1]); s.dot(HAT['b'], x, y, moss[2])
    return s


def odile():
    """Tres pares de gafas: unas puestas, otras en la frente y las de lejos colgadas."""
    s = someone('odile', DEEP, ramp('8a8890 a3a1a9 bbbac1 d1d0d6 e4e3e8'), (70, 54, 40), front=1)
    wrinkles(s, DEEP)
    glass = (222, 178, 70)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 3, glass); s.dot(HAT['f'], x, 5, glass)
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, glass)
    for x in range(8): s.dot(HAT['f'], x, 1, SOOT[2])
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 0, (150, 200, 214)); s.dot(HAT['f'], x, 1, (96, 150, 170))
    for face in 'rlb': s.fill(HAT[face], SOOT, 0, 1, 99, 2, 1, 3)
    s.fill(HAT['t'], ramp('8a8890 a3a1a9 bbbac1 d1d0d6'), 2, 3, 6, 7, 1, 3)                     # el moño
    plum = ramp('34203c 48304f 5e4166 76557e 906d98')
    s.wrap(BODY, plum, low=1, high=4); s.wrap(ARM, plum, 0, 9, 1, 3); s.wrap(ARM, SNOW, 8, 9, 2, 4, '')
    s.fill(BODY['f'], SNOW, 3, 0, 5, 3, 3, 5)
    for y in range(4): s.dot(COAT['f'], 2, y, BRASS[3 + y % 2]); s.dot(COAT['f'], 5, y, BRASS[4 - y % 2])
    for x in (2, 3, 4, 5): s.dot(COAT['f'], x, 4 + (x in (3, 4)), SHOE[2])                       # las de lejos
    s.dot(COAT['f'], 2, 5, (150, 200, 214)); s.dot(COAT['f'], 5, 5, (150, 200, 214))
    belt(s, 8, SHOE, BRASS[4])
    s.wrap(LEG, plum, 0, 11, 0, 2); s.wrap(SKIRT, plum, 0, 10, 1, 3, ''); s.wrap(LEG, SHOE, 11, 12, 1, 2, 'd')
    return s


def dalia():
    """Sombrero, gafas y los dos guantes."""
    s = someone('dalia', PALE, ramp('17120f 241c17 342922 463830'), (64, 82, 92), True)
    lens = (40, 34, 32)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 5, lens); s.dot(HAT['f'], x, 4, (150, 190, 204) if x in (1, 5) else (122, 162, 180))
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, lens)
    hat, coat = ramp('2a190d 3c2615 503520 67472c 80603f'), ramp('5a4a2e 75623f 907b53 a9936a')
    s.wrap(HAT, hat, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], RED, 0, 2, 99, 3, 2, 3); s.fill(HAT[face], hat, 0, 3, 99, 4, 3, 5)
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 8, 1, 3); s.wrap(ARM, SHOE, 8, 12, 1, 4, 'd')
    s.fill(BODY['f'], SNOW, 3, 0, 5, 4, 2, 4); belt(s, 9, SHOE, BRASS[4])
    s.wrap(LEG, ramp('3a3026 4b3f33 5e5042'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def osvaldo(name='osvaldo', old=False, glasses=False):
    """Sombrero y bufanda. Sin gafas y sin guantes. Hoy, con canas, el bigote y los ojos entrecerrados de no ver nada; con gafas, se le abren."""
    hair = ramp('3a322a 4d443a 62574b 796d60') if not old else GREY
    s = someone(name, TAN, hair, (84, 70, 50))
    if old:
        wrinkles(s, TAN)
        for x in range(1, 7): s.dot(HEAD['f'], x, 5 if x in (1, 6) else 6, GREY[3 + x % 2])
        if not glasses:
            for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 4, TAN[0])                         # entrecerrados
    else:
        for x in range(2, 6): s.dot(HEAD['f'], x, 5 + (x in (2, 5)), (77, 68, 58))
    hat, coat, scarf = ramp('1c2028 292f3a 38404e 4a5466 5e6a80'), ramp('4a4238 5e5548 73695a 897e6e'), ramp('6b5a14 8a761f a9922f c6ae48 dcc768')
    s.wrap(HAT, hat, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], SOOT, 0, 2, 99, 3, 1, 2); s.fill(HAT[face], hat, 0, 3, 99, 4, 3, 5)
    if glasses:                                                                            # grandes, de las de antes, y prestadas
        frame, glass = (226, 186, 84), (222, 242, 248)
        for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 3, frame); s.dot(HAT['f'], x, 5, frame); s.dot(HAT['f'], x, 4, (52, 44, 36) if x in (2, 5) else glass)
        for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, frame)
        for face in 'rl': s.fill(HAT[face], ramp('b08a3a d0a850'), 0 if face == 'l' else 3, 4, 5 if face == 'l' else 8, 5, 0, 1)
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 10, 1, 3)
    s.wrap(COAT, scarf, 0, 2, 1, 4, ''); s.fill(COAT['f'], scarf, 1, 2, 3, 7, 1, 4)
    for x in (1, 2): s.dot(COAT['f'], x, 7, scarf[0])
    if old:                                                                                # remiendos, y los mapas en la espalda
        for x, y in ((5, 6), (6, 6), (5, 7)): s.dot(BODY['f'], x, y, (138, 96, 70))
        for x in (2, 4): s.fill(COAT['b'], WHITE, x, 3, x + 1, 9, 2, 5)
        s.fill(COAT['b'], SHOE, 1, 7, 7, 8, 1, 3)
    belt(s, 9, SHOE, IRON[4])
    s.wrap(LEG, DARK, 0, 8, 1, 3); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def osvaldo_hoy(): return osvaldo('osvaldo_hoy', True)
def osvaldo_gafas(): return osvaldo('osvaldo_gafas', True, True)


def simon(name='simon', today=False):
    """Quien hizo las tumbas: el delantal de panadero lleno de barro. Hoy es YaporAky: el mismo delantal, con harina, la gorra y la cesta al brazo."""
    hair = ramp('3a2414 51351e 6b482a 86603a a27a4e') if not today else ramp('6a5a4a 83725f 9c8b76 b6a58e d0c0a8')
    s = someone(name, TAN, hair, (72, 96, 70), front=3)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (222, 146, 116))                              # colorado, del horno
    for x in range(2, 6): s.dot(HEAD['f'], x, 6, (150, 78, 62) if x in (3, 4) else TAN[2]) # se ríe
    if today: s.dot(HEAD['f'], 1, 6, TAN[1]); s.dot(HEAD['f'], 6, 6, TAN[1])
    shirt, mud = ramp('6a8296 84a0b4 a2bccc c0d6e2') if today else ramp('5e6a3a 78864c 94a364 b2c080'), ramp('3a2a1c 4f3a27 654c34')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 5, 1, 3); s.wrap(ARM, shirt, 4, 5, 0, 1, '')
    apron = WHITE
    s.fill(BODY['f'], apron, 1, 2, 7, 12, 2, 5)
    for x in (1, 6): s.fill(BODY['f'], apron, x, 0, x + 1, 2, 3, 4)
    for face in 'rlb': s.fill(BODY[face], apron, 0, 7, 99, 8, 2, 3)
    s.fill(COAT['b'], apron, 3, 7, 5, 11, 2, 4)
    s.wrap(LEG, ramp('4a4038 5e5248 74665a'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    s.fill(SKIRT['f'], apron, 0, 0, 4, 6, 2, 5)
    for face in 'rl': s.fill(SKIRT[face], apron, 0, 0, 2, 5, 2, 4)
    if today:
        cap = ramp('c9c3b4 dad5c8 e9e5db f5f3ec')
        s.wrap(HAT, cap, 0, 2, 1, 4, 't')
        for x, y in ((2, 4), (5, 6), (3, 9), (6, 8)): s.dot(BODY['f'], x, y, (255, 255, 252))
        for face in SIDES: s.dot(ARM[face], 1, 9, WHITE[5]); s.dot(ARM[face], 2, 7, WHITE[4])  # harina
        wicker, bread = ramp('6a4420 85592d a0713f bb8c54'), ramp('a8652a c98238 e2a252 f0c07a')
        one_arm(s, 'left', 'sleeve', wicker, 7, 11, 0, 4)                                  # la cesta, colgada del brazo
        one_arm(s, 'left', 'sleeve', bread, 6, 7, 1, 4)
    else:
        for x, y in ((2, 6), (3, 7), (5, 9), (6, 5), (2, 10), (5, 10), (4, 8)): s.dot(BODY['f'], x, y, mud[(x + y) % 3])
        for face in SIDES: s.dot(ARM[face], 1, 10, mud[1]); s.dot(ARM[face], 2, 11, mud[0]); s.dot(LEG[face], 1, 8, mud[1]); s.dot(LEG[face], 2, 6, mud[2])
        s.dot(HEAD['f'], 6, 2, mud[1]); s.dot(HEAD['f'], 5, 6, TAN[2])
    return s


def temprano(): return simon('temprano', True)


def vesna_joven():
    """Vispen hace veinte años: la misma ceja partida, la trenza todavía roja y la moneda al cinto. Sin sombrero, sin gafas y sin bufanda."""
    s = someone('vesna_joven', TAN, RED, (70, 92, 84), True)
    s.dot(HEAD['f'], 6, 3, TAN[4]); s.dot(HEAD['f'], 6, 6, TAN[0])
    top = ramp('1e4a48 2a6260 387b78 4b9591 66aeaa')
    s.wrap(BODY, top, low=1, high=4); s.wrap(ARM, top, 0, 5, 1, 3)
    s.fill(BODY['f'], TAN, 3, 0, 5, 1, 2, 4)
    belt(s, 8, SHOE, BRASS[4]); s.dot(BODY['f'], 6, 8, BRASS[5]); s.dot(BODY['f'], 6, 9, BRASS[3])
    for y in range(6): s.dot(COAT['f'], 6, y, RED[4 if y % 2 else 2]); s.dot(COAT['f'], 7, y, RED[2 if y % 2 else 4])  # la trenza, por delante
    for x in (6, 7): s.dot(COAT['f'], x, 6, SNOW[2])
    s.wrap(LEG, ramp('4a3b28 5f4d36 756046'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def hugo_joven():
    """Estrada hace veinte años: el pelo rojo, corto, y una bufanda. Mira a otro lado."""
    s = someone('hugo_joven', TAN, RED, (90, 74, 48), front=3)
    for x in (1, 6): s.dot(HEAD['f'], x, 7, RED[2]); s.dot(HEAD['f'], x, 6, RED[1])
    coat, scarf = ramp('23324a 304360 405676 526b8e'), ramp('8a8a86 a3a39e bbbbb5 d1d1cb e4e4df')
    s.wrap(BODY, coat, low=0, high=3); s.wrap(ARM, coat, 0, 10, 0, 3)
    for y in range(12): s.dot(BODY['f'], 4, y, SOOT[1])
    s.wrap(COAT, scarf, 0, 2, 1, 4, ''); s.fill(COAT['f'], scarf, 5, 2, 7, 6, 1, 4)
    for y in (3, 5): s.dot(COAT['f'], 5, y, RED[3]); s.dot(COAT['f'], 6, y, RED[3])
    belt(s, 10, SHOE, IRON[4])
    s.wrap(LEG, ramp('3a352e 4b453c 5d564b'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def ines():
    """El pelo blanco y un brazo vendado."""
    s = someone('ines', BROWN, SNOW, (60, 110, 130), True, front=2)
    top, vest = ramp('5a2338 74304a 8e415e a75674'), ramp('2e2a26 3f3a34 524c44 675f56')
    s.wrap(BODY, top, low=1, high=3); s.wrap(ARM, top, 0, 4, 1, 3)
    for face in SIDES:
        w = BODY[face][2]
        s.fill(BODY[face], vest, 0, 0, 2 if face == 'f' else w, 9, 1, 3)
        if face == 'f': s.fill(BODY[face], vest, 6, 0, 8, 9, 1, 3)
    belt(s, 9, SHOE, BRASS[3])
    s.wrap(LEG, vest, 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    one_arm(s, 'left', 'arm', SNOW, 4, 12, 1, 5)
    return s


def segunda():
    """Bi Dueto: cera de vela por los hombros, y media cara tapada. Repite lo que ya ha pasado una vez."""
    s = someone('segunda', PALE, ramp('2a1838 3a2450 4d3368 634683 7c5e9e'), (196, 150, 236), True, front=3)
    robe, wax = ramp('140f1d 1f182c 2c233e 3b3052 4d4069'), ramp('c0b48c d6cba6 e8dfc0 f5efd8')
    s.wrap(BODY, robe, low=1, high=4); s.wrap(ARM, robe, 0, 11, 1, 4)
    s.wrap(COAT, wax, 0, 1, 1, 4, '')
    for face in SIDES:
        for x in range(0, BODY[face][2], 2):                                                          # la cera, a churretes
            for y in range(1, 2 + (x * 3 + len(face)) % 4): s.dot(COAT[face], x, y, wax[3 - y % 3])
        for x in (0, 2): s.dot(SLEEVE[face], x, 0, wax[2]); s.dot(SLEEVE[face], x, 1, wax[1])
    for y in range(3, 12): s.dot(BODY['f'], 3, y, (150, 110, 200)); s.dot(BODY['f'], 4, y, (98, 70, 140))
    for y in (4, 7, 10): s.dot(BODY['f'], 2, y, wax[2]); s.dot(BODY['f'], 5, y, wax[2])                # todo, dos veces
    s.wrap(LEG, robe, 0, 12, 0, 2, 'd'); s.wrap(SKIRT, robe, 0, 12, 1, 3, '')
    mask = ramp('b8b0c4 cfc8d8 e4dfea f4f1f7')
    s.fill(HAT['f'], mask, 0, 3, 4, 8, 1, 4); s.dot(HAT['f'], 1, 4, (40, 22, 58)); s.dot(HAT['f'], 2, 4, (40, 22, 58)); s.dot(HAT['f'], 2, 6, (150, 110, 200)); s.dot(HAT['f'], 1, 7, (150, 110, 200))
    return s


# ── «La voz» ──────────────────────────────────────────────────────────────────

WOOL = ramp('a9a9a2 c3c3bc d9d9d3 ebebe6 fbfbf8')


def eyes(s, skin, color, down=False):
    """Mirar a otro lado, o hacia abajo: se corre lo de color y se deja lo blanco."""
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 4, (236, 234, 230))
    for x in ((2, 6) if not down else (2, 5)): s.dot(HEAD['f'], x, 4, color)


def hugo():
    """El pelo rojo ya con canas, una bufanda blanca y los auriculares al cuello. Mira a otro lado: está escuchando."""
    s = someone('hugo', TAN, RED, (90, 74, 48), front=2)
    wrinkles(s, TAN); eyes(s, TAN, (90, 74, 48))
    for face in 'rl':                                                                     # las canas, por las sienes
        for x in range(8):
            for y in range(2, 6):
                if s.im.getpixel((HEAD[face][0] + x, HEAD[face][1] + y))[:3] in [tuple(c) for c in RED] and (x + y) % 2: s.dot(HEAD[face], x, y, GREY[3])
    for x in range(8): s.dot(HEAD['f'], x, 2, GREY[2]) if x in (0, 7) else None
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, (150, 116, 92) if x % 2 else (160, 126, 102))  # sin afeitar
    knit = ramp('1f3a3c 2a4c4e 386264 487a7c 5f9698')
    s.wrap(BODY, knit, low=1, high=4); s.wrap(ARM, knit, 0, 10, 1, 4)
    for face in SIDES:
        for y in range(0, 10, 2):
            for x in range(y // 2 % 2, ARM[face][2], 2): s.dot(ARM[face], x, y, knit[1])
    s.wrap(COAT, WOOL, 0, 2, 1, 4, ''); s.fill(COAT['f'], WOOL, 2, 2, 4, 8, 1, 4); s.fill(COAT['b'], WOOL, 5, 2, 7, 6, 1, 4)
    for x in (2, 3): s.dot(COAT['f'], x, 8, WOOL[1])
    s.fill(COAT['b'], SOOT, 0, 0, 8, 1, 1, 3)                                              # los auriculares, al cuello
    for face in 'rl': s.fill(COAT[face], SOOT, 0, 0, 99, 1, 1, 3)
    for x in (0, 6): s.fill(COAT['f'], SOOT, x, 0, x + 2, 4, 0, 3); s.fill(COAT['f'], ramp('b23a30 d6503e ee7a5c'), x, 1, x + 2, 3, 0, 3)
    belt(s, 9, SHOE, BRASS[4])
    s.fill(BODY['f'], SOOT, 6, 9, 8, 12, 1, 3); s.dot(BODY['f'], 6, 10, (120, 230, 150))  # un aparato con una luz
    s.wrap(LEG, ramp('3a352e 4b453c 5d564b'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def nora():
    """Descalza, con un vestido manchado de tinta y el pelo que lleva doce años sin cortarse."""
    hair = ramp('1c1a22 2a2732 3a3644 4d4859 645e72')
    s = someone('nora', PALE, hair, (150, 176, 214), True, front=2)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, PALE[2])
    dress = ramp('8f8a78 aaa48f c2bca6 d6d1bd e8e4d4')
    s.wrap(BODY, dress, low=1, high=4); s.wrap(ARM, dress, 0, 8, 1, 4)
    ink, sea = (48, 60, 96), (78, 134, 164)
    for x, y in ((1, 4), (2, 4), (3, 5), (4, 5), (5, 4), (6, 3)): s.dot(BODY['f'], x, y, sea)  # se ha limpiado el pincel en la ropa: un río
    for x, y in ((2, 8), (5, 9), (5, 8), (1, 10)): s.dot(BODY['f'], x, y, ink)
    for face in SIDES:
        for x in range(0, 3): s.dot(ARM[face], x, 11, ink if x % 2 else sea)
        s.dot(ARM[face], 2, 9, ink)
    for face in SIDES: s.fill(COAT[face], hair, 0, 0, 99, 0, 1, 2)
    s.fill(COAT['b'], hair, 1, 0, 7, 10, 0, 4); s.fill(COAT['f'], hair, 0, 0, 1, 5, 1, 3); s.fill(COAT['f'], hair, 7, 0, 8, 5, 1, 3)
    for x in (2, 4, 6): s.dot(COAT['b'], x, 10, hair[1])
    s.fill(HAT['r'], BRASS, 2, 3, 6, 4, 3, 5); s.dot(HAT['r'], 1, 3, ink)                 # un pincel en la oreja
    s.wrap(SKIRT, dress, 0, 9, 1, 4, '')
    for face in SIDES: s.dot(SKIRT[face], 1, 7, sea); s.dot(SKIRT[face], 2, 8, sea)
    s.wrap(LEG, PALE, 0, 12, 2, 4, 'd')
    return s


def elvira():
    """Moño gris, chal y un delantal siempre limpio, por si viene alguien."""
    s = someone('elvira', PALE, GREY, (92, 110, 84), front=1)
    wrinkles(s, PALE)
    for y in (2, 3): s.dot(HEAD['f'], 1, y, PALE[3]); s.dot(HEAD['f'], 6, y, PALE[3])
    s.fill(HAT['b'], GREY, 2, 1, 6, 5, 2, 5); s.fill(HAT['t'], GREY, 2, 0, 6, 2, 2, 5); s.dot(HAT['b'], 5, 2, BRASS[5]); s.dot(HAT['b'], 2, 3, BRASS[5])
    dress, shawl = ramp('3d2c44 4f3a57 63496c 785b82'), ramp('4b5d3c 5f754c 75905e 8ea976 aac294')
    s.wrap(BODY, dress, low=1, high=3); s.wrap(ARM, dress, 0, 10, 1, 3)
    s.wrap(COAT, shawl, 0, 3, 1, 4, '')
    for face in SIDES:
        for x in range(0, COAT[face][2], 2): s.dot(COAT[face], x, 3, shawl[4])
        s.fill(SLEEVE[face], shawl, 0, 0, 99, 4, 1, 4)
        for x in (1, 3): s.dot(SLEEVE[face], x, 4, shawl[4])
    for y in range(4, 7): s.dot(COAT['f'], 3, y, shawl[3]); s.dot(COAT['f'], 4, y, shawl[2])
    s.fill(BODY['f'], WHITE, 1, 5, 7, 12, 3, 5); s.fill(COAT['b'], WHITE, 3, 7, 5, 11, 3, 5)
    s.wrap(LEG, dress, 0, 10, 0, 2); s.wrap(LEG, SHOE, 10, 12, 1, 2, 'd')
    s.wrap(SKIRT, dress, 0, 10, 1, 3, ''); s.fill(SKIRT['f'], WHITE, 0, 0, 4, 8, 3, 5)
    return s


def nico():
    """Seis años y un cubo en la cabeza. Es un casco."""
    s = someone('nico', TAN, ramp('3a2616 51371f 6b4a2b 86603a'), (62, 110, 70), front=2)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (214, 134, 110))
    for x in range(3, 5): s.dot(HEAD['f'], x, 6, WHITE[4])
    s.wrap(HAT, IRON, 0, 3, 2, 5, 't')
    for face in SIDES: s.fill(HAT[face], IRON, 0, 2, 99, 3, 0, 2)
    for x in range(1, 7): s.dot(HAT['t'], x, 1, IRON[1]); s.dot(HAT['t'], x, 6, IRON[1])
    for face in 'rl':                                                                     # el asa, de barbuquejo
        for y in range(3, 8): s.dot(HAT[face], 3, y, IRON[1])
    top = ramp('a8321f c4452c dc6040 ee8260')
    s.wrap(BODY, top, low=1, high=3); s.wrap(ARM, top, 0, 5, 1, 3)
    for face in SIDES:
        for y in (2, 5, 8): s.fill(BODY[face], WHITE, 0, y, 99, y + 1, 3, 4)
        s.fill(ARM[face], WHITE, 0, 2, 99, 3, 3, 4)
    short = ramp('2f4a68 3c5d80 4b7299')
    s.wrap(LEG, short, 0, 5, 0, 2); s.wrap(LEG, TAN, 5, 10, 2, 4); s.wrap(LEG, ramp('c89a24 dfb23a f0c95a'), 10, 12, 0, 2, 'd')
    s.fill(LEG['f'], SNOW, 1, 6, 3, 7, 2, 4)                                              # una tirita en la rodilla
    return s


def lila():
    """Seis años, dos coletas y una capa hecha con un mantel."""
    hair = ramp('7a5418 966c24 b18635 caa04b dfb968')
    s = someone('lila', PALE, hair, (96, 70, 150), True, front=2)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (230, 150, 140))
    for face, x in (('r', 5), ('l', 1)): s.fill(HAT[face], hair, x, 2, x + 2, 8, 1, 5); s.dot(HAT[face], x, 2, (200, 90, 200)); s.dot(HAT[face], x + 1, 2, (200, 90, 200))
    top, cloth = ramp('7c5cb4 9374cb ab8fde c2abed'), ramp('b23a3a c95050 dd6c6a')
    s.wrap(BODY, top, low=1, high=3); s.wrap(ARM, top, 0, 9, 1, 3)
    for x, y in ((3, 4), (4, 4), (3, 5), (4, 5), (2, 5), (5, 5), (3, 6), (4, 6), (3, 3)): s.dot(BODY['f'], x, y, (250, 214, 90))  # una estrella
    s.fill(COAT['b'], cloth, 0, 0, 8, 12, 0, 2)
    for y in range(12):
        for x in range(8):
            if (x // 2 + y // 2) % 2: s.dot(COAT['b'], x, y, WHITE[4])
    for x in range(8): s.dot(COAT['f'], x, 0, cloth[1])
    s.dot(COAT['f'], 3, 1, cloth[2]); s.dot(COAT['f'], 4, 1, cloth[2])
    s.wrap(SKIRT, top, 0, 4, 0, 2, '')
    s.wrap(LEG, WHITE, 0, 9, 2, 4); s.wrap(LEG, ramp('b8404f d05766 e47784'), 9, 12, 0, 2, 'd')
    return s


def fermin():
    """Ochenta y muchos, boina, bigote y chaleco. No oye."""
    s = someone('fermin', TAN, SNOW, (84, 96, 110), front=0)
    wrinkles(s, TAN)
    for x in range(1, 7): s.dot(HEAD['f'], x, 6, SNOW[3 if x in (1, 6) else 4])
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 2, SNOW[3])                                # unas cejas muy serias
    cap, vest = ramp('2a2e26 3a4034 4c5444 606a56'), ramp('4a3420 5f452b 765838 8e6d48')
    s.wrap(HAT, cap, 0, 2, 1, 3, 't'); s.fill(HAT['f'], cap, 0, 1, 8, 2, 0, 1); s.dot(HAT['t'], 3, 3, cap[3])
    s.wrap(BODY, WHITE, low=2, high=4); s.wrap(ARM, WHITE, 0, 10, 2, 4)
    for face in SIDES: s.fill(BODY[face], vest, 0, 0, 99, 10, 1, 3)
    for y in range(4): s.fill(BODY['f'], WHITE, 3 - (y < 2), y, 5 + (y < 2), y + 1, 3, 5)
    for y in (5, 7, 9): s.dot(BODY['f'], 4, y, BRASS[4])
    for x in (5, 6): s.dot(BODY['f'], x, 6, BRASS[5])                                     # la cadena del reloj
    s.wrap(LEG, ramp('3d3a36 4d4944 5f5a54'), 0, 10, 0, 2); s.wrap(LEG, SHOE, 10, 12, 1, 3, 'd')
    s.fill(HAT['l'], ramp('c08a78 d2a08c'), 2, 4, 4, 6, 0, 1)                             # se lleva la mano a la oreja de tanto no oír
    return s


def clara():
    """Gafas redondas, el pelo recogido con un lápiz y un libro bajo el brazo."""
    hair = ramp('4a1f14 64301f 7f432d 9a5a3f b27556')
    s = someone('clara', PALE, hair, (70, 100, 70), True, front=2)
    eyes(s, PALE, (70, 100, 70), True)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 3, BRASS[3]); s.dot(HAT['f'], x, 5, BRASS[3])
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, BRASS[3])
    s.fill(HAT['b'], hair, 2, 1, 6, 5, 1, 4)
    for i, x in enumerate(range(1, 7)): s.dot(HAT['b'], x, 1 + i // 2, (232, 190, 70) if x < 6 else (230, 120, 130))
    knit = ramp('8a5f1e a6762b c08f3c d4a753 e6c174')
    s.wrap(BODY, knit, low=1, high=4); s.wrap(ARM, knit, 0, 11, 1, 4)
    for x in range(2, 6): s.dot(BODY['f'], x, 0, WHITE[4])
    book = ramp('2c4a6e 3a5f8a 4b77a6')
    s.fill(COAT['f'], book, 4, 5, 8, 10, 0, 2); s.fill(COAT['l'], book, 0, 5, 2, 10, 0, 2)
    for y in range(6, 9): s.dot(COAT['f'], 7, y, WHITE[4])
    s.dot(COAT['f'], 5, 7, BRASS[5])
    s.wrap(SKIRT, ramp('3d4a3a 4e5d4a 61735c'), 0, 8, 0, 2, ''); s.wrap(LEG, SOOT, 0, 9, 1, 3); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def julio():
    """Se ha puesto la camisa buena. Lleva una flor en el ojal, y los ojos en otra parte."""
    hair = ramp('15110f 231c18 332923 463930 5a4b40')
    s = someone('julio', BROWN, hair, (70, 46, 30), front=3)
    eyes(s, BROWN, (60, 40, 26))
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (196, 110, 96))
    for x in range(3, 5): s.dot(HEAD['f'], x, 6, BROWN[0])
    shirt, vest = ramp('b06a80 c98398 dda0b2 edbfcc'), ramp('2a2f4a 383f60 495278 5d6892')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 10, 1, 3)
    for face in SIDES: s.fill(BODY[face], vest, 0, 2 if face == 'f' else 0, 99, 10, 1, 3)
    for y in range(2, 5): s.fill(BODY['f'], shirt, 3, y, 5, y + 1, 2, 4)
    s.dot(BODY['f'], 3, 1, vest[3]); s.dot(BODY['f'], 4, 1, vest[3])
    s.dot(COAT['f'], 6, 3, (226, 58, 58)); s.dot(COAT['f'], 6, 2, (240, 92, 84)); s.dot(COAT['f'], 5, 3, (240, 92, 84)); s.dot(COAT['f'], 6, 4, (70, 140, 64))
    belt(s, 10, SHOE, IRON[4])
    s.wrap(LEG, ramp('5b5348 70675a 867c6d'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def baltasar():
    """Comerciante: bigote encerado, chaleco de brocado y los bolsillos llenos de tarjetas."""
    hair = ramp('2a1d12 3d2b1b 523b26 6a4f35')
    s = someone('baltasar', TAN, hair, (64, 84, 54), front=1)
    for x in range(1, 7): s.dot(HEAD['f'], x, 5 if x in (1, 6) else 6, hair[1])
    hat, vest, coat = ramp('3b1f4a 502c62 683c7d 815098'), ramp('8a6a1c a98628 c7a33c e0c05c f1d98a'), ramp('24473a 31604e 417a64 54957c')
    s.wrap(HAT, hat, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], BRASS, 0, 2, 99, 3, 2, 5)
    s.dot(HAT['f'], 6, 1, (232, 80, 60)); s.dot(HAT['f'], 6, 0, (246, 130, 96))           # una pluma
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 10, 1, 3)
    for face in SIDES: s.fill(ARM[face], vest, 0, 9, 99, 10, 2, 4)
    s.fill(BODY['f'], vest, 2, 0, 6, 9, 1, 4)
    for y in range(0, 9, 2): s.dot(BODY['f'], 2 + y // 2 % 2, y, vest[4]); s.dot(BODY['f'], 5 - y // 2 % 2, y, vest[4])
    for y in (2, 5, 8): s.dot(BODY['f'], 4, y, SHOE[1])
    s.fill(COAT['f'], WHITE, 0, 8, 2, 11, 3, 5); s.fill(COAT['f'], WHITE, 6, 8, 8, 10, 3, 5)  # las tarjetas
    belt(s, 9, SHOE, BRASS[5])
    s.wrap(LEG, ramp('4a3a52 5d4a67 725d7e'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def tino():
    """Chaleco de faena con las ganzúas asomando, una detrás de la oreja, y dedos de quien abre cosas."""
    hair = ramp('2e1a10 47291a 653c26 835235')
    s = someone('tino', TAN, hair, (92, 66, 34), front=2)
    for x in range(1, 7): s.dot(HEAD['f'], x, 6, hair[2 if x % 2 else 1])                 # barba de tres días
    for x in (2, 5): s.dot(HEAD['f'], x, 7, hair[1])
    for x in (4, 5, 6): s.dot(HAT['l'], x, 3, IRON[4])                                    # la ganzúa
    s.dot(HAT['l'], 7, 2, IRON[5]); s.dot(HAT['f'], 7, 3, IRON[3])
    shirt, vest = ramp('6a2b22 86392d a24b3b bb6450'), ramp('2f3a2a 3f4d38 536549 6a7d5d 839675')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 5, 1, 3)
    for face in SIDES: s.fill(ARM[face], shirt, 0, 5, 99, 6, 0, 1)
    s.fill(BODY['f'], vest, 0, 0, 2, 10, 1, 4); s.fill(BODY['f'], vest, 6, 0, 8, 10, 1, 4); s.wrap(COAT, vest, 1, 9, 1, 3, '')
    s.im.paste((0, 0, 0, 0), (COAT['f'][0] + 2, COAT['f'][1], COAT['f'][0] + 6, COAT['f'][1] + 12))
    for x in (0, 6): s.fill(COAT['f'], vest, x, 6, x + 2, 9, 2, 5)
    for x, y in ((0, 5), (1, 4), (6, 5), (7, 4)): s.dot(COAT['f'], x, y, IRON[5 if y == 4 else 3])
    belt(s, 10, SHOE, IRON[5])
    s.wrap(LEG, ramp('33302c 46423c 5b564e 716b61'), 0, 8, 1, 3); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    for x in (1, 2): s.dot(LEG['f'], x, 4, (113, 107, 97))
    return s


def magda():
    """Vestido de gala a las cuatro de la mañana: granate, guantes largos y una pluma en el moño."""
    hair = ramp('3a1408 5b2110 82341a a84a28 c9673c')
    s = someone('magda', PALE, hair, (54, 104, 84), True, 1)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 3, (88, 58, 128))                           # sombra de ojos
    for x in (3, 4): s.dot(HEAD['f'], x, 6, (176, 34, 52))
    s.fill(HAT['t'], hair, 2, 2, 6, 6, 2, 5); s.fill(HAT['b'], hair, 2, 0, 6, 3, 1, 5)     # el moño
    for y in range(3): s.dot(HAT['l'], 3 + y % 2, y, (236, 232, 222)); s.dot(HAT['l'], 4, y, (206, 200, 190))
    s.dot(HAT['l'], 3, 3, BRASS[5])
    gown, glove = ramp('4a0c1e 6a1430 8d2040 b03353 cf5470'), ramp('1d1a24 2c2836 3e394a 544e62')
    s.wrap(BODY, gown, 2, 12, 1, 4, 'd'); s.fill(BODY['f'], PALE, 0, 0, 8, 2, 2, 5); s.fill(BODY['b'], PALE, 0, 0, 8, 4, 2, 5)
    for x in (0, 7): s.dot(BODY['f'], x, 1, gown[3]); s.dot(BODY['f'], x, 0, gown[3])
    for x in (2, 3, 4, 5): s.dot(BODY['f'], x, 1 if x in (3, 4) else 0, (240, 222, 150))   # el collar
    for x, y in ((1, 3), (4, 4), (6, 3), (2, 6), (5, 7), (3, 9), (6, 10), (1, 10)): s.dot(BODY['f'], x, y, (255, 200, 210))
    s.wrap(ARM, PALE, 0, 4, 2, 4); s.wrap(ARM, glove, 4, 12, 1, 3, 'd')
    for face in SIDES: s.fill(ARM[face], BRASS, 0, 4, 99, 5, 3, 5)
    s.wrap(SKIRT, gown, 0, 11, 1, 4, ''); s.wrap(LEG, gown, 0, 9, 0, 2); s.wrap(LEG, glove, 9, 12, 1, 3, 'd')
    for face in SIDES:
        for x in range(4): s.dot(SKIRT[face], x, 10, gown[4 if x % 2 else 2])
    return s


def ovidio():
    """Gorra de cochero, guardapolvo, bigote blanco y un reloj en cada muñeca."""
    s = someone('ovidio', BROWN, GREY, (58, 44, 34), front=1)
    wrinkles(s, BROWN)
    for x in range(1, 7): s.dot(HEAD['f'], x, 5 if x in (1, 6) else 6, GREY[4 if x % 2 else 3])
    cap, dust = ramp('252a33 343b47 464f5e 5b6577'), ramp('7a6a4a 95835f ae9c76 c6b690 dacdac')
    s.wrap(HAT, cap, 0, 3, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], SOOT, 0, 2, 99, 3, 1, 2)
    s.dot(HAT['f'], 3, 1, BRASS[5]); s.dot(HAT['f'], 4, 1, BRASS[4])
    for x in range(1, 7): s.dot(HAT['f'], x, 3, SOOT[1])                                   # la visera
    s.wrap(BODY, dust, low=1, high=4); s.wrap(ARM, dust, 0, 9, 1, 4)
    for face in SIDES: s.fill(ARM[face], BRASS, 0, 9, 99, 10, 2, 5)                        # los relojes
    s.dot(ARM['r'], 1, 9, (246, 246, 236)); s.dot(ARM['r'], 2, 9, (246, 246, 236)); s.dot(ARM['f'], 1, 9, (246, 246, 236))
    s.fill(BODY['f'], WHITE, 3, 0, 5, 3, 3, 5); s.dot(BODY['f'], 3, 2, (60, 78, 120)); s.dot(BODY['f'], 4, 2, (48, 64, 104))
    for y in (4, 6, 8, 10): s.dot(BODY['f'], 4, y, SHOE[1])
    s.wrap(SKIRT, dust, 0, 8, 1, 3, '')
    for y in range(8): s.dot(SKIRT['f'], 3, y, dust[0])
    s.wrap(LEG, DARK, 0, 7, 1, 3); s.wrap(LEG, SHOE, 7, 12, 1, 4, 'd')
    return s


def remedios():
    """Veinte años guardando una cámara: traje azul de plancha, moño de acero y tres llaves al cuello."""
    hair = ramp('6e6a68 87827f a19b97 bab4af d0cbc6')
    s = someone('remedios', DEEP, hair, (72, 50, 32), True, 1)
    wrinkles(s, DEEP)
    s.fill(HAT['t'], hair, 2, 3, 6, 7, 2, 5); s.fill(HAT['b'], hair, 2, 1, 6, 4, 1, 5)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 3, hair[1])
    suit = ramp('18233f 223156 2f426f 405789 566ea1')
    s.wrap(BODY, suit, low=1, high=3); s.wrap(ARM, suit, 0, 10, 1, 3)
    for face in SIDES: s.fill(ARM[face], WHITE, 0, 9, 99, 10, 3, 5)
    for y in range(4):
        for x in range(2 + y // 2, 6 - y // 2): s.dot(BODY['f'], x, y, WHITE[3 + (x + y) % 2])
    for x, y in ((2, 3), (4, 4), (6, 3)): s.dot(COAT['f'], x - (x == 6), y, BRASS[5]); s.dot(COAT['f'], x - (x == 6), y + 1, BRASS[3]); s.dot(COAT['f'], x - (x == 6), y + 2, BRASS[5])
    for x, y in ((2, 1), (3, 2), (5, 1), (4, 3)): s.dot(COAT['f'], x, y, BRASS[2])          # el cordón de las llaves
    belt(s, 9, SHOE, BRASS[5])
    s.wrap(SKIRT, suit, 0, 8, 1, 3, ''); s.wrap(LEG, suit, 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def guardia():
    """Un guardia cualquiera: capote gris, gorra de plato y la misma cara de sueño que los demás."""
    s = someone('guardia', TAN, ramp('2a2018 3b2d22 4f3d2e 64503e'), (70, 78, 84), front=1)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 5, TAN[1])
    cap, coat = ramp('2b2f38 3a404c 4c5462 616a7a'), ramp('3c4450 4d5765 606c7c 768394 8f9bac')
    s.wrap(HAT, cap, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], RED, 0, 2, 99, 3, 1, 3)
    s.dot(HAT['f'], 3, 1, BRASS[5]); s.dot(HAT['f'], 4, 1, BRASS[5])
    for x in range(1, 7): s.dot(HAT['f'], x, 3, SOOT[1])
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 10, 1, 3)
    for face in SIDES: s.fill(ARM[face], RED, 0, 8, 99, 9, 1, 3)
    for y in (1, 3, 5, 7): s.dot(BODY['f'], 2, y, BRASS[5]); s.dot(BODY['f'], 5, y, BRASS[5])
    for x in (0, 1, 6, 7): s.dot(BODY['f'], x, 0, BRASS[4])                               # las hombreras
    belt(s, 8, SHOE, BRASS[5])
    s.wrap(SKIRT, coat, 0, 5, 1, 3, ''); s.wrap(LEG, cap, 0, 7, 0, 2); s.wrap(LEG, SHOE, 7, 12, 1, 3, 'd')
    return s


def capo():
    """Cabeza de una de las familias: traje a rayas, flor en el ojal y el sombrero puesto hasta que lo merezcas."""
    s = someone('capo', PALE, ramp('1c1815 2b2521 3d352f 51473f'), (44, 52, 48), front=1)
    wrinkles(s, PALE)
    for x in (2, 3, 4, 5): s.dot(HEAD['f'], x, 6, (52, 44, 38))
    hat, suit = ramp('17171c 222229 303039 40404b'), ramp('1f2026 2c2d35 3b3c46 4c4d58 62636f')
    s.wrap(HAT, hat, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], WHITE, 0, 2, 99, 3, 2, 4); s.fill(HAT[face], hat, 0, 3, 99, 4, 2, 4)
    s.wrap(BODY, suit, low=0, high=2); s.wrap(ARM, suit, 0, 10, 0, 2)
    for box_ in (BODY, ARM):
        for face in SIDES:
            for x in range(1, box_[face][2], 3):
                for y in range(0, 10): s.dot(box_[face], x, y, suit[4])
    for y in range(5):
        for x in range(3 - (y < 2), 5 + (y < 2)): s.dot(BODY['f'], x, y, WHITE[3 + x % 2])
    for y in range(1, 6): s.dot(BODY['f'], 3 + y % 2, y, RED[2 + y % 2])
    s.dot(COAT['f'], 1, 2, (226, 40, 58)); s.dot(COAT['f'], 1, 3, (54, 112, 54))           # el clavel
    belt(s, 9, SHOE, BRASS[5])
    s.wrap(LEG, suit, 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 4, 'd')
    return s


def funcionario():
    """Visera verde, manguitos y tres bolígrafos: apunta todo lo que pasa en la ciudad de noche."""
    s = someone('funcionario', PALE, ramp('6b4a2c 87603b a3784c bc9162'), (88, 104, 112), front=1)
    frame = (58, 48, 44)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 3, frame); s.dot(HAT['f'], x, 5, frame)
    for x in (0, 3, 4, 7): s.dot(HAT['f'], x, 4, frame)
    eye, shirt, knit = ramp('1e5a34 2b7846 3b975a 55b573'), ramp('b9b6a8 cdcabd dedcd1 ecebe3'), ramp('5b3a28 754c35 906145 aa7957')
    for face in SIDES: s.fill(HAT[face], eye, 0, 1, 99, 2, 0, 3)
    for x in range(8): s.dot(HAT['f'], x, 2, eye[3 if x % 2 else 2])
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 6, 1, 3); s.wrap(ARM, SOOT, 6, 11, 0, 2)
    s.fill(BODY['f'], knit, 0, 2, 8, 10, 1, 3); s.fill(BODY['b'], knit, 0, 0, 8, 10, 1, 3)
    for y in range(4):
        for x in range(3 - (y < 2), 5 + (y < 2)): s.dot(BODY['f'], x, y, shirt[2 + x % 2])
    for y in range(1, 4): s.dot(BODY['f'], 3, y, (52, 70, 120)); s.dot(BODY['f'], 4, y, (66, 88, 146))
    for x, c in ((5, (40, 70, 170)), (6, (180, 40, 40)), (7, (30, 30, 34))): s.dot(COAT['f'], x, 4, c); s.dot(COAT['f'], x, 5, IRON[4])
    belt(s, 10, SHOE, IRON[4])
    s.wrap(LEG, ramp('4b4a44 605f57 77756b'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def ladron():
    """Antifaz, jersey a rayas y gorro de lana: se ha vestido de ladrón, y es el único momento en que lo parece."""
    s = someone('ladron', TAN, ramp('3d2a1a 543b26 6d5036 876748'), (70, 92, 60), front=1)
    for x in range(8):
        s.dot(HAT['f'], x, 3, SOOT[1])
        if x not in (1, 2, 5, 6): s.dot(HAT['f'], x, 4, SOOT[1])
    for face in 'rlb': s.fill(HAT[face], SOOT, 0, 3, 99, 4, 1, 2)
    wool = ramp('24262c 33363e 454954 5a5f6c')
    s.wrap(HAT, wool, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], wool, 0, 2, 99, 3, 2, 4)
    for box_ in (BODY, ARM):
        for face in SIDES:
            for y in range(0, 10): s.fill(box_[face], SOOT if y // 2 % 2 else WHITE, 0, y, 99, y + 1, 1 if y // 2 % 2 else 2, 2 if y // 2 % 2 else 5)
    s.wrap(ARM, SHOE, 10, 12, 1, 3, 'd'); belt(s, 10, SHOE, IRON[4])
    s.wrap(LEG, DARK, 0, 9, 1, 3); s.wrap(LEG, SHOE, 9, 12, 0, 2, 'd')
    s.fill(LEG['f'], ramp('7a5c2e 967442 b08c56'), 0, 5, 2, 7, 0, 2)                       # un remiendo
    return s


def dueno():
    """Capa de segunda mano, perilla y unos papeles que no son suyos."""
    hair = ramp('14161c 20242c 2f343f 414754')
    s = someone('dueno', PALE, hair, (96, 62, 30), True, 2)
    for y in (6, 7): s.dot(HEAD['f'], 3, y, hair[1]); s.dot(HEAD['f'], 4, y, hair[2])
    for x in (2, 5): s.dot(HEAD['f'], x, 5, hair[2])
    cape, silk, gold = ramp('2b1638 3d2150 532f6b 6b4187 8557a2'), ramp('8f8a7c a9a495 c3beae dad6c8'), BRASS
    s.wrap(BODY, silk, low=1, high=3); s.wrap(ARM, silk, 0, 10, 1, 3)
    s.wrap(COAT, cape, 0, 12, 1, 4, ''); s.im.paste((0, 0, 0, 0), (COAT['f'][0] + 2, COAT['f'][1] + 1, COAT['f'][0] + 6, COAT['f'][1] + 12))
    s.wrap(SLEEVE, cape, 0, 6, 1, 4, 't')
    for face in SIDES: s.fill(SLEEVE[face], gold, 0, 5, 99, 6, 2, 5)
    s.dot(COAT['f'], 3, 1, gold[5]); s.dot(COAT['f'], 4, 1, gold[4]); s.dot(COAT['f'], 2, 1, gold[3]); s.dot(COAT['f'], 5, 1, gold[3])
    s.fill(BODY['f'], WHITE, 4, 5, 6, 9, 3, 5)                                             # los papeles
    for y in (6, 7): s.dot(BODY['f'], 4, y, SOOT[2])
    belt(s, 9, SHOE, gold[5])
    s.wrap(SKIRT, cape, 0, 9, 0, 3, ''); s.im.paste((0, 0, 0, 0), (SKIRT['f'][0], SKIRT['f'][1], SKIRT['f'][0] + 4, SKIRT['f'][1] + 12))
    s.wrap(LEG, DARK, 0, 7, 1, 3); s.wrap(LEG, SHOE, 7, 12, 1, 4, 'd')
    return s


def perseguidor():
    """Gabardina, lupa en el bolsillo y un bigote de quita y pon: lleva tres años buscando a alguien que no sabe cómo es."""
    s = someone('perseguidor', TAN, ramp('5a3418 774822 94602f b07a42'), (64, 78, 110), front=1)
    false = ramp('1a1310 261c16 33271e')
    for x in (2, 3, 4, 5): s.dot(HAT['f'], x, 5, false[1 + x % 2])
    for x in (1, 6): s.dot(HAT['f'], x, 6, false[1])
    hat, mac = ramp('3b2f22 4d3e2d 614f3a 766149'), ramp('84693f a08250 ba9a62 cfb178 e0c791')
    s.wrap(HAT, hat, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], false, 0, 2, 99, 3, 0, 2); s.fill(HAT[face], hat, 0, 3, 99, 4, 2, 4)
    s.fill(BODY['f'], WHITE, 3, 0, 5, 3, 3, 5); s.dot(BODY['f'], 3, 1, RED[2]); s.dot(BODY['f'], 4, 2, RED[3])
    s.wrap(COAT, mac, 0, 12, 1, 4, ''); s.im.paste((0, 0, 0, 0), (COAT['f'][0] + 3, COAT['f'][1], COAT['f'][0] + 5, COAT['f'][1] + 3))
    s.wrap(ARM, mac, 0, 10, 1, 4, 't')
    for face in SIDES: s.fill(ARM[face], mac, 0, 8, 99, 9, 0, 1)
    for y in (4, 6): s.dot(COAT['f'], 2, y, SHOE[1]); s.dot(COAT['f'], 5, y, SHOE[1])
    for x, y in ((6, 1), (7, 1), (6, 2), (7, 2)): s.dot(COAT['f'], x, y, (176, 214, 230))  # la lupa
    s.dot(COAT['f'], 6, 3, BRASS[4]); s.fill(COAT['f'], SHOE, 0, 8, 8, 9, 1, 3); s.dot(COAT['f'], 3, 8, BRASS[5]); s.dot(COAT['f'], 4, 8, BRASS[4])
    s.wrap(SKIRT, mac, 0, 8, 1, 3, ''); s.wrap(LEG, ramp('35343a 44434a 55545c'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


def dalia_cara():
    """Luna sin sombrero ni gafas, y sin el guante de una mano. Tiene los ojos de alguien que está a punto de reírse."""
    hair = ramp('17120f 241c17 342922 463830 5a4a3f')
    s = someone('dalia_cara', PALE, hair, (74, 124, 108), True, 2)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (226, 160, 140)); s.dot(HEAD['f'], x, 3, hair[1])
    for x in (3, 4): s.dot(HEAD['f'], x, 6, (168, 78, 74))
    s.dot(HEAD['f'], 5, 5, PALE[3]); s.dot(HEAD['f'], 2, 6, PALE[2]); s.dot(HEAD['f'], 5, 6, (168, 78, 74)); s.dot(HEAD['f'], 6, 5, (168, 78, 74)) # media sonrisa
    s.wrap(HAT, hair, 0, 1, 2, 4, 't')
    for y in range(8): s.dot(HAT['b'], 2, y, hair[3]); s.dot(HAT['b'], 5, y, hair[1])
    coat = ramp('5a4a2e 75623f 907b53 a9936a')
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 8, 1, 3)
    for face in SIDES: s.fill(ARM[face], coat, 0, 8, 99, 9, 0, 1)
    one_arm(s, 'left', 'arm', SHOE, 8, 12, 1, 4, True)
    s.fill(BODY['f'], SNOW, 3, 0, 5, 4, 2, 4); belt(s, 9, SHOE, BRASS[4])
    s.wrap(LEG, ramp('3a3026 4b3f33 5e5042'), 0, 8, 0, 2); s.wrap(LEG, SHOE, 8, 12, 1, 3, 'd')
    return s


# ── «La misma cuenta» ──

def genaro():
    """Casco con lámpara, tirantes y la cara tiznada. Presta al cuarenta y lo lleva apuntado en el bolsillo."""
    s = someone('genaro', TAN, ramp('2a1e16 3e2d21 54402f 6b533e'), (70, 52, 36), front=1)
    wrinkles(s, TAN)
    for x in range(1, 7): s.dot(HEAD['f'], x, 6, (62, 45, 33) if x % 2 else (84, 64, 47))
    for x in (1, 6): s.dot(HEAD['f'], x, 7, (62, 45, 33))
    for x, y in ((1, 5), (6, 3), (5, 5)): s.dot(HEAD['f'], x, y, TAN[0])                   # tizne
    helm, lamp = ramp('8a6a14 ab871f c9a42e e0c04a f0d878'), (255, 250, 214)
    s.wrap(HAT, helm, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], helm, 0, 2, 99, 3, 0, 2)
    for x in (3, 4): s.dot(HAT['f'], x, 0, IRON[2]); s.dot(HAT['f'], x, 1, lamp)
    shirt, pants = ramp('6a3226 824232 9a5542 b46d57'), ramp('2c3440 3a4452 4a5666 5e6b7c')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 6, 1, 3)
    for y in range(8):
        for x in (1, 6): s.dot(BODY['f'], x, y, SHOE[2]); s.dot(BODY['b'], x, y, SHOE[2])
    s.fill(BODY['f'], WHITE, 4, 3, 6, 5, 3, 5); s.dot(BODY['f'], 5, 4, (90, 90, 120))      # la libreta de las deudas
    belt(s, 8, SHOE, BRASS[4])
    for face in SIDES: s.dot(ARM[face], 1, 9, SOOT[2]); s.dot(ARM[face], 2, 11, SOOT[1])
    s.wrap(LEG, pants, 0, 8, 0, 3); s.wrap(LEG, SHOE, 8, 12, 0, 2, 'd')
    return s


def tomasa():
    """Delantal verde, moño prieto, pendientes y una balanza asomando del bolsillo."""
    hair = ramp('3c1f14 54301f 6f432c 8a5a3e')
    s = someone('tomasa', PALE, hair, (60, 88, 60), True, 1)
    s.fill(HAT['t'], hair, 2, 2, 6, 6, 1, 4); s.fill(HAT['b'], hair, 2, 0, 6, 3, 1, 4)
    for face, x in (('r', 5), ('l', 2)): s.dot(HEAD[face], x, 5, BRASS[5])
    for x in (3, 4): s.dot(HEAD['f'], x, 6, (176, 62, 62))
    dress, apron = ramp('8c6f8e a587a6 bd9fbd d4bad3'), ramp('1f5a3c 2b7350 3c8d66 56a87e')
    s.wrap(BODY, dress, low=1, high=3); s.wrap(ARM, dress, 0, 5, 1, 3); s.wrap(ARM, WHITE, 4, 5, 3, 4, '')
    s.fill(BODY['f'], apron, 1, 2, 7, 12, 1, 4)
    for x in (1, 6): s.fill(BODY['f'], apron, x, 0, x + 1, 2, 2, 3)
    for face in 'rlb': s.fill(BODY[face], apron, 0, 7, 99, 8, 0, 2)
    s.fill(COAT['b'], apron, 3, 7, 5, 11, 1, 3)
    for x in (4, 5, 6): s.dot(COAT['f'], x, 8, BRASS[4])                                   # la balanza
    s.dot(COAT['f'], 5, 7, BRASS[5]); s.dot(COAT['f'], 4, 9, IRON[4]); s.dot(COAT['f'], 6, 9, IRON[3])
    s.wrap(SKIRT, dress, 0, 9, 1, 3, ''); s.fill(SKIRT['f'], apron, 0, 0, 4, 7, 1, 4)
    s.wrap(LEG, WHITE, 0, 10, 1, 3); s.wrap(LEG, SHOE, 10, 12, 1, 3, 'd')
    return s


def rita():
    """Dos coletas tiesas, peto vaquero y una mochila más grande que ella. Hoy es jueves."""
    hair = ramp('1c1512 2c211b 3e3027 534137')
    s = someone('rita', BROWN, hair, (70, 46, 28), True, 2)
    for face, x in (('r', 5), ('l', 1)):
        s.fill(HAT[face], hair, x, 2, x + 2, 7, 1, 4)
        for d in (0, 1): s.dot(HAT[face], x + d, 2, (236, 196, 60))
    for x in range(3, 5): s.dot(HEAD['f'], x, 6, WHITE[4])
    s.dot(HEAD['f'], 5, 6, BROWN[0])                                                       # le falta un diente, y sonríe
    shirt, denim = ramp('c8a028 dcb63c edcb5c f8de88'), ramp('2b4a78 375b90 466ea8 5b85bf')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 4, 1, 3)
    for face in SIDES: s.fill(BODY[face], denim, 0, 6, 99, 12, 0, 3)
    s.fill(BODY['f'], denim, 2, 3, 6, 6, 1, 3)
    for x in (2, 5): s.fill(BODY['f'], denim, x, 0, x + 1, 3, 1, 3); s.dot(BODY['f'], x, 3, BRASS[5])
    pack = ramp('8c2a3a a83a4c c44f62 dc6c7e')
    s.fill(COAT['b'], pack, 0, 0, 8, 11, 0, 3); s.fill(COAT['b'], pack, 2, 5, 6, 9, 2, 4)
    for x in (1, 6): s.fill(COAT['f'], pack, x, 0, x + 1, 8, 1, 3)
    for x in range(3, 5): s.dot(COAT['b'], x, 5, BRASS[4])
    s.wrap(LEG, denim, 0, 10, 0, 3); s.wrap(LEG, ramp('d8d8dc ebebef fafafc'), 10, 12, 0, 2, 'd')
    for y in (4, 5): s.dot(LEG['f'], 2, y, (226, 120, 90))                                 # un parche
    return s


def celia():
    """Gorro y chubasquero amarillos, y debajo un jersey que pica solo de verlo."""
    hair = ramp('6a4a2a 85603a a07a4e bb9668')
    s = someone('celia', TAN, hair, (52, 104, 120), True, 2)
    wrinkles(s, TAN)
    oil, knit = ramp('b8860f d09e1c e6b730 f4cd54 fbe08a'), ramp('2e4a5c 3d5e72 4f748a 678da3')
    s.wrap(HAT, oil, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], oil, 0, 2, 99, 3, 0, 1)
    s.fill(HAT['b'], oil, 0, 2, 8, 5, 1, 3)
    s.wrap(BODY, oil, low=1, high=4); s.wrap(ARM, oil, 0, 10, 1, 4)
    for y in range(12):
        for x in (3, 4): s.dot(BODY['f'], x, y, knit[1 + (x + y) % 3])
    for y in (3, 6, 9): s.dot(BODY['f'], 5, y, SOOT[1])
    for face in SIDES: s.fill(ARM[face], oil, 0, 9, 99, 10, 0, 1)
    s.wrap(SKIRT, oil, 0, 5, 1, 3, '')
    for y in range(5): s.dot(SKIRT['f'], 3, y, oil[0])
    s.wrap(LEG, DARK, 0, 6, 1, 3); s.wrap(LEG, ramp('1f4a3c 2c6250 3d7c67'), 6, 12, 0, 2, 'd')
    return s


def bartolo():
    """Servilleta puesta, mofletes y un tenedor en el bolsillo por si acaso."""
    s = someone('bartolo', PALE, ramp('5a3a1c 744e28 8f6537 aa7e4a'), (78, 60, 44), front=1)
    for x, y in ((1, 5), (6, 5), (0, 5), (7, 5)): s.dot(HEAD['f'], x, y, (226, 142, 120))
    for x in range(2, 6): s.dot(HEAD['f'], x, 6, (150, 78, 62) if x in (3, 4) else PALE[2])
    shirt, vest = ramp('d2d6dc e0e3e8 eceef2 f8f9fb'), ramp('4a2e44 5e3d57 74506c 8c6784')
    s.wrap(BODY, shirt, low=0, high=3); s.wrap(ARM, shirt, 0, 9, 0, 3)
    for face in SIDES: s.fill(BODY[face], vest, 0, 1, 99, 10, 0, 3)
    for y, a, e in ((0, 1, 7), (1, 1, 7), (2, 1, 7), (3, 2, 6), (4, 2, 6), (5, 3, 5)): s.fill(COAT['f'], WHITE, a, y, e, y + 1, 3, 5)
    for x, y in ((3, 2), (5, 3)): s.dot(COAT['f'], x, y, (196, 70, 44))                    # salsa
    for y in (6, 7): s.dot(COAT['f'], 6, y, IRON[5] if y == 6 else IRON[3])
    s.dot(COAT['f'], 5, 6, IRON[4])
    belt(s, 10, SHOE, BRASS[4])
    s.wrap(LEG, ramp('3a3a30 4a4a3e 5c5c4d'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def pura():
    """Noventa y un años, chal rosa, collar de perlas y un paraguas de caballero que no es suyo."""
    s = someone('pura', PALE, SNOW, (104, 128, 150), front=1)
    wrinkles(s, PALE)
    for x in (2, 5): s.dot(HEAD['f'], x, 5, PALE[2])
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (226, 160, 150))
    s.fill(HAT['t'], SNOW, 0, 0, 8, 8, 1, 5); s.fill(HAT['b'], SNOW, 0, 0, 8, 4, 1, 4)
    for face in 'rl': s.fill(HAT[face], SNOW, 0, 0, 8, 3, 1, 4)
    dress, shawl = ramp('39465c 4a5970 5e6e88 76879f'), ramp('b26a80 c98398 dd9fb1 edbdca')
    s.wrap(BODY, dress, low=1, high=3); s.wrap(ARM, dress, 0, 10, 1, 3)
    s.wrap(COAT, shawl, 0, 4, 0, 3, '')
    for face in SIDES:
        for x in range(0, COAT[face][2], 2): s.dot(COAT[face], x, 4, shawl[3])
        s.fill(SLEEVE[face], shawl, 0, 0, 99, 5, 0, 3)
    for x in range(2, 6): s.dot(COAT['f'], x, 1 if x in (3, 4) else 0, SNOW[5])            # las perlas
    s.wrap(SKIRT, dress, 0, 10, 1, 3, ''); s.wrap(LEG, WHITE, 0, 10, 1, 3); s.wrap(LEG, SHOE, 10, 12, 1, 2, 'd')
    one_arm(s, 'right', 'sleeve', SOOT, 8, 12, 0, 2)                                       # el paraguas, del brazo
    one_arm(s, 'right', 'sleeve', ramp('6a4420 85592d a0713f'), 7, 8, 0, 2)
    return s


def eusebio():
    """Uniforme azul de cartero, gorra con chapa y una bolsa de la que asoman sobres ya abiertos."""
    s = someone('eusebio', DEEP, ramp('16120f 241d18 342b24 463b32'), (66, 46, 30), front=1)
    for x in range(2, 6): s.dot(HEAD['f'], x, 6, (36, 28, 22))                             # bigotito
    for x in (2, 5): s.dot(HEAD['f'], x, 2, (36, 28, 22)); s.dot(HEAD['f'], x + (1 if x == 5 else -1), 3, (36, 28, 22))
    blue = ramp('1c3768 274882 345b9c 4772b4 628cc9')
    s.wrap(HAT, blue, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], SOOT, 0, 2, 99, 3, 0, 2)
    for x in (3, 4): s.dot(HAT['f'], x, 1, BRASS[5])
    s.wrap(BODY, blue, low=1, high=4); s.wrap(ARM, blue, 0, 10, 1, 4)
    for face in SIDES: s.fill(ARM[face], BRASS, 0, 9, 99, 10, 3, 5)
    for y in (2, 4, 6): s.dot(BODY['f'], 4, y, BRASS[5])
    for i in range(8): s.dot(COAT['f'], min(7, i), i, SHOE[3]); s.dot(COAT['b'], max(0, 7 - i), i, SHOE[3])
    for face in 'fl': s.fill(COAT[face], SHOE, 5 if face == 'f' else 0, 7, 8 if face == 'f' else 4, 12, 1, 4)
    for x in (5, 6, 7): s.dot(COAT['f'], x, 7, WHITE[4 if x % 2 else 3])                   # los sobres
    s.dot(COAT['l'], 1, 7, WHITE[4]); s.dot(COAT['l'], 2, 7, WHITE[3]); s.dot(COAT['f'], 6, 8, (190, 50, 50))
    s.wrap(LEG, blue, 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    return s


def lazaro():
    """Abrigo gris, cara de cualquiera y las manos azules de frío. Debajo, el chaleco de la ventanilla, con la chapa aún puesta."""
    hair = ramp('5c564e 6e675e 80796f 938b81')
    s = someone('lazaro', PALE, hair, (116, 130, 138), front=1)
    wrinkles(s, PALE)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 3, hair[1])
    coat, vest, ice = ramp('4a4d52 5c6066 6f737a 84888f 9a9ea5'), ramp('2c4440 3a5751 4b6b64'), ramp('6f93ad 8fb2c9 b2d0e2 d6eaf5')
    s.wrap(BODY, vest, low=0, high=2); s.wrap(ARM, coat, 0, 10, 1, 4)
    for face in SIDES: s.fill(ARM[face], ice, 0, 10, 99, 12, 0, 3)
    s.fill(ARM['d'], ice, 0, 0, 4, 4, 1, 3)
    for y in range(3):
        for x in (3, 4): s.dot(BODY['f'], x, y, WHITE[4])
    s.dot(BODY['f'], 3, 2, (60, 64, 72)); s.dot(BODY['f'], 4, 3, (60, 64, 72))
    s.dot(BODY['f'], 5, 4, BRASS[4])                                                       # la chapa: «Ventanilla 1»
    s.wrap(COAT, coat, 0, 12, 1, 4, '')
    for y in range(12):                                                                    # abierto por delante
        for x in range(3 - (y > 7), 5 + (y > 7)): s.im.putpixel((COAT['f'][0] + x, COAT['f'][1] + y), (0, 0, 0, 0))
        s.dot(COAT['f'], 2 - (y > 7), y, coat[0]); s.dot(COAT['f'], 5 + (y > 7), y, coat[0])
    for x in (1, 6): s.dot(COAT['f'], x, 0, coat[4]); s.dot(COAT['f'], x, 1, coat[4])
    s.wrap(SKIRT, coat, 0, 9, 1, 3, '')
    s.wrap(LEG, ramp('34373c 42464c 52565d'), 0, 9, 0, 2); s.wrap(LEG, SHOE, 9, 12, 0, 2, 'd')
    return s


def mina():
    """Un abrigo de alguien mucho más grande, con las mangas hasta los dedos, y un gorro de lana."""
    hair = ramp('2e2030 42304a 58425f 6f5877')
    s = someone('mina', PALE, hair, (84, 110, 150), True, 2)
    eyes(s, PALE, (84, 110, 150), True)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (196, 168, 190))                               # el frío, en los mofletes
    wool, coat = ramp('7a3038 94404a ae545f c56d78'), ramp('5a4630 6e583e 846c4f 9a8163 b0977a')
    s.wrap(HAT, wool, 0, 2, 0, 3, 't')
    for face in SIDES:
        for x in range(8): s.dot(HAT[face], x, 2, WHITE[4 if x % 2 else 3])
    for x, y in ((3, 3), (4, 3), (3, 4), (4, 4)): s.dot(HAT['t'], x, y, WHITE[5])           # el pompón
    s.wrap(BODY, coat, low=1, high=4); s.wrap(ARM, coat, 0, 11, 1, 4); s.wrap(SLEEVE, coat, 6, 11, 0, 3, '')
    for face in SIDES: s.fill(ARM[face], ramp('9cbcd2 bcd6e6 dcecf5'), 0, 11, 99, 12, 0, 2)
    for y in range(12): s.dot(BODY['f'], 4, y, coat[0])
    for y in (2, 5, 8): s.dot(BODY['f'], 5, y, SHOE[1]); s.dot(BODY['f'], 3, y, SHOE[1])
    s.wrap(COAT, coat, 0, 2, 2, 5, '')
    s.wrap(SKIRT, coat, 0, 10, 0, 3, '')
    for y in range(10): s.dot(SKIRT['f'], 3, y, coat[0])
    s.wrap(LEG, WHITE, 0, 9, 1, 3); s.wrap(LEG, ramp('2e3440 3d4554 4f596b'), 9, 12, 0, 2, 'd')
    return s


# ── La aldea de los humanos. Se llaman por lo que hacen: el nombre de cada cual va en los textos ──

FEATHER, FLEECE = ramp('0c0c11 16161e 22222d 32323f 484859'), ramp('3a3f46 4a5059 5c636d 727a85 8b939e a6adb7')


def feather(s, face, x, y, tall=3):
    """Una pluma negra, con su brillo azulado."""
    for i in range(tall): s.dot(face, x, y + i, FEATHER[4 if i == 0 else 2]); s.dot(face, x + 1, y + i, FEATHER[1 if i < tall - 1 else 3])


def mark(s, face, x, y, pal):
    """El ala que llevan todos cosida en alguna parte."""
    for dx, dy in ((0, 1), (1, 0), (2, 0), (3, 0), (1, 1), (2, 1), (2, 2)): s.dot(face, x + dx, y + dy, pal)


def village(name, skin, hair, eye, cloth, long=False, front=2, legs=None):
    """Lo que llevan todos: lana, un fajín oscuro y botas altas."""
    s = someone(name, skin, hair, eye, long, front)
    s.wrap(BODY, cloth, low=1, high=4); s.wrap(ARM, cloth, 0, 9, 1, 4)
    belt(s, 8, FEATHER, FEATHER[4])
    s.wrap(LEG, legs or ramp('2d2a28 3c3835 4c4743 5d5751'), 0, 7, 0, 3); s.wrap(LEG, SHOE, 7, 12, 1, 3, 'd')
    s.wrap(SKIRT, cloth, 0, 4, 1, 4, '')
    return s


def ala_guardia():
    """Diecisiete años, las botas de otra persona y plumas negras en el pelo."""
    hair = ramp('3b1a10 54271a 6f3826 8c4c34 a86548 c28262')
    s = village('ala_guardia', TAN, hair, (92, 132, 84), ramp('32402e 41523b 53684b 687f5e 82987a'), True, 3)
    for x, y in ((1, 5), (2, 5), (5, 5), (6, 5)): s.dot(HEAD['f'], x, y, TAN[2])           # pecas
    feather(s, HAT['r'], 4, 1, 4); feather(s, HAT['r'], 6, 2, 3); feather(s, HAT['l'], 1, 1, 4)
    for x in range(8): s.dot(HAT['f'], x, 1, SHOE[3]); s.dot(HAT['b'], x, 1, SHOE[2])      # la cinta
    for face in 'rl':
        for x in range(8): s.dot(HAT[face], x, 1, SHOE[3]) if face == 'l' and x not in (1, 2) else None
    s.wrap(COAT, FEATHER, 0, 3, 1, 4, '')                                                 # la capa corta, de plumas
    for face in SIDES:
        for x in range(0, 8, 2): s.dot(COAT[face], x, 3, FEATHER[2]); s.dot(COAT[face], x, 4, FEATHER[1])
    mark(s, BODY['f'], 4, 5, WHITE[3])
    big = ramp('4a2f1c 63412a 7e563a 99704f b58b69')
    s.wrap(LEG, big, 5, 12, 1, 4, 'd'); s.wrap(SKIRT, big, 5, 7, 2, 5, '')                 # las botas, que le sobran
    for face in SIDES: s.dot(SKIRT[face], 1, 7, big[0])
    return s


def ala_mayor():
    """Muy mayor, muy recta y de gris. Al cuello, el medallón."""
    white = ramp('9a9ca6 b2b4bd c9cad1 dcdde2 eeeef1')
    s = village('ala_mayor', PALE, white, (108, 124, 150), FLEECE, True, 1)
    wrinkles(s, PALE)
    for x in (2, 5): s.dot(HEAD['f'], x, 3, white[1])
    s.fill(HAT['t'], white, 2, 2, 6, 6, 1, 4); s.fill(HAT['b'], white, 2, 0, 6, 3, 1, 4)   # el moño
    feather(s, HAT['b'], 5, 0, 4)
    robe = ramp('23262c 30343c 3f444e 515763 666d7b 7f8694')
    s.wrap(BODY, robe, low=1, high=4); s.wrap(ARM, robe, 0, 11, 1, 4); s.wrap(SLEEVE, robe, 6, 11, 2, 5, '')
    s.wrap(LEG, robe, 0, 12, 0, 3); s.wrap(SKIRT, robe, 0, 12, 1, 4, '')
    s.wrap(COAT, FLEECE, 0, 3, 2, 5, '')                                                     # el chal
    silver = ramp('8d94a6 b4bbcb dde2ec f7f9fd')
    for i in range(3): s.dot(COAT['f'], i, 2 + i, silver[1]); s.dot(COAT['f'], 7 - i, 2 + i, silver[1])
    for x in range(2, 6):
        for y in range(4, 8):
            if (x in (2, 5)) and (y in (4, 7)): continue
            s.dot(COAT['f'], x, y, silver[3 if y < 6 else 2])                              # el medallón
    for x, y in ((3, 5), (4, 5), (3, 6)): s.dot(COAT['f'], x, y, FEATHER[1])
    for y in range(12): s.dot(SKIRT['f'], 3, y, robe[0])
    return s


def twin(name, turned):
    """Los dos llevan la misma ropa, del revés uno del otro: media negra y media clara."""
    hair = ramp('15120f 221d18 322b24 453c33 5b5046')
    s = village(name, BROWN, hair, (120, 84, 40), FLEECE, front=2)
    dark, pale = ramp('1a1c22 262932 343843 464b58 5b6170'), ramp('8d8779 a59f90 bcb6a7 d1ccbe e3dfd4')
    for face in SIDES:
        x, y, w, h = BODY[face]
        half = w // 2
        left, right = (dark, pale) if (face in 'fb') == (turned == (face == 'f')) else (pale, dark)
        s.fill(BODY[face], left, 0, 0, half, 12, 1, 4); s.fill(BODY[face], right, half, 0, 99, 12, 1, 4)
    belt(s, 7, SHOE, BRASS[4])
    near, far = ('right', 'left') if turned else ('left', 'right')
    one_arm(s, near, 'arm', dark, 0, 9, 1, 4); one_arm(s, far, 'arm', pale, 0, 9, 1, 4)
    for limb, pal in ((near, pale), (far, dark)): one_arm(s, limb, 'skirt', pal, 0, 5, 1, 4)
    wrap = ramp('6a5f4d 85785f 9f9176 b9ab90')
    s.wrap(ARM, wrap, 9, 11, 0, 3, '')                                                     # las muñecas vendadas
    x = 1 if turned else 5
    feather(s, HAT['f'], x, 0, 3)
    mark(s, BODY['f'], 4 if turned else 0, 3, dark[0] if not turned else pale[4])
    return s


def ala_gemelo(): return twin('ala_gemelo', False)
def ala_otro(): return twin('ala_otro', True)


def ala_herrera():
    """Los brazos al aire, como troncos, y un mandil de cuero quemado."""
    hair = ramp('2a0f0c 411a14 5a281f 763a2d 93503f')
    s = village('ala_herrera', DEEP, hair, (196, 120, 50), ramp('5a2c1e 723a28 8b4b35 a45f46 ba775c'), front=1)
    s.wrap(ARM, DEEP, 0, 12, 1, 4, 'd'); s.wrap(ARM, ramp('5a2c1e 723a28 8b4b35'), 0, 2, 1, 3)
    for y in (4, 7): s.dot(ARM['f'], 1, y, DEEP[1]); s.dot(ARM['r'], 2, y + 1, DEEP[1])     # quemaduras
    for face in SIDES: s.fill(SLEEVE[face], SHOE, 0, 8, 99, 11, 1, 4)                       # las muñequeras
    for x in range(0, 4, 2): s.dot(SLEEVE['f'], x, 9, IRON[4])
    hide = ramp('2c1f16 3d2c20 523d2e 6a523f 83694f')
    s.fill(COAT['f'], hide, 1, 2, 7, 12, 1, 4); s.fill(SKIRT['f'], hide, 0, 0, 4, 8, 1, 4)
    for x in (1, 6): s.fill(COAT['f'], hide, x, 0, x + 1, 2, 3, 4)
    for x, y in ((2, 9), (5, 6), (4, 10), (3, 4)): s.dot(COAT['f'], x, y, SOOT[1])
    mark(s, COAT['f'], 2, 5, IRON[3])
    for face in SIDES: s.fill(HAT[face], SHOE, 0, 1, 99, 2, 2, 4)
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 1, IRON[4]); s.dot(HAT['f'], x, 2, SOOT[1])  # las gafas de fragua, subidas
    s.fill(HAT['b'], hair, 3, 4, 5, 8, 1, 4)
    return s


def ala_huesped():
    """Pelo blanco, la ropa buena muy usada y ojos de no haber dormido. Por los hombros le asoman plumas que no lleva cosidas."""
    white = ramp('a9abb4 bfc0c8 d3d4da e5e5ea f5f5f7')
    s = village('ala_huesped', PALE, white, (70, 72, 84), ramp('1b1b23 272731 353541 464654 5a5a6a'), True, 3)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 5, (134, 96, 104))                          # las ojeras
    wrinkles(s, PALE)
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 5, (134, 96, 104))
    for x in range(2, 6): s.dot(HEAD['f'], x, 7, white[2])
    s.wrap(COAT, FEATHER, 0, 4, 0, 4, ''); s.wrap(SLEEVE, FEATHER, 0, 5, 0, 4, '')
    for face in SIDES:
        for x in range(0, 8, 2): s.dot(COAT[face], x, 4, FEATHER[3]); s.dot(COAT[face], x, 5, FEATHER[1])
        for x in range(1, 4, 2): s.dot(SLEEVE[face], x, 5, FEATHER[3]); s.dot(SLEEVE[face], x, 6, FEATHER[0])
    for x in range(3, 5):
        for y in range(5): s.im.putpixel((COAT['f'][0] + x, COAT['f'][1] + y), (0, 0, 0, 0)); s.dot(BODY['f'], x, y, WHITE[2 + (x + y) % 2])
    for face in 'rl':
        for x in range(1, 4): s.dot(ARM[face], x, 11, FEATHER[1])                          # los dedos, ya negros
    s.wrap(ARM, FEATHER, 10, 12, 0, 2, 'd')
    s.wrap(SKIRT, FEATHER, 0, 9, 0, 3, '')
    return s


def ala_vecina():
    """Pañuelo de lana, delantal y una pluma prendida."""
    hair = ramp('4a3520 614729 7b5c37 967348 b18d5f')
    s = village('ala_vecina', PALE, hair, (84, 110, 90), ramp('4a2b33 613a43 7a4c56 94616b ad7a83'), True, 2)
    s.wrap(HAT, FLEECE, 0, 2, 2, 5, 't'); s.fill(HAT['b'], FLEECE, 1, 2, 7, 6, 1, 4)
    s.fill(BODY['f'], WHITE, 1, 5, 7, 12, 1, 4); s.fill(SKIRT['f'], WHITE, 0, 0, 4, 7, 1, 3)
    s.wrap(SKIRT, ramp('4a2b33 613a43 7a4c56 94616b'), 0, 10, 1, 4, ''); s.fill(SKIRT['f'], WHITE, 0, 0, 4, 7, 1, 3)
    feather(s, BODY['f'], 5, 1, 3)
    return s


def ala_vecino():
    """Chaleco de borrego, barba y las mangas subidas."""
    hair = ramp('2a2320 3b322d 4f443e 665952 80726a')
    s = village('ala_vecino', TAN, hair, (72, 60, 48), ramp('5b6066 72787f 8a9098 a3a9b0 bcc1c7'), front=2)
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, hair[1 + x % 2])
    for x in (1, 2, 5, 6): s.dot(HEAD['f'], x, 6, hair[2])
    fleece = ramp('8f8571 a79d88 beb5a1 d3ccba e6e1d3')
    s.wrap(COAT, fleece, 0, 8, 1, 5, '')
    for y in range(8):
        for x in (3, 4): s.im.putpixel((COAT['f'][0] + x, COAT['f'][1] + y), (0, 0, 0, 0))
    s.wrap(ARM, TAN, 5, 12, 2, 4, 'd'); s.wrap(ARM, fleece, 4, 5, 2, 4, '')
    mark(s, COAT['b'], 2, 2, FEATHER[2])
    return s


def ala_crio():
    """Un jersey que le llega a las rodillas y una pluma demasiado grande en el pelo."""
    hair = ramp('1c1512 2b211c 3c2f28 503f36 665246')
    s = village('ala_crio', BROWN, hair, (60, 44, 32), ramp('7a5a1c 967227 b18b36 caa54e dfbe6d'), front=3)
    for y in (3, 6): 
        for face in SIDES: s.fill(BODY[face], WHITE, 0, y, 99, y + 1, 2, 4)
    s.wrap(SKIRT, ramp('7a5a1c 967227 b18b36 caa54e'), 0, 7, 1, 4, '')
    feather(s, HAT['l'], 3, 0, 5); feather(s, HAT['f'], 6, 0, 2)
    return s


# ── La gente de las otras aldeas ──

def lips(s, face, x, y, pal):
    """La boca que llevan todos los caníbales en alguna parte, enseñando los dientes."""
    for dx, dy, c in ((1, 0, 1), (2, 0, 1), (0, 1, 2), (3, 1, 2), (1, 2, 3), (2, 2, 3)): s.dot(face, x + dx, y + dy, pal[c])
    for dx in (1, 2): s.dot(face, x + dx, y + 1, WHITE[5 if dx == 1 else 3])


GARNET, SATIN = ramp('3d0f1c 571628 731f36 8f2c47 ab405c c65c76'), ramp('0e0e12 17171d 222229 2f2f38 3f3f4a')


def boca_vecino():
    """De etiqueta para cenar: chaqueta de terciopelo, pajarita y la servilleta ya en el bolsillo. Un ojo no es del mismo color que el otro."""
    hair = ramp('2a1a12 3b261a 4e3424 644530 7a573e')
    s = someone('boca_vecino', PALE, hair, (70, 50, 38), front=1)
    for x, y in ((0, 1), (1, 1), (7, 1), (0, 2), (7, 2)): s.dot(HEAD['f'], x, y, hair[2])  # la raya, a un lado
    for y in range(7): s.dot(HEAD['t'], 2, y, hair[0])
    for face in 'rl': s.fill(HEAD[face], hair, 3 if face == 'l' else 4, 3, 5 if face == 'l' else 5, 6, 1, 2)
    s.dot(HEAD['f'], 6, 4, (226, 178, 62)); s.dot(HEAD['f'], 5, 4, (250, 240, 206))       # el ojo de otro color
    s.dot(HEAD['f'], 2, 6, PALE[2]); s.dot(HEAD['f'], 5, 6, (168, 96, 86))                 # sonríe, un poco
    velvet = ramp('10261f 17362c 20483b 2b5c4c 39725f 4b8a75')
    s.wrap(BODY, velvet, low=1, high=4); s.wrap(ARM, velvet, 0, 10, 1, 4); s.wrap(ARM, WHITE, 10, 11, 3, 5, '')
    for y in range(7):
        wide = 2 if y < 2 else 1 if y < 6 else 0
        for x in range(4 - wide, 4 + wide): s.dot(BODY['f'], x, y, WHITE[3 + (x + y) % 2])
        for x in (3 - wide, 4 + wide): s.dot(BODY['f'], x, y, SATIN[3 if y < 3 else 2])    # las solapas, de raso
    for x, c in ((2, 3), (3, 1), (4, 1), (5, 3)): s.dot(BODY['f'], x, 0, GARNET[c])        # la pajarita
    s.dot(BODY['f'], 4, 3, GREY[3]); s.dot(BODY['f'], 4, 5, GREY[3])
    for y in range(7, 12): s.dot(BODY['f'], 4, y, velvet[0])
    s.dot(BODY['f'], 3, 8, BRASS[5])
    s.dot(COAT['f'], 6, 3, WHITE[5]); s.dot(COAT['f'], 7, 3, WHITE[4]); s.dot(COAT['f'], 6, 2, WHITE[5]); s.dot(COAT['f'], 7, 2, GARNET[4])  # la servilleta, con una mancha
    s.wrap(SKIRT, velvet, 0, 2, 1, 3, '')
    s.wrap(LEG, SATIN, 0, 10, 1, 3); s.wrap(LEG, SATIN, 10, 12, 0, 1, 'd')
    for y in range(10): s.dot(LEG['r'], 1, y, SATIN[4])                                    # el galón
    s.dot(LEG['f'], 1, 10, SATIN[4]); s.dot(LEG['f'], 2, 10, WHITE[3])
    lips(s, BODY['b'], 2, 3, GARNET)
    return s


def boca_vecina():
    """Vestido de noche, guantes hasta el codo y perlas. Al sonreír le asoma un colmillo, solo uno."""
    hair = ramp('5a2413 74321b 8f4526 aa5b35 c2744a')
    s = someone('boca_vecina', BROWN, hair, (62, 96, 78), front=2)
    for x in (1, 6): s.dot(HEAD['f'], x, 5, (176, 104, 88))
    s.fill(HAT['t'], hair, 2, 3, 6, 8, 2, 5); s.fill(HAT['b'], hair, 2, 0, 6, 4, 1, 4)     # el recogido
    s.fill(HEAD['f'], BROWN, 2, 1, 4, 2, 4, 5)                                             # el flequillo, a un lado
    for y in range(2, 5): s.dot(HEAD['f'], 7, y, hair[3 - y % 2])
    for x in range(2, 6): s.dot(HAT['b'], x, 1, BRASS[5 if x % 2 else 3])                  # la peineta
    for x in range(2, 6): s.dot(HEAD['f'], x, 6, (126, 38, 50) if x in (3, 4) else (104, 44, 44))
    s.dot(HEAD['f'], 4, 7, (246, 242, 234))                                                # el colmillo
    s.wrap(BODY, GARNET, low=1, high=4)
    for face in SIDES: s.fill(BODY[face], BROWN, 0, 0, 99, 2, 3, 4)                         # los hombros, al aire
    s.dot(BODY['f'], 3, 2, BROWN[3]); s.dot(BODY['f'], 4, 2, BROWN[3])
    for x in range(1, 7): s.dot(BODY['f'], x, 0 if x in (1, 6) else 1, WHITE[5 if x % 2 else 3])  # las perlas
    for face in SIDES: s.fill(BODY[face], SATIN, 0, 7, 99, 8, 2, 3)
    lips(s, BODY['f'], 2, 6, BRASS[2:])                                                    # y la boca, de hebilla
    s.wrap(ARM, SATIN, 4, 12, 1, 3, 'd')
    for face in SIDES: s.fill(ARM[face], SATIN, 0, 4, 99, 5, 3, 4)
    s.wrap(LEG, GARNET, 0, 11, 1, 3); s.wrap(LEG, SATIN, 11, 12, 0, 1, 'd')
    s.wrap(SKIRT, GARNET, 0, 11, 1, 4, '')
    for face in SIDES:
        for x in range(4): s.dot(SKIRT[face], x, 10, GARNET[5 if x % 2 else 4])
    for y in range(3, 11): s.dot(SKIRT['f'], 0, y, GARNET[0])
    return s


CAST = [vesna, elio, bruna, teo, aldana, mensajero, tinta, impresor,
        pell, oscos, haze, bruno, blas, benito, roen, merk, testigo, maton,
        abel, nadir, ruth, kasimir, lia, odile, dalia, osvaldo, abel_joven, vesna_joven, hugo_joven, ines, segunda,
        hugo, nora, elvira, nico, lila, fermin, clara, julio, baltasar,
        tino, magda, ovidio, remedios, guardia, capo, funcionario, ladron, dueno, dalia_cara, perseguidor,
        osvaldo_hoy, osvaldo_gafas, temprano, simon,
        genaro, tomasa, rita, celia, bartolo, pura, eusebio, lazaro, mina,
        ala_guardia, ala_mayor, ala_gemelo, ala_otro, ala_herrera, ala_huesped, ala_vecina, ala_vecino, ala_crio,
        boca_vecino, boca_vecina]



def sheet(people):
    """Un dibujo de todos, de frente y de espaldas. Si son pocos, más grandes y con la cara de cerca."""
    n, back = len(people), (34, 34, 46)
    if n > 4:
        k = 7
        out = Image.new('RGB', (n * 16 * k + (n + 1) * 18, 2 * 32 * k + 44), back)
        for i, s in enumerate(people):
            for turn in (0, 1):
                im = standing(s, turn == 1, k)
                out.paste(im, (18 + i * (16 * k + 18), 14 + turn * (32 * k + 16)), im)
        return out
    k, gap, face = 12, 20, 26
    wide = 2 * 16 * k + 8 * face + 4 * gap
    out = Image.new('RGB', (n * wide, 32 * k + 2 * gap), back)
    for i, s in enumerate(people):
        front = standing(s, False, face).crop((4 * face, 0, 12 * face, 8 * face))
        for im, x in ((standing(s, False, k), gap), (standing(s, True, k), 2 * gap + 16 * k), (front, 3 * gap + 32 * k)): out.paste(im, (i * wide + x, gap), im)
    return out


if __name__ == '__main__':
    os.makedirs(TEXTURES, exist_ok=True)
    people = [finish(who()) for who in CAST]
    for s in people: s.save()
    if len(sys.argv) > 1:
        if len(sys.argv) > 2: people = [p for p in people if os.path.basename(p.name) in sys.argv[2:]]
        sheet(people).save(sys.argv[1])
