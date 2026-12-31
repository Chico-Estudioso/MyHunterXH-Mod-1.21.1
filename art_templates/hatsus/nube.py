"""Baja las fotos que la CI ha hecho dentro del juego y las junta en hojas, en build/nube/. El juego no se abre en el ordenador del autor.

    python nube.py claude/blockbench-aura guaridas aura      la rama, qué trabajo «cliente (…)» y por qué empieza el nombre de las fotos

Hace falta gh con la sesión iniciada. Usa la última vez que terminó ese trabajo en esa rama, aunque los demás sigan.
"""
import json
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

HERE = Path(__file__).resolve().parent
OUT = HERE.parents[1] / "build/nube"
sys.path.insert(0, str(HERE.parent / "modelos"))
import fotos  # noqa: E402


def gh(*args, **more):
    return subprocess.run(["gh", *args], cwd=HERE, check=True, **more)


def main(branch, job, part=""):
    runs = json.loads(gh("run", "list", "--branch", branch, "--limit", "10", "--json", "databaseId,headSha", capture_output=True).stdout)
    for run in runs:
        jobs = [j for j in json.loads(gh("run", "view", str(run["databaseId"]), "--json", "jobs", capture_output=True).stdout)["jobs"] if f"cliente ({job}" in j["name"] and j["status"] == "completed"]
        if jobs:
            break
    else:
        raise SystemExit(f"Ninguna prueba terminada de {branch} tiene «cliente ({job}…)»")
    OUT.mkdir(parents=True, exist_ok=True)

    def fetch(j):
        name = j["name"].replace("cliente ", "").strip("()").replace(", ", "-").replace(" ", "-")
        log = OUT / f"{name}.txt"
        with open(log, "wb") as f:
            # El registro lleva colores de consola: sin esa opción, gh no lo escribe.
            gh("api", "--allow-escape-sequences", f"repos/{{owner}}/{{repo}}/actions/jobs/{j['databaseId']}/logs", stdout=f)
        return name, log

    print("Commit", run["headSha"][:8])
    with ThreadPoolExecutor() as pool:
        for name, log in list(pool.map(fetch, jobs)):
            print(f"── {name}")
            for old in (OUT / name).glob("*.jpg"):  # las de otra vez, si no, se mezclan con las nuevas
                old.unlink()
            fotos.main(log, OUT / name, part)


if __name__ == "__main__":
    if len(sys.argv) < 3:
        raise SystemExit(__doc__)
    sys.stdout.reconfigure(encoding="utf-8")
    main(*sys.argv[1:4])
