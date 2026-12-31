"""Comprueba la lámina editable, la exportación para Java y las tres filas de ojos sin abrir el juego."""
from collections import Counter
import base64
from io import BytesIO
from itertools import product
import json
import re
from pathlib import Path
from PIL import Image, ImageChops
from taller import ART, BUILD, PARTS, PIECES, RACES, SETS, OUTFITS, preview, local_groups

# El eje X del editor y dos de sus giros se invierten al exportar a Bedrock.
def key(name, at, size, angles, grow, uv):
    return name, tuple(round(v,3) for v in at), tuple(size), tuple(angles), grow, tuple(uv)


def check_project(stem):
    preview(stem == 'piezas')
    project = json.loads(Path(f'art/blockbench/{stem}.bbmodel').read_text(encoding='utf8'))
    texture = Image.open(BytesIO(base64.b64decode(project['textures'][0]['source'].split(',')[1]))).convert('RGBA')
    atlas = Image.open(BUILD/f'relieves-{stem}.png')
    assert ImageChops.difference(texture.crop((0,0,256,256)), atlas).getbbox(alpha_only=False) is None
    expected = Counter()
    scene = json.loads((BUILD/f'{stem}.geo.json').read_text())['minecraft:geometry'][0]
    for group in scene['bones']:
        if group['name'].endswith(('__detalle','__base')):
            for c in group['cubes']:
                expected[key(group['name'], c['origin'], c['size'], c['rotation'], c['inflate'], c['uv'])] += 1
    actual = Counter()
    for cube in project['elements']:
        name = cube['name']
        if not name.endswith(('__detalle','__base')): continue
        size = [round(b-a,3) for a,b in zip(cube['from'],cube['to'])]
        x,y,z = cube.get('rotation', [0,0,0])
        at = [-cube['to'][0], *cube['from'][1:]]
        actual[key(name, at, size, (-x,-y,z), cube.get('inflate',0), cube.get('uv_offset',[0,0]))] += 1
        assert all(f['texture'] == 0 for f in cube['faces'].values())
    assert actual == expected, (actual-expected, expected-actual)
    return sum(count for key_tuple,count in actual.items() if key_tuple[0].endswith('__detalle'))


total = check_project('razas') + check_project('piezas')
atlas = Image.open(ART/'race/relieves.png')
assert ImageChops.difference(Image.open(BUILD/'relieves-piezas.png'), atlas).getbbox(alpha_only=False) is None

assets = ART.parent.parent
groups = json.loads((assets/'race_details.json').read_text())
assert groups == local_groups(BUILD/'razas.geo.json') + local_groups(BUILD/'piezas.geo.json', True)
assert {g['id'] for g in groups} == set(PARTS) | set(PIECES)
assert sum(len(g['cubes']) for g in groups) == total
assert (ART/'race/relieves.png').is_file()
for g in groups:
    for c in g['cubes']:
        u,v = c['uv']
        w,h,d = c['size']
        assert 0 <= u <= 128-2*(w+d) and 0 <= v <= 128-h-d
        assert min(w,h,d) + 2*c['grow'] > 0
        front = atlas.crop((2*(u+d), 2*(v+d), 2*(u+d+w), 2*(v+d+h)))
        assert front.getbbox(), (g['id'], c['uv'])

# El catálogo de Java manda sobre la raza y la parte del cuerpo de cada pieza.
source = Path('src/main/java/com/myhunterxh/race/piece/Piece.java').read_text(encoding='utf8')
slots = {'CABEZA': {'HEAD'}, 'BRAZOS': {'RIGHT_ARM','LEFT_ARM'}, 'PECHO': {'BODY'},
         'PIERNAS': {'RIGHT_LEG','LEFT_LEG'}, 'CORAZON': {'BODY'}}
catalog = re.findall(r'^    ([A-Z_]+)\(([A-Z]+), ([A-Z]+),', source, re.M)
assert len(catalog) == 60
models = PARTS | PIECES
for name,race,slot in catalog:
    assert {g['bone'] for g in groups if g['id'] == name.lower()} == slots[slot], name
maximum = 0
for i,race in enumerate(['humana',*RACES]):
    pair = SETS[-2:] if not i else [x[1:] for x in OUTFITS[2*i-2:2*i]]
    ids = [name.lower() for name,r,_ in catalog if r.lower() == race]
    assert ids == [p for a in zip(*pair) for p in a], race
    for outfit in product(*zip(*pair)):
        count = sum(len(models[name]) for name in outfit)
        maximum = max(maximum, count + len(PARTS.get(race,[])))
# El coste que se dibuja es el de la raza y las cinco piezas juntas.
assert maximum <= 102, maximum
for race in RACES:
    base = Image.open(ART/'race'/(race+'.png'))
    mask = Image.open(ART/'race'/(race+'_glow.png'))
    xs = [x for x in range(8,16) if mask.getpixel((x,12))[3]]
    assert xs
    for u,v,dy in [(0,0,0),(32,0,-1),(0,32,1)]:
        for x in xs:
            assert [i for i in range(8) if mask.getpixel((u+x,v+8+i))[3]] == [4+dy]
            assert base.getpixel((u+x,v+12+dy)) == base.getpixel((x,12))
for piece in ('ojo_rapaz','visor','agua_abisal','ojo_rojo','hocico'):
    im = Image.open(ART/'race/piece'/(piece+'.png'))
    for x in (9,10,13,14):
        assert im.getpixel((x,12)) == im.getpixel((32+x,11)) == im.getpixel((x,45))
print(f'{total} cubos, 60 piezas, 192 combinaciones completas, hasta {maximum} cubos de detalle por personaje')
