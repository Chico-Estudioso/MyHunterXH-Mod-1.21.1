#!/usr/bin/env python3
"""Guarda un lote de skins y pone en el juego las que ya tienen sitio. Desde la raíz del repositorio:

    python3 -I art_templates/personajes/poner.py guardar <carpeta> <grupo>    del lote que ha mandado el autor a art_templates/personajes/skins/<grupo>
    python3 art_templates/personajes/poner.py                                 al juego, las que digan los sitios de en-el-juego.json
    python3 art_templates/personajes/poner.py mirar                           lo mismo sin tocar nada: falla si alguna no es la guardada

Lo de fuera se lee con «-I» y solo se copia si es una skin que vale (revisar.py). Se vuelve a escribir al guardarla, así que del archivo de fuera no queda más que el dibujo.
en-el-juego.json dice dónde va cada una: "grupo/archivo": "sitio dentro de textures/entity", los dos sin .png. Con un asterisco al final valen todas las que empiecen así:
"ciudadanos/ciudadano_*": "ciudadano/*".
"""
import json, os, sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)  # con -I no está
from revisar import GUARDADAS, JUEGO, huella, pngs, revisa  # noqa: E402
from PIL import Image  # noqa: E402


def abre(ruta): return Image.open(ruta).convert('RGBA')


def sitios():
    """(guardada, sitio en el juego) de cada una, con los asteriscos ya resueltos."""
    for de, a in json.load(open(os.path.join(AQUI, 'en-el-juego.json'), encoding='utf8')).items():
        if not de.endswith('*'):
            yield os.path.join(GUARDADAS, de + '.png'), os.path.join(JUEGO, a + '.png')
            continue
        carpeta, antes = os.path.split(de[:-1])
        for ruta in pngs(os.path.join(GUARDADAS, carpeta)):
            n = os.path.basename(ruta)
            if n.startswith(antes): yield ruta, os.path.join(JUEGO, a[:-1] + n[len(antes):])


def guardar(carpeta, grupo):
    destino = os.path.join(GUARDADAS, grupo)
    os.makedirs(destino, exist_ok=True)
    for ruta in pngs(carpeta):
        im = abre(ruta)
        mal, _ = revisa(im)
        if mal: sys.exit(f'{ruta}: {", ".join(mal)}')
        im.save(os.path.join(destino, os.path.basename(ruta)), optimize=True)
    print(f'{len(pngs(destino))} en {os.path.relpath(destino)}')


def poner(solo_mirar):
    todas, otras = list(sitios()), 0
    for de, a in todas:
        im = abre(de)
        if os.path.exists(a) and huella(abre(a)) == huella(im): continue
        otras += 1
        print(('no es la guardada: ' if solo_mirar else 'puesta: ') + os.path.relpath(a, JUEGO))
        if solo_mirar: continue
        os.makedirs(os.path.dirname(a), exist_ok=True)
        im.save(a, optimize=True)
    print(f'{len(todas)} skins con sitio, {otras} ' + ('distintas' if solo_mirar else 'cambiadas'))
    return solo_mirar and otras


if __name__ == '__main__':
    if len(sys.argv) == 4 and sys.argv[1] == 'guardar': guardar(*sys.argv[2:])
    elif sys.argv[1:] in ([], ['mirar']): sys.exit(1 if poner(bool(sys.argv[1:])) else 0)
    else: sys.exit(__doc__)
