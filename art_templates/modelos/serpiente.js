// Un cuerpo largo que se mueve por donde uno dice. En vez de doblar cada junta a ojo, se da el rumbo de cada tramo —cuánto sube y hacia qué lado va,
// contado desde el suelo, no desde el tramo anterior— y de ahí salen los giros. Vale para una serpiente, un cuello o un tentáculo.
//
//     const s = require('./serpiente');
//     s.build(m, { name: 'tail', parent: 'body', from: [0, 16, 4], sign: 1, len: 6, rest: [[-50, 0], [-12, 75], …] })
//     s.poses(names, 1, rest, [[0, rumbos], [0.3, rumbos, 'easeInQuad'], …])      ← de una postura a otra
//     s.flow(names, 1, rest, 1.2, t => rumbos, { turns: 1 })                       ← algo que no para, y casa al repetirse
//
// sign: hacia dónde crece, 1 hacia atrás (una cola) y -1 hacia delante (un cuello). Un rumbo es [subida, lado]: +subida, hacia arriba; +lado, a su
// derecha; 180 de lado, media vuelta. Entre un tramo y el siguiente no puede haber más de 90 grados.
'use strict';
const { round } = require('./taller');
const RAD = Math.PI / 180;

const matrix = r => {
    const [a, b, c] = r.map(v => v * RAD), [sa, ca, sb, cb, sc, cc] = [Math.sin(a), Math.cos(a), Math.sin(b), Math.cos(b), Math.sin(c), Math.cos(c)];
    return [[cc * cb, cc * sb * sa - sc * ca, cc * sb * ca + sc * sa], [sc * cb, sc * sb * sa + cc * ca, sc * sb * ca - cc * sa], [-sb, cb * sa, cb * ca]];
};
const under = (A, B) => [0, 1, 2].map(i => [0, 1, 2].map(j => A[0][i] * B[0][j] + A[1][i] * B[1][j] + A[2][i] * B[2][j])); // A al revés, por B
const euler = M => [Math.atan2(M[2][1], M[2][2]), Math.asin(Math.max(-1, Math.min(1, -M[2][0]))), Math.atan2(M[1][0], M[0][0])].map(v => v / RAD);

// Los giros de cada tramo, a partir de los rumbos. base: lo que ya va girado el hueso del que cuelga. Un rumbo puede llevar un tercer número: lo que se ladea.
const angles = (sign, headings, base = [0, 0, 0]) => {
    let up = matrix(base);
    return headings.map(([rise, side, roll = 0]) => {
        const M = matrix([-sign * rise, sign * side, 0]), R = matrix([0, 0, roll]), full = M.map(r => [0, 1, 2].map(k => r[0] * R[0][k] + r[1] * R[1][k] + r[2] * R[2][k]));
        const out = euler(under(up, full));
        up = full;
        return out;
    });
};

const names = (name, n) => Array.from({ length: n }, (_, i) => `${name}_${i + 1}`);
const less = (a, b) => a.map((v, k) => round(v - b[k], 2));

// Hace los huesos, derechos y con su postura de descanso. draw(i, hueso, desde, largo) pone las piezas de cada tramo. Devuelve dónde acaba.
const build = (m, { name, parent, from, sign, len, rest, draw }) => {
    const turn = angles(sign, rest);
    let at = from.slice(), up = parent;
    rest.forEach((_, i) => {
        const bone = `${name}_${i + 1}`, L = typeof len === 'function' ? len(i) : len;
        m.bone(bone, up, at.slice(), turn[i].map(v => round(v, 3)));
        draw(i, bone, at.slice(), L);
        at = [at[0], at[1], at[2] + sign * L];
        up = bone;
    });
    return { end: at, last: up };
};

// Un mismo giro se puede escribir de varias maneras (355 y -5 son el mismo), y al pasar de una a otra el hueso da una vuelta entera que nadie ha pedido.
// Esto mira cuánto separa una postura de la siguiente y cuánto recorre el hueso; si recorre de más, escribe el giro de la manera más cercana y, si no basta,
// pone momentos en medio por el camino corto. Las pistas que ya van bien no se tocan.
const apart = (A, B) => Math.acos(Math.max(-1, Math.min(1, (A.reduce((n, r, i) => n + r[0] * B[i][0] + r[1] * B[i][1] + r[2] * B[i][2], 0) - 1) / 2))) / RAD;
const road = (p, q) => {
    let n = 0, was = matrix(p);
    for (let i = 1; i <= 16; i++) { const now = matrix(p.map((v, j) => v + (q[j] - v) * i / 16)); n += apart(was, now); was = now; }
    return n;
};
const lost = (p, q, more = 30) => road(p, q) > apart(matrix(p), matrix(q)) + more;
const nearest = (r, was) => {
    const near = v => v.map((x, j) => x - 360 * Math.round((x - was[j]) / 360)), a = near(r), b = near([r[0] + 180, 180 - r[1], r[2] + 180]);
    return road(was, b) < road(was, a) - 1 ? b : a;
};
const between = (A, B, k) => { // parte del camino corto de A a B
    const D = under(A, B), w = apart(A, B) * RAD;
    if (w < 1e-4) return A;
    const u = [D[2][1] - D[1][2], D[0][2] - D[2][0], D[1][0] - D[0][1]], n = Math.hypot(...u) || 1, [x, y, z] = u.map(v => v / n), c = Math.cos(w * k), s = Math.sin(w * k), d = 1 - c;
    const R = [[c + x * x * d, x * y * d - z * s, x * z * d + y * s], [y * x * d + z * s, c + y * y * d, y * z * d - x * s], [z * x * d - y * s, z * y * d + x * s, c + z * z * d]];
    return A.map(r => [0, 1, 2].map(j => r[0] * R[0][j] + r[1] * R[1][j] + r[2] * R[2][j]));
};
const CURVES = {
    linear: k => k, easeInQuad: k => k * k, easeOutQuad: k => k * (2 - k), easeInOutSine: k => (1 - Math.cos(Math.PI * k)) / 2, easeInOutQuad: k => k < 0.5 ? 2 * k * k : 1 - 2 * (1 - k) ** 2,
    easeInCubic: k => k ** 3, easeOutCubic: k => 1 - (1 - k) ** 3, easeOutBack: k => 1 + 2.70158 * (k - 1) ** 3 + 1.70158 * (k - 1) ** 2,
};
const steady = (rotation, still, start = still) => {
    const full = rotation.map(([t, r, e]) => [t, r.map((v, j) => v + still[j]), e]), first = full[0][1], last = full[full.length - 1][1], off = v => v.some((x, j) => Math.abs(x - still[j]) > 190);
    if (!off(first) && !off(last) && !full.some((k, i) => i && lost(full[i - 1][1], k[1]))) return rotation;
    const out = [];
    let was = start;
    full.forEach(([t, r, e], i) => {
        const to = nearest(r, was);
        if (i && lost(was, to)) {
            const curve = CURVES[e || 'linear'], A = matrix(was), B = matrix(to), n = Math.ceil(apart(A, B) / 12) + 1, t0 = full[i - 1][0];
            if (!curve) throw new Error(`serpiente: falta la curva ${e}`);
            for (let k = 1; k < n; k++) { was = nearest(euler(between(A, B, curve(k / n))), was); out.push([t0 + (t - t0) * k / n, was]); }
            was = nearest(r, was);
            out.push([t, was]);
        } else out.push([t, was = to, e]);
    });
    // Si acaba como empezó pero escrito de otra manera, el último momento lleva dos valores, el de llegada y el de salida: a la vista son lo mismo, y lo que
    // venga después sale del bueno. Un momento así no admite curva: la que tuviera se reparte antes, en momentos.
    if (apart(matrix(first), matrix(last)) < 1 && out[0][1].some((v, j) => Math.abs(v - was[j]) > 90)) {
        const [t, r, e] = out.pop(), [t0, from] = out[out.length - 1];
        for (let k = 1; e && k < 6; k++) out.push([t0 + (t - t0) * k / 6, from.map((v, j) => v + (r[j] - v) * CURVES[e](k / 6))]);
        out.push([t, r], [t, out[0][1]]);
    }
    return out.map(([t, r, e]) => [round(t, 3), less(r, still), e]);
};

// Lo mismo para una pista suelta, la de un brazo que se lleva a un sitio. Solo toca la que da una vuelta de más, y empieza y acaba escrita como estaba: lo de antes y lo de después ya casan con eso
const unspun = track => {
    if (track[0][1].some(v => Math.abs(v) > 340)) track = track.map(([t, r, e]) => [t, r.map((v, j) => v - 360 * Math.round(track[0][1][j] / 360)), e]); // empieza una vuelta más allá: se cuenta desde la de siempre
    if (!track.some((k, i) => i && k[0] - track[i - 1][0] > 0.002 && lost(track[i - 1][1], k[1], 60))) return track; // 60, como giros.py
    const out = steady(track, [0, 0, 0], track[0][1]), [t, end] = track[track.length - 1];
    if (out[out.length - 1][1].some((v, j) => Math.abs(v - end[j]) > 90)) out.push([t, end]);
    return out;
};

const poses = (list, sign, rest, keys, base = () => [0, 0, 0]) => {
    const still = angles(sign, rest), out = Object.fromEntries(list.map(b => [b, { rotation: [] }]));
    for (const [t, headings, curve] of keys) angles(sign, headings, base(t)).forEach((r, i) => out[list[i]].rotation.push([round(t, 3), less(r, still[i]), curve]));
    list.forEach((b, i) => { if (still[i]) out[b].rotation = steady(out[b].rotation, still[i]); });
    return out;
};

const flow = (list, sign, rest, length, at, { turns = 1, base = () => [0, 0, 0], each = 12 } = {}) => {
    const n = each * turns;
    return poses(list, sign, rest, Array.from({ length: n + 1 }, (_, i) => [length * i / n, at(length * (i % n) / n)]), t => base(t >= length ? 0 : t));
};

// De unos rumbos a otros: k = 0, los primeros; 1, los segundos.
const mix = (a, b, k) => a.map((v, i) => v.map((x, j) => x + ((b[i][j] || 0) - x) * k));

module.exports = { build, poses, flow, mix, names, angles, matrix, under, euler, unspun };
