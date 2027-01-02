#!/usr/bin/env python3
"""Qué modelos de Blockbench están hechos y el juego no usa, aquí y en las ramas de Blockbench que aún no han entrado.

    python3 art_templates/modelos/sin_enganchar.py           lo que hay en esta carpeta
    python3 art_templates/modelos/sin_enganchar.py ramas     además, lo que traen las ramas claude/blockbench-… sin juntar (antes: git fetch)
    python3 art_templates/modelos/sin_enganchar.py ci        lo mismo que el primero; falla si hay uno sin usar y sin apuntar

Un modelo nuevo se engancha o se apunta en esperan.json, con lo que espera: "a quién le toca: por qué". Así ninguno se queda hecho y olvidado.
"""
import json
import os
import re
import subprocess
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(os.path.dirname(AQUI))
GEO = "src/main/resources/assets/myhunterxh/geo"
CARAS = "src/main/resources/assets/myhunterxh/textures/entity"
SKINS = "art_templates/modelos/pieles/skins"
JAVA = "src/main/java"
# Lo que solo mira o fotografía no cuenta como usarlo.
NO_CUENTA = (JAVA + "/com/myhunterxh/gametest/", JAVA + "/com/myhunterxh/client/dev/")


def git(*que):
    return subprocess.run(["git", "-c", "core.quotepath=off", *que], cwd=RAIZ, capture_output=True, text=True).stdout


def archivos(ref, carpeta):
    lista = git("ls-tree", "-r", "--name-only", ref, "--", carpeta) if ref else git("ls-files", "--cached", "--others", "--exclude-standard", "--", carpeta)
    return [a for a in lista.splitlines() if ref or os.path.exists(os.path.join(RAIZ, a))]


def literales(ref):
    """Lo que el código escribe entre comillas, por archivo."""
    orden = ["grep", "--no-line-number", "-o", "-E"] + (["-e", r'"[^"]+"', ref] if ref else ["--untracked", "-e", r'"[^"]+"']) + ["--", JAVA]
    dicho = {}
    for linea in git(*orden).splitlines():
        if ref:
            linea = linea[len(ref) + 1:]
        archivo, _, texto = linea.partition(":")
        if not archivo.startswith(NO_CUENTA):
            dicho.setdefault(archivo, set()).add(texto.strip('"'))
    return dicho


def sin_registrar(ref):
    """Las clases de client/hatsu que el juego no llega a usar: los dibujos que nadie nombra y lo que solo comparten ellos. Están hechos, pero no se ven, así que lo que piden no cuenta como usado."""
    todas = git(*(["ls-tree", "-r", "--name-only", ref] if ref else ["ls-files", "-co", "--exclude-standard"]), "--", JAVA).splitlines()
    clases = {a.rsplit("/", 1)[1][:-5]: a for a in todas if "/client/hatsu/" in a and a.endswith(".java")}
    patron, nombra = "|".join(sorted(clases, key=len, reverse=True)), {}
    for linea in git("grep", "--no-line-number", "-o", "-w", "-E", *([] if ref else ["--untracked"]), "-e", patron, *([ref] if ref else []), "--", JAVA).splitlines() if clases else []:
        archivo, _, clase = (linea[len(ref) + 1:] if ref else linea).partition(":")
        nombra.setdefault(clase, set()).add(archivo)
    dormidas, antes = set(), -1
    while len(dormidas) != antes:
        antes = len(dormidas)
        dormidas |= {a for clase, a in clases.items() if nombra.get(clase, set()) - {a} <= dormidas}
    return dormidas


def sueltos(ref=None):
    """Los modelos y las skins que nadie pide."""
    dicho = literales(ref)
    for archivo in sin_registrar(ref):
        dicho.pop(archivo, None)
    todo = set().union(*dicho.values()) if dicho else set()
    # Una Mau y su criatura se llaman igual (el Ojo suelto): que la Mau exista no quiere decir que la criatura esté puesta.
    maus = set().union(*(d for a, d in dicho.items() if a.endswith("/MauRegistry.java")))
    cuerpos = set().union(*(d for a, d in dicho.items() if "/entity/" in a or "/registry/" in a or "/client/render/" in a))
    # Los de los Hatsus y las Maus se llaman como su técnica: solo cuenta lo que piden sus dibujos.
    dibujos = set().union(*(d for a, d in dicho.items() if "/client/hatsu/" in a))

    def usado(carpeta, nombre):
        if carpeta == "hatsu":
            return nombre in dibujos
        if nombre in maus:
            return nombre in cuerpos
        if nombre in todo or f"geo/{carpeta}/{nombre}.geo.json" in todo:
            return True
        # Los que se llaman por partes: "cerbero" y "_fusion". Los cuerpos de la gente, solo si los dice el archivo que los engancha.
        base, _, cola = nombre.rpartition("_")
        quienes = [d for d in dicho.values() if "_" + cola in d] if base else []
        return any(t.rpartition("/")[2] == base for d in quienes for t in d) if cola == "body" else bool(quienes) and base in todo

    modelos = [a[len(GEO) + 1:-len(".geo.json")].split("/", 1) for a in archivos(ref, GEO) if a.endswith(".geo.json")]
    faltan = [n for c, n in modelos if not usado(c, n)]
    caras = {os.path.basename(a) for a in archivos(ref, CARAS)}
    faltan += [os.path.basename(a)[:-4] + " (skin)" for a in archivos(ref, SKINS) if a.endswith(".png") and os.path.basename(a) not in caras]
    return sorted(faltan), {n for _, n in modelos}


def apuntados():
    with open(os.path.join(AQUI, "esperan.json"), encoding="utf8") as f:
        return {n: por for por, nombres in json.load(f).items() for n in nombres}


def ensena(titulo, nombres, motivo):
    if not nombres:
        return
    print(titulo)
    for por in sorted({motivo(n) for n in nombres}):
        print(f"  {por}: " + ", ".join(n for n in nombres if motivo(n) == por))


def main():
    modo = sys.argv[1] if len(sys.argv) > 1 else ""
    espera = apuntados()
    faltan, hay = sueltos()
    nuevos = [n for n in faltan if n not in espera]
    ensena("Hechos y sin usar, apuntados:", [n for n in faltan if n in espera], espera.get)
    ensena("Hechos y sin usar, SIN APUNTAR:", nuevos, lambda n: "hay que engancharlos o apuntarlos en art_templates/modelos/esperan.json")
    ensena("Ya enganchados, se pueden quitar de esperan.json:", sorted(n for n in espera if n in hay and n not in faltan), lambda n: "sobran")
    if modo == "ramas":
        for rama in git("for-each-ref", "--format=%(refname:short)", "refs/remotes/origin/claude/blockbench-*").split():
            if git("rev-list", "--count", f"origin/main..{rama}").strip() in ("", "0"):
                continue
            suyos, todos = sueltos(rama)
            trae = sorted(todos - hay)
            print(f"{rama}, sin juntar:")
            print("  trae: " + (", ".join(trae) or "ningún modelo nuevo"))
            print("  de esos, sin enganchar: " + (", ".join(n for n in suyos if n in trae or n.endswith("(skin)")) or "ninguno"))
            print("  engancha de los de aquí: " + (", ".join(n for n in faltan if n in todos and n not in suyos) or "ninguno"))
    if not faltan:
        print("Todo lo hecho se usa.")
    if modo == "ci" and nuevos:
        sys.exit(1)


if __name__ == "__main__":
    main()
