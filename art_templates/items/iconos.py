"""Una lámina con los iconos de los objetos que se digan, con su nombre. Para los documentos.

    python3 art_templates/items/iconos.py docs/img/x.png katana war_fan / venom_ink venom_slow      cada / empieza una fila
"""
import json, os, sys
from PIL import Image, ImageDraw, ImageFont

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src/main/resources/assets/myhunterxh')


def font(size):
    for f in ('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 'C:/Windows/Fonts/segoeui.ttf', 'DejaVuSans.ttf'):
        try: return ImageFont.truetype(f, size)
        except OSError: pass
    return ImageFont.load_default(size)


def sheet(path, rows, icon=128, cell=176):
    names, small = json.load(open(os.path.join(RES, 'lang/es_es.json'), encoding='utf-8')), font(14)
    high = icon + 56
    img = Image.new('RGB', (max(map(len, rows)) * cell, len(rows) * high), (30, 32, 42))
    d = ImageDraw.Draw(img)
    for r, row in enumerate(rows):
        for c, i in enumerate(row):
            x, y = c * cell + (img.width - len(row) * cell) // 2, r * high
            d.rectangle((x + 4, y + 4, x + cell - 5, y + high - 5), fill=(38, 41, 54))
            art = Image.open(os.path.join(RES, 'textures/item', i + '.png')).convert('RGBA').resize((icon, icon), Image.NEAREST)
            img.paste(art, (x + (cell - icon) // 2, y + 8), art)
            lines = ['']
            for w in names['item.myhunterxh.' + i].split(): lines = lines[:-1] + [(lines[-1] + ' ' + w).strip()] if d.textlength(lines[-1] + ' ' + w, font=small) < cell - 14 else lines + [w]
            for n, text in enumerate(lines): d.text((x + cell / 2, y + icon + 18 + n * 17), text, font=small, fill='white', anchor='mm')
    img.save(path)
    print(sum(map(len, rows)), 'iconos en', path, img.size)


if __name__ == '__main__':
    if len(sys.argv) < 3: sys.exit(__doc__)
    sheet(sys.argv[1], [r.split() for r in ' '.join(sys.argv[2:]).split('/')])
