"""Saca las fotos que ClientCheck deja en el registro y junta las que empiezan igual.

    ./gradlew runClientCheck -Pfotos=bestias > registro.txt
    python fotos.py registro.txt carpeta [trozo del nombre]
"""
import base64
import collections
import pathlib
import re
import sys

from PIL import Image, ImageDraw


def main(log, out, part=''):
    out = pathlib.Path(out)
    out.mkdir(parents=True, exist_ok=True)
    photos = collections.OrderedDict()
    for line in open(log, encoding='utf8', errors='replace'):
        m = re.search(r'CLIENTE_JPG:([^:]+):(\S+)', line)
        if m:
            photos.setdefault(m[1], []).append(m[2])
        elif 'CLIENTE ' in line and 'JPG' not in line:
            print(line.strip()[-200:])
    kept = []
    for name, chunks in photos.items():
        if part in name:
            (out / f'{name}.jpg').write_bytes(base64.b64decode(''.join(chunks)))
            kept.append(name)
    w, h, cols = 480, 270, 4
    for page in range(0, len(kept), 12):
        some = kept[page:page + 12]
        sheet = Image.new('RGB', (w * cols, (h + 18) * -(-len(some) // cols)), (30, 30, 30))
        draw = ImageDraw.Draw(sheet)
        for i, name in enumerate(some):
            image = Image.open(out / f'{name}.jpg')
            image.thumbnail((w, h))
            x, y = i % cols * w, i // cols * (h + 18)
            sheet.paste(image, (x, y + 18))
            draw.text((x + 6, y + 3), name, fill=(255, 255, 255))
        sheet.save(out / f'hoja-{page // 12 + 1}.png')
    print(len(kept), 'fotos en', out)


if __name__ == '__main__':
    main(*sys.argv[1:])
