#!/usr/bin/env python3
"""Lámina de skins vistas de frente, cada una con su nombre y el de su archivo debajo.

    python3 art_templates/personajes/lamina.py <lista.json> <salida.jpg> [columnas] [commit]

El JSON es una lista de grupos: [["Título", [["archivo sin .png", "Nombre"], ...]], ...]. El archivo se busca dentro de textures/entity, así que
los de las tramas van con su carpeta: "personaje/vesna". Las que aún esperan sitio, de art_templates/personajes/skins: "aldeas/ola_mayor". Vale para skins de
64×64 y de 128×128. Con un tercer dato, su sitio en textures/entity, y un commit de antes del cambio, al lado sale en pequeño la que había: ["secundarios/secundario_20_tania",
"Rusa Norton", "personaje/aldana"].
"""
import io, json, os, re, subprocess, sys
from PIL import Image, ImageDraw, ImageFont
from revisar import sin_izquierda

AQUI = os.path.dirname(os.path.abspath(__file__))
PIELES = os.path.join(AQUI, '../../src/main/resources/assets/myhunterxh/textures/entity')
GUARDADAS = os.path.join(AQUI, 'skins')
# Las que no son de una trama y también llevan cada lado con su dibujo: las dice el juego.
_CUERPOS = open(os.path.join(AQUI, '../../src/main/java/com/myhunterxh/entity/NpcBody.java'), encoding='utf8').read()
DE_LADO = re.search(r'SIDED = Set\.of\((.*?)\);', _CUERPOS, re.S).group(1)
CARPETAS = ('personaje/', *re.findall(r'"textures/entity/(.*?)"', re.search(r'SIDED_IN = List\.of\((.*?)\);', _CUERPOS, re.S).group(1)))
K, HUECO, FILA = 5, 150, 222


def letra(n, negrita=False):
    # DejaVu en la nube; en Windows, Segoe.
    for f in ('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if negrita else ''), 'segoeuib.ttf' if negrita else 'segoeui.ttf'):
        try:
            return ImageFont.truetype(f, n)
        except OSError:
            pass
    return ImageFont.load_default(n)


def archivo(piel):
    return next(r for r in (os.path.join(d, piel + '.png') for d in (PIELES, GUARDADAS)) if os.path.exists(r))


def cada_lado(piel): return piel.startswith(CARPETAS) or f'/{piel}.png"' in DE_LADO or archivo(piel).startswith(GUARDADAS)


def antes(commit, sitio):
    """La que había en ese sitio."""
    de = 'src/main/resources/assets/myhunterxh/textures/entity/' + sitio + '.png'
    return Image.open(io.BytesIO(subprocess.run(['git', 'show', commit + ':' + de], capture_output=True, check=True, cwd=os.path.join(AQUI, '../..')).stdout)).convert('RGBA')


def frente(piel, cada_brazo, k_=K):
    """El cuerpo entero de frente. Quien sale en una trama lleva cada brazo y cada pierna con su dibujo; los demás, el derecho en los dos lados."""
    s = (piel if isinstance(piel, Image.Image) else Image.open(archivo(piel))).convert('RGBA'); k = s.width // 64
    out = Image.new('RGBA', (16, 32))
    izq = ((36, 52), (52, 52), (20, 52), (4, 52)) if cada_brazo else ((44, 20), (44, 36), (4, 20), (4, 36))
    for (x, y), de, encima, w, h, vuelta in (((4, 0), (8, 8), (40, 8), 8, 8, False), ((4, 8), (20, 20), (20, 36), 8, 12, False), ((0, 8), (44, 20), (44, 36), 4, 12, False),
                                             ((12, 8), izq[0], izq[1], 4, 12, not cada_brazo), ((4, 20), (4, 20), (4, 36), 4, 12, False), ((8, 20), izq[2], izq[3], 4, 12, not cada_brazo)):
        for u, v in (de, encima):
            c = s.crop((u * k, v * k, (u + w) * k, (v + h) * k)).resize((w, h), Image.NEAREST)
            out.alpha_composite(c.transpose(Image.FLIP_LEFT_RIGHT) if vuelta else c, (x, y))
    return out.resize((16 * k_, 32 * k_), Image.NEAREST)


def main(lista, salida, columnas='12', commit=''):
    grupos, n = json.load(open(lista, encoding='utf8')), int(columnas)
    alto = sum(46 + FILA * -(-len(g) // n) for _, g in grupos) + 20
    im = Image.new('RGB', (n * HUECO + 20, alto), '#12141c'); d = ImageDraw.Draw(im); y = 10
    for titulo, gente in grupos:
        d.text((16, y + 8), titulo, font=letra(22, True), fill='#f2e6c0'); y += 46
        for i, (piel, nombre, *sitio) in enumerate(gente):
            x, yy = 10 + i % n * HUECO, y + i // n * FILA
            d.rectangle([x + 3, yy, x + HUECO - 4, yy + FILA - 8], fill='#1d2130')
            f = frente(piel, cada_lado(piel)); im.paste(f, (x + (HUECO - f.width) // 2 + (22 if sitio and commit else 0), yy + 8), f)
            if sitio and commit:
                v = antes(commit, sitio[0]); v = frente(v, not sin_izquierda(v), 2); im.paste(v, (x + 12, yy + 104), v)
                d.text((x + 13, yy + 88), 'antes', font=letra(11), fill='#8a8fa3')
            for texto, dy, t, c in ((nombre, 172, 14, '#ffffff'), (piel.split('/')[-1], 192, 11, '#9fb4d8')):
                while d.textlength(texto, font=letra(t)) > HUECO - 12: t -= 1
                d.text((x + (HUECO - d.textlength(texto, font=letra(t))) / 2, yy + dy), texto, font=letra(t), fill=c)
        y += FILA * -(-len(gente) // n)
    im.save(salida, quality=88)


if __name__ == '__main__':
    main(*sys.argv[1:5])
