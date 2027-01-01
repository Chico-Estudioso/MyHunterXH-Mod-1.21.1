#!/usr/bin/env python3
"""Los enemigos corrientes de la curva D (docs/PROPUESTA-DIFICULTAD.md): cinco skins de 64x64. Desde la raíz del repositorio:

    python3 art_templates/foes/generar.py             # escribe las texturas
    python3 art_templates/foes/generar.py lamina.png  # y además un dibujo de todas

Cada uno se tiene que reconocer de lejos por su papel, así que lo que lo distingue está en la silueta y en el color, no en la cara. Un enemigo nuevo es
una función aquí y su nombre en FOES, que es el de su entidad. Las herramientas son las de art_templates/caldera. Se pueden repintar a mano.
"""
import importlib.util, os, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('gente', os.path.join(HERE, '..', 'caldera', 'generar.py'))
g = importlib.util.module_from_spec(spec)
spec.loader.exec_module(g)
Skin, ramp, SIDES = g.Skin, g.ramp, g.SIDES
HEAD, HAT, BODY, COAT, ARM, SLEEVE, LEG, SKIRT = g.HEAD, g.HAT, g.BODY, g.COAT, g.ARM, g.SLEEVE, g.LEG, g.SKIRT
BRASS, IRON, SOOT = g.BRASS, g.IRON, g.SOOT

WHITE = ramp('9a9890 b5b3a9 cdcbc1 e0ded5 eeece5 faf9f5')
LEATHER = ramp('24160e 3a2517 533622 6d4a30 896142 a67c58')
SKINS = dict(pale=ramp('8f5f45 a87356 bf8968 d29d7c e2b293 f0c8ac'), tan=ramp('7a4c33 925f42 ab7654 c18d69 d4a482 e6bd9e'),
             dark=ramp('3f271d 523327 694434 805643 986c56 b0856d'))


def person(name, skin, hair, eye, brow=None, side=4, back=6):
    s, tone = Skin(name), SKINS[skin]
    s.wrap(HEAD, tone, low=2, high=4)
    s.hair(hair, 2, side, back)
    s.face(tone, eye, brow or hair[1], tone[0])
    s.wrap(ARM, tone, low=2, high=3)
    return s, tone


def strap(s, pal, x0=0):
    """Una correa cruzada, por delante y por detrás."""
    for y in range(9):
        x = x0 + y * 7 // 8
        for k in (0, 1): s.dot(BODY['f'], x + k, y, pal[3 if k else 1]); s.dot(BODY['b'], 7 - x - k, y, pal[2])


def despierta():
    """Alguien de la calle que se ha puesto a entrenar: sin chaqueta, con las manos y los antebrazos vendados y una cinta en la frente."""
    hair = ramp('2a1a0e 41291a 5b3b25 765034 916848 ac835f')
    s, tone = person('despierta_contigo', 'tan', hair, (70, 92, 60), side=5, back=7)
    top, pants = ramp('6a5a34 82713f 9b894f b3a064 c9b77c dccc98'), ramp('262b30 343b42 434c55 535e69 65717d 7a8793')
    s.wrap(BODY, top, low=2, high=4)
    s.fill(BODY['f'], tone, 2, 0, 6, 2, 2, 3); s.fill(BODY['b'], tone, 2, 0, 6, 2, 2, 3)
    for face in 'rl': s.fill(BODY[face], tone, 0, 0, 99, 3, 2, 3)
    for y in (6, 7): s.dot(BODY['f'], 5, y, top[0])                            # un roto
    for face in SIDES: s.fill(BODY[face], WHITE, 0, 10, 99, 11, 1, 3)
    s.dot(BODY['f'], 2, 11, WHITE[3]); s.dot(BODY['f'], 2, 10, WHITE[1])
    for face in SIDES:
        for y in range(5, 12):
            for x in range(ARM[face][2]): s.dot(ARM[face], x, y, WHITE[4 if (x + y) % 3 else 2])   # las vendas, cruzadas
    s.fill(ARM['d'], WHITE, low=1, high=3)
    band = ramp('8a8a80 b5b3a9 d8d6cb f2f0e6')
    for face in SIDES: s.fill(HAT[face], band, 0, 2, 99, 3, 2, 3)
    s.fill(HAT['b'], band, 3, 3, 4, 7, 1, 3); s.fill(HAT['b'], band, 5, 3, 6, 6, 1, 2)            # las puntas de la cinta
    s.wrap(LEG, pants, 0, 9, 1, 3); s.wrap(LEG, WHITE, 8, 10, 2, 3, ''); s.wrap(LEG, LEATHER, 10, 12, 1, 3, 'd')
    s.fill(LEG['f'], tone, 1, 4, 3, 6, 2, 3)
    return s


def veterano():
    """De la mafia de toda la vida: traje de raya, abrigo echado por los hombros, canas y una cicatriz."""
    hair = ramp('55565c 6f7077 898b92 a3a5ab bcbec3 d4d6d9')
    s, tone = person('veterano_mafia', 'pale', hair, (52, 60, 74), brow=hair[1], side=4, back=5)
    suit, coat, tie = ramp('141319 1d1b24 282531 342f3f 423c4f 524b61'), ramp('2c1a1c 42262a 59343a 71444b 8a575e a36d74'), ramp('123a68 1a5494 2470c0 4d92dc')
    for x in range(1, 7): s.dot(HEAD['f'], x, 7, hair[2])                       # barba corta
    s.dot(HEAD['f'], 1, 6, hair[2]); s.dot(HEAD['f'], 6, 6, hair[2]); s.dot(HEAD['f'], 3, 5, hair[3]); s.dot(HEAD['f'], 4, 5, hair[3])
    for y, x in ((2, 6), (3, 6), (5, 5), (6, 5)): s.dot(HEAD['f'], x, y, (196, 118, 104))          # la cicatriz
    s.wrap(BODY, suit, low=1, high=3); s.wrap(ARM, suit, 0, 10, 1, 3); s.wrap(ARM, WHITE, 9, 10, 3, 4, '')
    for face in SIDES:
        for x in range(1, BODY[face][2], 3):
            for y in range(12): s.dot(BODY[face], x, y, suit[4])
    for y in range(6):
        for x in range(2 + y // 3, 6 - y // 3): s.dot(BODY['f'], x, y, WHITE[4])
    for y in range(6): s.dot(BODY['f'], 3 + y % 2, y, tie[2]); s.dot(BODY['f'], 4 - y % 2, y, tie[1])
    s.dot(BODY['f'], 6, 4, BRASS[5]); s.dot(BODY['f'], 3, 8, SOOT[5]); s.dot(BODY['f'], 3, 10, SOOT[5])
    # El abrigo, sobre los hombros: se ve por detrás, por los lados y en las mangas vacías.
    s.fill(COAT['b'], coat, low=1, high=4); s.fill(COAT['t'], coat, low=2, high=4)
    for face in 'rl': s.fill(COAT[face], coat, low=1, high=3)
    for y in range(12): s.dot(COAT['f'], 0, y, coat[3]); s.dot(COAT['f'], 7, y, coat[3])
    s.wrap(SLEEVE, coat, 0, 7, 1, 4, 't')
    s.wrap(LEG, suit, 0, 10, 1, 3); s.wrap(LEG, SOOT, 10, 12, 0, 2, 'd'); s.dot(LEG['f'], 1, 10, SOOT[5])
    for face in 'rlb': s.fill(SKIRT[face], coat, 0, 0, 99, 5, 1, 3)
    for face in SIDES: s.fill(HAT[face], SOOT, 0, 1, 99, 2, 0, 2); s.fill(HAT[face], coat, 0, 0, 99, 1, 2, 4)
    s.fill(HAT['t'], coat, low=1, high=3)
    for x in range(8): s.dot(HAT['f'], x, 2, SOOT[1])                           # el ala, que le hace sombra
    return s


def escudo():
    """Ancho y tapado: peto de placas, hombreras, guardabrazos con una runa verde y la boca cubierta."""
    hair = ramp('16140f 231f18 322c23 433b2f 564c3d 6b5f4d')
    s, tone = person('escudo_nen', 'dark', hair, (80, 190, 110), side=3, back=4)
    cloth, plate, rune = ramp('1c2b31 273b43 344d57 43616d 547684 698d9c'), ramp('3a444c 4f5b64 66747e 7f8e98 9aa8b1 b8c4cb'), ramp('1a6a2e 27924a 3fc065 86ee9c')
    s.wrap(BODY, cloth, low=1, high=3); s.wrap(ARM, cloth, 0, 6, 1, 3)
    for face in 'fb':
        s.fill(COAT[face], plate, 0, 0, 8, 8, 2, 5)
        for x in range(8): s.dot(COAT[face], x, 3, plate[1]); s.dot(COAT[face], x, 7, plate[0])
        for x in (0, 7): s.dot(COAT[face], x, 1, BRASS[4]); s.dot(COAT[face], x, 5, BRASS[4])
    for face in 'rl': s.fill(COAT[face], plate, 0, 1, 4, 7, 1, 3)
    for x, y in ((3, 1), (4, 1), (2, 2), (5, 2), (2, 4), (5, 4), (3, 5), (4, 5)): s.dot(COAT['f'], x, y, rune[3 if y < 4 else 2])   # un círculo de Nen
    for face in SIDES: s.fill(BODY[face], LEATHER, 0, 9, 99, 11, 1, 3)
    s.dot(BODY['f'], 3, 9, BRASS[4]); s.dot(BODY['f'], 4, 9, BRASS[5])
    # Hombreras y guardabrazos.
    s.wrap(SLEEVE, plate, 0, 4, 2, 5, 't'); s.wrap(SLEEVE, plate, 6, 11, 1, 4, '')
    for face in SIDES:
        s.fill(SLEEVE[face], BRASS, 0, 3, 99, 4, 1, 3); s.dot(SLEEVE[face], 1, 8, rune[3]); s.dot(SLEEVE[face], 2, 8, rune[3]); s.dot(SLEEVE[face], 1, 9, rune[1]); s.dot(SLEEVE[face], 2, 9, rune[1])
    s.wrap(ARM, LEATHER, 10, 12, 1, 3, 'd')
    # La cara, de la nariz para abajo, detrás de una placa; en la frente, otra.
    for face in 'frl': s.fill(HAT[face], plate, 0, 5, 99, 8, 1, 3)
    for x in (2, 3, 4, 5): s.dot(HAT['f'], x, 6, plate[0])
    for face in SIDES: s.fill(HAT[face], plate, 0, 1, 99, 3, 2, 4)
    s.dot(HAT['f'], 3, 2, rune[2]); s.dot(HAT['f'], 4, 2, rune[3])
    s.wrap(LEG, cloth, 0, 8, 1, 3); s.wrap(LEG, LEATHER, 8, 12, 0, 2, 'd')
    s.wrap(SKIRT, plate, 4, 8, 1, 4, ''); s.wrap(SKIRT, cloth, 0, 3, 2, 4, '')
    return s


def perseguidor():
    """Hecho para correr detrás de alguien: pañuelo que le tapa la boca, capa corta rota, piernas vendadas y los ojos dorados."""
    hair = ramp('3a120c 571c12 76291a 963826 b54d37 d06a50')
    s, tone = person('perseguidor_nen', 'tan', hair, (250, 200, 60), brow=hair[0], side=6, back=8)
    cape, top, pants = ramp('2a0f0c 421712 5d221a 782f24 934033 ad5546'), ramp('17181c 212329 2d3038 3b3f49 4b505c 5d6371'), ramp('2b241c 3d3428 514636 675a47 7f705a 988871')
    # El pelo, largo y hacia atrás.
    s.fill(HAT['t'], hair, low=2, high=4); s.fill(HAT['b'], hair, 1, 0, 7, 8, 1, 4)
    for x, y in ((0, 2), (7, 2), (2, 2), (5, 2), (0, 3)): s.dot(HAT['f'], x, y, hair[3])
    for face in 'frl': s.fill(HAT[face], cape, 0, 5, 99, 8, 2, 4)                # el pañuelo
    s.fill(HAT['b'], cape, 0, 6, 8, 8, 1, 3)
    s.wrap(BODY, top, low=1, high=3); s.wrap(ARM, top, 0, 4, 1, 3); s.wrap(ARM, LEATHER, 7, 12, 1, 3, 'd')
    strap(s, LEATHER)
    for face in SIDES: s.fill(BODY[face], LEATHER, 0, 9, 99, 11, 0, 2)
    for x in (1, 3, 6): s.dot(BODY['f'], x, 10, BRASS[3])
    s.wrap(COAT, cape, 0, 3, 2, 5, 't')
    for x in range(8):                                                          # la capa, con el bajo roto
        for y in range(3, 9 + (x * 5) % 4): s.dot(COAT['b'], x, y, cape[max(0, 4 - y // 3)])
    s.wrap(SLEEVE, cape, 0, 3, 2, 4, 't')
    for face in SIDES: s.dot(SLEEVE[face], 1, 3, cape[1]); s.dot(SLEEVE[face], 3, 3, cape[2])
    s.wrap(LEG, pants, 0, 6, 1, 3); s.wrap(LEG, WHITE, 6, 11, 0, 2, '')
    for face in SIDES:
        for y in (7, 9): s.fill(LEG[face], LEATHER, 0, y, 99, y + 1, 2, 3)
    s.wrap(LEG, SOOT, 11, 12, 1, 2, 'd')
    return s


def tirador():
    """Quieto y lejos: gorra con visera, una lente roja en un ojo, guantelete de tiro en el brazo y el carcaj a la espalda."""
    hair = ramp('1b1a14 29271e 39362a 4b4738 5f5a48 75705b')
    s, tone = person('tirador_nen', 'pale', hair, (86, 74, 48), side=4, back=6)
    vest, shirt, cap_ = ramp('262b17 363d21 48512d 5b663b 707c4b 87945f'), ramp('57523f 6d6750 847d63 9b9478 b2ab8f c8c2a8'), ramp('1f2414 2e351d 3e4728 505b35 647045')
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 9, 1, 3)
    for face in SIDES: s.fill(COAT[face], vest, 0, 1, 99, 10, 1, 4)
    for y in range(1, 10): s.dot(COAT['f'], 3, y, vest[0])
    for x0 in (0, 5):
        for y0 in (3, 6): s.fill(COAT['f'], vest, x0, y0, x0 + 3, y0 + 2, 4, 5); s.dot(COAT['f'], x0 + 1, y0, vest[0])   # los bolsillos
    strap(s, LEATHER); s.fill(COAT['b'], LEATHER, 2, 0, 5, 10, 1, 4)            # el carcaj
    for x, c in ((2, 0), (3, 1), (4, 0)): s.dot(COAT['b'], x, 0, [(224, 60, 52), (238, 236, 230)][c]); s.dot(COAT['t'], x, 3, [(224, 60, 52), (238, 236, 230)][c])
    s.wrap(SLEEVE, LEATHER, 5, 11, 1, 4, '')
    for face in SIDES: s.dot(SLEEVE[face], 1, 6, BRASS[4]); s.dot(SLEEVE[face], 1, 9, BRASS[4]); s.dot(SLEEVE[face], 2, 8, (224, 60, 52))
    s.wrap(HAT, cap_, 0, 2, 1, 4, 't')
    for face in SIDES: s.fill(HAT[face], cap_, 0, 2, 99, 3, 0, 1)
    for x in range(8): s.dot(HAT['f'], x, 2, cap_[0]); s.dot(HAT['f'], x, 3, SOOT[1] if x in (0, 7) else cap_[1])
    for x, y in ((5, 4), (6, 4), (5, 5), (6, 5)): s.dot(HAT['f'], x, y, (255, 92, 70) if (x + y) % 2 else (190, 30, 30))   # la lente
    for x, y in ((4, 4), (7, 4), (4, 5), (7, 5)): s.dot(HAT['f'], x, y, IRON[2])
    s.fill(HAT['l'], IRON, 0, 4, 8, 5, 1, 2)
    s.wrap(LEG, ramp('34302a 454038 585248 6d665a'), 0, 8, 1, 3); s.wrap(LEG, LEATHER, 8, 12, 0, 3, 'd')
    s.fill(SKIRT['r'], LEATHER, 0, 2, 4, 5, 2, 4)
    return s


FOES = [despierta, veterano, escudo, perseguidor, tirador]


if __name__ == '__main__':
    people = [f() for f in FOES]
    for s in people: s.save()
    if len(sys.argv) > 1:
        k = 8
        sheet = Image.new('RGB', (len(people) * (2 * 16 * k + 36) + 12, 32 * k + 28), (34, 34, 46))
        for i, s in enumerate(people):
            for back in (0, 1):
                im = g.standing(s, back == 1, k)
                sheet.paste(im, (14 + i * (2 * 16 * k + 36) + back * (16 * k + 8), 14), im)
        sheet.save(sys.argv[1])
