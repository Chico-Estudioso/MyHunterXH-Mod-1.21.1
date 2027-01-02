#!/usr/bin/env python3
"""La gente que se busca: seis maneras de ir vestido, las quince caras de los carteles y cuatro tonos de cada una (360 skins de 64x64, y
las seis ropas sin nadie dentro, para la pantalla). Desde la raíz del repositorio:

    python3 art_templates/bounty/generar.py             # escribe las texturas
    python3 art_templates/bounty/generar.py lamina.png  # y además un dibujo: cada cara con sus cuatro tonos, y cada ropa

A quien se busca se le distingue por la ropa, por lo que lleva y por su aura. La cara ya no sirve: las cuatro personas del fuego llevan la del cartel, cada una con
otro pelo, otra piel y otros ojos. Las caras y los tonos son de caras.py; aquí solo va la ropa, que tapa lo que le toca (el sombrero, el pelo; las gafas, los ojos).
El nombre de cada skin es <ropa>_<cara>_<tono>, y la ropa se llama como en bounty/Look.
"""
import importlib.util, os, random, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('gente', os.path.join(HERE, '..', 'caldera', 'generar.py'))
g = importlib.util.module_from_spec(spec)
spec.loader.exec_module(g)
Skin, ramp, SIDES = g.Skin, g.ramp, g.SIDES
HEAD, HAT, BODY, COAT, ARM, SLEEVE, LEG, SKIRT = g.HEAD, g.HAT, g.BODY, g.COAT, g.ARM, g.SLEEVE, g.LEG, g.SKIRT
BRASS, IRON, SOOT = g.BRASS, g.IRON, g.SOOT
TEXTURES = 'src/main/resources/assets/myhunterxh/textures/'

WHITE = ramp('9a9890 b5b3a9 cdcbc1 e0ded5 eeece5 faf9f5')
DARK = ramp('121317 1a1c22 24272f 30343e 3e434f 4f5563')
SHOE = ramp('17110d 241b15 33271f 45362b 594739 6e5a49')

spec = importlib.util.spec_from_file_location('caras', os.path.join(HERE, 'caras.py'))
caras = importlib.util.module_from_spec(spec)
spec.loader.exec_module(caras)
TONES = [caras.tones(i) for i in range(len(caras.FACES))]
# Quien solo se conoce por la ropa, en la pantalla: del color del cartel, para no decir nada que aún no se sepa.
UNKNOWN = dict(skin=ramp('7a4a22 92602f a97640 bf8d52 d3a467 e6bd80'), hair=ramp('3a2010 4b2c17 5e3a20 70482a 835636 966442'), eye=(74, 44, 20))


def person(outfit, who):
    """Alguien con su cabeza y sus brazos, sin vestir. {@code who} es la cara y el tono, o None si no se sabe quién es."""
    f = TONES[who[0]][who[1]] if who else UNKNOWN
    s = Skin('entity/buscado/%s_%d_%d' % ((outfit,) + who) if who else 'gui/bounty/outfit_' + outfit)
    s.dice = random.Random(outfit)                                            # la misma tela para todos
    if who: s.im.paste(caras.person(who[0], f).im.crop((0, 0, 64, 16)), (0, 0))
    else: s.wrap(HEAD, f['skin'], low=2, high=4)
    s.wrap(ARM, f['skin'], low=2, high=3)
    return s, f


def belt(s, y, pal, buckle):
    for face in SIDES: s.fill(BODY[face], pal, 0, y, 99, y + 1, 1, 2)
    s.dot(BODY['f'], 3, y, buckle); s.dot(BODY['f'], 4, y, buckle)


def gabardina(n):
    """Larga, de color arena, con el cuello subido y sombrero."""
    s, f = person('gabardina', n)
    coat = ramp('5d4a30 77603f 917850 ab9164 c4aa7b d9c397')
    s.wrap(BODY, coat, low=2, high=4); s.wrap(ARM, coat, 0, 10, 2, 4); s.wrap(ARM, coat, 9, 10, 0, 1, '')
    for y in range(12): s.dot(BODY['f'], 4, y, coat[0])
    for y in (2, 5, 9): s.dot(BODY['f'], 2, y, SHOE[1]); s.dot(BODY['f'], 5, y, SHOE[1])
    belt(s, 7, coat[:2] + coat[:2] + coat[:2], BRASS[4])
    s.wrap(COAT, coat, 0, 2, 3, 5, '')                                        # el cuello, subido
    s.wrap(SKIRT, coat, 0, 9, 1, 3, '')
    for y in range(9): s.dot(SKIRT['f'], 0, y, coat[0])
    s.wrap(LEG, DARK, 0, 9, 1, 3); s.wrap(LEG, SHOE, 9, 12, 1, 3, 'd')
    hat = ramp('2b1c12 3d2a1c 523a28 684b35 7f5f45 967357')
    s.wrap(HAT, hat, 0, 2, 2, 4, 't')
    for face in SIDES: s.fill(HAT[face], SOOT, 0, 2, 99, 3, 1, 2); s.fill(HAT[face], hat, 0, 3, 99, 4, 3, 4)
    s.fill(HEAD['f'], f['skin'], 0, 2, 8, 3, 1, 2)                              # la sombra del ala
    return s


def mono(n):
    """Un mono de faena naranja, con tirantes y remiendo."""
    s, f = person('mono', n)
    suit, shirt = ramp('83320c a84312 cb591a e6732a f48f47 fbad6e'), WHITE
    s.wrap(BODY, shirt, low=1, high=3); s.wrap(ARM, shirt, 0, 5, 1, 3)
    for face in 'fb':
        s.fill(BODY[face], suit, 1, 3, 7, 12, 2, 4)
        for x in (1, 6): s.fill(BODY[face], suit, x, 0, x + 1, 3, 3, 4)
    for face in 'rl': s.fill(BODY[face], suit, 0, 6, 9, 12, 2, 3)
    s.dot(BODY['f'], 1, 3, BRASS[4]); s.dot(BODY['f'], 6, 3, BRASS[4])
    s.fill(BODY['f'], suit, 2, 5, 6, 7, 0, 1); s.dot(BODY['f'], 3, 4, IRON[4])   # el bolsillo, con una llave dentro
    s.wrap(LEG, suit, 0, 10, 2, 4); s.wrap(LEG, SHOE, 10, 12, 1, 3, 'd')
    s.fill(LEG['f'], ramp('24406e 31558f 4470b0'), 1, 4, 3, 6, 0, 2)
    # Un pañuelo atado a la cabeza.
    band = ramp('8f1f1f b22c2a cf4038 e35c50')
    s.wrap(HAT, band, 1, 3, 1, 3, ''); s.fill(HAT['b'], band, 3, 3, 5, 6, 1, 2)
    return s


def kimono(n):
    """Morado, cruzado, con olas blancas abajo y una faja ancha."""
    s, f = person('kimono', n)
    silk, sash = ramp('2c1846 3c2360 4f317c 644397 7b59b0 9576c6'), ramp('8c6a16 ae8722 cfa634 e6c354')
    s.wrap(BODY, silk, low=2, high=4)
    for y in range(6):                                                        # las solapas, cruzadas
        for x in (3 - y // 2, 4 + y // 2 - (y > 3)):
            if 0 <= x < 8: s.dot(BODY['f'], x, y, WHITE[4])
    s.fill(BODY['f'], f['skin'], 3, 0, 5, 2, 2, 3)
    for face in SIDES: s.fill(BODY[face], sash, 0, 7, 99, 10, 1, 3)
    for x in range(8): s.dot(BODY['f'], x, 8, sash[0] if x % 3 == 0 else sash[3])
    s.fill(BODY['b'], sash, 2, 5, 6, 10, 2, 3)
    s.wrap(ARM, silk, 0, 9, 2, 4); s.wrap(SLEEVE, silk, 4, 9, 1, 3, '')
    s.wrap(SLEEVE, WHITE, 8, 9, 3, 4, '')
    s.wrap(LEG, silk, 0, 11, 1, 3); s.wrap(SKIRT, silk, 0, 10, 1, 3, '')
    for face in SIDES:
        for x in range(4):
            s.dot(SKIRT[face], x, 7 + (x % 2), WHITE[4]); s.dot(SKIRT[face], x, 9, WHITE[3] if x % 2 else silk[3])
    s.wrap(LEG, ramp('5b3d20 7a552f 987044'), 11, 12, 1, 2, 'd')
    s.fill(HAT['t'], f['hair'], 2, 2, 6, 6, 1, 3); s.fill(HAT['b'], f['hair'], 2, 0, 6, 3, 1, 3)   # el moño
    s.dot(HAT['t'], 1, 3, sash[3]); s.dot(HAT['t'], 6, 4, sash[3])
    return s


def capucha(n):
    """Verde oscuro, con la capucha puesta y la cara a la sombra."""
    s, f = person('capucha', n)
    cloth = ramp('15291d 1e3a29 295038 376748 48805b 5f9a73')
    for y in range(8):
        for x in range(8):
            for box in (HEAD, HAT):                                           # también lo que lleve por encima: una máscara, un parche
                r, gr, b, a = s.im.getpixel((box['f'][0] + x, box['f'][1] + y))
                if a: s.dot(box['f'], x, y, (int(r * .78), int(gr * .78), int(b * .82)))
    for face in 'rlb': s.fill(HAT[face], cloth, low=1, high=3)
    s.fill(HAT['t'], cloth, low=2, high=3)
    for x in range(8): s.dot(HAT['f'], x, 0, cloth[3]); s.dot(HAT['f'], x, 1, cloth[1])
    for y in range(8): s.dot(HAT['f'], 0, y, cloth[2]); s.dot(HAT['f'], 7, y, cloth[2])
    for x in (1, 6): s.dot(HAT['f'], x, 7, cloth[2])
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 2, f['hair'][3 if x in (2, 5) else 2])   # le asoma el pelo
    s.wrap(BODY, cloth, low=1, high=3); s.wrap(ARM, cloth, 0, 10, 1, 3)
    s.dot(BODY['f'], 3, 1, WHITE[3]); s.dot(BODY['f'], 5, 1, WHITE[3]); s.dot(BODY['f'], 3, 2, WHITE[2]); s.dot(BODY['f'], 5, 3, WHITE[2])
    s.fill(BODY['f'], cloth, 1, 7, 7, 10, 0, 1); s.fill(BODY['f'], cloth, 0, 11, 8, 12, 0, 1)
    s.wrap(COAT, cloth, 0, 2, 2, 4, ''); s.fill(COAT['b'], cloth, 1, 0, 7, 5, 1, 3)
    s.wrap(LEG, ramp('24262c 32353d 41454f 525763'), 0, 10, 1, 3); s.wrap(LEG, WHITE, 10, 12, 1, 3, 'd')
    return s


def traje(n):
    """Negro, con camisa blanca, corbata roja y gafas de sol."""
    s, f = person('traje', n)
    tie = ramp('6f1114 961a1c bd2b2a d84a42')
    s.wrap(BODY, DARK, low=1, high=3); s.wrap(ARM, DARK, 0, 10, 1, 3); s.wrap(ARM, WHITE, 9, 10, 3, 4, '')
    for y in range(6):
        for x in range(2 + y // 3, 6 - y // 3): s.dot(BODY['f'], x, y, WHITE[4])
    for y in range(6): s.dot(BODY['f'], 3 if y % 2 else 4, y, tie[2]); s.dot(BODY['f'], 4 if y % 2 else 3, y, tie[1] if y else tie[3])
    s.dot(BODY['f'], 1, 3, WHITE[5]); s.dot(BODY['f'], 4, 8, SOOT[5])
    s.wrap(LEG, DARK, 0, 10, 0, 2); s.wrap(LEG, SOOT, 10, 12, 0, 2, 'd'); s.dot(LEG['f'], 1, 10, SOOT[5]); s.dot(LEG['f'], 2, 10, SOOT[5])
    for x in range(8): s.dot(HAT['f'], x, 4, SOOT[0])
    for x in (1, 2, 5, 6): s.dot(HAT['f'], x, 5, SOOT[0])
    s.dot(HAT['f'], 1, 4, (92, 104, 130)); s.dot(HAT['f'], 5, 4, (92, 104, 130))
    for face in 'rl': s.fill(HAT[face], SOOT, 0 if face == 'l' else 4, 4, 4 if face == 'l' else 8, 5, 0, 1)
    return s


def chaleco(n):
    """Chaleco de rayas sobre camisa celeste, con pajarita y bombín."""
    s, f = person('chaleco', n)
    vest, shirt = ramp('6b4c0c 8c6714 b0851f cfa335 e6bf55 f4d880'), ramp('5c88a8 74a3c2 8fbcd8 acd2e8 c8e4f3 e0f2fa')
    s.wrap(BODY, shirt, low=2, high=4); s.wrap(ARM, shirt, 0, 10, 2, 4); s.wrap(ARM, SOOT, 5, 6, 1, 2, '')
    for face in SIDES:
        w = BODY[face][2]
        for x in range(w):
            for y in range(1, 11): s.dot(BODY[face], x, y, vest[4 if x % 2 else 2])
    for y in range(5):
        for x in range(2 + (y + 1) // 2, 6 - (y + 1) // 2): s.dot(BODY['f'], x, y, shirt[4])
    for x, c in ((2, 2), (3, 1), (4, 1), (5, 2)): s.dot(BODY['f'], x, 0, ramp('6f1114 961a1c bd2b2a')[c])
    for y in (6, 8): s.dot(BODY['f'], 3, y, SOOT[1])
    s.dot(BODY['f'], 5, 7, BRASS[5]); s.dot(BODY['f'], 6, 6, BRASS[4]); s.dot(BODY['f'], 6, 8, BRASS[4])   # la cadena del reloj
    s.wrap(LEG, ramp('34302c 46413b 59534b 6e675d'), 0, 10, 1, 3); s.wrap(LEG, SHOE, 10, 12, 1, 3, 'd')
    s.wrap(HAT, SOOT, 0, 2, 1, 3, 't')
    for face in SIDES: s.fill(HAT[face], ramp('6f1114 961a1c'), 0, 2, 99, 3, 0, 1); s.fill(HAT[face], SOOT, 0, 3, 99, 4, 3, 4)
    return s


OUTFITS = [gabardina, mono, kimono, capucha, traje, chaleco]


def save(s):
    """Con su propia paleta, que pesa bastante menos: son muchas."""
    px = s.im.load()
    look = lambda x, y: px[x, y] if px[x, y][3] else (0, 0, 0, 0)
    colors = sorted({look(x, y) for x in range(64) for y in range(64)}, key=lambda c: (c[3], c))
    if len(colors) > 256: s.im.save(TEXTURES + s.name + '.png', optimize=True); return
    at, im = {c: i for i, c in enumerate(colors)}, Image.new('P', (64, 64))
    im.putpalette([v for c in colors for v in c[:3]])
    for x in range(64):
        for y in range(64): im.putpixel((x, y), at[look(x, y)])
    im.save(TEXTURES + s.name + '.png', optimize=True, transparency=bytes(c[3] for c in colors))


def picture(path):
    k, pad = 4, 10
    w, h = 16 * k + pad, 32 * k + pad
    sheet = Image.new('RGB', (w * 15 + pad, h * 4 + 20 * k * 4 + pad), (34, 34, 46))
    for i in range(15):
        for n in range(4):                                                    # cada cara con sus cuatro tonos; la ropa, una por cara
            im = g.standing(OUTFITS[i % 6]((i, n)), False, k)
            sheet.paste(im, (pad + i * w, pad + n * h), im)
            head = caras.bust(caras.whole(caras.person(i, TONES[i][n]).im), 4).resize((16 * k, 12 * k), Image.NEAREST)
            sheet.paste(head, (pad + i * w, pad + 4 * h + n * 20 * k), head)
    sheet.save(path)


if __name__ == '__main__':
    os.makedirs(TEXTURES + 'entity/buscado', exist_ok=True)
    os.makedirs(TEXTURES + 'gui/bounty', exist_ok=True)
    for outfit in OUTFITS:
        save(outfit(None))
        for face in range(len(TONES)):
            for n in range(4): save(outfit((face, n)))
    if len(sys.argv) > 1: picture(sys.argv[1])
