#!/usr/bin/env python3
"""Campos `static` que piden un objeto, un bloque o una criatura del mod nada más cargarse su clase.

Las clases con @EventBusSubscriber las carga NeoForge antes de registrar nada: si una de ellas lo hace, el juego no se abre.
Compila y en el servidor no se nota, porque allí las de cliente no se cargan. Se arregla pidiéndolo al usarlo: un método o un Supplier.

    python3 .github/registro_antes.py          falla si hay alguno
    python3 .github/registro_antes.py todos    enseña también los de las demás clases, que se cargan más tarde
"""
import pathlib
import re
import sys

ASKS = re.compile(r"\b(?:Mod[A-Z]\w*|ContinentBlocks|IslandBlocks)\.\w+(?:\.get\([^()]*\))*\.(?:get|value)\(\)")
FIELD = re.compile(r"^ {4}(?:public |private |protected )?(?:static final|final static|static) [^\n(=]*=(.*?);\n", re.S | re.M)
LATER = re.compile(r"(?:\(\)|\b\w+|\([^()]*\)) *-> *(?:\{.*?\}|[^,;]*)", re.S)


def found(text):
    """(línea, lo que pide) de cada campo que pide algo fuera de una lambda."""
    for m in FIELD.finditer(text):
        now = LATER.sub("", m.group(1))
        if ASKS.search(now):
            yield text[:m.start()].count("\n") + 1, ASKS.search(now).group(0)


def main(every):
    bad = 0
    for p in sorted(pathlib.Path(__file__).resolve().parent.parent.glob("src/main/java/**/*.java")):
        text = p.read_text(encoding="utf-8")
        early = "@EventBusSubscriber" in text
        if not early and not every:
            continue
        for line, what in found(text):
            bad += early
            print(f"{'ROMPE' if early else 'más tarde'}  {p.name}:{line}  {what}")
    if bad:
        print("Esas clases se cargan antes de que exista nada del mod: el juego no se abriría. Pídelo al usarlo, no en el campo.")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main("todos" in sys.argv[1:]))
