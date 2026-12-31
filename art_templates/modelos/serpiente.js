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

const poses = (list, sign, rest, keys, base = () => [0, 0, 0]) => {
    const still = angles(sign, rest), out = Object.fromEntries(list.map(b => [b, { rotation: [] }]));
    for (const [t, headings, curve] of keys) angles(sign, headings, base(t)).forEach((r, i) => out[list[i]].rotation.push([round(t, 3), less(r, still[i]), curve]));
    return out;
};

const flow = (list, sign, rest, length, at, { turns = 1, base = () => [0, 0, 0], each = 12 } = {}) => {
    const n = each * turns;
    return poses(list, sign, rest, Array.from({ length: n + 1 }, (_, i) => [length * i / n, at(length * (i % n) / n)]), t => base(t >= length ? 0 : t));
};

// De unos rumbos a otros: k = 0, los primeros; 1, los segundos.
const mix = (a, b, k) => a.map((v, i) => v.map((x, j) => x + ((b[i][j] || 0) - x) * k));

module.exports = { build, poses, flow, mix, names, angles, matrix, under, euler };
