"""Las gráficas de docs/PROPUESTA-DIFICULTAD.md, con las cuentas de curva.py. Se llama con «curva.py dibujar». Pide Pillow."""
import pathlib
from PIL import Image, ImageDraw, ImageFont
import curva as k

OUT = k.ROOT / "docs/img"
S = 2  # se dibuja al doble y se reduce: así las líneas salen limpias
INK, SOFT, GRID, AXIS, WASH = "#191919", "#666666", "#ececec", "#bdbdbd", "#eef1ea"
COLOR = {"A": "#7a7a7a", "B": "#f47230", "C": "#00b894", "D": "#257de0"}  # la de hoy, en gris: es contra lo que se compara
WIDE = {"A": 2, "B": 2, "C": 2, "D": 3}
FONTS = [pathlib.Path("/usr/share/fonts/opentype/inter"), pathlib.Path("/usr/share/fonts/truetype/dejavu")]


def font(size, bold=False):
    for name in (("Inter-SemiBold.otf", "DejaVuSans-Bold.ttf") if bold else ("Inter-Regular.otf", "DejaVuSans.ttf")):
        for folder in FONTS:
            if (folder / name).exists(): return ImageFont.truetype(str(folder / name), size * S)
    return ImageFont.load_default(size * S)


class Plot:
    """Un hueco con sus ejes dentro de la imagen."""
    def __init__(self, d, box, top, step, unit):
        self.d, self.box, self.top = d, box, top
        x0, y0, x1, y1 = box
        for v in range(0, top + 1, step):
            y = self.y(v)
            d.line([(x0 * S, y), (x1 * S, y)], fill=AXIS if v == 0 else GRID, width=S)
            d.text(((x0 - 10) * S, y), f"{v}{unit}", font=font(13), fill=SOFT, anchor="rm")
        for v in (1, 20, 40, 60, 80, 100): d.text((self.x(v), (y1 + 10) * S), str(v), font=font(13), fill=SOFT, anchor="ma")
        d.text(((x0 + x1) / 2 * S, (y1 + 32) * S), "Tu nivel de Cazador", font=font(13), fill=SOFT, anchor="ma")

    def x(self, level): return (self.box[0] + (level - 1) / 99 * (self.box[2] - self.box[0])) * S
    def y(self, v): return (self.box[3] - v / self.top * (self.box[3] - self.box[1])) * S

    def band(self, text):
        a, b = (100 * v for v in k.BAND)
        self.d.rectangle([self.x(1), self.y(b), self.x(100), self.y(a)], fill=WASH)
        if text: self.d.text((self.x(100) - 10 * S, self.y(b) + 8 * S), text, font=font(13, True), fill="#4d5a41", anchor="ra")

    def marks(self, names, low=()):
        for name in names:
            x = self.x(k.LEVELS[name])
            y = self.box[1] * S
            while y < self.box[3] * S:
                self.d.line([(x, y), (x, min(y + 5 * S, self.box[3] * S))], fill="#a8a8a8", width=int(1.5 * S))
                y += 10 * S
            side = "ra" if name in low else "la"
            self.d.text((x + (-6 if name in low else 6) * S, (self.box[1] + 2) * S), f"{name} (nv {k.LEVELS[name]})", font=font(12), fill=SOFT, anchor=side)

    def lines(self, rows, ends=True):
        for key, row in rows.items():
            points = [(self.x(l), self.y(min(v, self.top))) for l, v in row]
            self.d.line(points, fill=COLOR[key], width=WIDE[key] * S, joint="curve")
        if not ends: return
        last, want = None, sorted(rows, key=lambda q: -rows[q][-1][1])
        for key in want:  # de arriba abajo, separadas; si se ha movido, con su línea
            at = self.y(rows[key][-1][1])
            y = at if last is None else max(at, last + 18 * S)
            last = y
        shift = max(0, last - self.y(0))
        last = None
        for key in want:
            at = self.y(rows[key][-1][1])
            y = at - shift if last is None else max(at - shift, last + 18 * S)
            last = y
            x = self.x(100)
            self.d.line([(x + 4 * S, at), (x + 14 * S, y), (x + 22 * S, y)], fill=COLOR[key], width=S)
            self.d.text((x + 27 * S, y), key, font=font(14, True), fill=INK, anchor="lm")


def legend(d, x, y):
    for key in "ABCD":
        d.line([(x * S, y * S), ((x + 24) * S, y * S)], fill=COLOR[key], width=WIDE[key] * S)
        text = f"{key}. {k.TITLES[key]}"
        d.text(((x + 31) * S, y * S), text, font=font(14, key == "D"), fill=INK, anchor="lm")
        x += 31 + d.textlength(text, font=font(14, key == "D")) / S + 26


def save(img, name):
    img = img.resize((img.width // S, img.height // S), Image.LANCZOS).quantize(128, dither=Image.Dither.NONE)
    img.save(OUT / name, optimize=True)
    print(OUT / name, (OUT / name).stat().st_size // 1024, "KB")


def main():
    everyone = {q: {l: k.normal(l, r) for l in range(1, 101)} for q, r in k.CURVES.items()}
    rows = {q: [(l, 100 * v["lost"]) for l, v in e.items()] for q, e in everyone.items()}

    img = Image.new("RGB", (1280 * S, 760 * S), "white")
    d = ImageDraw.Draw(img)
    d.text((40 * S, 26 * S), "Cuánta vida te cuesta un encuentro normal, según tu nivel", font=font(23, True), fill=INK)
    d.text((40 * S, 60 * S), "Con el equipo normal de ese nivel: a espada y en Ten, sin esquivar, sin Hatsus y sin curarte. Son cuentas calibradas con la CI, no una partida.", font=font(13), fill=SOFT)
    legend(d, 40, 100)
    p = Plot(d, (90, 140, 1210, 690), 100, 20, " %")
    p.band("Medio difícil: entre el 15 y el 40 % de tu vida")
    p.marks(["Examen", "★1", "★2", "★3", "Renacer", "★4"], low=("Renacer",))
    p.lines(rows)
    save(img, "dificultad-curvas.png")

    img = Image.new("RGB", (1280 * S, 560 * S), "white")
    d = ImageDraw.Draw(img)
    legend(d, 40, 30)
    d.text((40 * S, 60 * S), "Con netherita encantada desde el principio", font=font(18, True), fill=INK)
    d.text((40 * S, 86 * S), "Vida que cuesta un encuentro normal, con Protección IV y Filo V.", font=font(13), fill=SOFT)
    p = Plot(d, (90, 125, 585, 490), 50, 10, " %")
    p.band("Medio difícil")
    p.lines({q: [(l, 100 * k.normal(l, r, "experto")["lost"]) for l in range(1, 101)] for q, r in k.CURVES.items()})
    d.text((680 * S, 60 * S), "Experiencia por minuto", font=font(18, True), fill=INK)
    d.text((680 * S, 86 * S), "Solo con sueltos y suponiendo 45 segundos entre uno y otro. Sin misiones.", font=font(13), fill=SOFT)
    p = Plot(d, (720, 125, 1215, 490), 100, 20, "")
    p.lines({q: [(l, v["xp_min"]) for l, v in e.items()] for q, e in everyone.items()})
    save(img, "dificultad-experto.png")
