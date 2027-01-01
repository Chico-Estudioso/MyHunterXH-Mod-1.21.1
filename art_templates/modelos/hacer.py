"""Prepara modelos y los deja en build/modelos/, listos para Blockbench:   python hacer.py pegaso [pegaso_fusion …]

Las plantillas (plantillas/*.js) se hacen igual, por su nombre: cuadrupedo_alas, cuadrupedo, cuerpo_tramos y humanoide.
Con «lamina» detrás, lo de después de Blockbench: comprueba lo exportado y junta la lámina.
    python hacer.py pegaso pegaso_fusion lamina
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
OUT = HERE.parent.parent / "build/modelos"


def run(*cmd):
    if subprocess.run([str(c) for c in cmd], cwd=HERE).returncode:
        raise SystemExit(1)


names = [a for a in sys.argv[1:] if a != "lamina"]
OUT.mkdir(parents=True, exist_ok=True)
if "lamina" in sys.argv:
    run("node", "comprobar.js", *names)
    run(sys.executable, "lamina.py", *names)
else:
    for n in names:
        script = f"{n}.js" if (HERE / f"{n}.js").exists() else f"plantillas/{n}.js"
        run("node", script, OUT / f"{n}.json")
        run(sys.executable, "piel.py" if (HERE / "pieles" / f"{n}.py").exists() else "pintar.py", OUT / f"{n}.json", OUT / f"{n}.png")
