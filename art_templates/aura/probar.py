"""Enseña el aura fuera del juego, con el mismo código que la pinta dentro (client/aura/AuraPainter).

    python probar.py                 → build/aura/ren.png y ren.gif
    python probar.py foto.png        → lo mismo, con esa foto al lado para comparar la silueta

La foto de referencia no se guarda en el repositorio: no es nuestra.
"""
import subprocess, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

REPO = Path(__file__).resolve().parents[2]
OUT = REPO / "build/aura"
SKINS = REPO / "src/main/resources/assets/myhunterxh/textures/entity"
BACK, INK, FRAMES = (20, 22, 26), (235, 238, 242), 36


def sheet(folder, i, k, photo):
    img, font = Image.new("RGB", (1290 * k, 908 * k), BACK), ImageFont.truetype("segoeui.ttf", 15 * k)
    draw = ImageDraw.Draw(img)
    gym = 651 if photo else 328
    if photo:
        img.paste(photo.resize((634 * k, 360 * k), Image.LANCZOS), (5 * k, 28 * k))
        draw.text((8 * k, 4 * k), "Referencia", font=font, fill=INK)
    img.paste(Image.open(folder / f"gym_{i:02d}.png"), (gym * k, 28 * k))
    draw.text(((gym + 3) * k, 4 * k), "El Ren del mod, en blanco", font=font, fill=INK)
    for n, (name, text) in enumerate((("front", "De frente"), ("side", "De lado"), ("top", "Desde arriba"))):
        img.paste(Image.open(folder / f"{name}_{i:02d}.png"), ((5 + n * 428) * k, 419 * k))
        draw.text(((8 + n * 428) * k, 394 * k), text, font=font, fill=INK)
    return img


def main():
    photo = None
    if len(sys.argv) > 1:
        photo = Image.open(sys.argv[1]).convert("RGB")
        photo = photo.crop((0, photo.height - round(photo.width * 360 / 634), photo.width, photo.height))
    for d in ("clases", "grande", "mov"):
        (OUT / d).mkdir(parents=True, exist_ok=True)
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", OUT / "clases", REPO / "src/main/java/com/myhunterxh/client/aura/AuraPainter.java", Path(__file__).with_name("Prueba.java")], check=True)
    run = lambda *a: subprocess.Popen(["java", "-cp", OUT / "clases", "Prueba", SKINS, *map(str, a)])
    for job in [run(OUT / "mov", FRAMES), run(OUT / "grande", 1, 2, 7)]:
        if job.wait():
            sys.exit("MAL: no se ha podido dibujar")
    sheet(OUT / "grande", 0, 2, photo).save(OUT / "ren.png", optimize=True)
    moves = [sheet(OUT / "mov", i, 1, photo).resize((968, 681), Image.LANCZOS) for i in range(FRAMES)]
    palette = moves[0].quantize(200, method=Image.MEDIANCUT)
    moves = [m.quantize(palette=palette, dither=Image.NONE) for m in moves]
    moves[0].save(OUT / "ren.gif", save_all=True, append_images=moves[1:], duration=83, loop=0)
    print("build/aura/ren.png", "build/aura/ren.gif")


main()
