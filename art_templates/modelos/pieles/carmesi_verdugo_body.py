import uniforme_purpura as u
from piel import liso, luz, tela


def pinta(s):
    u.cabeza(s)
    u.cuerpo(s)
    u.sonrisa(s)
    u.botas(s)
    s.paint("pico_* base", tela(u.MORADO, 5, 0.45, base=0.48))
    s.paint("pico_* base", lambda p: u.SOMBRA[2] if p.face in ("up", "south") and p.i in (p.w // 2 - 1, p.w // 2) else None)
    cloth, hem = tela(u.SOMBRA, 15, 0.7, base=0.62), u.dientes(18.0)

    def manto(p):
        if p.face == "down":
            return ""
        q = p.x if p.face in ("north", "south") else p.z
        cut = 2 * abs(((q + 50.25) / 3) % 1 - 0.5) * 2
        low = p.y - p.y0
        if p.face != "up" and low < cut:
            return ""
        if p.face != "up" and low < cut + 0.5:
            return u.ROJO[3]
        return cloth(p)
    s.paint("esclavina *_manto", manto)
    s.draw("esclavina", "north", 5, 3, [".r..r.", "rRrrRr", "rRRRRr", "rRWRRr", ".rRRr.", "..rr.."], {"r": u.ROJO[1], "R": u.VENA, "W": luz("ffc8b0")})
    s.paint("*_puno", liso(u.ROJO, 0.5))
    # Las manos, al descubierto y encendidas por dentro: por ahí dispara
    s.paint("*_arm", lambda p: u.CUERO[3 if p.j % 2 else 2] if p.j >= 21 else None, "north south east west")
    s.paint("*_arm", lambda p: luz("ffb0a0") if 2 <= p.i <= 5 and 2 <= p.j <= 5 else u.VENA if 1 <= p.i <= 6 and 1 <= p.j <= 6 else u.CUERO[1], "down")
    s.paint("*_arm", lambda p: u.VENA if p.j == 23 or p.j == 22 and p.i % 3 == 1 else None, "north south east west")

    def faldon(p):
        end = p.name.endswith("_2")
        q = abs(p.x)
        if end and p.y - p.y0 < 2 * abs(((p.x + 50) / 2) % 1 - 0.5) * 1.5:
            return ""
        if p.face in ("north", "south") and p.i in (0, p.w - 1):
            return u.ROJO[3 if p.face == "north" else 2]
        if p.face in ("north", "south") and not end and abs(q - (p.y - 7.5) * 0.5) < 0.3:
            return u.ROJO[2]
        return cloth(p)
    s.paint("delante_* detras_*", faldon)

