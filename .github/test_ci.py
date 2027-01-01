"""Ejecuta el selector real sin abrir Minecraft ni consumir minutos de los trabajos de juego."""
import json
import os
from pathlib import Path
import re
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = "src/main/java/com/myhunterxh/"
ART = "src/main/resources/assets/myhunterxh/"
WORKFLOW = (ROOT / ".github/workflows/build.yml").read_text(encoding="utf-8")
SOURCE = (ROOT / JAVA / "client/dev/ClientCheck.java").read_text(encoding="utf-8")
PARTS = set(re.findall(r'"([^"]+)"', next(line for line in SOURCE.splitlines() if " PARTS = List.of(" in line)))
MODS = PARTS - {"edificios", "cierre"}


class Plan(unittest.TestCase):
    def check(self, *files, mode="", normal=(), mods=(), island=False, network=False):
        result = subprocess.run(
            [os.environ.get("BASH_EXE", "bash"), ".github/que-probar.sh"],
            input="".join(path + "\n" for path in files), cwd=ROOT, text=True,
            env={**os.environ, "QUE": mode}, capture_output=True, encoding="utf-8")
        self.assertEqual(result.returncode, 0, result.stderr)
        output = dict(line.split("=", 1) for line in result.stdout.splitlines())
        photos = json.loads(output["partes"])
        self.assertCountEqual([(p["parte"], p["mods"]) for p in photos],
                              [(p, "") for p in normal] + [(p, "con mods") for p in mods])
        self.assertEqual(output["isla"], str(island).lower())
        self.assertEqual(output["red"], str(network).lower())

    def test_no_conflict_marks(self):
        """Una mezcla a medias no la nota ni Java ni el juego si cae en un script o en un documento."""
        found = subprocess.run(["git", "grep", "-lE", "^(<{7}|>{7}) "], cwd=ROOT, text=True, capture_output=True).stdout
        self.assertEqual("", found, "Quedan marcas de conflicto en:\n" + found)

    def test_docs(self):
        filters = [line for line in WORKFLOW.splitlines() if "paths-ignore:" in line]
        self.assertEqual(len(filters), 2)
        for line in filters:
            for pattern in ("**.md", "docs/**", "art/**", "**.bbmodel"):
                self.assertIn(pattern, line)
        self.check("README.md", "docs/img/foto.jpg", "art/blockbench/test.bbmodel", "ejemplo.bbmodel")

    def test_draft(self):
        self.assertIn("ready_for_review", WORKFLOW)
        self.assertIn("converted_to_draft", WORKFLOW)
        self.assertIn("github.event.pull_request.draft && 'nada'", WORKFLOW)
        self.check("build.gradle", mode="nada")

    def test_screens(self):
        self.check(ART + "lang/es_es.json", ART + "textures/gui/nen.png",
                   JAVA + "client/screen/GachaScreen.java", "CHANGELOG.md", normal={"pantallas"})

    def test_world(self):
        self.check(JAVA + "client/hatsu/Efecto.java", ART + "geo/ejemplo.geo.json",
                   normal=PARTS - {"edificios"}, mods=MODS)

    def test_rules(self):
        self.check(JAVA + "card/CardEffects.java", JAVA + "gametest/CardTests.java",
                   normal=PARTS, island=True, network=True)

    def test_mixed_and_sensitive(self):
        for files in [(JAVA + "card/CardEffects.java", ART + "lang/en_us.json"),
                      (JAVA + "client/render/Pixels.java", JAVA + "client/ui/NenUI.java"),
                      (JAVA + "network/NenPacketHandler.java",), (JAVA + "nen/capability/NenCapability.java",),
                      (JAVA + "nen/innate/Rebirth.java",), (JAVA + "common/registry/ModItems.java",),
                      ("build.gradle",), (".github/workflows/build.yml",), ("ruta/desconocida",)]:
            with self.subTest(files=files):
                self.check(*files, normal=PARTS, mods=MODS, island=True, network=True)

    def test_main(self):
        self.assertIn("github.event_name == 'push' && 'main'", WORKFLOW)
        self.check("build.gradle", mode="main", normal={"cierre"})

    def test_manual(self):
        self.check(mode="todo", normal=PARTS, mods=MODS, island=True, network=True)
        self.check(mode="isla", island=True)
        self.check(mode="red", network=True)
        self.check(mode="pantallas", normal={"pantallas"})


if __name__ == "__main__":
    unittest.main()
