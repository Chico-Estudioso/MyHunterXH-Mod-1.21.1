// Un cuerpo largo que va por un camino: reptar, enterrarse, salir del suelo, erguirse. Se dan los puntos por los que pasa, de la cola a la cabeza, y de ahí salen el sitio y los giros
// de cada tramo. A diferencia de curvas.js, aquí el lomo queda siempre hacia arriba: es para lo que va por el suelo. Crece hacia delante, -z.
//
//     const W = require('./reptar')({ name: 'seg', lens: [6, 7, …], rest: [[x, y, z], …], look: [subida, lado] });
//     W.build(m, 'body', (i, hueso, desde, largo) => { … });     los huesos, rectos, con su postura de descanso. «body» tiene que nacer en W.from. El último es la cabeza
//     …W.move(L, 0.05, t => ({ points, look }))                  de qué puntos pasa en cada momento. Sin look, la cabeza sigue el camino; con free, a medias (0 a 1)
//     W.keys([[0, W.rest], [0.4, puntos, 'easeInQuad'], …])      un camino que va cambiando de una postura a otra (las mismas vueltas: el mismo número de puntos)
//     W.slide(camino, s)                                          el trozo de camino que ocupa cuando la cola va por el píxel s
'use strict';
const c = require('./curvas'), s = require('./serpiente');
const RAD = Math.PI / 180, mix = (a, b, k) => a.map((v, j) => v + (b[j] - v) * k), sum = l => l.reduce((a, b) => a + b, 0);
const EASE = {
    linear: k => k, easeInQuad: k => k * k, easeOutQuad: k => k * (2 - k), easeInOutSine: k => (1 - Math.cos(Math.PI * k)) / 2, easeInCubic: k => k ** 3, easeOutCubic: k => 1 - (1 - k) ** 3,
    easeInOutCubic: k => k < 0.5 ? 4 * k ** 3 : 1 - (2 - 2 * k) ** 3 / 2, easeOutBack: k => 1 + 2.70158 * (k - 1) ** 3 + 1.70158 * (k - 1) ** 2,
};
module.exports = ({ name = 'seg', lens, rest, look }) => {
    const N = lens.length, names = [...s.names(name, N), 'head'], long = sum(lens);
    // Una línea fina, y cuánto se lleva andado en cada punto de ella
    const line = points => { const l = points.length > 2 ? c.spline(points, 12) : points, d = [0]; for (let i = 1; i < l.length; i++) d.push(d[i - 1] + c.far(c.less(l[i], l[i - 1]))); return { l, d }; };
    const spot = ({ l, d }, at) => {
        const end = d.length - 1;
        if (at <= 0 || at >= d[end]) { const [a, b, o, off] = at <= 0 ? [l[1], l[0], l[0], -at] : [l[end - 1], l[end], l[end], at - d[end]], v = c.one(c.less(b, a)); return o.map((x, j) => x + v[j] * off); } // más allá de las puntas, sigue recta
        let lo = 0, hi = end; while (hi - lo > 1) { const m = (lo + hi) >> 1; if (d[m] <= at) lo = m; else hi = m; }
        return mix(l[lo], l[hi], (at - d[lo]) / (d[hi] - d[lo] || 1));
    };
    // Los rumbos de cada tramo. Por la vertical se pasa sin dar la vuelta: se sigue subiendo más allá de 90
    const headings = (points, want, free = 0) => {
        const path = line(points), out = [];
        let p = spot(path, 0), done = 0, was = null;
        const base = p;
        lens.forEach((L, i) => {
            done += L;
            const d = c.one(c.less(spot(path, done), p)), flat = Math.hypot(d[0], d[2]), rise = Math.asin(Math.max(-1, Math.min(1, d[1]))) / RAD, side = flat < 0.02 && was ? was[1] : Math.atan2(d[0], -d[2]) / RAD;
            const ways = [[rise, side], [180 - rise, side + 180]].map(([r, a]) => was ? [r - 360 * Math.round((r - was[0]) / 360), a - 360 * Math.round((a - was[1]) / 360)] : [r, a]);
            const h = was ? ways.sort((a, b) => Math.hypot(a[0] - was[0], a[1] - was[1]) - Math.hypot(b[0] - was[0], b[1] - was[1]))[0] : ways[0];
            out.push(h); was = h; p = p.map((x, j) => x + d[j] * L);
        });
        out.push(want ? mix([want[0], want[1], want[2] || 0], [was[0], was[1] - 360 * Math.round((was[1] - want[1]) / 360), 0], free) : was.slice());
        return { base, out, end: p };
    };
    const still = headings(rest, look), from = still.base;
    return {
        names, rest, from, long, end: still.end,
        build: (m, parent, draw) => s.build(m, { name, parent, from, sign: -1, len: i => lens[i] || 0, rest: still.out.slice(0, N), draw }),
        headRest: () => s.angles(-1, still.out)[N], // lo que lleva girado la cabeza respecto al último tramo
        keys: list => t => {
            const i = Math.max(0, list.findIndex((k, n) => n === list.length - 1 || t < list[n + 1][0])), [t0, a] = list[i], n = list[i + 1];
            if (!n) return a;
            const k = EASE[n[2] || 'linear'](Math.max(0, Math.min(1, (t - t0) / (n[0] - t0))));
            return a.map((p, j) => mix(p, n[1][j], k));
        },
        slide: (points, at, n = 24) => { const path = line(points); return Array.from({ length: n }, (_, i) => spot(path, at + long * 1.15 * i / (n - 1))); },
        move(L, step, where) {
            const count = Math.round(L / step), base = [], turns = [];
            for (let i = 0; i <= count; i++) { const t = L * i / count, w = where(t), h = headings(w.points, w.look, w.free); base.push([Math.round(t * 1000) / 1000, c.less(h.base, from).map(v => Math.round(v * 100) / 100)]); turns.push([t, h.out]); }
            return c.slim({ body: { position: base }, ...s.poses(names, -1, still.out, turns) });
        },
    };
};
