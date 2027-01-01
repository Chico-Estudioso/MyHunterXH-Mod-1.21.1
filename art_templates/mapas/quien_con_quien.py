#!/usr/bin/env python3
"""Dibuja quién conoce a quién: caras con su nombre y líneas entre ellas.

    python3 art_templates/mapas/quien_con_quien.py <mapa.json> <salida.jpg>

El JSON lleva `gente` (id: {nombre, x, y, tipo, piel}), `lineas` ([a, b, clase]) y `clases` ({clase: {color, ancho, texto}}).
`piel` es un archivo de textures/entity; sin ella sale una silueta. x e y van de 0 a 100.
"""
import json, os, sys
from PIL import Image, ImageDraw, ImageFont

AQUI = os.path.dirname(os.path.abspath(__file__))
PIELES = os.path.join(AQUI, '../../src/main/resources/assets/myhunterxh/textures/entity')
TIPOS = dict(POTENCIADOR='#FFD700', TRANSMUTADOR='#1E90FF', EMISOR='#FF2020', CONJURADOR='#32CD32', MANIPULADOR='#9B30FF', ESPECIALISTA='#FF69B4')
ANCHO, ALTO, ARRIBA, CARA = 1800, 1120, 90, 72


def letra(n, negrita=False):
    return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if negrita else ''), n)


def cara(piel):
    if not piel:
        im = Image.new('RGBA', (8, 8), '#39404f')
        for x in (2, 5): im.putpixel((x, 4), (150, 160, 180, 255))
        return im.resize((CARA, CARA), Image.NEAREST)
    sk = Image.open(os.path.join(PIELES, piel)).convert('RGBA')
    k = sk.width // 64
    im = sk.crop((8 * k, 8 * k, 16 * k, 16 * k))
    im.alpha_composite(sk.crop((40 * k, 8 * k, 48 * k, 16 * k)))
    return im.resize((CARA, CARA), Image.NEAREST)


def main(entrada, salida):
    m = json.load(open(entrada))
    im = Image.new('RGB', (ANCHO, ALTO), '#12141c'); d = ImageDraw.Draw(im)
    d.text((40, 26), m['titulo'], font=letra(34, True), fill='#f2e6c0')
    pos = {k: (70 + g['x'] / 100 * (ANCHO - 140), ARRIBA + 60 + g['y'] / 100 * (ALTO - ARRIBA - 210)) for k, g in m['gente'].items()}
    for clase in m['clases']:  # por orden: lo primero, debajo
        for a, b, c in m['lineas']:
            if c == clase: d.line([pos[a], pos[b]], fill=m['clases'][c]['color'], width=m['clases'][c]['ancho'])
    for k, g in m['gente'].items():
        x, y = pos[k]; h = CARA // 2; c = TIPOS[g['tipo']]
        d.rectangle([x - h - 5, y - h - 5, x + h + 5, y + h + 5], fill=c)
        im.paste(cara(g.get('piel')).convert('RGB'), (int(x - h), int(y - h)))
        f = letra(19, True); w = d.textlength(g['nombre'], font=f)
        d.rectangle([x - w / 2 - 6, y + h + 8, x + w / 2 + 6, y + h + 33], fill='#12141c')
        d.text((x - w / 2, y + h + 9), g['nombre'], font=f, fill='#ffffff' if g.get('piel') else '#9fe3ff')
    x = 40
    for c in reversed(list(m['clases'].values())):
        d.line([x, ALTO - 34, x + 46, ALTO - 34], fill=c['color'], width=c['ancho']); d.text((x + 58, ALTO - 46), c['texto'], font=letra(19), fill='#d8d8d8')
        x += 90 + d.textlength(c['texto'], font=letra(19))
    for t, c in TIPOS.items():
        d.rectangle([x, ALTO - 43, x + 18, ALTO - 25], fill=c); d.text((x + 25, ALTO - 46), t.capitalize(), font=letra(17), fill='#d8d8d8'); x += 44 + d.textlength(t.capitalize(), font=letra(17))
    im.save(salida, quality=90)


if __name__ == '__main__':
    main(*sys.argv[1:3])
