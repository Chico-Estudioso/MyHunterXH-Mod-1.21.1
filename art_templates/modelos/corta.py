"""Resume lo que dice comprobar.js cuando un modelo sale MAL: qué piezas están sueltas ya de pie, cuáles solo al moverse y en qué animación, y cada una por su nombre.

    node comprobar.js machi_body > salida.txt
    python corta.py salida.txt
"""
import collections
import json
import os
import re
import sys

B = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../build/modelos/')
cur = None; names = {}
def nom(t):
    b, n = t.split('#'); l = names.get(b, []); return l[int(n) - 1] if int(n) <= len(l) else t
out = {}
for l in open(sys.argv[1], encoding='utf8'):
    l = l.rstrip()
    m = re.match(r'(MAL|BIEN)\s+(\S+?):', l)
    if m:
        cur = m[2]; names = collections.defaultdict(list)
        for c in json.load(open(B + cur + '.json', encoding='utf8'))['cubes']: names[c['bone']].append(c['name'])
        out[cur] = {'pie': [], 'mov': collections.defaultdict(list), 'otro': []}; print(); print(l); continue
    if not cur: print(l); continue
    t = l.strip(' -')
    m = re.match(r'(.*?)(de pie:|: sueltas|: separados)(.*)', t)
    if not m: print('   ', t[:200]); continue
    items = [x.strip() for x in m[3].split(',')]
    for x in items:
        k = re.sub(r' \([\d.]+ s\)', '', x); s = re.search(r'\(([\d.]+) s\)', x)
        k = nom(k) if '#' in k else k
        if 'de pie' in m[2]: out[cur]['pie'].append(k)
        elif k not in out[cur]['pie']: out[cur]['mov'][k].append(m[1].strip() + ('@' + s[1] if s else ''))
for i, o in out.items():
    if o['pie'] or o['mov']:
        print('\n==', i); print('  DE PIE:', ', '.join(o['pie']))
        for k, v in o['mov'].items(): print('  ', k, '->', len(v), ' '.join(v[:5]))
