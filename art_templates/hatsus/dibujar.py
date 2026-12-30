"""Enseña los Hatsus fuera del juego, con los mismos modelos, gestos y pintores que usa el mod.

    python dibujar.py roca            → build/hatsus/roca.png, la lámina
    python dibujar.py roca video      → además, roca.webp (de lado), roca_ojos.webp (en primera persona) y roca_noche.webp (sin cargar y de noche)

Antes hay que preparar el modelo: python ../modelos/hacer.py jajanken_rock
"""
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
OUT, SRC = REPO / "build/hatsus", REPO / "src/main/java/com/myhunterxh/client"
SKINS = REPO / "src/main/resources/assets/myhunterxh/textures/entity"
BACK, INK, SOFT = (20, 22, 26), (235, 238, 242), (150, 156, 166)
TYPES = (("Potenciador", "FFD700", "gon"), ("Transmutador", "1E90FF", "killua"), ("Emisor", "FF2020", "leorio"), ("Conjurador", "32CD32", "kurapika"), ("Manipulador", "9B30FF", "illumi"), ("Especialista", "FF69B4", "pairo"))
FPS = 24


def compile_all():
    gson = next(Path.home().glob(".gradle/caches/modules-2/files-2.1/com.google.code.gson/gson/2.1*/*/gson-2.1*[0-9].jar"))
    (OUT / "clases").mkdir(parents=True, exist_ok=True)
    pose = [SRC / "pose" / f"{n}.java" for n in ("PoseClip", "PoseRig", "Pose", "PoseBone")]
    subprocess.run(["javac", "-encoding", "UTF-8", "-cp", gson, "-d", OUT / "clases", SRC / "aura/AuraPainter.java", *pose, *(SRC / "hatsu").glob("*Fx*.java"), *HERE.glob("*.java")], check=True)
    return f"{OUT / 'clases'};{gson}" if sys.platform == "win32" else f"{OUT / 'clases'}:{gson}"


def shots(path, scene, name, size, place, color, charge, skin, camera, times):
    folder = OUT / "fotos"
    folder.mkdir(exist_ok=True)
    subprocess.run(["java", "-cp", path, scene, SKINS, REPO / "build/modelos", HERE / "gestos.json", folder, name, *map(str, size), place, color, str(charge), skin, camera, *(f"{t:.4f}" for t in times)], check=True)
    return [Image.open(folder / f"{name}_{i:03d}.png") for i in range(len(times))]


def sheet(title, rows, file, width=1800):
    """rows: (texto, [(foto, pie)…]). Cada fila se reparte el ancho."""
    big, small = ImageFont.truetype("segoeuib.ttf", 26), ImageFont.truetype("segoeui.ttf", 17)
    fitted, y = [], 56
    for text, cells in rows:
        w = (width - 6 * (len(cells) + 1)) // len(cells)
        h = round(cells[0][0].height * w / cells[0][0].width)
        fitted.append((text, cells, w, h, y))
        y += 32 + h + 30
    img = Image.new("RGB", (width, y + 4), BACK)
    draw = ImageDraw.Draw(img)
    draw.text((8, 10), title, font=big, fill=INK)
    for text, cells, w, h, top in fitted:
        draw.text((8, top + 2), text, font=small, fill=INK)
        for i, (photo, foot) in enumerate(cells):
            x = 6 + i * (w + 6)
            img.paste(photo.resize((w, h), Image.LANCZOS), (x, top + 30))
            draw.text((x + 3, top + 32 + h), foot, font=small, fill=SOFT)
    img.save(OUT / file, optimize=True)
    print(OUT / file)


def video(frames, file):
    frames[0].save(OUT / file, save_all=True, append_images=frames[1:], duration=round(1000 / FPS), loop=0, quality=80, method=2)
    print(OUT / file, f"{(OUT / file).stat().st_size / 1e6:.1f} MB")


def roca(path, move):
    gold = ("DAY", "FFD700")
    def close(charge, t, name, color=TYPES[0], place="DAY"): return shots(path, "Roca", name, (450, 400), place, color[1], charge, color[2], "cerca", [t])[0]
    solo = shots(path, "Roca", "solo", (450, 400), *gold, 1, "gon", "sola", [20, 60, 180, 1000])
    moments = [(-1.2, "Carga: el aura del cuerpo se va al puño"), (-0.05, "Llena: tiembla y el suelo cede"), (0.10, "Sale disparada"), (0.17, "Golpea y se para un instante"), (0.42, "Revienta: cráter, onda y polvo"), (1.12, "Los trozos vuelven a ser aura")]
    acts = shots(path, "Roca", "acto", (720, 405), *gold, 1, "gon", "lado", [t for t, _ in moments])
    eyes = [(-0.05, "En primera persona, cargada"), (0.10, "Al soltarla"), (0.34, "Revienta")]
    mine = shots(path, "Roca", "ojos", (720, 405), *gold, 1, "gon", "ojos", [t for t, _ in eyes])
    levels = [close(1, t, f"nivel{i}") for i, t in enumerate((-2.0, -1.55, -0.9, -0.1))]
    colors = [close(1, -0.1, f"color{i}", c, "DAY" if i < 3 else "NIGHT") for i, c in enumerate(TYPES)]
    sheet("Jajanken: Roca", [
        ("El modelo: un puño de piedra partida, con el aura encendida por dentro", list(zip(solo, ("de frente", "de lado", "por detrás, por donde entra el brazo", "desde arriba")))),
        ("La carga se nota: crece a tirones", list(zip(levels, ("recién empezada", "un tercio", "dos tercios", "llena")))),
        ("De principio a fin", [(a, t) for a, (_, t) in zip(acts[:3], moments[:3])]), ("", [(a, t) for a, (_, t) in zip(acts[3:], moments[3:])]),
        ("Por tus ojos", [(a, t) for a, (_, t) in zip(mine, eyes)]),
        ("Coge el color de quien la lanza", [(p, c[0] + ("" if i < 3 else ", de noche")) for i, (p, c) in enumerate(zip(colors, TYPES))]),
    ], "roca.png")
    if move:
        span = lambda a, b: [a + i / FPS for i in range(round((b - a) * FPS))]
        video(shots(path, "Roca", "v1", (800, 450), *gold, 1, "gon", "lado", span(-2.7, 1.9)), "roca.webp")
        video(shots(path, "Roca", "v2", (800, 450), *gold, 1, "gon", "ojos", span(-2.7, 1.9)), "roca_ojos.webp")
        video(shots(path, "Roca", "v3", (800, 450), *gold, 0, "gon", "lado", span(-0.4, 1.7)) + shots(path, "Roca", "v4", (800, 450), "NIGHT", "1E90FF", 1, "killua", "lado", span(-2.6, 1.9)), "roca_noche.webp")


if __name__ == "__main__":
    globals()[sys.argv[1]](compile_all(), "video" in sys.argv)
