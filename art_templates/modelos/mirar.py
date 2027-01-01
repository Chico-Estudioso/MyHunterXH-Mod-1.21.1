"""Para mirar un modelo mientras se hace. Las fotos las saca Blockbench (Taller.around, Taller.clip y Taller.sheet); esto las junta.

    python mirar.py vistas meruem_body            las vistas de Taller.around('meruem_body', …), en build/vistas.png
    python mirar.py lamina meruem_body            comprueba lo exportado, hace la lámina y la parte en trozos que se ven bien: build/lamina_1.png…
    python mirar.py momentos 8                    lo último de Taller.clip, un fotograma de cada tantos, con su nombre y su segundo: build/momentos.png
    python mirar.py video salida.webp             lo último de Taller.clip, en un vídeo
"""
import json
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
BUILD = HERE.parent.parent / "build"
CLIP, GREY, FPS = BUILD / "modelos/video", (74, 92, 106), 14


def grid(images, cols, out, labels=None):
    w, h = images[0].size
    sheet = Image.new("RGB", (w * cols, h * -(-len(images) // cols)), GREY)
    draw = ImageDraw.Draw(sheet)
    for i, im in enumerate(images):
        x, y = i % cols * w, i // cols * h
        sheet.paste(im, (x, y), im)
        if labels:
            draw.text((x + 6, y + 4), labels[i], fill=(255, 255, 255))
    sheet.save(out)
    print(out, sheet.size, len(images))


def views(name):
    grid([Image.open(f).convert("RGBA") for f in sorted((BUILD / f"modelos/{name}_vistas").glob("*.png"))], 4, BUILD / "vistas.png")


def sheet(name):
    for script in (["node", "comprobar.js"], [sys.executable, "lamina.py"]):
        done = subprocess.run([*script, name], cwd=HERE, capture_output=True, text=True, encoding="utf8")
        print((done.stdout + done.stderr).strip())
    im = Image.open(HERE.parent.parent / f"docs/img/modelo-{name.replace('_', '-')}.png").convert("RGB")
    for i, y in enumerate(range(0, im.height, 1000)):
        im.crop((0, y, im.width, min(im.height, y + 1000))).save(BUILD / f"lamina_{i + 1}.png")
    print("lámina", im.size)


def frames():
    """Los fotogramas del último clip, cada uno con el nombre de su animación y el segundo."""
    clip = json.loads((CLIP / "clip.json").read_text("utf8"))
    return [(CLIP / f"{k:04d}.png", name, t) for k, (name, t) in enumerate(clip)]


def moments(every=8, wide=300, row=8):
    wide, row = int(wide), int(row)
    pick = [f for i, f in enumerate(frames()) if i % int(every) == 0]
    ims = [Image.open(p).convert("RGBA") for p, *_ in pick]
    ims = [im.resize((wide, im.height * wide // im.width)) for im in ims]
    grid(ims, row, BUILD / "momentos.png", [f"{n} {t:.2f}" for _, n, t in pick])


def video(out):
    font, film = ImageFont.truetype("segoeui.ttf", 20), []
    for path, name, _ in frames():
        shot = Image.open(path).convert("RGBA")
        im = Image.new("RGB", shot.size, GREY)
        im.paste(shot, (0, 0), shot)
        ImageDraw.Draw(im).text((14, shot.height - 32), name, font=font, fill=(236, 240, 244))
        film.append(im)
    film[0].save(out, save_all=True, append_images=film[1:], duration=1000 // FPS, loop=0, quality=72, method=2)
    print(out, len(film), "fotogramas", Path(out).stat().st_size // 1024, "KB")


{"vistas": views, "lamina": sheet, "momentos": moments, "video": video}[sys.argv[1]](*sys.argv[2:])
