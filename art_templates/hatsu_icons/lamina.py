"""Una lámina con los iconos de los Hatsus que se digan, por tipo de Nen y con su nombre. Para los documentos.

    python3 art_templates/hatsu_icons/lamina.py docs/img/x.jpg whirl_kick mole …      los que se digan
    python3 art_templates/hatsu_icons/lamina.py docs/img/x.jpg sin-instructor         los que esperan instructor
"""
import json, os, re, sys
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
RES, JAVA = (os.path.join(ROOT, 'src/main', p) for p in ('resources/assets/myhunterxh', 'java/com/myhunterxh/hatsu'))
TYPES = {'ENHANCER': ('Potenciador', '#FFD700'), 'TRANSMUTER': ('Transmutador', '#4AA3FF'), 'EMITTER': ('Emisor', '#FF5050'),
         'CONJURER': ('Conjurador', '#32CD32'), 'MANIPULATOR': ('Manipulador', '#B46BFF'), 'SPECIALIST': ('Especialista', '#FF69B4')}


def font(size):
    for f in ('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 'C:/Windows/Fonts/segoeui.ttf', 'DejaVuSans.ttf'):
        try: return ImageFont.truetype(f, size)
        except OSError: pass
    return ImageFont.load_default(size)


def types():
    out = {}
    for f in sorted(os.listdir(os.path.join(JAVA, 'techniques'))):
        t = open(os.path.join(JAVA, 'techniques', f), encoding='utf-8').read()
        out.update(re.findall(r'new HatsuTechnique\("(\w+)",\s*(?:NenType\.)?(\w+)', t))
    return out


def waiting():
    t = re.sub(r'//[^\n]*', '', open(os.path.join(JAVA, 'HatsuSheets.java'), encoding='utf-8').read())
    return [i for b in re.findall(r'\n\s+waiting\((.*?)\);', t, re.S) for i in re.findall(r'\bis\("(\w+)"', b)]


def sheet(path, ids, icon=96, cell=150, cols=6):
    names, kinds = json.load(open(os.path.join(RES, 'lang/es_es.json'), encoding='utf-8')), types()
    rows = [(k, [i for i in ids if kinds.get(i) == k][n:n + cols], n == 0) for k in TYPES for n in range(0, sum(kinds.get(i) == k for i in ids), cols)]
    img = Image.new('RGB', (150 + cols * cell, len(rows) * cell + 12), (30, 32, 42))
    d, small, big = ImageDraw.Draw(img), font(13), font(16)
    for r, (k, line, first) in enumerate(rows):
        y = r * cell + 12
        d.rectangle((0, y - 4, img.width, y + cell - 10), fill=(38, 41, 54))
        d.rectangle((0, y - 4, 5, y + cell - 10), fill=TYPES[k][1])
        if first: d.text((18, y + 34), TYPES[k][0], font=big, fill=TYPES[k][1])
        for c, i in enumerate(line):
            x = 150 + c * cell
            art = Image.open(os.path.join(RES, 'textures/gui/hatsu', i + '.png')).convert('RGBA').resize((icon, icon), Image.NEAREST)
            img.paste(art, (x + (cell - icon) // 2, y + 2), art)
            words, lines = names['hatsu.myhunterxh.' + i].split(), ['']
            for w in words: lines = lines[:-1] + [(lines[-1] + ' ' + w).strip()] if d.textlength(lines[-1] + ' ' + w, font=small) < cell - 6 else lines + [w]
            for n, text in enumerate(lines): d.text((x + cell / 2, y + icon + 12 + n * 15), text, font=small, fill='white', anchor='mm')
    img.save(path, quality=90)
    print(len(ids), 'iconos en', path, img.size)


if __name__ == '__main__':
    if len(sys.argv) < 3: sys.exit(__doc__)
    sheet(sys.argv[1], waiting() if sys.argv[2] == 'sin-instructor' else sys.argv[2:])
