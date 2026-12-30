"""Enseña el aura fuera del juego, con el mismo código que la pinta dentro (client/aura/AuraPainter).

    python probar.py                       → build/aura/ren, tecnicas, colores, reparto y tiempos, en .png y .webp
    python probar.py tecnicas              → solo esa escena
    python probar.py ren foto.png          → con esa foto al lado, para comparar la silueta

La foto de referencia no se guarda en el repositorio: no es nuestra.
"""
import subprocess, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

REPO = Path(__file__).resolve().parents[2]
OUT = REPO / "build/aura"
SKINS = REPO / "src/main/resources/assets/myhunterxh/textures/entity"
BACK, INK, FRAMES = (20, 22, 26), (235, 238, 242), 36
TYPES = ("Potenciador", "Transmutador", "Emisor", "Conjurador", "Manipulador", "Especialista")


SCENES = ("ren", "tecnicas", "colores", "reparto", "tiempos")


def cells(scene, photo, move):
    """Qué va en cada lámina: nombre de la foto, texto, sitio. Y el tamaño de todo."""
    if scene == "ren":
        gym = 651 if photo else 328
        return [("gym", "El Ren del mod, en blanco", gym, 28)] + [(n, t, 5 + i * 428, 419) for i, (n, t) in enumerate((("front", "De frente"), ("side", "De lado"), ("top", "Desde arriba")))], (1290, 908)
    if scene == "tecnicas":
        views = ("de frente, de día", "de lado, de día", "de frente, de noche", "de lado, de noche")
        return [(f"t{i}{j}", f"{name} {view}", 5 + j * 306, 28 + i * 358) for i, name in enumerate(("Ten", "Ren", "Ken")) for j, view in enumerate(views)], (1229, 1079)
    if scene == "reparto":
        views = ("de frente, de día", "de lado, de día", "de frente, de noche", "de lado, de noche")
        return [(f"r{i}{j}", f"{name} {view}", 5 + j * 306, 28 + i * 358) for i, name in enumerate(("Ryu al pegar,", "Ryu en una patada,", "Ko")) for j, view in enumerate(views)], (1229, 1079)
    if scene == "tiempos":
        if move:
            return [(f"m{i}0", name, 5 + i * 306, 28) for i, name in enumerate(("Encender el Ren, de día", "Encender el Ren, de noche", "Zetsu, de día", "Zetsu, de noche"))], (1229, 393)
        burst = ("Encender el Ren: coge aire", "revienta", "sube y abre la onda", "un tercio de segundo", "se va calmando", "el Ren de siempre")
        fold = ("Zetsu: aún con el Ren", "se le meten las puntas", "se pega al cuerpo", "se va al pecho", "se apaga", "nada")
        return [(f"m{i}{j}", text if i % 2 == 0 else "", 5 + j * 306, 28 + (i // 2) * 754 + (i % 2) * 366) for i in range(4) for j, text in enumerate(burst if i < 2 else fold)], (1841, 1513)
    return [(f"c{i}{j}", name if i == 0 else "", 5 + j * 306, 28 + i * 336) for i in range(2) for j, name in enumerate(TYPES)], (1841, 700)


def sheet(scene, folder, i, k, photo):
    places, (w, h) = cells(scene, photo, k == 1)
    img, font = Image.new("RGB", (w * k, h * k), BACK), ImageFont.truetype("segoeui.ttf", 15 * k)
    draw = ImageDraw.Draw(img)
    if photo and scene == "ren":
        img.paste(photo.resize((634 * k, 360 * k), Image.LANCZOS), (5 * k, 28 * k))
        draw.text((8 * k, 4 * k), "Referencia", font=font, fill=INK)
    for name, text, x, y in places:
        img.paste(Image.open(folder / f"{name}_{i:02d}.png"), (x * k, y * k))
        draw.text(((x + 3) * k, (y - 25) * k), text, font=font, fill=INK)
    return img


def main():
    asked = [a for a in sys.argv[1:] if a in SCENES] or list(SCENES)
    photo = next((Image.open(a).convert("RGB") for a in sys.argv[1:] if a not in asked), None)
    if photo:
        photo = photo.crop((0, photo.height - round(photo.width * 360 / 634), photo.width, photo.height))
    (OUT / "clases").mkdir(parents=True, exist_ok=True)
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", OUT / "clases", REPO / "src/main/java/com/myhunterxh/client/aura/AuraPainter.java", Path(__file__).with_name("Prueba.java")], check=True)
    jobs = []
    for scene in asked:
        for kind, *how in (("mov", FRAMES, 1, 0), ("grande", 1, 2, 7)):
            folder = OUT / scene / kind
            folder.mkdir(parents=True, exist_ok=True)
            jobs.append(subprocess.Popen(["java", "-cp", OUT / "clases", "Prueba", SKINS, folder, *map(str, how), scene]))
    if any([job.wait() for job in jobs]):
        sys.exit("MAL: no se ha podido dibujar")
    for scene in asked:
        sheet(scene, OUT / scene / "grande", 0, 2, photo).save(OUT / f"{scene}.png", optimize=True)
        moves = [sheet(scene, OUT / scene / "mov", i, 1, photo) for i in range(FRAMES)]
        moves[0].save(OUT / f"{scene}.webp", save_all=True, append_images=moves[1:], duration=83, loop=0, quality=88, method=3)
        print(f"build/aura/{scene}.png", f"build/aura/{scene}.webp")


main()
