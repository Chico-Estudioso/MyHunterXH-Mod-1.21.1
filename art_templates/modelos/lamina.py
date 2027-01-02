"""Junta en una lámina las fotos que saca Taller.sheet: vistas, vistas con el color del aura, siluetas y fotogramas.

    python lamina.py pegaso [pegaso_fusion …]        → docs/img/modelo-pegaso.png
    python lamina.py grupo:carmesi-rasos             → docs/img/modelo-carmesi-rasos.png, varios en una (grupos.json)
    python lamina.py versiones:caras-de-la-trama     → docs/img/caras-de-la-trama.jpg, cada persona junto a sus otras versiones (grupos.json, «filas»). Antes, Taller.fichas de todas
    python lamina.py plantillas                      → docs/img/modelo-plantillas.png, todas en una
"""
import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
REPO = HERE.parent.parent
BACK, BAND, INK, SOFT = (74, 92, 108), (48, 60, 72), (238, 242, 246), (188, 200, 212)
W, VH, FW, FH = 1920, 440, 240, 220


def font(size, bold=False):
    for name in (["segoeuib.ttf", "DejaVuSans-Bold.ttf"] if bold else ["segoeui.ttf", "DejaVuSans.ttf"]):
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            pass
    return ImageFont.load_default(size)


def tint(im, color):
    """Solo se tiñe lo gris, que es la bestia: el jugador de pega se queda como está."""
    out = im.copy()
    px = out.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a and max(r, g, b) - min(r, g, b) < 8:
                px[x, y] = tuple(v * c // 255 for v, c in zip((r, g, b), color)) + (a,)
    return out


def shadow(im):
    out = Image.new("RGBA", im.size, (12, 14, 18, 255))
    out.putalpha(im.getchannel("A"))
    return out


def main(name):
    conf = json.loads((HERE / "laminas.json").read_text(encoding="utf8"))
    conf = {**conf[""], **conf[name]}
    folder = REPO / "build/modelos" / f"{name}_lamina"
    color = tuple(int(conf["color"][i:i + 2], 16) for i in (0, 2, 4))
    views = [Image.open(folder / f"vista_{i}.png").convert("RGBA") for i in range(4)]
    rows, poses = conf["animaciones"], [Image.open(f).convert("RGBA") for f in sorted(folder.glob("postura_*.png"))]
    sheet = Image.new("RGBA", (W, 64 + (4 if poses else 2) * (VH + 34) + len(rows) * (FH + 34)), BACK + (255,))
    draw = ImageDraw.Draw(sheet)
    draw.text((20, 14), conf["titulo"], font=font(28, True), fill=INK)
    draw.text((W - 20, 24), "Dibujo de Blockbench, no es una foto del juego", font=font(18), fill=SOFT, anchor="ra")
    y = 64

    def band(text):
        draw.rectangle((0, y, W, y + 34), fill=BAND)
        draw.text((20, y + 5), text, font=font(18), fill=INK)

    band(conf.get("vistas_texto", "Delante, lado, detrás y tres cuartos") + (", junto a un jugador" if not name.endswith("_fusion") else ""))
    for i, v in enumerate(views):
        sheet.alpha_composite(v, (i * 480, y + 34))
    y += VH + 34
    own = conf.get("propio")  # va a color: no lo tiñe nadie
    band("Y en silueta" if own else "Con el color de su aura, como la tiñe el juego, y en silueta")
    for i, v in enumerate([shadow(views[k]) for k in (0, 1, 2, 3)] if own else [tint(views[3], color), tint(views[1], color), shadow(views[1]), shadow(views[3])]):
        sheet.alpha_composite(v, (i * 480, y + 34))
    y += VH + 34
    for text, images in ((conf["posturas"]["texto"], poses), ("Las mismas, en silueta", [shadow(p) for p in poses])) if poses else ():
        band(text)
        for i, v in enumerate(images):
            sheet.alpha_composite(v, (i * v.width, y + 34))
        y += VH + 34
    for k, row in enumerate(rows):
        band(row["texto"])
        wide = conf.get("ancho", FW)
        for i, f in enumerate(sorted(folder.glob(f"anim_{k:02d}_*.png"))[:W // wide]):
            sheet.alpha_composite(Image.open(f).convert("RGBA"), (i * wide, y + 34))
        y += FH + 34
    save(sheet, name)


def templates():
    """Las plantillas, en una sola lámina: cada una con su vista de tres cuartos y unos fotogramas."""
    names = sorted(p.stem for p in (HERE / "plantillas").glob("*.js"))
    conf = json.loads((HERE / "laminas.json").read_text(encoding="utf8"))
    sheet = Image.new("RGBA", (W, 64 + len(names) * (2 * FH + 34)), BACK + (255,))
    draw = ImageDraw.Draw(sheet)
    draw.text((20, 14), "Plantillas", font=font(28, True), fill=INK)
    draw.text((W - 20, 24), "Dibujo de Blockbench, no es una foto del juego", font=font(18), fill=SOFT, anchor="ra")
    for n, name in enumerate(names):
        y, folder, rows = 64 + n * (2 * FH + 34), REPO / "build/modelos" / f"{name}_lamina", conf[name]["animaciones"]
        shown = [next(k for k, r in enumerate(rows) if r["id"] == a) for a in ("walk", "death" if name == "humanoide" else "attack")]
        draw.rectangle((0, y, W, y + 34), fill=BAND)
        draw.text((20, y + 5), f"{conf[name]['titulo'].split(': ')[1]} ({name}): {' y '.join(rows[k]['id'] for k in shown)}", font=font(18), fill=INK)
        sheet.alpha_composite(Image.open(folder / "vista_3.png").convert("RGBA"), (0, y + 34))
        for j, k in enumerate(shown):
            for i, f in enumerate(sorted(folder.glob(f"anim_{k:02d}_*.png"))[1:7]):
                sheet.alpha_composite(Image.open(f).convert("RGBA"), (480 + i * FW, y + 34 + j * FH))
    save(sheet, "plantillas")


def group(name):
    """La gente sencilla, varios en una lámina: de cada uno, sus cuatro vistas y ocho momentos. Lo prepara Taller.group."""
    conf = json.loads((HERE / "grupos.json").read_text(encoding="utf8"))
    conf = {**conf[""], **conf[name]}
    tall = 34 + VH + FH + 8
    sheet = Image.new("RGBA", (W, 64 + len(conf["gente"]) * tall), BACK + (255,))
    draw = ImageDraw.Draw(sheet)
    draw.text((20, 14), conf["titulo"], font=font(28, True), fill=INK)
    draw.text((W - 20, 24), "Dibujo de Blockbench, no es una foto del juego", font=font(18), fill=SOFT, anchor="ra")
    for n, (who, text) in enumerate(conf["gente"].items()):
        y, folder = 64 + n * tall, REPO / "build/modelos" / f"{who}_lamina"
        draw.rectangle((0, y, W, y + 34), fill=BAND)
        draw.text((20, y + 5), text, font=font(18), fill=INK)
        for i in range(4):
            sheet.alpha_composite(Image.open(folder / f"vista_{i}.png").convert("RGBA"), (i * 480, y + 34))
        for i, (move, t, _) in enumerate(conf["momentos"]):
            sheet.alpha_composite(Image.open(folder / f"momento_{i}.png").convert("RGBA"), (i * FW, y + 34 + VH))
            draw.text((i * FW + 8, y + 34 + VH), move, font=font(15), fill=SOFT)
    save(sheet, name)


def versions(name):
    """La misma persona en cada versión: entera y de cara, una al lado de otra. Lo prepara Taller.fichas."""
    conf = json.loads((HERE / "grupos.json").read_text(encoding="utf8"))[name]
    wide, tall, gap = 470, 372, 20
    lengths = [sum(len(v) for v in row.values()) * wide + (len(row) - 1) * gap for row in conf["filas"]]
    full = max(lengths) + 2 * gap
    sheet = Image.new("RGB", (full, 64 + len(lengths) * (tall + 68 + gap)), BACK)
    draw = ImageDraw.Draw(sheet)
    draw.text((gap, 14), conf["titulo"], font=font(28, True), fill=INK)
    draw.text((full - gap, 24), "Dibujo de Blockbench, no es una foto del juego", font=font(18), fill=SOFT, anchor="ra")
    for n, row in enumerate(conf["filas"]):
        x, y = (full - lengths[n]) // 2, 64 + n * (tall + 68 + gap)
        for who, looks in row.items():
            draw.rectangle((x, y, x + len(looks) * wide, y + 34), fill=BAND)
            draw.text((x + 12, y + 5), who, font=font(19, True), fill=INK)
            for id, text in looks.items():
                folder = REPO / "build/modelos" / f"{id}_vistas"
                body, face = (Image.open(folder / f).convert("RGBA") for f in ("a1.png", "b0.png"))
                body, face = body.resize((tall * body.width // body.height, tall)), face.resize((tall * face.width // face.height, tall))
                for im, at, room in ((body, x, 224), (face, x + 226, 240)):
                    im = im.crop(((im.width - room) // 2, 0, (im.width + room) // 2, tall))
                    sheet.paste(im, (at, y + 68), im)
                draw.text((x + 12, y + 40), text[0].upper() + text[1:], font=font(17), fill=SOFT)
                x += wide
            x += gap
    out = REPO / "docs/img" / f"{name}.jpg"
    sheet.save(out, quality=88, optimize=True)
    print(f"{out.relative_to(REPO)}: {sheet.width}x{sheet.height}, {out.stat().st_size // 1024} KB")


def save(sheet, name):
    folder = REPO / ("build/modelos" if (HERE / "plantillas" / f"{name}.js").exists() else "docs/img")
    out = folder / f"modelo-{name.replace('_', '-')}.png"
    # Con tan pocos colores, uno que salga en poco sitio (las piernas del muñeco) acababa siendo el del fondo: por eso se afinan después de elegirlos.
    # Si pasa de 1 MB, con menos tonos: un modelo con mucho pelo o mucha venda no cabe con los 256.
    for tones in (256, 160, 112):
        sheet.convert("RGB").quantize(tones, Image.Quantize.MAXCOVERAGE, kmeans=4, dither=Image.Dither.NONE).save(out, optimize=True)
        size = out.stat().st_size
        if size <= 1_000_000:
            break
    print(f"{out.relative_to(REPO)}: {sheet.width}x{sheet.height}, {size // 1024} KB")
    if size > 1_000_000:
        raise SystemExit("Pasa de 1 MB hasta con 112 tonos: quitar fotogramas")


for arg in sys.argv[1:]:
    templates() if arg == "plantillas" else group(arg[6:]) if arg.startswith("grupo:") else versions(arg[10:]) if arg.startswith("versiones:") else main(arg)
