"""Que no quede ningún enlace roto en los documentos del repo: a otro documento, a una imagen o a un apartado.

    python3 art_templates/documentos/enlaces.py              los dice todos, con su línea, y acaba en error si hay alguno
    python3 art_templates/documentos/enlaces.py arreglar     arregla los que apunten a un documento que está en la otra carpeta (docs/ o docs/archivados/)

Mira los .md enteros y, en el código y los scripts, las veces que se nombra un documento por su ruta. Un enlace entero entre acentos graves es un ejemplo y no se mira.
En los documentos de docs/, nombrar a otro sin enlace también cuenta: `archivados/LO-QUE-SEA.md`, si está archivado.
Después de juntar una rama conviene pasar «arreglar»: lo que otra persona haya escrito con la ruta de antes se pone solo en su sitio.
Un apartado que ya no se llama así no lo arregla: dice cuál se le parece. Para meter o sacar un documento, archivar.py.
"""
import difflib
import os
import re
import subprocess
import sys
import unicodedata
from functools import lru_cache
from pathlib import Path
from urllib.parse import unquote

REPO = Path(__file__).resolve().parents[2]
DOCS, STORE = REPO / "docs", REPO / "docs/archivados"
TEXT = {".md", ".java", ".py", ".js", ".sh", ".yml", ".gradle", ".html", ".txt", ".toml"}
CODE = re.compile(r"(?<!`)(`+)(?!`).+?(?<!`)\1(?!`)")
LINK = re.compile(r"""(\]\(\s*<?|^\s*\[[^\]]+\]:\s+<?|(?:src|href)=["'])([^)\s>"']+)""")
NAMED = re.compile(r"(?<![\w/.:-])docs/[\w./-]*?\.md\b")
LOOSE = re.compile(r"(?<![\[`])`(?:archivados/)?([\w-]+\.md)`(?!`)")


def files():
    """Todo lo que se escribe a mano, también lo que aún no está en git."""
    seen = subprocess.run(["git", "ls-files", "-coz", "--exclude-standard"], cwd=REPO, check=True, capture_output=True).stdout.decode()
    return sorted({p for p in map(REPO.joinpath, filter(None, seen.split("\0"))) if p.suffix in TEXT and p.is_file()})


def slug(title):
    """Cómo llama GitHub a un apartado: en minúsculas, sin signos ni dibujos y con guiones."""
    title = re.sub(r"!?\[([^\]]*)\]\([^)]*\)|<[^>]+>", lambda m: m[1] or "", title.strip().rstrip("#").strip())
    return "".join("-" if c == " " else c for c in title.lower() if c in " -" or unicodedata.category(c)[0] in "LM" or unicodedata.category(c) in ("Nd", "Pc"))


def prose(text):
    """Las líneas que no están dentro de un bloque de código, con su número."""
    fence = None
    for i, line in enumerate(text.split("\n")):
        mark = re.match(r"\s*(`{3,}|~{3,})", line)
        if mark and (fence is None or line.strip().startswith(fence)):
            fence = mark[1] if fence is None else None
        elif fence is None:
            yield i, line


@lru_cache(None)
def anchors(path):
    found, times = set(), {}
    for _, line in prose(path.read_text(encoding="utf-8")):
        found.update(re.findall(r"""<a\s[^>]*(?:id|name)=["']([^"']+)""", line))
        if title := re.match(r"\s{0,3}#{1,6}\s+(.*)", line):
            name = slug(title[1])
            times[name] = times.get(name, -1) + 1
            found.add(f"{name}-{times[name]}" if times[name] else name)
    return found


def inside(path):
    return path == REPO or REPO in path.parents


def document(name):
    """Dónde está ahora un documento, por su nombre. None si no hay ninguno, o si es un README, que los hay en varios sitios."""
    return next((p for p in (DOCS / name, STORE / name) if p.exists() and name != "README.md"), None)


def meant(holder, target):
    """Lo que se quería decir cuando la ruta no lleva a nada: lo mismo, visto desde la otra carpeta, o el documento que se llama así. None si no hay."""
    other = {DOCS: STORE, STORE: DOCS}.get(holder.parent)
    seen = Path(os.path.normpath(other / target)) if other else None
    return seen if seen and seen.exists() and inside(seen) else document(Path(target).name) if target.endswith(".md") else None


def sweep(path, text):
    """Lo que está mal en un archivo, (línea, qué, por qué), y su texto con lo que se sabe arreglar."""
    wrong, lines = [], text.split("\n")

    def link(i, whole, m):
        url, (where, _, part) = m[2], m[2].partition("#")
        if re.match(r"[a-zA-Z][\w+.-]*:|//", url) or any(a <= m.start(2) < b for a, b in whole):
            return m[0]
        goal = Path(os.path.normpath(path.parent / unquote(where))) if where else path
        if not goal.exists() or not inside(goal):
            right = meant(path, unquote(where))
            wrong.append((i + 1, url, f"está en {right.relative_to(REPO).as_posix()}" if right else "no existe", bool(right)))
            return m[0] if right is None else m[1] + Path(os.path.relpath(right, path.parent)).as_posix() + ("#" + part if part else "")
        if part and goal.suffix == ".md" and unquote(part) not in anchors(goal):
            near = difflib.get_close_matches(unquote(part), anchors(goal), 1, 0.5)
            wrong.append((i + 1, url, "no hay un apartado que se llame así" + (f"; se parece #{near[0]}" if near else ""), False))
        return m[0]

    def named(i, m):
        if (REPO / m[0]).exists():
            return m[0]
        right = document(Path(m[0]).name)
        wrong.append((i + 1, m[0], f"está en {right.relative_to(REPO).as_posix()}" if right else "no existe", bool(right)))
        return right.relative_to(REPO).as_posix() if right else m[0]

    def loose(i, m):
        right = document(m[1])
        said = m[1] if right is None or path.parent == STORE else right.relative_to(DOCS).as_posix()
        if right is None or f"`{said}`" == m[0]:
            return m[0]
        wrong.append((i + 1, m[0], f"está en {right.relative_to(REPO).as_posix()}", True))
        return f"`{said}`"

    if path.suffix in (".md", ".html"):
        for i, line in prose(text):
            whole = [c.span() for c in CODE.finditer(line)]
            lines[i] = LINK.sub(lambda m: link(i, whole, m), line)
            if path.parent in (DOCS, STORE):
                lines[i] = LOOSE.sub(lambda m: loose(i, m), lines[i])
    for i, line in enumerate(lines):
        goals = [m.span(2) for m in LINK.finditer(line)] if path.suffix in (".md", ".html") else []
        lines[i] = NAMED.sub(lambda m: m[0] if any(a <= m.start() < b for a, b in goals) else named(i, m), line)
    return sorted(wrong), "\n".join(lines)


def check():
    """Cada enlace roto, como (archivo, línea, qué, por qué, si tiene arreglo)."""
    anchors.cache_clear()
    return [(p, *w) for p in files() for w in sweep(p, p.read_bytes().decode("utf-8"))[0]]


def mend():
    """Arregla lo que se pueda. Devuelve cuántos enlaces y en cuántos archivos."""
    anchors.cache_clear()
    links = touched = 0
    for p in files():
        text = p.read_bytes().decode("utf-8")
        wrong, right = sweep(p, text)
        if right != text:
            p.write_bytes(right.encode("utf-8"))
            links, touched = links + sum(w[3] for w in wrong), touched + 1
    return links, touched


def tell():
    """Dice los rotos. Cero si no queda ninguno: sirve de código de salida."""
    wrong = check()
    for p, line, what, why, _ in wrong:
        print(f"✘ {p.relative_to(REPO).as_posix()}:{line}  {what}  {why}")
    print(f"✘ {len(wrong)} enlaces rotos" if wrong else "✔ Ningún enlace roto")
    return bool(wrong)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    if sys.argv[1:] == ["arreglar"]:
        print("{} enlaces arreglados en {} archivos".format(*mend()))
    elif sys.argv[1:]:
        sys.exit(__doc__)
    sys.exit(tell())
