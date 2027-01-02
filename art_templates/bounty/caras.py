#!/usr/bin/env python3
"""Las quince caras de los carteles de «Se busca», tres por peligro, con la ropa que llevan en la foto. Desde la raíz del repositorio:

    python3 art_templates/bounty/caras.py carpeta    # escribe allí las quince skins, los retratos sueltos y la lámina con todas

Cada cara es un dibujo de 8x8 escrito con letras: la primera dice de qué es (s piel, h pelo, w y e el ojo, m la boca, f pecas, x cicatriz, y las suyas) y el
número, lo clara que es. Los lados, la nuca y la coronilla salen de hasta dónde baja el pelo. Así la misma cara se pinta con otra piel, otro pelo y otros
ojos cambiando solo el tono ({@code tone}): los cuatro de cada una los da {@code tones}, y son los de la gente que hay junto al fuego. La ropa de la foto no es ninguna de las seis de generar.py: quien se busca ya se ha cambiado, y si no, sería una pista.
"""
import importlib.util, os, random, sys
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('gente', os.path.join(HERE, '..', 'caldera', 'generar.py'))
g = importlib.util.module_from_spec(spec)
spec.loader.exec_module(g)
Skin, ramp, SIDES = g.Skin, g.ramp, g.SIDES
HEAD, HAT, BODY, COAT, ARM, SLEEVE, LEG, SKIRT = g.HEAD, g.HAT, g.BODY, g.COAT, g.ARM, g.SLEEVE, g.LEG, g.SKIRT
BRASS, IRON, SOOT = g.BRASS, g.IRON, g.SOOT

# ── Tonos ─────────────────────────────────────────────────────────────────────

SKINS = dict(
    clara=ramp('a8705a c48a70 dba68a edc0a4 f8d6bf ffe8d8'), rosada=ramp('a5665a c47e70 dc9a88 efb6a3 f9cfbe ffe3d6'), palida=ramp('a08a88 bda6a2 d6c2bc e8d8d1 f4e9e3 fdf6f2'),
    dorada=ramp('80522f a06b41 bf8656 d6a06e e8ba8a f5d2a8'), tostada=ramp('6e4127 8b5636 a86d47 c2865c d7a077 e9bb95'), curtida=ramp('6b3c2a 874f38 a4664a bd7e5f d09879 e2b399'),
    morena=ramp('472a1d 5f3a28 7a4d35 946245 ad7a5a c79475'), oscura=ramp('2e1b15 41281f 57372b 6d4739 845a49 9c705d'), ceniza=ramp('4a403c 625650 7c6e66 96877d b0a095 c8bab0'))
HAIRS = dict(
    castano=ramp('2e1a0e 452917 5e3a21 784c2d 92613c ab7a51'), negro=ramp('0c0b10 15141b 201f29 2d2c39 3d3c4c 53526a'), gris=ramp('5b5a5e 77767a 929195 acabae c5c4c6 dddcdd'),
    blanco=ramp('8b8c98 a7a8b3 c0c1ca d6d7dd e8e9ed f8f8fa'), naranja=ramp('7a2a08 a33c0c cb5312 e96f1f f78f3d ffb169'), rojo=ramp('4c0f0c 6c1812 8d241a ad3526 c94d39 e06c54'),
    rubio=ramp('7c5a22 9d7630 bd9343 d8b05c ebc97d f8e0a4'), acero=ramp('25272f 363943 494d59 5f6472 787e8d 949aa9'))


def mix(a, b, k): return tuple(round(x + (y - x) * k) for x, y in zip(a, b))


def tone(skin, hair, eye): return dict(skin=SKINS[skin], hair=HAIRS[hair], eye=eye)


# ── Pintar una cabeza ─────────────────────────────────────────────────────────

def token(t, look, mats):
    """El color de una casilla, o None si va vacía."""
    c, n = t[0], int(t[1]) if len(t) > 1 and t[1].isdigit() else 3
    skin = look['skin']
    if c == '.': return None
    if c == 'w': return (244, 241, 233) if n == 3 else (206, 203, 198)
    if c == 'e': return look['eye'] if n == 3 else mix(look['eye'], (0, 0, 0), .55)
    if c == 'm': return mix(skin[1], (150, 44, 48), .5 if n == 3 else .25)
    if c == 'f': return mix(skin[2], (176, 84, 40), .45)
    if c == 'x': return mix(skin[5], (255, 176, 168), .45) if n >= 3 else mix(skin[1], (150, 40, 44), .5)
    return {'s': skin, 'h': look['hair'], **mats}[c][n]


def paint(s, face, rows, look, mats):
    for y, row in enumerate(rows.strip().splitlines()):
        for x, t in enumerate(row.split()):
            c = token(t, look, mats)
            if c: s.dot(face, x, y, c)


def strands(s, face, pal, x, y, low, high):
    """Pelo: mechones verticales, no ruido."""
    n = (x * 5 + y // 3 * 3 + len(s.name)) % 4
    s.dot(face, x, y, pal[max(0, min(5, low + (high - low) * (3 - n) // 3))])


def round_head(s, look, side, back=7, beard=None, top='h', low=2, high=4):
    """Los lados, la nuca y la coronilla. {@code side}: hasta qué fila baja el pelo, de la cara a la nuca; {@code beard}: desde cuál empieza la barba."""
    skin, hair = look['skin'], look['hair']
    for name in 'rl':
        f = HEAD[name]
        for x in range(8):
            d = 7 - x if name == 'r' else x
            for y in range(8):
                if y < side[d]: strands(s, f, hair, x, y, low, high)
                elif beard and y >= beard[d]: strands(s, f, hair, x, y, 1, 3)
                else: s.dot(f, x, y, skin[2 if y > 6 or d > 5 else 3])
        for y, n in ((4, 4), (5, 1)):
            if side[3] <= 4: s.dot(f, 4 if name == 'r' else 3, y, skin[n]); s.dot(f, 3 if name == 'r' else 4, y, skin[n - 1 if n else 0])
    for x in range(8):
        for y in range(8):
            if y < back: strands(s, HEAD['b'], hair, x, y, low, high)
            else: s.dot(HEAD['b'], x, y, skin[2])
            if top == 'h': strands(s, HEAD['t'], hair, x, y, low, high)
            else: s.dot(HEAD['t'], x, y, skin[4 if 1 < x < 6 and y > 2 else 3])
            s.dot(HEAD['d'], x, y, hair[1] if beard and y > 3 else skin[1])


def band(s, pal, y0, y1, box=HEAD, low=1, high=3, faces=SIDES):
    for f in faces: s.fill(box[f], pal, 0, y0, 99, y1, low, high)


SHORT, BALD, LONG, CROP = [2, 3, 4, 4, 5, 6, 6, 7], [0] * 8, [8] * 8, [2, 2, 3, 3, 4, 5, 6, 6]

# ── Las quince ────────────────────────────────────────────────────────────────
# Cada una: su tono, sus colores propios, el frente de la cabeza, lo que lleva por encima (hat) y su ropa de la foto.

LEATHER, WHITE, DENIM = ramp('1d1411 2d201b 3f2e27 544038 6b544a 84695d'), ramp('9a968c b5b1a6 cdc9be e0ddd3 efede5 faf9f4'), ramp('1f3048 2c4362 3b577d 4e6e97 678ab2 86a6ca')
TROUSERS, BOOTS = ramp('23252c 30333c 3e424d 4f5460 626874 788090'), ramp('17110d 241b15 33271f 45362b 594739 6e5a49')
GOLD, INK, BONE = ramp('6d4710 946415 bd8822 dcaa38 f0cb60 fde9a0'), ramp('0c1016 131a24 1b2634 263448 334660 455c7c'), ramp('8f8468 afa384 c9bfa0 ded6bb eee8d2 faf6e8')


def legs(s, pal=TROUSERS):
    s.wrap(LEG, pal, 0, 9, 1, 3); s.wrap(LEG, BOOTS, 9, 12, 1, 3, 'd')


def shirt(s, pal, sleeve, look, low=2, high=4):
    """Una camiseta: las mangas llegan hasta esa fila y lo demás es brazo."""
    s.wrap(BODY, pal, low=low, high=high); s.wrap(ARM, look['skin'], low=2, high=3); s.wrap(ARM, pal, 0, sleeve, low, high, 't')


def neck(s, look, rows):
    """El cuello y el escote, por filas: (desde, hasta)."""
    for y, (a, b) in enumerate(rows):
        for x in range(a, b): s.dot(BODY['f'], x, y, look['skin'][2 if y == 0 else 3])


def pelusa(s, k):
    """Flequillo revuelto, pecas y una camiseta cualquiera. Nadie diría que ha hecho nada."""
    paint(s, HEAD['f'], """
        h3 h4 h3 h3 h4 h3 h2 h3
        h3 h3 h4 h2 h3 h4 h3 h2
        h2 h3 s4 h3 h3 s4 h3 h2
        h2 h1 h1 s4 s4 h1 h1 s3
        s3 w  e  s4 s4 e  w  s3
        s3 f  s4 s3 s3 s4 f  s3
        s3 s4 f  m  m  f  s4 s3
        s2 s3 s3 s4 s4 s3 s3 s2""", k, {})
    round_head(s, k, SHORT)
    paint(s, HAT['f'], """
        .. h4 h5 .. h4 h5 .. ..
        .. .. h4 .. .. h4 h3 ..""", k, {})
    tee = ramp('3d5230 4d6a3b 608347 759b58 8db36f a7c98c')
    shirt(s, tee, 4, k); neck(s, k, [(2, 6), (3, 5)])
    for x in (2, 5): s.dot(BODY['f'], x, 1, tee[1])
    s.dot(BODY['f'], 3, 2, tee[1]); s.dot(BODY['f'], 4, 2, tee[1]); s.dot(BODY['f'], 1, 0, tee[1]); s.dot(BODY['f'], 6, 0, tee[1])
    legs(s, DENIM)


def bigote(s, k):
    """Entradas, papada y un bigote del que está muy orgulloso."""
    paint(s, HEAD['f'], """
        s4 s4 s5 s4 s4 s4 s4 s4
        h2 s4 s4 s5 s4 s4 s4 h2
        h2 s4 s4 s4 s4 s4 s4 h2
        h1 h2 h2 s3 s3 h2 h2 h1
        s3 w  e  s4 s4 e  w  s3
        s3 s2 s3 s5 s4 s3 s2 s3
        s3 h2 h3 h2 h2 h3 h2 s3
        s2 h1 s3 m  m  s3 h1 s2""", k, {})
    round_head(s, k, [1, 4, 5, 5, 6, 6, 7, 7], 7)
    for x in range(8):                                                        # la coronilla, pelada
        for y in range(8):
            if 0 < x < 7 and y > 2: s.dot(HEAD['t'], x, y, k['skin'][4 if 2 < x < 6 else 3])
    polo = ramp('6b2016 8a2d1f a83d2b c2523c d66c54 e68c75')
    shirt(s, polo, 5, k); neck(s, k, [(3, 5), (3, 5), (3, 5)])
    for x, y in ((2, 0), (5, 0), (1, 0), (6, 0), (2, 1), (5, 1)): s.dot(BODY['f'], x, y, WHITE[4 if y else 3])
    s.dot(BODY['f'], 4, 3, WHITE[4]); s.wrap(ARM, WHITE, 4, 5, 3, 4, '')
    for f in SIDES: s.fill(BODY[f], BOOTS, 0, 10, 99, 11, 1, 2)
    legs(s)


def abuela(s, k):
    """Moño, gafas redondas y rebeca. Lleva cuarenta años haciéndolo y es la primera vez que le hacen un cartel."""
    paint(s, HEAD['f'], """
        h4 h3 h4 h4 h3 h4 h4 h3
        h3 h4 h3 s3 s3 h3 h4 h3
        h3 s4 s4 s4 s4 s4 s4 h3
        s3 h4 h3 s4 s4 h3 h4 s3
        g2 w  e  g4 g3 e  w  g2
        s2 g4 g3 s4 s3 g3 g4 s2
        s3 s2 s4 m  m  s4 s2 s3
        s2 s3 s2 s4 s4 s2 s3 s2""", k, dict(g=GOLD))
    round_head(s, k, [3, 4, 5, 5, 6, 6, 7, 7], 7)
    for f, a in (('r', 3), ('l', 0)): s.fill(HEAD[f], GOLD, a, 4, a + 5, 5, 2, 3)
    s.fill(HAT['t'], k['hair'], 2, 1, 6, 5, 3, 5); s.fill(HAT['b'], k['hair'], 2, 0, 6, 3, 2, 4)
    knit, blouse = ramp('4a3560 614878 7a5d92 9476ab ae92c3 c9b2da'), WHITE
    s.wrap(BODY, knit, low=2, high=4); s.wrap(ARM, knit, 0, 11, 2, 4); s.wrap(ARM, k['skin'], 11, 12, 2, 3, 'd')
    s.fill(BODY['f'], blouse, 3, 0, 5, 12, 3, 4)
    for x in (2, 5): s.dot(BODY['f'], x, 0, blouse[4]); s.dot(BODY['f'], x, 1, blouse[3])
    s.dot(BODY['f'], 3, 0, k['skin'][2]); s.dot(BODY['f'], 4, 0, k['skin'][2])
    for x in range(2, 6): s.dot(BODY['f'], x, 2 if x in (3, 4) else 1, BONE[5])   # el collar de perlas
    for y in range(1, 12, 2):
        for f in 'rlb': s.fill(BODY[f], knit, 0, y, 99, y + 1, 1, 2)
        for f in SIDES: s.fill(ARM[f], knit, 0, y, 99, y + 1, 1, 2)
    for y in (4, 7): s.dot(BODY['f'], 2, y, GOLD[4])
    legs(s, ramp('2c2630 3b3340 4b4252 5d5266'))


def ceja(s, k):
    """Melena con la raya a un lado, la ceja partida y la cazadora vaquera."""
    paint(s, HEAD['f'], """
        h2 h3 h3 h2 h4 h3 h2 h2
        h2 h3 h2 h4 s4 h3 h2 h1
        h2 h2 h3 s4 s4 s4 h2 h1
        h1 h1 x  h1 s4 h1 h1 h1
        h1 w  e  s4 s4 e  w  h1
        h1 s3 s3 s3 s2 s3 s3 h1
        h1 s3 s4 m  m  s4 s3 h1
        h1 s2 s3 s3 s3 s3 s2 h1""", k, {})
    round_head(s, k, LONG, 8, low=1, high=3)
    paint(s, HAT['f'], """
        h3 h4 h4 h3 .. h4 h3 h2
        h3 h4 h3 .. .. .. h3 h2
        h3 .. .. .. .. .. .. h2""", k, {})
    s.dot(HEAD['f'], 7, 5, GOLD[4]); s.dot(HEAD['l'], 2, 5, GOLD[4])          # un pendiente, solo en un lado
    s.wrap(BODY, DENIM, low=2, high=4); s.wrap(ARM, DENIM, 0, 10, 2, 4); s.wrap(ARM, k['skin'], 10, 12, 2, 3, 'd')
    s.fill(BODY['f'], WHITE, 2, 1, 6, 12, 3, 4); neck(s, k, [(2, 6), (3, 5)])
    for x, y in ((1, 0), (6, 0), (2, 1), (5, 1), (2, 2), (5, 2)): s.dot(BODY['f'], x, y, DENIM[5])
    for y in range(3, 12): s.dot(BODY['f'], 2, y, DENIM[1]); s.dot(BODY['f'], 5, y, DENIM[1])
    for x in (0, 7): s.dot(BODY['f'], x, 4, DENIM[1]); s.dot(BODY['f'], x, 5, GOLD[3])
    for y in range(4):                                                        # el pelo, por delante de los hombros
        for x in (0, 7):
            s.dot(COAT['f'], x, y, k['hair'][2 if y % 2 else 1])
        if y < 3: s.dot(COAT['f'], 1, y, k['hair'][2]); s.dot(COAT['f'], 6, y, k['hair'][1])
    s.fill(COAT['b'], k['hair'], 1, 0, 7, 4, 1, 3)
    legs(s, ramp('1c1d22 272930 33353e 42454f'))


def tirita(s, k):
    """Barba cerrada, la nariz rota con su tirita y una camiseta de tirantes."""
    paint(s, HEAD['f'], """
        h2 h3 h2 h3 h2 h3 h3 h2
        h2 h2 h3 h2 h3 h2 h2 h2
        h1 s4 s4 s4 s4 s4 s4 h1
        s3 h1 h1 s4 s4 h1 h1 s3
        s3 w  e  s4 s4 e  w  s3
        h2 s4 p0 p1 p1 p0 s4 h2
        h1 h2 h3 h2 h2 h3 h2 h1
        h1 h2 h2 m  m  h2 h2 h1""", k, dict(p=ramp('c08a68 dba883')))
    round_head(s, k, CROP, 6, beard=[5, 5, 6, 7, 8, 8, 8, 8], low=1, high=3)
    paint(s, HAT['f'], """
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. h3 h2 h3 h3 h2 h3 ..
        .. h2 h3 .. .. h3 h2 ..""", k, {})
    vest = ramp('5c5e63 74767b 8d8f94 a6a8ac bfc0c3 d6d7d9')
    shirt(s, vest, 0, k); s.fill(ARM['t'], k['skin'], low=2, high=3)
    neck(s, k, [(1, 7), (2, 6), (2, 6), (3, 5)])
    for x in (0, 7):
        for y in range(3): s.dot(BODY['f'], x, y, k['skin'][3])
    for y in range(5, 12, 3): s.fill(BODY['f'], vest, 0, y, 8, y + 1, 1, 2)
    legs(s, ramp('3a3226 4c4232 5f5340 75674f'))


def cresta(s, k):
    """Cresta, un ojo morado y cazadora de cuero con tachuelas."""
    paint(s, HEAD['f'], """
        s2 s3 h1 h2 h3 h1 s3 s2
        s2 s3 h1 h3 h2 h1 s3 s2
        s3 s4 s4 h1 h2 s4 s4 s3
        s3 v1 v1 s4 s4 h1 h1 s3
        v2 w2 e  v2 s4 e  w  s3
        s3 v2 v2 s3 s2 s4 s3 s3
        s3 s4 s3 m  m  m  s3 s3
        s2 s3 s3 i4 s3 s3 s3 s2""", k, dict(v=ramp('4b2f52 66406a 855a80 a77c98'), i=IRON))
    round_head(s, k, BALD, 0, top='s')
    skin = k['skin']
    for f in 'rlb':
        for x in range(8):
            for y in range(5): s.dot(HEAD[f], x, y, mix(skin[3], k['hair'][1], .28 + .06 * ((x + y) % 2)))      # los lados, rapados
    for y in range(8):
        for x in (3, 4): s.dot(HEAD['t'], x, y, k['hair'][3 + (x + y) % 2]); s.dot(HAT['t'], x, y, k['hair'][4 if (x + y) % 3 else 5]); s.dot(HEAD['b'], x, y, k['hair'][3 if y < 6 else 2])
        for x in (3, 4):
            if y < 6: s.dot(HAT['b'], x, y, k['hair'][3 + (x + y) % 2])
    paint(s, HAT['f'], """
        .. .. h2 h3 h4 h2 .. ..
        .. .. h1 h2 h3 h1 .. ..""", k, {})
    for y in (4, 5): s.dot(HEAD['r'], 4, y, IRON[5])                          # aros en la oreja
    s.wrap(BODY, SOOT, low=1, high=3); s.wrap(ARM, SOOT, 0, 11, 1, 3); s.wrap(ARM, skin, 11, 12, 2, 3, 'd')
    s.fill(BODY['f'], ramp('7d1d1d 9a2a28 b53c37 cb534b'), 3, 1, 5, 12, 1, 3); neck(s, k, [(3, 5)])
    for x, y in ((1, 0), (2, 0), (5, 0), (6, 0), (2, 1), (5, 1), (1, 1), (6, 1), (2, 2), (5, 2)): s.dot(BODY['f'], x, y, SOOT[4])
    for y in range(3, 12): s.dot(BODY['f'], 2, y, IRON[4 if y % 2 else 2])     # la cremallera
    for x in (1, 6): s.dot(BODY['f'], x, 1, IRON[5])
    for x in (0, 2): s.dot(ARM['f'], x, 1, IRON[5]); s.dot(ARM['r'], x + 1, 1, IRON[5])
    s.dot(ARM['f'], 1, 2, IRON[4]); s.dot(ARM['f'], 3, 2, IRON[4])
    legs(s, ramp('1c1d22 272930 33353e 42454f'))


def tajo(s, k):
    """Un tajo de arriba abajo que se llevó un ojo por delante."""
    paint(s, HEAD['f'], """
        h3 h2 h3 h4 h3 h2 h3 h2
        h2 h3 h4 h3 s4 x  h3 h2
        h2 h3 s4 s4 s4 x  s4 h2
        h1 h1 h1 s3 s3 x1 x  h1
        h1 w  e  s4 s4 o4 o5 h1
        h2 s2 s3 s4 s3 x1 x  h2
        h1 f  h1 m  m  h1 x  h1
        s2 h1 h1 h2 h1 h1 h1 s2""", k, dict(o=ramp('6f7f86 8fa1a6 aebdc0 c6d2d3 d9e1e1 eef2f1')))
    s.dot(HEAD['f'], 1, 6, k['skin'][2])
    round_head(s, k, [7, 7, 7, 7, 7, 8, 8, 8], 8, beard=[7, 7, 7, 8, 8, 8, 8, 8], low=1, high=3)
    paint(s, HAT['f'], """
        h4 h3 h4 .. h4 h3 h4 h3
        h3 h4 .. .. .. .. .. h3
        h3 .. .. .. .. .. .. h2
        h2 .. .. .. .. .. .. h2""", k, {})
    drab = ramp('343a26 454c33 585f41 6c7452 838b68 9ca383')
    s.wrap(BODY, drab, low=2, high=4); s.wrap(ARM, drab, 0, 11, 2, 4); s.wrap(ARM, k['skin'], 11, 12, 2, 3, 'd')
    s.fill(BODY['f'], ramp('6f6658 877d6d a09684 b8ae9b'), 3, 0, 5, 12, 1, 3); neck(s, k, [(3, 5), (3, 5)])
    for x, y in ((1, 0), (2, 0), (5, 0), (6, 0), (2, 1), (5, 1)): s.dot(BODY['f'], x, y, drab[5])
    for y in range(2, 12): s.dot(BODY['f'], 2, y, drab[1]); s.dot(BODY['f'], 5, y, drab[1])
    for x in (0, 6): s.fill(BODY['f'], drab, x, 4, x + 2, 7, 0, 1); s.fill(BODY['f'], drab, x, 4, x + 2, 5, 4, 5)
    s.fill(ARM['f'], drab, 0, 2, 4, 3, 0, 1); s.dot(ARM['f'], 1, 1, GOLD[3]); s.dot(ARM['f'], 2, 1, GOLD[3])
    legs(s, ramp('3a3226 4c4232 5f5340 75674f'))


def parche(s, k):
    """Parche, barba en dos trenzas y cuello de piel de lobo. Mucho mar encima."""
    paint(s, HEAD['f'], """
        h3 l1 h4 h3 h4 h3 h4 h2
        h2 s4 l1 s4 s4 s4 s3 h2
        h1 s4 s4 l1 s4 s4 s4 h1
        s2 h3 h3 s4 l1 l0 l0 l1
        s2 w  e  s4 s4 l0 l1 s2
        h1 s2 s3 s5 s4 s3 s2 h1
        h1 h3 h4 h2 h2 h4 h3 h1
        h2 h1 h3 m  m  h3 h1 h2""", k, dict(l=ramp('120d0c 2a1d17 4a3529')))
    round_head(s, k, [3, 4, 4, 4, 5, 6, 7, 7], 7, beard=[5, 5, 6, 7, 8, 8, 8, 8])
    for d in range(8): s.dot(HEAD['l'], d, 3, LEATHER[1]); s.dot(HEAD['b'], d, 3 - d // 2, LEATHER[1]); s.dot(HEAD['r'], d, 0, LEATHER[1])
    paint(s, HAT['f'], """
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        h2 h4 h5 h3 h3 h5 h4 h2
        h3 h2 h4 .. .. h4 h2 h3""", k, {})
    fur, coat = ramp('4b4540 655d56 81776e 9c9187 b6aca1 cfc6bc'), ramp('1c2a33 283a46 364c5a 465f70 5a7586 738e9f')
    s.wrap(BODY, coat, low=1, high=3); s.wrap(ARM, coat, 0, 10, 1, 3); s.wrap(ARM, LEATHER, 10, 12, 1, 3, 'd')
    for f in SIDES:
        w = BODY[f][2]
        for x in range(w):
            for y in range(3 if x % 3 else 2): s.dot(COAT[f], x, y, fur[(x * 7 + y * 5) % 4 + 1])
    for x in range(4):
        for f in SIDES:
            for y in range(3 if x % 2 else 2): s.dot(SLEEVE[f], x, y, fur[(x * 5 + y * 7) % 4 + 1])
    for f in 't': s.fill(COAT[f], fur, low=2, high=4); s.fill(SLEEVE[f], fur, low=2, high=4)
    for x in (2, 5):                                                          # las trenzas, con sus anillas
        for y in range(5): s.dot(COAT['f'], x, y, k['hair'][4 if y % 2 else 3])
        s.dot(COAT['f'], x, 3, GOLD[4]); s.dot(COAT['f'], x, 5, k['hair'][2])
    for y in range(3, 12): s.dot(BODY['f'], 3, y, coat[0])
    for y in (5, 8): s.dot(BODY['f'], 4, y, GOLD[3])
    for f in SIDES: s.fill(BODY[f], LEATHER, 0, 9, 99, 10, 1, 3)
    legs(s, LEATHER)


def zarpazo(s, k):
    """Dos trenzas y tres zarpazos en la mejilla. Del animal no se ha vuelto a saber."""
    paint(s, HEAD['f'], """
        h3 h4 h4 h3 h4 h3 h4 h3
        h3 h3 h4 h2 h3 h4 h3 h3
        h3 s4 s4 s4 x1 s4 s4 x1
        h2 h1 h1 x1 s4 h1 x1 h2
        h2 w  e  s4 s4 e  w  h2
        s3 x1 s4 s3 x1 s4 s4 x1
        x1 s4 s4 x1 m  m  x1 s3
        s2 s3 x1 s4 s4 x1 s3 s2""", k, {})
    round_head(s, k, [5, 6, 6, 6, 7, 7, 8, 8], 8)
    for y in range(8): s.dot(HEAD['t'], 3, y, k['hair'][1]); s.dot(HEAD['b'], 3, y, k['hair'][1])
    for f, a in (('r', 7), ('l', 0)):
        for y in range(4, 8): s.dot(HAT[f], a, y, k['hair'][4 if y % 2 else 2])
    bead = ramp('1f6f74 2c9297 49b5b6')
    wool, line = ramp('5b4630 755c40 907352 aa8c68 c2a683 d8c1a2'), ramp('2b4a52 3a626b 4d7b85')
    s.wrap(BODY, wool, low=2, high=4); s.wrap(ARM, wool, 0, 8, 2, 4); s.wrap(ARM, k['skin'], 8, 12, 2, 3, 'd')
    neck(s, k, [(3, 5)])
    for f in SIDES:                                                           # el poncho, con su greca
        w = BODY[f][2]
        for x in range(w):
            s.dot(BODY[f], x, 3 + x % 2, line[1]); s.dot(BODY[f], x, 6, ramp('7c2a1c a23b28')[x % 2]); s.dot(BODY[f], x, 8 + (x + 1) % 2, line[1])
        for x in range(4): s.dot(ARM[f], x, 3 + x % 2, line[1]); s.dot(ARM[f], x, 6, ramp('7c2a1c a23b28')[x % 2])
    for x in (1, 6):
        for y in range(6): s.dot(COAT['f'], x, y, k['hair'][4 if y % 2 else 2])
        s.dot(COAT['f'], x, 5, bead[2]); s.dot(COAT['f'], x, 6, k['hair'][3]); s.dot(COAT['f'], 0 if x == 1 else 7, 0, k['hair'][2])
    for x, y in ((2, 1), (3, 2), (4, 2), (5, 1)): s.dot(COAT['f'], x, y, BONE[4 if x % 2 else 5])      # colmillos
    legs(s, LEATHER)


def tinta(s, k):
    """Cabeza rapada y tatuada, aro en la nariz y a pecho descubierto."""
    paint(s, HEAD['f'], """
        t1 s4 s4 t1 t1 s4 s4 t1
        t1 t1 s4 t1 t1 s4 t1 t1
        s3 t1 t1 s5 s5 t1 t1 s3
        s3 s3 h0 s4 s4 h0 s3 s3
        t1 w  e  s4 s4 e  w  t1
        t1 s3 s4 g4 g3 s4 s3 t1
        t1 s3 s3 m  m  s3 s3 t1
        s1 t1 s3 t1 t1 s3 t1 s1""", k, dict(t=INK, g=GOLD))
    round_head(s, k, BALD, 0, top='s')
    for f in 'rlb':
        for x in range(8):
            for y in range(7):
                if abs(x - 3.5) + y in (2.5, 3.5, 7.5) or y == 6 and f != 'b': s.dot(HEAD[f], x, y, INK[1])
    for x in range(8):
        for y in range(8):
            if abs(x - 3.5) + abs(y - 3.5) in (3, 6): s.dot(HEAD['t'], x, y, INK[1])
    for f, x in (('r', 4), ('l', 3)): s.dot(HEAD[f], x, 5, GOLD[4])
    s.wrap(BODY, k['skin'], low=2, high=3); s.wrap(ARM, k['skin'], low=2, high=3)
    f = BODY['f']
    for x, y in ((1, 2), (2, 2), (5, 2), (6, 2), (2, 3), (5, 3), (3, 4), (4, 4), (3, 6), (4, 6)): s.dot(f, x, y, k['skin'][1])
    for x, y in ((0, 2), (1, 3), (2, 4), (5, 4), (6, 3), (7, 2), (0, 4), (1, 5), (2, 6), (5, 6), (6, 5), (7, 4)): s.dot(f, x, y, INK[1])
    for x, y in ((1, 0), (2, 1), (3, 2), (4, 2), (5, 1), (6, 0)): s.dot(COAT['f'], x, y, BONE[5 if x % 2 else 3])
    s.dot(COAT['f'], 3, 3, GOLD[4]); s.dot(COAT['f'], 4, 3, GOLD[3])
    for face in SIDES:
        for x in range(4):
            for y in (2, 4, 5): s.dot(ARM[face], x, y, INK[1])
        s.fill(ARM[face], GOLD, 0, 9, 4, 10, 2, 4)
        s.fill(BODY[face], ramp('5d1a1c 7a2527 963535'), 0, 9, 99, 12, 0, 2)
    legs(s, ramp('3b2a33 4d3843 604754 755968'))


def bozal(s, k):
    """Un bozal de hierro que no le ha puesto nadie: lo lleva porque quiere. Y media frente quemada."""
    paint(s, HEAD['f'], """
        h4 h3 h4 h5 h4 h3 h4 h3
        h3 h4 h3 h4 h5 h4 h3 h3
        h2 s4 s4 s4 q3 q2 q3 h2
        h2 h2 h1 s3 q2 q1 q3 q2
        s2 w  e  s4 s3 e  w2 q3
        i3 i5 i4 i4 i4 i4 i5 i3
        i2 n0 i4 n0 n0 i4 n0 i2
        i1 i2 i3 i2 i2 i3 i2 i1""", k, dict(i=IRON, n=SOOT, q=[mix(c, (150, 60, 52), .45) for c in k['skin']]))
    round_head(s, k, [3, 4, 4, 4, 5, 6, 7, 7], 8, low=2, high=5)
    for f in 'rl':
        for x in range(8): s.dot(HEAD[f], x, 5, IRON[2]); s.dot(HEAD[f], x, 7 if (x > 3) == (f == 'r') else 5, IRON[1])
        s.fill(HEAD[f], IRON, 5 if f == 'r' else 0, 5, 8 if f == 'r' else 3, 8, 1, 3)
    for x in range(8): s.dot(HEAD['b'], x, 5, LEATHER[1])
    for x in (3, 4): s.dot(HEAD['b'], x, 5, IRON[4])
    paint(s, HAT['f'], """
        .. h5 h4 h5 .. h5 .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        .. .. .. .. .. .. .. ..
        i3 i5 i4 i4 i4 i4 i5 i3
        i2 .. .. .. .. .. .. i2
        i1 i2 i3 i2 i2 i3 i2 i1""", k, dict(i=IRON))
    wool = ramp('141820 1e2430 2a3242 384256 4a566e 606d88')
    s.wrap(BODY, wool, low=1, high=3); s.wrap(ARM, wool, 0, 9, 1, 3); s.wrap(ARM, LEATHER, 9, 12, 1, 3, 'd')
    s.wrap(COAT, wool, 0, 1, 4, 5, '')                                        # cuello alto
    for y in range(8):                                                        # correas cruzadas y una placa
        for x in (y, 7 - y): s.dot(BODY['f'], x, y + 1, LEATHER[3]); s.dot(BODY['b'], x, y + 1, LEATHER[3])
    for x in (3, 4): s.dot(BODY['f'], x, 4, IRON[5]); s.dot(BODY['f'], x, 5, IRON[3])
    for f in SIDES: s.fill(ARM[f], IRON, 0, 0, 4, 3, 2, 4); s.fill(ARM[f], IRON, 0, 2, 4, 3, 0, 1); s.dot(ARM[f], 1, 0, IRON[5])
    s.fill(ARM['t'], IRON, low=3, high=4)
    for f in SIDES: s.fill(BODY[f], LEATHER, 0, 10, 99, 11, 1, 3)
    legs(s, ramp('1c1d22 272930 33353e 42454f'))


def porcelana(s, k):
    """Media máscara de porcelana, rota. La otra media sonríe igual."""
    paint(s, HEAD['f'], """
        h2 h3 h2 h3 h2 h3 h2 h1
        h2 h2 h3 h2 b5 b4 b5 h1
        h1 h2 s4 s4 b4 b5 n1 b4
        h1 h1 h1 s4 b5 n1 b5 b4
        h1 w  e  s4 b4 n0 n0 b3
        h1 s3 s4 s3 b5 b4 r3 b4
        h1 s3 s3 m  r2 r2 b4 b3
        h1 s2 s3 s3 b4 b3 b4 h1""", k, dict(b=ramp('8c8a92 aaa8ae c6c4c8 dcdadc eeecec fbfafa'), n=SOOT, r=ramp('5f0f16 7e161f a1222b c03a40')))
    s.dot(HEAD['f'], 6, 4, (196, 30, 40))                                     # lo que brilla al fondo del ojo
    round_head(s, k, LONG, 8, low=1, high=3)
    porcelain = ramp('8c8a92 aaa8ae c6c4c8 dcdadc eeecec fbfafa')
    s.fill(HEAD['l'], porcelain, 0, 2, 2, 7, 3, 5)
    for x in range(2, 8): s.dot(HEAD['l'], x, 3, ramp('5f0f16 7e161f a1222b c03a40')[1])
    paint(s, HAT['f'], """
        h3 h4 h3 h4 .. h3 h3 h2
        h3 h3 .. .. .. .. .. h2
        h2 h3 .. .. .. .. .. ..
        h2 .. .. .. .. .. .. ..""", k, {})
    silk, trim = ramp('3a0d14 54141d 701e29 8e2b37 ab3f4a c65c64'), GOLD
    s.wrap(BODY, silk, low=1, high=3); s.wrap(ARM, silk, 0, 10, 1, 3); s.wrap(ARM, SOOT, 10, 12, 1, 3, 'd')
    s.wrap(COAT, silk, 0, 2, 3, 5, '')                                        # cuello subido, de camisa de teatro
    for x, y in ((3, 0), (4, 0)): s.im.putpixel((COAT['f'][0] + x, COAT['f'][1] + y), (0, 0, 0, 0)); s.dot(BODY['f'], x, y, k['skin'][2])
    for y in range(1, 12): s.dot(BODY['f'], 3 if y % 2 else 4, y, trim[3]); s.dot(BODY['f'], 4 if y % 2 else 3, y, silk[1])
    for x in (1, 6):
        for y in range(3, 9): s.dot(BODY['f'], x, y, silk[0 if y % 2 else 4])
    for y in range(5):
        s.dot(COAT['f'], 0, y, k['hair'][2 if y % 2 else 1]); s.dot(COAT['f'], 7, y, k['hair'][2 if y % 2 else 1])
        if y < 4: s.dot(COAT['f'], 1, y, k['hair'][2 if y % 2 else 3])
    s.fill(COAT['b'], k['hair'], 0, 0, 8, 7, 1, 3)
    for f in SIDES:
        for x in range(4): s.dot(ARM[f], x, 2, trim[3 if x % 2 else 4])
    legs(s, ramp('1c1d22 272930 33353e 42454f'))


def llanto(s, k):
    """Los ojos negros del todo y dos surcos que le bajan hasta la barbilla. La corona es de hueso."""
    paint(s, HEAD['f'], """
        h3 o3 h4 o3 o3 h4 o3 h3
        o1 o2 o1 r3 r4 o1 o2 o1
        h4 s4 s4 s5 s5 s4 s4 h4
        h3 n1 n0 s4 s4 n0 n1 h3
        h4 n0 e  n1 n1 e  n0 h4
        h3 s3 n1 s4 s4 n1 s3 h3
        h4 s3 n1 m  m  n1 s3 h4
        h3 s2 n1 s3 s3 n1 s2 h3""", k, dict(o=BONE, n=SOOT, r=ramp('5f0f16 7e161f a1222b d0353c ee6a62')))
    round_head(s, k, LONG, 8, low=3, high=5)
    band(s, BONE, 0, 2, HAT, 1, 2, 'rlb')
    for f in 'rlb':
        for x in range(0, 8, 2): s.dot(HAT[f], x, 0, BONE[4]); s.im.putpixel((HAT[f][0] + x + 1, HAT[f][1]), (0, 0, 0, 0))
    paint(s, HAT['f'], """
        .. o4 .. o4 o4 .. o4 ..
        o1 o2 o1 .. .. o1 o2 o1
        h5 .. .. .. .. .. .. h5
        h4 .. .. .. .. .. .. h4""", k, dict(o=BONE))
    plume = ramp('08090d 101219 1a1d28 272b3a 383d51 50566e')
    s.wrap(BODY, plume, low=1, high=2); s.wrap(ARM, plume, 0, 11, 1, 2); s.wrap(ARM, k['skin'], 11, 12, 2, 3, 'd')
    for f in SIDES:                                                           # un manto de plumas: puntas claras, por filas
        w = BODY[f][2]
        for y in range(12):
            for x in range(w): s.dot(BODY[f], x, y, plume[(4 if (x + y // 2) % 2 else 2) if y % 2 else (3 if (x + y // 2) % 2 else 1)])
        for y in range(10):
            for x in range(4): s.dot(ARM[f], x, y, plume[(5 if (x + y // 2) % 2 else 2) if y % 2 else (3 if (x + y // 2) % 2 else 1)])
    neck(s, k, [(2, 6), (3, 5), (3, 5)])
    for x, y in ((2, 1), (5, 1), (2, 2), (5, 2), (3, 3), (4, 3)): s.dot(BODY['f'], x, y, BONE[5 if y % 2 else 3])
    s.dot(BODY['f'], 3, 4, (208, 53, 60)); s.dot(BODY['f'], 4, 4, (161, 34, 43)); s.dot(BODY['f'], 3, 5, BONE[4]); s.dot(BODY['f'], 4, 5, BONE[3])
    for y in range(7):
        for x in (0, 7): s.dot(COAT['f'], x, y, k['hair'][4 if y % 2 else 3])
        if y < 5: s.dot(COAT['f'], 1, y, k['hair'][5 if y % 2 else 4]); s.dot(COAT['f'], 6, y, k['hair'][4 if y % 2 else 3])
    s.fill(COAT['b'], k['hair'], 0, 0, 8, 10, 3, 5)
    legs(s, plume)


def melena(s, k):
    """Una melena que no cabe en el cartel, pintura de guerra y una cadena que era de otra cosa."""
    paint(s, HEAD['f'], """
        h2 h3 h1 h3 h2 h3 h1 h2
        h3 h1 h3 h2 h3 h1 h3 h1
        h1 h2 s3 x  s4 s3 h2 h2
        h1 p1 p2 x  p2 p2 p1 h1
        p0 w  e  p1 p1 e  w  p0
        h1 s3 s4 s2 s2 s4 s3 h1
        h2 h1 h3 m  m  h3 h1 h1
        h1 h3 h2 h1 h2 h3 h2 h1""", k, dict(p=ramp('5a0f0d 7e1713 a5231b c8372a e05a46'), o=BONE))
    round_head(s, k, LONG, 8, low=1, high=3)
    paint(s, HAT['f'], """
        h3 h4 h2 h4 h3 h4 h2 h3
        h4 h2 .. .. h4 .. h4 h3
        h3 .. .. .. .. .. .. h3
        h2 .. .. .. .. .. .. h2
        .. .. .. .. .. .. .. ..
        h2 .. .. .. .. .. .. h2
        o4 h3 h4 .. .. h4 h3 o4
        h2 h4 g4 h1 h1 g4 h3 h2""", k, dict(g=GOLD, o=BONE))
    for f in 'rlb':
        for x in range(8):
            for y in range(8):
                if (x * 3 + y * 5) % 7 < 4: s.dot(HAT[f], x, y, k['hair'][2 + (x + y) % 3])
    for x in range(8):
        for y in range(8):
            if (x * 5 + y * 3) % 7 < 4: s.dot(HAT['t'], x, y, k['hair'][3 + (x + y) % 2])
    hide = ramp('3b2415 53351f 6d482c 885e3c a27650 bb9069')
    s.wrap(BODY, k['skin'], low=2, high=3); s.wrap(ARM, k['skin'], low=2, high=3)
    f = BODY['f']
    for x, y in ((1, 3), (2, 4), (5, 4), (6, 3), (3, 5), (4, 5)): s.dot(f, x, y, k['skin'][1])
    for x, y in ((4, 3), (5, 2), (3, 4), (2, 5), (1, 6)): s.dot(f, x, y, mix(k['skin'][5], (255, 176, 168), .45))      # le han dado, y no ha servido
    for y in range(9):                                                        # la cadena, de hombro a cadera
        s.dot(f, min(7, y), y + 1, IRON[5 if y % 2 else 3]); s.dot(BODY['b'], 7 - min(7, y), y + 1, IRON[4 if y % 2 else 2])
    for face in SIDES:
        s.fill(BODY[face], hide, 0, 9, 99, 12, 1, 3)
        for x in range(4):
            for y in range(4 if x % 2 else 3): s.dot(SLEEVE[face], x, y, hide[(x * 5 + y * 3) % 4 + 1])      # hombreras de piel
            s.dot(ARM[face], x, 8, IRON[4]); s.dot(ARM[face], x, 9, IRON[2])
        s.dot(SLEEVE[face], 1, 1, BONE[5]); s.dot(SLEEVE[face], 2, 0, BONE[4])
    s.fill(SLEEVE['t'], hide, low=2, high=4)
    for y in range(4):
        for x in (0, 7): s.dot(COAT['f'], x, y, k['hair'][1 + (x + y) % 3])
        for x in (1, 2, 5, 6):
            if y < 3 - (x in (2, 5)): s.dot(COAT['f'], x, y, k['hair'][1 + (x * 3 + y) % 3])
    for x in (3, 4): s.dot(COAT['f'], x, 0, k['hair'][2]); s.dot(COAT['f'], x, 1, GOLD[3 if x == 3 else 4])      # la barba, con su anilla
    s.fill(COAT['b'], k['hair'], 0, 0, 8, 6, 1, 3)
    legs(s, hide)


def quebrado(s, k):
    """La cara rota y vuelta a unir con oro. El ojo cosido no le hace falta."""
    paint(s, HEAD['f'], """
        c2 c4 c3 r3 r4 c3 c4 c2
        c1 c2 c1 c3 c3 c1 c2 c1
        h1 s3 s3 s3 o5 s3 s3 h1
        h1 s3 n1 o5 s3 h0 h0 h1
        h1 n0 n0 o4 s3 y5 y4 h1
        h1 n1 s2 o5 s3 s3 o4 h1
        h1 s2 o4 m2 m2 s2 o5 h1
        h1 o5 s1 s2 s2 o4 s1 h1""", k, dict(c=IRON, r=ramp('3f0a3a 5e1457 86217b b53aa3 dc6fca'), o=GOLD, n=SOOT, y=ramp('6d4710 946415 bd8822 dcaa38 ffcf4a fff3b0')))
    round_head(s, k, [4, 6, 6, 7, 7, 8, 8, 8], 8, low=1, high=3)
    band(s, IRON, 0, 2, HAT, 1, 4, 'rlb')
    for face in 'rlb':
        for x in range(0, 8, 2): s.im.putpixel((HAT[face][0] + x, HAT[face][1]), (0, 0, 0, 0))
        for x in range(1, 8, 4): s.dot(HAT[face], x, 1, GOLD[4])
    white = HAIRS['blanco']
    for y in range(8): s.dot(HEAD['l'], 1, y, white[4 if y % 2 else 3])
    paint(s, HAT['f'], """
        c4 .. c5 .. .. c5 .. c4
        c2 c3 c2 g4 g5 c2 c3 c2""", k, dict(c=IRON, g=GOLD))
    for y in range(2, 8): s.dot(HAT['f'], 7, y, white[5 if y % 2 else 3]); s.dot(HAT['f'], 0, y, k['hair'][2 if y % 2 else 1])
    night, plate = ramp('0b0810 150f1e 20182e 2d2340 3d3054 52426e'), IRON
    s.wrap(BODY, night, low=1, high=3); s.wrap(ARM, night, 0, 11, 1, 3); s.wrap(ARM, GOLD, 11, 12, 2, 4, 'd')
    f = BODY['f']
    for y in range(12):                                                       # la coraza, agrietada con oro
        for x in range(2, 6): s.dot(f, x, y, plate[max(0, 3 - y // 4 + (x in (3, 4)) - (y % 4 == 3))])
    for x, y in ((5, 1), (4, 2), (4, 3), (3, 4), (2, 5), (3, 6), (3, 7), (4, 8)): s.dot(f, x, y, GOLD[5 if y % 2 else 4])
    for y in range(12): s.dot(f, 1, y, GOLD[2]); s.dot(f, 6, y, GOLD[2])
    s.dot(f, 3, 0, k['skin'][2]); s.dot(f, 4, 0, k['skin'][2])
    for face in SIDES:
        for x in range(4): s.dot(SLEEVE[face], x, 0, GOLD[4 if x % 2 else 5]); s.dot(SLEEVE[face], x, 1, plate[3]); s.dot(SLEEVE[face], x, 2, plate[2 if x % 2 else 4]); s.dot(SLEEVE[face], x, 3, GOLD[2 if x % 2 else 3])
    s.fill(SLEEVE['t'], plate, low=3, high=4)
    for y in range(4): s.dot(COAT['f'], 0, y, k['hair'][2 if y % 2 else 1]); s.dot(COAT['f'], 7, y, white[4 if y % 2 else 3])
    s.fill(COAT['b'], night, 0, 0, 8, 12, 2, 4)
    legs(s, night)


# La cifra impresa de cada uno en su cartel, su dibujo y sus colores de la foto.
FACES = [
    (500, pelusa, tone('clara', 'castano', (78, 116, 70))), (1000, bigote, tone('dorada', 'negro', (70, 48, 32))), (2500, abuela, tone('morena', 'blanco', (54, 38, 30))),
    (5000, ceja, tone('tostada', 'negro', (62, 88, 74))), (10000, tirita, tone('oscura', 'negro', (40, 28, 24))), (20000, cresta, tone('rosada', 'naranja', (58, 110, 150))),
    (50000, tajo, tone('curtida', 'castano', (60, 84, 112))), (100000, parche, tone('curtida', 'gris', (70, 120, 132))), (200000, zarpazo, tone('clara', 'rojo', (52, 126, 84))),
    (350000, tinta, tone('morena', 'negro', (176, 122, 30))), (500000, bozal, tone('ceniza', 'blanco', (62, 104, 138))), (750000, porcelana, tone('palida', 'negro', (110, 52, 120))),
    (1000000, llanto, tone('palida', 'blanco', (214, 44, 48))), (2000000, melena, tone('tostada', 'negro', (206, 150, 40))), (3000000, quebrado, tone('ceniza', 'negro', (120, 40, 110)))]

DANGERS = 5


def danger(i): return i // (len(FACES) // DANGERS) + 1


def money(n): return '{:,}'.format(n).replace(',', '.')


# ── Los otros tres ────────────────────────────────────────────────────────────

def light(c): return .299 * c[0] + .587 * c[1] + .114 * c[2]


def like(c, by):
    """El color de {@code by}, igual de claro que {@code c}: en una foto en sepia salen los dos igual."""
    want, have = light(c), max(1, light(by))
    out = [v * want / have for v in by]
    top = max(out)
    if top > 255: out = [want + (v - want) * (255 - want) / (top - want) for v in out]   # no cabe: menos color y la misma luz
    return tuple(round(v) for v in out)


# El pelo y los ojos de los otros tres, para el pelo oscuro y para el claro. Se cambia solo el color: lo claro que es cada pelo lo enseña la foto.
DARK_HAIR = [(112, 22, 16), (20, 56, 116), (22, 84, 44), (84, 30, 104), (96, 54, 20)]
LIGHT_HAIR = [(244, 196, 84), (150, 196, 240), (246, 160, 186), (160, 222, 168), (200, 176, 240)]
EYES = [(40, 124, 64), (40, 92, 170), (134, 74, 24), (116, 48, 150), (30, 128, 132), (160, 40, 40)]
CHROMA = dict(clara='rosada dorada ceniza', rosada='clara dorada palida', palida='clara dorada rosada', dorada='clara tostada ceniza', tostada='dorada curtida ceniza',
              curtida='dorada rosada morena', morena='curtida dorada ceniza', oscura='curtida tostada ceniza', ceniza='clara curtida dorada')


def vivid(c, k): return [max(0, min(255, light(c) + (v - light(c)) * k)) for v in c]


def far(c, others): return min(sum(abs(a - b) for a, b in zip(c, o)) for o in others) if others else 999


def tones(i):
    """Los cuatro tonos de una cara: el de la foto y otros tres igual de claros, para que la foto no descarte a nadie."""
    own = FACES[i][2]
    skin = next(k for k, v in SKINS.items() if v is own['skin'])
    hair_mid, out = own['hair'][3], [own]
    for n, other in enumerate(CHROMA[skin].split()):
        pool = DARK_HAIR if light(hair_mid) < 150 else LIGHT_HAIR
        hue = max(pool, key=lambda c: far(like(hair_mid, c), [o['hair'][3] for o in out]))
        eye = max(EYES, key=lambda c: far(like(own['eye'], c), [o['eye'] for o in out]))
        out.append(dict(skin=[like(a, vivid(b, 1.2)) for a, b in zip(own['skin'], SKINS[other])], hair=[like(c, hue) for c in own['hair']], eye=like(own['eye'], eye)))
    return out


def person(i, look=None):
    """La persona número i, con la ropa de la foto. Con otro tono, la misma cara de otros colores."""
    n, draw, own = FACES[i]
    s = Skin('buscado/foto_%02d' % (i + 1))
    draw(s, look or own)
    return s


# ── La entrega ────────────────────────────────────────────────────────────────

def whole(im):
    """Con el brazo y la pierna izquierdos puestos, como en una skin normal: en el juego los dos lados son el mismo dibujo."""
    out = im.copy()
    for (x, y), (nx, ny) in (((40, 16), (32, 48)), ((40, 32), (48, 48)), ((0, 16), (16, 48)), ((0, 32), (0, 48))):
        flip = lambda box: im.crop(box).transpose(Image.FLIP_LEFT_RIGHT)
        for a, b, w, h, c in ((4, 0, 4, 4, 4), (8, 0, 4, 4, 8), (0, 4, 4, 12, 8), (4, 4, 4, 12, 4), (8, 4, 4, 12, 0), (12, 4, 4, 12, 12)): out.paste(flip((x + a, y + b, x + a + w, y + b + h)), (nx + c, ny + b))
    return out


def bust(im, rows=8):
    """De frente, cabeza y pecho: 16 casillas de ancho, 8 de cabeza y las del pecho que se pidan. Lo que va por encima, aplastado sobre lo de debajo."""
    out = Image.new('RGBA', (16, 8 + rows), (0, 0, 0, 0))
    for x, y, u, v, w, h in ((4, 8, 20, 20, 8, rows), (0, 8, 44, 20, 4, rows), (12, 8, 36, 52, 4, rows), (4, 8, 20, 36, 8, rows), (0, 8, 44, 36, 4, rows), (12, 8, 52, 52, 4, rows), (4, 0, 8, 8, 8, 8), (4, 0, 40, 8, 8, 8)):
        out.alpha_composite(im.crop((u, v, u + w, v + h)), (x, y))
    return out


def sheet(busts, k=24):
    """Las quince, con el encuadre de sus carteles: un hueco de 745x680 en el que cada casilla de la skin mide 41."""
    w, h, gap, under = round(745 / 41 * k), round(680 / 41 * k), 2 * k, 3 * k
    side, top = (w - 16 * k) // 2, round(54 / 41 * k)
    out = Image.new('RGB', (5 * w + 6 * gap, 3 * (h + under) + 4 * gap), (238, 236, 230))
    d = ImageDraw.Draw(out)
    bold = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    font = ImageFont.truetype(bold, k) if os.path.exists(bold) else ImageFont.load_default()
    for i, b in enumerate(busts):
        x, y = gap + i % 5 * (w + gap), gap + i // 5 * (h + under + gap)
        tile = Image.new('RGBA', (w, h), (190, 200, 208, 255))
        big = b.resize((16 * k, b.height * k), Image.NEAREST)
        tile.alpha_composite(big.crop((0, 0, 16 * k, h - top)), (side, top))
        out.paste(tile.convert('RGB'), (x, y))
        text = '%02d · Peligro %d · %s J' % (i + 1, danger(i), money(FACES[i][0]))
        d.text((x + w / 2, y + h + k * 1.4), text, (40, 36, 32), font, anchor='mm')
    return out


def deliver(out):
    for d in ('skins', 'retratos'): os.makedirs(os.path.join(out, d), exist_ok=True)
    busts = []
    for i in range(len(FACES)):
        skin = whole(person(i).im)
        skin.save(os.path.join(out, 'skins', '%02d_peligro%d_%d.png' % (i + 1, danger(i), FACES[i][0])))
        b = bust(skin)
        busts.append(b)
        b.resize((1024, 1024), Image.NEAREST).save(os.path.join(out, 'retratos', '%02d.png' % (i + 1)))
    sheet(busts).save(os.path.join(out, 'lamina-carteles.png'))


if __name__ == '__main__':
    if len(sys.argv) < 2: sys.exit(__doc__)
    deliver(sys.argv[1])
