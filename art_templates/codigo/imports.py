"""Clases que se usan sin importar, del mod, de Minecraft o de Java. Sin compilar: aquí no se puede.

    python3 art_templates/codigo/imports.py [rama]

Solo mira lo que ha cambiado respecto a la rama (origin/main si no se dice), que es lo que aún no ha compilado la CI.
Conoce las clases del mod y todas las que importa algún archivo suyo. Una que no haya importado nunca nadie se le escapa.
Las de dentro de una clase de Minecraft que se hereda (Item.Properties, CustomPacketPayload.Type…) van en INHERITED.
"""
import collections
import os
import re
import subprocess
import sys

ROOT = 'src/main/java'
STRIP = re.compile(r'"""[\s\S]*?"""|//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
IMPORT = re.compile(r'^import (static )?([\w.]+?)\.(\w+|\*);', re.M)
DECLARED = re.compile(r'\b(?:class|interface|enum|record)\s+(\w+)')
INHERITED = {'Properties', 'Type', 'Flag'}
GENERIC = re.compile(r'[<,]\s*([A-Z]\w*)\s+extends')


def main():
    base = sys.argv[1] if len(sys.argv) > 1 else 'origin/main'
    git = lambda *a: subprocess.run(['git', *a], capture_output=True, text=True, check=True).stdout.split('\n')
    changed = {f for f in git('diff', '--name-only', base, '--', ROOT) + git('ls-files', '-o', '--exclude-standard', ROOT) if f.endswith('.java')}
    text, own, known = {}, collections.defaultdict(set), collections.defaultdict(set)
    for folder, _, names in os.walk(ROOT):
        for name in names:
            if not name.endswith('.java'):
                continue
            path = os.path.join(folder, name)
            body = STRIP.sub(' ', open(path, encoding='utf-8').read())
            text[path] = body
            package = os.path.relpath(folder, ROOT).replace(os.sep, '.')
            own[name[:-5]].add(package)
            for static, where, what in IMPORT.findall(body):
                if not static and what != '*' and what[0].isupper():
                    known[what].add(where)
    inside = {path: set(DECLARED.findall(body)) for path, body in text.items()}
    by_name = {os.path.basename(path)[:-5]: path for path in text}

    def inherited(path, seen):
        """Lo que declara un archivo, y lo de quien extiende."""
        if path in seen or path not in text:
            return set()
        seen.add(path)
        out = set(inside[path])
        for parents in re.findall(r'\b(?:extends|implements)\s+([\w.,<>\s?]+?)\s*\{', text[path]):
            for parent in re.findall(r'[A-Z]\w*', parents):
                out |= inherited(by_name.get(parent, ''), seen)
        return out

    wrong = []
    for path in sorted(changed & text.keys()):
        body = text[path]
        package = os.path.relpath(os.path.dirname(path), ROOT).replace(os.sep, '.')
        imports = IMPORT.findall(body)
        have = {what for _, _, what in imports}
        stars = {where for _, where, what in imports if what == '*'}
        have |= inherited(path, set()) | set(GENERIC.findall(body))
        for parent in re.findall(r'\bnew\s+([A-Z]\w*)', body):  # una clase anónima hereda lo de dentro
            have |= inside.get(by_name.get(parent, ''), set())
        rest = re.sub(r'^(?:import|package)[^\n]*', '', body, flags=re.M)
        for word in sorted(set(re.findall(r'(?<![\w.])([A-Z]\w*[a-z]\w*)\b(?!\s*\()', rest)) | set(re.findall(r'\bnew\s+([A-Z]\w*)', rest))):
            where = own.get(word, set()) | known.get(word, set())
            if not where or word in have or word in INHERITED or package in where or where & stars:
                continue
            line = next((i for i, l in enumerate(open(path, encoding='utf-8'), 1) if re.search(r'(?<![\w.])' + word + r'\b', STRIP.sub(' ', l)) and not l.startswith('import')), 0)
            wrong.append(f'{path}:{line}  {word}  ({", ".join(sorted(where)[:2])})')
    print('\n'.join(wrong) if wrong else f'✔ Nada sin importar en {len(changed)} archivos')
    return 1 if wrong else 0


if __name__ == '__main__':
    sys.exit(main())
