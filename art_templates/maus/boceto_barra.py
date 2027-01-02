"""Bocetos de la barra de Nen. No son fotos: sirven para enseñarla antes de programarla.

    python3 art_templates/maus/boceto_barra.py docs/img/mau-barra.png                la Mau en la novena ranura
    python3 art_templates/maus/boceto_barra.py automata docs/img/automata-barra.png  la de un autómata: nueve Hatsus y la Mau con su gesto, píxel a píxel como
                                                                                     la pinta NenHudRenderer.drawMauByHand. Si allí cambia, aquí también
"""
import os, sys
from PIL import Image, ImageDraw, ImageFont

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
ICONOS = os.path.join(RAIZ, 'src/main/resources/assets/myhunterxh/textures/gui/hatsu')
E = 4  # lo que mide un pixel del juego
VERDE, ORO, GRIS, BLANCO = (50, 205, 50), (255, 200, 60), (176, 172, 190), (240, 238, 232)
TINTA = {'#': (34, 38, 46), 'h': (92, 100, 112), 'o': (150, 160, 172), 'v': (70, 230, 90), 'w': (225, 255, 225)}
DIBUJOS = {
    'Pistola de Nen': """
................
................
..hhhhhhhhhhhv..
..hoooooooohhvw.
..hhhhhhhhhhhv..
...#hhhh#.......
...#hoh##.......
..##hhh#.v......
..hhh###v.......
.hhoh...........
.hhh............
.hoh............
.hhh............
................
................
................""",
    'Campana': """
.......hh.......
......h..h......
.......hh.......
.....hhhhhh.....
....hoohhhhh....
....hohhhhhh....
....hohhhhhh....
...hhohhhhhhh...
...hohhhhhhhh...
...hohhhhhhhh...
..hhohhhhhhhhh..
..vvvvvvvvvvvv..
.hhhhhhhhhhhhhh.
......#oo#......
.......##.......
................""",
    'Cepo': """
................
................
....v......v....
...hv..vv..vh...
..hhhh.vv.hhhh..
.hoh.v....v.hoh.
.hh..........hh.
.h.vv......vv.h.
.h.vv......vv.h.
.hh..........hh.
.hhh.v....v.hhh.
..hhhh.vv.hhhh..
...hhhhhhhhhh...
.......o........
......o.o.......
.......o........""",
    'Peldaños': """
................
................
..........vvvvv.
..........hhhhh.
..........#h....
..........#.....
.....vvvvvv.....
.....hhhhh......
.....#h.........
.....#..........
vvvvvv..........
hhhhh...........
#h..............
#...............
................
................""",
}


def letra(t, negrita=False):
    return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if negrita else ''), t)


def icono(nombre):
    im = Image.new('RGBA', (16, 16))
    for y, fila in enumerate(DIBUJOS[nombre].strip('\n').split('\n')):
        for x, c in enumerate(fila):
            if c in TINTA: im.putpixel((x, y), TINTA[c] + (255,))
    return im


def ranura(lienzo, x, y, im, numero, borde, apagada=0.0, pie=None):
    d = ImageDraw.Draw(lienzo, 'RGBA')
    lado = 20 * E
    d.rectangle([x, y, x + lado - 1, y + lado - 1], fill=(14, 13, 20, 235), outline=borde, width=E)
    grande = im.resize((16 * E, 16 * E), Image.NEAREST if im.width <= 16 else Image.LANCZOS)
    lienzo.paste(grande, (x + 2 * E, y + 2 * E), grande)
    if apagada: d.rectangle([x + E, y + E, x + lado - 1 - E, y + E + int((lado - 2 * E) * apagada)], fill=(5, 5, 10, 190))
    d.text((x + 6, y + 3), numero, font=letra(15, True), fill=ORO, stroke_width=2, stroke_fill=(0, 0, 0))
    if pie: d.text((x + lado - 7, y + lado - 5), pie, font=letra(17, True), fill=BLANCO, anchor='rd', stroke_width=2, stroke_fill=(0, 0, 0))


def barra(lienzo, y, elegida, espera=0.0, pie=None):
    x = 46
    hatsus = ['nen_chain', 'judgment_chain', 'nen_barrier', 'deep_purple', 'smoky_jail', 'copy_object', 'gallery_fake', 'dowsing_chain']
    for i, h in enumerate(hatsus):
        ranura(lienzo, x, y, Image.open(os.path.join(ICONOS, h + '.png')).convert('RGBA'), str(i + 1), (70, 66, 86))
        x += 20 * E - E
    x += 8 * E
    d = ImageDraw.Draw(lienzo, 'RGBA')
    ranura(lienzo, x, y, icono(elegida), '9', VERDE, espera, pie)
    medio = x + 10 * E
    d.polygon([(medio - 9, y - 8), (medio + 9, y - 8), (medio, y - 18)], fill=VERDE)
    bajo = y + 20 * E
    d.polygon([(medio - 9, bajo + 8), (medio + 9, bajo + 8), (medio, bajo + 18)], fill=VERDE)
    for i, n in enumerate(DIBUJOS):
        d.rectangle([x + 20 * E + 10, y + 8 + i * 18, x + 20 * E + 18, y + 16 + i * 18], fill=VERDE if n == elegida else (70, 66, 86))
    return x


def main(salida):
    alto = 660
    im = Image.new('RGB', (1180, alto), (24, 22, 32))
    d = ImageDraw.Draw(im)
    d.text((46, 26), 'La Mau, en la novena ranura', font=letra(28, True), fill=ORO)
    d.text((46, 66), 'Un Conjurador, con la barra de Nen abierta (Alt)', font=letra(18), fill=BLANCO)
    casos = [('Lista', 'Campana', 0, None, ['Con la 9 sale la Campana.', 'Los cuatro puntos son', 'las que llevas.']),
             ('Giras la rueda', 'Cepo', 0, None, ['Ahora la 9 lanza el Cepo.', 'La cámara no se para.']),
             ('Recién lanzada', 'Cepo', 0.7, '6', ['Seis segundos hasta la', 'siguiente, sea la que sea.'])]
    for i, (titulo, cual, espera, pie, texto) in enumerate(casos):
        y = 150 + i * 170
        d.text((46, y - 32), titulo, font=letra(19, True), fill=BLANCO)
        x = barra(im, y, cual, espera, pie)
        d.text((x + 130, y - 2), cual, font=letra(19, True), fill=VERDE)
        for j, t in enumerate(texto): d.text((x + 130, y + 24 + j * 23), t, font=letra(16), fill=(200, 196, 190))
    d.text((46, alto - 46), 'Boceto. Con la barra cerrada, agachado y con clic derecho, sale siempre la de explorar: aquí, los Peldaños.', font=letra(16), fill=GRIS)
    im.save(salida)


# ── La de un autómata ─────────────────────────────────────────────────────────

MAUS = os.path.join(ICONOS, '..', 'mau')


class Pantalla:
    """Lo justo de GuiGraphics, con sus mismas medidas: cada punto del juego son E puntos de la imagen."""

    def __init__(self, lienzo, x, y): self.im, self.x, self.y = lienzo, x, y

    def fill(self, x0, y0, x1, y1, argb):
        capa = Image.new('RGBA', ((x1 - x0) * E, (y1 - y0) * E), (argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >> 24 & 255))
        self.im.paste(capa, (self.x + x0 * E, self.y + y0 * E), capa)

    def frame(self, x, y, w, h, c):
        for r in ((x, y, x + w, y + 1), (x, y + h - 1, x + w, y + h), (x, y + 1, x + 1, y + h - 1), (x + w - 1, y + 1, x + w, y + h - 1)): self.fill(*r, c)

    def icono(self, ruta, x, y, lado, tinte=None):
        im = Image.open(ruta).convert('RGBA').resize((lado * E, lado * E), Image.NEAREST)
        if tinte: im = Image.merge('RGBA', [b.point(lambda v, t=t: v * t // 255) for b, t in zip(im.split(), (tinte, tinte, tinte + 12, 255))])
        self.im.paste(im, (self.x + x * E, self.y + y * E), im)

    def texto(self, t, x, y, c): ImageDraw.Draw(self.im).text((self.x + x * E, self.y + y * E), t, font=letra(8 * E - 4, True), fill=c, stroke_width=2, stroke_fill=(0, 0, 0))


def gesto(g, x, y, lit, off):
    linea, cuerpo = 0xFFB8B4C6, 0xFF1A1822
    g.fill(x + 3, y, x + 6, y + 4, lit)
    for i in range(4): g.fill(x + 1 + i, y + 4 + i, x + 8 - i, y + 5 + i, lit)
    for r in ((1, 9, 8, 10), (1, 21, 8, 22), (0, 10, 1, 21), (8, 10, 9, 21)): g.fill(x + r[0], y + r[1], x + r[2], y + r[3], linea)
    g.fill(x + 1, y + 10, x + 8, y + 21, cuerpo)
    g.fill(x + 5, y + 10, x + 8, y + 14, lit)
    g.fill(x + 4, y + 10, x + 5, y + 14, linea)
    g.fill(x + 1, y + 14, x + 8, y + 15, linea)
    if off:
        for i in range(9): g.fill(x + i, y + 20 - i, x + i + 1, y + 22 - i, 0xFFE0483C)


def automata(salida):
    hatsus = ['jajanken_rock', 'aura_burst', 'big_bang_impact', 'lightning_palm', 'nen_ball', 'star_rain', 'frost_nova', 'chain_lightning', 'blink_step']
    color, apagado = 0xFFFFD700, 0xFF6A6678
    im = Image.new('RGB', (1250, 640), (24, 22, 32))
    d = ImageDraw.Draw(im)
    d.text((46, 26), 'La barra de un autómata', font=letra(28, True), fill=ORO)
    d.text((46, 66), 'Nueve Hatsus, del 1 al 9. Su Mau, más pequeña, sin tecla y con el gesto al lado', font=letra(18), fill=BLANCO)
    casos = [('Lista', 0, False, ['Agáchate y haz clic', 'derecho con las', 'manos vacías']), ('Recién lanzada', 0.7, False, ['Recarga igual', 'que las demás']), ('Con el gesto apagado', 0, True, ['Se ve que no', 'va a salir'])]
    for n, (titulo, espera, off, texto) in enumerate(casos):
        y = 152 + n * 160
        d.text((46, y - 36), titulo, font=letra(19, True), fill=BLANCO)
        g = Pantalla(im, 46, y)
        for i, h in enumerate(hatsus):
            x = i * 22
            g.fill(x, 0, x + 20, 22, 0xCC0B0B12)
            g.icono(os.path.join(ICONOS, h + '.png'), x + 2, 3, 16)
            g.frame(x, 0, 20, 22, 0xFF333344)
            g.texto(str(i + 1), x + 2, 1, ORO)
        x, vivo = 9 * 22 - 2 + 8, espera == 0 and not off
        g.fill(x, 6, x + 16, 22, 0xCC0B0B12)
        g.icono(os.path.join(MAUS, 'sure_fist.png'), x + 1, 7, 14, 80 if off else None)
        if espera:
            g.fill(x + 1, 7, x + 15, 7 + round(14 * espera), 0xC0050508)
            g.texto('6', x + 10, 13, BLANCO)
        g.frame(x, 6, 16, 16, color if vivo else 0xFF44444E)
        gesto(g, x + 27, 0, color if vivo else apagado, off)
        dx = x + 19
        for i in range(3):
            g.fill(dx + 2 - i, i, dx + 3 + i, i + 1, color)
            g.fill(dx + 2 - i, 21 - i, dx + 3 + i, 22 - i, color)
        for i in range(4): g.fill(dx + 1, 4 + i * 4, dx + 4, 7 + i * 4, color if i == 0 else 0xFF8A8698)
        for j, t in enumerate(texto): d.text((46 + 250 * E, y + 6 + j * 24), t, font=letra(17), fill=(200, 196, 190))
    d.text((46, 594), 'Dibujado con las mismas medidas que en el juego. No es una foto.', font=letra(16), fill=GRIS)
    im.save(salida, optimize=True)


if __name__ == '__main__': (automata if sys.argv[1] == 'automata' else main)(sys.argv[-1])
