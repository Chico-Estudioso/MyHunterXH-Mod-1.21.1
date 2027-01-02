"""Dos materiales de los Hatsus que dibujan y doblan: «ink», un brochazo de tinta, y «paper», papel doblado.

ink    Hebras a lo largo, los bordes cargados de tinta y, donde se acaba la brocha, cerdas sueltas con huecos entre medias.
       flow: por dónde corre, "x", "y" o "z" (si no se dice, a lo largo de la pieza) · dry: en qué punta se seca, 1 la de más y -1 la de menos · from: desde dónde empieza a secarse, de 0 a 1
paper  Liso, con sus fibras y el canto claro. Las medidas van de 0 a 1 en la cara ancha: primero la x (o la y, si va de canto) y luego la z (o la y).
       cut: [[a, b], …], la figura que queda al recortar · creases: [[a0, b0, a1, b1], …], las marcas de los dobleces · text: [a0, b0, a1, b1], el trozo escrito · writing: con qué color, «writing» si no se dice · fine: 2, letra el doble de pequeña
"""
import math

AXIS = {"east": 0, "west": 0, "up": 1, "down": 1, "north": 2, "south": 2}


def ink(cube, face, p, light, noise):
    """El tono, y si ahí ya no queda tinta."""
    size, opt, axis, name = cube["size"], cube["opt"], AXIS[face], cube["name"].replace("left", "right")
    flow = {"x": 0, "y": 1, "z": 2}[opt["flow"]] if "flow" in opt else max(range(3), key=lambda k: size[k])
    v = 0.52 + opt.get("shade", 0.0) + light * 1.6
    if axis == flow:  # la punta del brochazo: tinta apoyada
        end = 1 if p[flow] > size[flow] / 2 else -1
        return v - 0.12 + 0.10 * (noise(name, axis, int(p[(flow + 1) % 3] * 2), int(p[(flow + 2) % 3] * 2)) - 0.5), opt.get("dry") == end
    side = next(k for k in range(3) if k not in (flow, axis))
    hair, along = int(p[side] * 2), p[flow] / size[flow]
    v += 0.20 * (noise(name, axis, hair) - 0.5) + 0.12 * (noise(name, axis, hair // 2, int(p[flow] / 3.5)) - 0.5)
    near = min(p[side], size[side] - p[side])
    if size[side] > 2 and near < 0.55:
        v -= 0.13  # la tinta se junta en los bordes
    if noise(name, axis, "gota", int(p[side] * 1.3), int(p[flow] * 1.3)) > 0.965:
        v -= 0.16
    if opt.get("dry"):
        wide = max((k for k in range(3) if k != flow), key=lambda k: size[k])
        hair = int(min(p[wide], size[wide] - 0.3) * 2)  # el canto sigue a la cerda que tiene al lado
        out = along if opt["dry"] > 0 else 1 - along
        start = opt.get("from", 0.45)
        left = start + (1 - start) * (0.15 + 0.85 * noise(name, "cerda", hair))  # cada cerda llega hasta donde llega
        v += 0.10 * max(0.0, (out - start) / (1 - start))
        if out > left or out > start and noise(name, axis, "hueco", hair, int(p[flow] * 1.1)) < 0.34 * (out - start) / (1 - start):
            return v, True
    return v, False


def inside(a, b, ring):
    hit = False
    for (ax, ay), (bx, by) in zip(ring, ring[1:] + ring[:1]):
        if (ay > b) != (by > b) and a < (bx - ax) * (b - ay) / (by - ay) + ax:
            hit = not hit
    return hit


def far(a, b, line, wide, high):
    """Lo lejos que queda una marca, en unidades."""
    x0, y0, x1, y1 = line[0] * wide, line[1] * high, line[2] * wide, line[3] * high
    dx, dy, x, y = x1 - x0, y1 - y0, a * wide, b * high
    t = max(0, min(1, ((x - x0) * dx + (y - y0) * dy) / (dx * dx + dy * dy or 1)))
    return math.hypot(x - x0 - dx * t, y - y0 - dy * t), (x - x0) * dy - (y - y0) * dx > 0


def paper(cube, face, p, light, noise):
    """El tono, si ahí está recortado y si es letra."""
    size, opt, axis, name = cube["size"], cube["opt"], AXIS[face], cube["name"].replace("left", "right")
    thin = size.index(1) if 1 in size else axis
    ka, kb = [k for k in range(3) if k != thin]
    wide, high = size[ka], size[kb]
    a, b = p[ka] / wide, p[kb] / high
    if axis != thin:  # el canto: se pinta donde el recorte llegue hasta él
        a, b = ((min(int(v * n), n - 1) + 0.5) / n for v, n in ((a, wide), (b, high)))  # lo mismo que el píxel de la cara que tiene al lado
    if opt.get("mirrored") and ka == 0:
        a = 1 - a
    if opt.get("cut") and not inside(a, b, opt["cut"]):
        return 0.0, True, False
    v = 0.80 + opt.get("shade", 0.0) + light * 1.3 + 0.05 * (noise(name, axis, int(p[ka] * 2), int(p[kb] * 2)) - 0.5)
    if axis != thin:
        return v + 0.12, False, False
    if noise(name, "fibra", int(a * wide / 1.5), int(b * high)) > 0.95:
        v -= 0.05
    for line in opt.get("creases", []):
        gap, over = far(a, b, line, wide, high)
        if gap < 0.55:
            v -= 0.20
        elif gap < 1.1 and over:
            v += 0.09
        elif gap < 2.2 and not over:
            v -= 0.05
    ring = opt.get("cut") or [[0, 0], [1, 0], [1, 1], [0, 1]]
    if min(far(a, b, [*q, *r], wide, high)[0] for q, r in zip(ring, ring[1:] + ring[:1])) < 0.6:
        v += 0.09  # el borde coge la luz
    if opt.get("text"):
        a0, b0, a1, b1 = opt["text"]
        if a0 <= a <= a1 and b0 <= b <= b1:
            fine = opt.get("fine", 1)
            x, y = int((a - a0) * wide * fine), int((b - b0) * high * fine)  # columnas de letras de tres por tres, con su hueco
            if x % 4 < 3 and y % 4 < 3 and noise(name, "letra", x, y) > 0.42:
                return 0.52 + 0.2 * noise(name, "trazo", x, y), False, True
    return v, False, False
