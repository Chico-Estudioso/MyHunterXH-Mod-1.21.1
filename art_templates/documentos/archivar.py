"""Mete un documento en docs/archivados/ o lo saca, y deja bien todos los enlaces. Lo demás lo cuenta docs/archivados/README.md.

    python3 art_templates/documentos/archivar.py                          qué hay archivado y qué está fuera ahora mismo
    python3 art_templates/documentos/archivar.py sacar DISENO-CLAN        cuando hay algo de lo suyo sin resolver
    python3 art_templates/documentos/archivar.py meter DISENO-CLAN        cuando se acaba. Valen varios a la vez
    python3 art_templates/documentos/archivar.py meter DISENO-NUEVO --grupo "El mundo" --va "De qué trata, en media línea" --de "`worldgen/`"
                                                                          la primera vez, para apuntarlo en la tabla. Si el grupo no está, se crea

Lo mueve con git, así que conserva su historia. No hace commit ni cambia nada de lo que dice el documento, solo sus enlaces.
"""
import argparse
import re
import subprocess
import sys
from pathlib import Path

import enlaces
from enlaces import DOCS, REPO, STORE

INDEX, OUT = STORE / "README.md", " **(fuera ahora)**"
ROW = re.compile(r"^\| \[`([\w-]+)`\]\([^)]*\)( \*\*\(fuera ahora\)\*\*)? \|", re.M)
HEAD = "| Documento | De qué va | Subsistema |\n|---|---|---|\n"


def table():
    """Lo apuntado en la tabla: nombre → si está marcado como fuera."""
    return {m[1]: bool(m[2]) for m in ROW.finditer(INDEX.read_text(encoding="utf-8"))}


def note(name, group, about, what):
    """Apunta uno nuevo, el último de su grupo."""
    parts = re.split(r"(?m)^(?=## )", INDEX.read_text(encoding="utf-8").rstrip("\n") + "\n")
    where = next((i for i, p in enumerate(parts) if p.split("\n")[0] == f"## {group}"), None)
    if where is None:
        parts[-1] += "\n"
        parts.append(f"## {group}\n\n{HEAD}")
        where = len(parts) - 1
    last = where == len(parts) - 1
    parts[where] = f"{parts[where].rstrip()}\n| [`{name}`]({name}.md) | {about} | {what} |\n" + ("" if last else "\n")
    INDEX.write_text("".join(parts), encoding="utf-8", newline="\n")


def mark(name, out):
    text = INDEX.read_text(encoding="utf-8")
    INDEX.write_text(ROW.sub(lambda m: m[0][:-2].removesuffix(OUT) + (OUT if out else "") + " |" if m[1] == name else m[0], text), encoding="utf-8", newline="\n")


def move(names, out, new=None):
    here, there = (STORE, DOCS) if out else (DOCS, STORE)
    known, files = table(), [n + ".md" for n in names]
    for name, file in zip(names, files):
        if not (here / file).is_file() or name == "README":
            sys.exit(f"✘ {name} no está en {here.relative_to(REPO).as_posix()}/" + (", ya está donde dices" if (there / file).is_file() else ""))
        if not out and name not in known and not new:
            groups = re.findall(r"(?m)^## (.*)", INDEX.read_text(encoding="utf-8"))
            sys.exit(f"✘ {name} no está en la tabla. La primera vez hay que decir --grupo, --va y --de. Grupos: {' · '.join(groups)}")
    for name, file in zip(names, files):
        subprocess.run(["git", "mv", here / file, there / file], cwd=REPO, check=True)
        if not out and name not in known:
            note(name, *new)
        mark(name, out)
        print(f"✔ {name} → {there.relative_to(REPO).as_posix()}/")
    links, touched = enlaces.mend()
    print(f"✔ {links} enlaces cambiados en {touched} archivos")
    return enlaces.tell()


def show():
    known = table()
    for title, those in (("Archivados", [n for n in known if (STORE / f"{n}.md").exists()]), ("Fuera ahora", [n for n in known if (DOCS / f"{n}.md").exists()])):
        print(f"{title}: {len(those)}", *(f"  {n}" for n in those), sep="\n")
    lost = {p.stem for p in STORE.glob("*.md")} - set(known) - {"README"}
    if lost:
        print("✘ Sin apuntar en la tabla:", *sorted(lost))
    return bool(lost)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    sys.stderr.reconfigure(encoding="utf-8")
    a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    a.add_argument("que", nargs="?", choices=["meter", "sacar"])
    a.add_argument("documentos", nargs="*", type=lambda n: Path(n).name.removesuffix(".md"))
    a.add_argument("--grupo")
    a.add_argument("--va", help="de qué trata")
    a.add_argument("--de", help="de qué subsistema es")
    o = a.parse_args()
    if not o.que:
        sys.exit(show())
    if not o.documentos:
        a.error("falta decir cuál")
    sys.exit(move(o.documentos, o.que == "sacar", (o.grupo, o.va, o.de) if o.grupo and o.va and o.de else None))
