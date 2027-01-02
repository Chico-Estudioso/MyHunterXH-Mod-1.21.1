#!/usr/bin/env python3
"""Arregla una skin que no está hecha para el cuerpo del juego, sin redibujarla. Desde la raíz del repositorio:

    python3 art_templates/personajes/repintar.py <skin.png> …                       las repinta en su sitio
    python3 art_templates/personajes/repintar.py comparar <salida.png> <skin.png> …  cada una por delante, de lado y por detrás: como está en main y como ha quedado

Dos cosas, y solo donde hacen falta:
- **El brazo fino, de tres píxeles,** pasa a cuatro: se repite la columna del medio y cada cara va a su sitio. El cuerpo del juego lo lleva ancho, y por detrás se veía una raya.
- **Lo que solo está en la segunda capa** se copia debajo, y las caras que nadie pintó (los costados, la parte de dentro de los brazos y las piernas) salen de la de al lado.
"""
import io, os, subprocess, sys
from PIL import Image, ImageDraw, ImageOps
import lamina, revisar

# Dónde empieza la segunda capa de cada parte.
ENCIMA = {'la cabeza': (32, 0), 'el cuerpo': (16, 32), 'el brazo derecho': (40, 32), 'el brazo izquierdo': (48, 48), 'la pierna derecha': (0, 32), 'la pierna izquierda': (0, 48)}
# Cómo caen las caras de un brazo de tres: de dónde a dónde, y si hay que ensancharla.
FINO = (((4, 0, 3, 4), (4, 0), True), ((7, 0, 3, 4), (8, 0), True), ((0, 4, 4, 12), (0, 4), False), ((4, 4, 3, 12), (4, 4), True), ((7, 4, 4, 12), (8, 4), False), ((11, 4, 3, 12), (12, 4), True))
K = 7


def ancha(cara):
    """De tres columnas a cuatro."""
    out = Image.new('RGBA', (4, cara.height))
    for a, b in enumerate((0, 1, 1, 2)): out.paste(cara.crop((b, 0, b + 1, cara.height)), (a, 0))
    return out


def ensancha(im, u, v):
    """Un brazo de tres píxeles, en su sitio de la skin."""
    de = im.crop((u, v, u + 16, v + 16)); im.paste((0, 0, 0, 0), (u, v, u + 16, v + 16))
    for (x, y, w, h), (a, b), corta in FINO:
        cara = de.crop((x, y, x + w, y + h))
        im.paste(ancha(cara) if corta else cara, (u + a, v + b))


def sitios(u, v, w, h, d): return dict(t=(u + d, v, w, d), d=(u + d + w, v, w, d), r=(u, v + d, d, h), f=(u + d, v + d, w, h), l=(u + d + w, v + d, d, h), b=(u + 2 * d + w, v + d, w, h))


def vacia(cara): return not any(cara.getchannel('A').tobytes())


def debajo(im, parte):
    """Pinta la primera capa de una parte que solo tiene la segunda, entera."""
    u, v, w, h, d = revisar.PARTES[parte]
    aqui, encima = sitios(u, v, w, h, d), sitios(*ENCIMA[parte], w, h, d)
    c = {k: im.crop((x, y, x + a, y + b)) for k, (x, y, a, b) in encima.items()}
    if all(map(vacia, c.values())): return
    for k, otro in (('r', 'l'), ('l', 'r')):
        # Un costado, como el otro. Si no hay ninguno, como sigue la espalda.
        if vacia(c[k]): c[k] = ImageOps.mirror(c[otro]) if not vacia(c[otro]) else ImageOps.mirror(c['b'].crop((w - d, 0, w, h) if k == 'r' else (0, 0, d, h)))
    for k, fila in (('t', 0), ('d', h - 1)):
        fondo = c['f'].crop((0, fila, w, fila + 1)).resize((w, d)); fondo.alpha_composite(c[k]); c[k] = fondo
    for k, cara in c.items(): im.paste(cara, aqui[k][:2])


def repinta(im):
    hecho = []
    for (u, v), nombre in (((40, 16), 'el brazo derecho'), ((40, 32), 'la manga derecha'), ((32, 48), 'el brazo izquierdo'), ((48, 48), 'la manga izquierda')):
        trozo = im.crop((u, v, u + 16, v + 16))
        if not vacia(trozo) and vacia(trozo.crop((14, 4, 16, 16))):
            ensancha(im, u, v); hecho.append(nombre + ', a cuatro')
    solo = [p for p in revisar.PARTES if all(map(vacia, revisar.caras(im, p).values()))]
    if len(solo) == len(revisar.PARTES):
        for p in solo: debajo(im, p)
        hecho.append('la primera capa, entera')
    return hecho


# ── Para verlas ───────────────────────────────────────────────────────────────

def vista(s, lado):
    """El cuerpo de frente, de lado o por detrás, como lo dibuja el juego: el lado izquierdo es el derecho. Lo que nadie pintó se ve en rosa."""
    f = {'f': 'f', 'r': 'r', 'b': 'b'}[lado]
    im = Image.new('RGBA', (20, 32))
    def pon(parte, x, y, cara, vuelta=False):
        u, v, w, h, d = revisar.PARTES[parte]
        ancho = d if cara in 'rl' else w
        fondo = Image.new('RGBA', (ancho, h), (255, 0, 220, 255))
        for de in ((u, v), ENCIMA[parte]):
            a, b, c, e = sitios(*de, w, h, d)[cara]; fondo.alpha_composite(s.crop((a, b, a + c, b + e)))
        im.paste(ImageOps.mirror(fondo) if vuelta else fondo, (x, y))
    if lado == 'r': # el brazo, adelantado: se ve también el costado y la pierna
        pon('la cabeza', 6, 0, f); pon('el cuerpo', 8, 8, f); pon('la pierna derecha', 8, 20, f); pon('el brazo derecho', 2, 8, f)
        return im
    a, b = ('el brazo derecho', 2), ('el brazo derecho', 14)
    pon('la cabeza', 6, 0, f); pon('el cuerpo', 6, 8, f)
    pon(a[0], a[1], 8, f, lado == 'b'); pon(b[0], b[1], 8, f, lado == 'f')
    pon('la pierna derecha', 6, 20, f, lado == 'b'); pon('la pierna derecha', 10, 20, f, lado == 'f')
    return im


def antes(ruta):
    raiz = subprocess.run(['git', 'rev-parse', '--show-toplevel'], capture_output=True, text=True, check=True).stdout.strip()
    de = os.path.relpath(os.path.abspath(ruta), raiz)
    return Image.open(io.BytesIO(subprocess.run(['git', 'show', 'origin/main:' + de], capture_output=True, check=True).stdout)).convert('RGBA')


def comparar(salida, rutas):
    ancho, alto = 3 * 22 * K, 32 * K
    im = Image.new('RGB', (2 * ancho + 90, len(rutas) * (alto + 50) + 46), '#1d2130'); d = ImageDraw.Draw(im)
    d.text((30, 12), 'Antes', font=lamina.letra(20, True), fill='#f2e6c0'); d.text((ancho + 60, 12), 'Después', font=lamina.letra(20, True), fill='#f2e6c0')
    for i, ruta in enumerate(rutas):
        y = 46 + i * (alto + 50)
        for s, x0 in ((antes(ruta), 30), (Image.open(ruta).convert('RGBA'), ancho + 60)):
            for j, lado in enumerate('frb'):
                v = vista(s, lado).resize((20 * K, 32 * K), Image.NEAREST); im.paste(v, (x0 + j * 22 * K, y), v)
        d.text((30, y + alto + 8), revisar.nombre(ruta), font=lamina.letra(15), fill='#9fb4d8')
    im.save(salida)


if __name__ == '__main__':
    if sys.argv[1:2] == ['comparar'] and len(sys.argv) > 3: comparar(sys.argv[2], sys.argv[3:])
    elif len(sys.argv) > 1:
        for ruta in sys.argv[1:]:
            im = Image.open(ruta).convert('RGBA'); hecho = repinta(im)
            if hecho: im.save(ruta, optimize=True)
            print(f'{revisar.nombre(ruta)}: {"; ".join(hecho) or "no hacía falta"}')
    else: sys.exit(__doc__)
