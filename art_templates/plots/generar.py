#!/usr/bin/env python3
"""La gente de las tramas de las profesiones: una skin de 64x64 por persona. Desde la raíz del repositorio:

    python3 art_templates/plots/generar.py             # escribe las texturas
    python3 art_templates/plots/generar.py lamina.png  # y además un dibujo de todas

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


CAST = [vesna, elio, bruna, teo, aldana, mensajero, tinta, impresor]

if __name__ == '__main__':
    os.makedirs(TEXTURES, exist_ok=True)
    people = [who() for who in CAST]
    for s in people: s.save()
    if len(sys.argv) > 1:
        k, n = 7, len(people)
        sheet = Image.new('RGB', (n * 16 * k + (n + 1) * 18, 2 * 32 * k + 44), (34, 34, 46))
        for i, s in enumerate(people):
            for back in (0, 1):
                im = g.standing(s, back == 1, k)
                sheet.paste(im, (18 + i * (16 * k + 18), 14 + back * (32 * k + 16)), im)
        sheet.save(sys.argv[1])
