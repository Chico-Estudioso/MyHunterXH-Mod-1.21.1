"""Para mirar un modelo mientras se hace. Las fotos las saca Blockbench (Taller.around, Taller.clip y Taller.sheet); esto las junta.

    python mirar.py vistas meruem_body            las vistas de Taller.around('meruem_body', …), en build/vistas.png. Con varios nombres, uno por fila
    python mirar.py lamina meruem_body            comprueba lo exportado, hace la lámina y la parte en trozos que se ven bien: build/lamina_1.png…
    python mirar.py momentos 8                    lo último de Taller.clip, un fotograma de cada tantos, con su nombre y su segundo: build/momentos.png
    python mirar.py caras serie                   las caras de un grupo (Taller.faces): build/caras.png
    python mirar.py desfile serie salida.webp     un grupo entero moviéndose a la vez (Taller.parade), en un vídeo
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


def views(*names):
    shots = {n: sorted((BUILD / f"modelos/{n}_vistas").glob("*.png")) for n in names}
    if len(names) == 1:
        return grid([Image.open(f).convert("RGBA") for f in shots[names[0]]], 4, BUILD / "vistas.png")
    # Varios a la vez: cada uno en su fila, con dos de la cara
    grid([Image.open(f).convert("RGBA").resize((288, 360)) if f.stem[0] == "a" else Image.open(f).convert("RGBA").resize((360, 360)).crop((36, 0, 324, 360)) for n in names for f in shots[n][:6]], 6, BUILD / "vistas.png")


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


def faces(name):
    """Las caras de un grupo (Taller.faces): tres fotos de cada uno, dos por fila."""
    ids = [*json.loads((Path(__file__).parent / "grupos.json").read_text("utf8"))[name]["gente"]]
    shots = sorted((BUILD / "modelos" / f"{name}_caras").glob("*.png"))
    grid([Image.open(p).convert("RGBA") for p in shots], 6, BUILD / "caras.png", [f"{ids[i // 3]}" if i % 3 == 0 else "" for i in range(len(shots))])


def parade(name, out, cols=6):
    """Todos los de un grupo moviéndose a la vez (Taller.parade), cada uno con su nombre."""
    ids = [*json.loads((HERE / "grupos.json").read_text("utf8"))[name]["gente"]]
    shots = [sorted((BUILD / "modelos" / f"{i}_desfile").glob("*.png")) for i in ids]
    font, film, cols = ImageFont.truetype("segoeui.ttf", 18), [], int(cols)
    for k in range(len(shots[0])):
        w, h = Image.open(shots[0][0]).size
        im = Image.new("RGB", (w * cols, h * -(-len(ids) // cols)), GREY)
        draw = ImageDraw.Draw(im)
        for n, files in enumerate(shots):
            shot, at = Image.open(files[k]).convert("RGBA"), (n % cols * w, n // cols * h)
            im.paste(shot, at, shot)
            draw.text((at[0] + w // 2, at[1] + h - 26), ids[n].replace("_body", "").capitalize(), font=font, fill=(236, 240, 244), anchor="ma")
        film.append(im)
    film[0].save(out, save_all=True, append_images=film[1:], duration=1000 // 12, loop=0, quality=72, method=2)
    film[30].save(BUILD / "desfile.png")
    print(out, film[0].size, len(film), "fotogramas", Path(out).stat().st_size // 1024, "KB")


{"desfile": parade, "caras": faces, "vistas": views, "lamina": sheet, "momentos": moments, "video": video}[sys.argv[1]](*sys.argv[2:])
