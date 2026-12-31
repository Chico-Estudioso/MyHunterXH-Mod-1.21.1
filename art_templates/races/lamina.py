"""Une las vistas de Blockbench. Con el argumento piezas usa las diez figuras de taller.OUTFITS."""
import base64
import io
from PIL import Image, ImageDraw, ImageFont
import json
import sys
from taller import ART, BUILD, OUTFITS

names = ['Humana', 'Vampiro', 'Autómata', 'Gente del agua', 'Hombre lobo', 'Caníbal', 'Injertos · I', 'Injertos · II']
colors = ['f4c783', 'ff6579', '87d8fc', '57ebd9', 'edb681', 'ff608d', 'fdd47b', 'bcdf79']
pieces = 'piezas' in sys.argv
out = Image.new('RGB', (2096,1120) if pieces else (1680, 1000), '#101722')
draw = ImageDraw.Draw(out)


def label(x, y, title, size, color='#f4ece1', bold=False):
    draw.text((x,y), title, fill=color, font=ImageFont.truetype('segoeuib.ttf' if bold else 'segoeui.ttf', size))


if pieces:
    names, colors = names[1:6], colors[1:6]
    lang = json.loads((ART.parent.parent/'lang/es_es.json').read_text(encoding='utf8'))
label(26, 13, 'Las 50 piezas de las razas' if pieces else 'Razas e injertos', 34, bold=True)
label(out.width-470, 29, 'Vistas de Blockbench   /   Misma skin de prueba', 19, '#c2d0df')
shots = (BUILD/('piezas-fotos.txt' if pieces else 'fotos.txt')).read_text().splitlines()
for i in range(len(OUTFITS) if pieces else len(names)):
    column = i//2 if pieces else i%4
    x, y = 16+416*column, 80+(506*(i%2) if pieces else 458*(i//4))
    title = names[column] + (' · II' if i%2 else ' · I') if pieces else names[i]
    draw.rounded_rectangle((x, y, x+400, y+(490 if pieces else 436)), radius=13, fill='#303f51')
    label(x+20,y+10,title,24,'#'+colors[column if pieces else i],True)
    for j in range(2):
        pic = Image.open(io.BytesIO(base64.b64decode(shots[2*i+j]))).convert('RGBA')
        if pieces:
            pic = pic.crop((50,0,410,700)).resize((188,366),Image.Resampling.LANCZOS)
        else:
            pic = pic.crop((50,0,380,680)).resize((170,351),Image.Resampling.LANCZOS)
        out.paste(pic, (x+(10 if pieces else 19)+191*j,y+48),pic)
    if pieces:
        titles = [lang['piece.myhunterxh.'+name] for name in OUTFITS[i][1:]]
        for k, row in enumerate((titles[:3],titles[3:])):
            title = '  ·  '.join(row)
            size = 18
            while draw.textlength(title, font=ImageFont.truetype('segoeui.ttf',size)) > 368: size -= 1
            label(x+16, y+422+k*26, title, size)
    elif i >= 6:
        label(x+16,y+398, ['Ojo rapaz · Garras · Cuero · Corvejones · Alfa',
                             'Hocico · Tendones · Escamas · Almohadillas · Glándula'][i-6], 15, '#ebedf1')
out.save('docs/img/piezas-blockbench.png' if pieces else 'docs/img/razas-blockbench.png', optimize=True)
