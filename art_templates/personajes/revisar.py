#!/usr/bin/env python3
"""Mira si unas skins valen para el juego, antes de ponerlas. Desde la raíz del repositorio:

    python3 art_templates/personajes/revisar.py <skin.png o carpeta> …    cada una: si vale, qué le falta y dónde está ya
    python3 art_templates/personajes/revisar.py juego                     las que ya lleva el juego: quién comparte dibujo y a cuáles les falta un trozo

Una skin vale si mide 64×64, lleva el brazo de cuatro píxeles y no le queda un hueco en la primera capa. «Cada lado con lo suyo» es que los brazos o las piernas no son uno el espejo
del otro: entonces, si su dueño no tiene cuerpo propio ni sale en una trama, su archivo va en NpcBody.SIDED, o el lado izquierdo saldrá copiado del derecho.
"""
import glob, hashlib, os, sys
from PIL import Image, ImageOps

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../..')
JUEGO = os.path.join(RAIZ, 'src/main/resources/assets/myhunterxh/textures/entity')
GUARDADAS = os.path.join(RAIZ, 'art_templates/personajes/skins')
# Dónde empieza cada parte en la skin, y lo que mide: ancho, alto y fondo.
PARTES = {'la cabeza': (0, 0, 8, 8, 8), 'el cuerpo': (16, 16, 8, 12, 4), 'el brazo derecho': (40, 16, 4, 12, 4), 'el brazo izquierdo': (32, 48, 4, 12, 4),
          'la pierna derecha': (0, 16, 4, 12, 4), 'la pierna izquierda': (16, 48, 4, 12, 4)}
LADOS = (('el brazo derecho', 'el brazo izquierdo'), ('la pierna derecha', 'la pierna izquierda'))
OTRO_LADO = {'r': 'l', 'l': 'r'}


def caras(im, parte):
    """Las seis caras de una parte."""
    u, v, w, h, d = PARTES[parte]
    return {c: im.crop((x, y, x + a, y + b)) for c, (x, y, a, b) in dict(t=(u + d, v, w, d), d=(u + d + w, v, w, d), r=(u, v + d, d, h), f=(u + d, v + d, w, h), l=(u + d + w, v + d, d, h),
                                                                       b=(u + 2 * d + w, v + d, w, h)).items()}


def alfa(im, *caja): return (im.crop(caja) if caja else im).getchannel('A').tobytes()


def puntos(im):
    b = im.tobytes()
    return [b[i:i + 4] for i in range(0, len(b), 4)]


def huecos(im, parte): return sum(a < 255 for c in caras(im, parte).values() for a in alfa(c))


def sin_izquierda(im): return not any(alfa(im, 32, 52, 48, 64)) and not any(alfa(im, 16, 52, 32, 64))


def es_fina(im):
    """El brazo de tres píxeles deja sin pintar las dos últimas columnas."""
    return not any(alfa(im, 54, 20, 56, 32))


def cambia_de_lado(im):
    """¿Es un brazo, o una pierna, distinto del otro? Un punto de sombra no cuenta: uno de cada diez, sí."""
    for derecha, izquierda in LADOS:
        a, b = caras(im, derecha), caras(im, izquierda)
        pares = [(p, q) for c in a for p, q in zip(puntos(a[c]), puntos(ImageOps.mirror(b[OTRO_LADO.get(c, c)])))]
        if sum(sum(abs(i - j) for i, j in zip(p[:3], q[:3])) > 60 for p, q in pares) * 10 > len(pares): return True
    return False


def revisa(im):
    """(lo que está mal, lo que conviene saber)"""
    if im.size != (64, 64): return ['mide %d×%d, y tiene que medir 64×64' % im.size], []
    if es_fina(im): return ['lleva el brazo fino, de tres píxeles'], []
    media = sin_izquierda(im)
    mal = [f'a {p} le faltan {n} píxeles' for p in PARTES for n in [huecos(im, p)] if n and not (media and 'izquierd' in p)]
    sabe = ['sin lado izquierdo: solo con el cuerpo de todos, que copia el derecho'] if media else ['cada lado con lo suyo'] if not mal and cambia_de_lado(im) else []
    if not any(alfa(im, 32, 0, 64, 16)): sabe.append('sin segunda capa en la cabeza')
    return mal, sabe


def huella(im): return hashlib.sha256(b''.join(p if p[3] else bytes(4) for p in puntos(im))).hexdigest()


def pngs(donde): return sorted(glob.glob(os.path.join(donde, '**/*.png'), recursive=True)) if os.path.isdir(donde) else [donde]


def nombre(ruta):
    for base, antes in ((JUEGO, ''), (GUARDADAS, 'guardada: ')):
        if os.path.abspath(ruta).startswith(os.path.abspath(base)): return antes + os.path.relpath(ruta, base)[:-4]
    return os.path.basename(ruta)[:-4]


def personas():
    """Las skins del juego: sin los dibujos de los modelos propios, los ecos ni las bestias."""
    for ruta in pngs(JUEGO):
        n = nombre(ruta)
        if n.endswith(('_body', '_glowmask')) or n.startswith(('echo/', 'race/', 'nen_')): continue
        im = Image.open(ruta).convert('RGBA')
        if im.size == (64, 64): yield n, im


def juego():
    iguales, finas, con_cuerpo = {}, [], {n[:-5] for n in map(nombre, pngs(JUEGO)) if n.endswith('_body')}
    for n, im in personas():
        iguales.setdefault(huella(im), []).append(n)
        if es_fina(im) and n.split('/')[-1] not in con_cuerpo: finas.append(n)
    print('Con el mismo dibujo (* con cuerpo propio: solo se nota con los modelos 3D apagados):')
    for grupo in iguales.values():
        if len(grupo) > 1: print('  ' + ', '.join(n + '*' * (n.split('/')[-1] in con_cuerpo) for n in grupo))
    print('Con el brazo fino y sin cuerpo propio, que por detrás enseñan una raya sin pintar: ' + (', '.join(finas) or 'ninguna'))


def main(donde):
    ya = {}
    for ruta in pngs(JUEGO) + pngs(GUARDADAS): ya.setdefault(huella(Image.open(ruta).convert('RGBA')), []).append(ruta)
    rutas, malas = [r for d in donde for r in pngs(d)], 0
    for ruta in rutas:
        im = Image.open(ruta).convert('RGBA')
        mal, sabe = revisa(im)
        malas += bool(mal)
        otras = [nombre(r) for r in ya.get(huella(im), []) if os.path.abspath(r) != os.path.abspath(ruta)]
        print(f'{"MAL" if mal else "vale"}  {nombre(ruta)}' + ''.join(': ' * (i == 0) + ', ' * (i > 0) + t for i, t in enumerate(mal + sabe + (['igual que ' + ' y '.join(otras)] if otras else []))))
    print(f'{len(rutas)} skins, {malas} que no valen')
    return malas


if __name__ == '__main__':
    if sys.argv[1:] == ['juego']: juego()
    elif len(sys.argv) > 1: sys.exit(1 if main(sys.argv[1:]) else 0)
    else: sys.exit(__doc__)
