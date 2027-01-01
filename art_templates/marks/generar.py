#!/usr/bin/env python3
"""La marca de cada raza, la que se ve con el Gyo: en el reflejo, en la hoja de más y donde haga falta. En blanco, para teñirla en el juego. Desde la raíz:

    python3 art_templates/marks/generar.py             # escribe las imágenes
    python3 art_templates/marks/generar.py lamina.png  # y además una lámina
"""
import os, sys
from math import cos, pi, sin
from PIL import Image, ImageDraw, ImageFilter

OUT = 'src/main/resources/assets/myhunterxh/textures/gui/mark'
SIZE, K = 64, 8


def leaf(x, y, degrees, long, wide):
    """Una pluma: nace en (x, y), va hacia esos grados (0, a la derecha; 90, abajo) y acaba en punta redonda."""
    a = degrees * pi / 180
    side = [(0, .35), (.25, .8), (.6, 1), (.85, .8), (.97, .4), (1, 0)]
    out = [(t * long, w * wide / 2) for t, w in side] + [(t * long, -w * wide / 2) for t, w in reversed(side)]
    return [(x + u * cos(a) - v * sin(a), y + u * sin(a) + v * cos(a)) for u, v in out]


def humana(d):
    """Un ala abierta: las plumas largas salen de la punta del hueso y las cortas, encima, tapan donde nacen."""
    def each(points):
        d.polygon([(x * K, y * K) for x, y in points], fill=255, outline=0, width=K)

    bone = [(54, 47), (51, 35), (45, 24), (36, 16), (26, 13)]
    for i in range(8):  # de fuera adentro
        t = i / 7
        x, y = 27 + 25 * t, 14 + 28 * t ** 1.5
        each(leaf(x, y, 172 - 66 * t, 27 + 7 * (1 - abs(2 * t - .7)) - 11 * t, 9.4))
    for i in range(6):
        t = i / 5
        x, y = 29 + 23 * t, 14 + 27 * t ** 1.5
        each(leaf(x, y, 158 - 54 * t, 14, 7.6))
    d.line([(x * K, y * K) for x, y in bone], fill=255, width=5 * K, joint='curve')
    for x, y in (bone[0], bone[-1]): d.ellipse([(x - 2.5) * K, (y - 2.5) * K, (x + 2.5) * K, (y + 2.5) * K], fill=255)


def make(draw):
    im = Image.new('L', (SIZE * K, SIZE * K))
    draw(ImageDraw.Draw(im))
    small = im.resize((SIZE, SIZE), Image.LANCZOS)
    glow = im.filter(ImageFilter.GaussianBlur(2.4 * K)).resize((SIZE, SIZE), Image.LANCZOS)
    alpha = Image.eval(small, lambda v: 255 if v > 110 else 0)
    alpha = Image.merge('L', [Image.composite(alpha, Image.eval(glow, lambda v: int(v * .45)), alpha)])
    white = Image.new('L', (SIZE, SIZE), 255)
    return Image.merge('RGBA', (white, white, white, alpha))


MARKS = {'humana': humana}

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for name, draw in MARKS.items(): make(draw).save(f'{OUT}/{name}.png')
    if len(sys.argv) > 1:
        sheet = Image.new('RGB', (264 * len(MARKS), 264), (20, 30, 52))
        for i, draw in enumerate(MARKS.values()):
            art = make(draw).resize((256, 256), Image.NEAREST)
            sheet.paste(Image.new('RGB', art.size, (190, 170, 255)), (264 * i + 4, 4), art)
        sheet.save(sys.argv[1])
    print(len(MARKS), 'marcas')
