import uniforme_purpura as u
from piel import liso, tela


def pinta(s):
    u.cabeza(s)
    u.cuerpo(s)
    u.sonrisa(s)
    u.corazon(s, 10, 5)
    u.botas(s)
    s.paint("nuca", tela(u.MORADO, 5, 0.45, base=0.42))
    s.paint("bolsa", liso(u.CUERO, 0.55))
    s.paint("bolsa", lambda p: u.ROJO[2] if p.i in (3, 4) and p.j in (2, 3) else u.CUERO[1] if p.j == 1 else None, "south")
    pad = liso(u.CUERO, 0.6)
    s.paint("*_hombro", lambda p: u.ROJO[3 if p.face != "south" else 2] if p.j == p.h - 1 and p.face not in ("up", "down") else u.CUERO[1] if p.j % 3 == 2 and p.face not in ("up", "down") else pad(p))
    wrap = lambda p: u.VENDA[0] if (p.j + p.i // 3) % 3 == 0 else u.VENDA[3 if p.j < 4 else 2]
    s.paint("*_guante *_cabo", wrap)
    s.paint("*_arm", lambda p: u.VENDA[1 if p.j % 2 else 2] if p.j >= 16 else None)
    s.paint("*_nudillos", liso(u.CUERO, 0.62))
    s.paint("*_nudillos", lambda p: u.CUERO[5] if p.i % 2 == 0 and p.j in (1, 2) else u.CUERO[0] if p.i % 2 else None, "north")
    s.paint("*_rodilla", liso(u.CUERO, 0.62))
    s.paint("*_rodilla", lambda p: u.ROJO[2] if 2 < p.i < 5 and 1 < p.j < 4 else None, "north")
