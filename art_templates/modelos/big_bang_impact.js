// El Big Bang antes de serlo: una estrella que se forja encima del puño. En el centro, el corazón, casi blanco; alrededor, una corteza partida por donde se escapa la luz; y tres anillos de piezas sueltas,
// uno por cada tercio de la carga, cada uno en su plano. Debajo, el puño, liso y pequeño, con sus tapas de aura. Las piezas llevan el pivote en su centro: el código las trae de una en una, las hace girar y las aprieta.
'use strict';
const { Model } = require('./taller'), losas = require('./losas');
const m = new Model('big_bang_impact', [256, 256]), slab = losas(m, [0, 8, 0], 'light'), star = losas(m, [0, 48, 0], 'light');
m.bone('root', null, [0, 0, 0]);

// ── El puño: los nudillos miran a -z ─
slab('fist', [0, 0, 0], [0, 0, 0], [[0, 0, 0.6], [7, 7, 6], null, { mat: 'core', glow: 1 }],
    ...[-3, -1, 1, 3].map((x, i) => [[x, 0.4, -3], [2, [6, 7, 7, 6][i], 3], null, { shade: i % 2 ? 0.05 : 0.14 }]), [[-4.4, -1.4, -2.2], [2, 3, 5], [0, -18, 0], { shade: 0.1 }], [[0, 0, 4.6], [8, 8, 2], null, { shade: 0.2 }], [[0, 0, 6.4], [6, 6, 2], null, { shade: -0.05 }]);
[[0, 6, 0, 0], [6, 0, 0, 90], [0, -6, 0, 180], [-6, 0, 0, 270]].forEach(([x, y, z, r], i) => slab('shell_' + (i + 1), [x, y, z], [0, 0, -r], [[0, 0, 0], [7, 1, 9], null, { shade: 0.1 }], [[0, 1, 1], [4, 1, 5], null, { shade: 0.2 }]));

// ── El corazón: tres cubos cruzados, que hacen una bola de picos cortos ─
star('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [13, 13, 13], null, { mat: 'core', glow: 1 }], [[0, 0, 0], [12, 12, 12], [45, 0, 45], { mat: 'core', glow: 1 }], [[0, 0, 0], [12, 12, 12], [0, 45, 45], { mat: 'core', glow: 1 }]);

// ── La corteza: un casquete en cada esquina y una placa en cada cara, con la luz saliendo entre medias ─
let k = 0;
for (const x of [-1, 1]) for (const y of [-1, 1]) for (const z of [-1, 1]) star('crust_' + ++k, [x * 7.6, y * 7.6, z * 7.6], [0, 0, 0], [[0, 0, 0], [6, 6, 6], null, { shade: -0.08 }], [[x * 2.4, y * 2.4, z * 2.4], [3, 3, 3], null, { shade: 0.16 }]);
[[1, 0, 0], [-1, 0, 0], [0, 1, 0], [0, -1, 0], [0, 0, 1], [0, 0, -1]].forEach((n, i) => star('plate_' + (i + 1), n.map(v => v * 11.4), [0, 0, 0], [[0, 0, 0], n.map(v => v ? 2 : 6), null, { shade: 0.06 }], [n.map(v => v * 1.8), n.map(v => v ? 3 : 2), null, { shade: 0.24 }]));

// ── Los anillos ─
const rad = Math.PI / 180, mul = (a, b) => a.map((r, i) => b[0].map((_, j) => r.reduce((t, v, n) => t + v * b[n][j], 0)));
const X = a => [[1, 0, 0], [0, Math.cos(a), -Math.sin(a)], [0, Math.sin(a), Math.cos(a)]], Y = a => [[Math.cos(a), 0, Math.sin(a)], [0, 1, 0], [-Math.sin(a), 0, Math.cos(a)]], Z = a => [[Math.cos(a), -Math.sin(a), 0], [Math.sin(a), Math.cos(a), 0], [0, 0, 1]];
const euler = r => [Math.atan2(r[2][1], r[2][2]), Math.asin(Math.max(-1, Math.min(1, -r[2][0]))), Math.atan2(r[1][0], r[0][0])].map(v => +(v / rad).toFixed(3));
// Radio, piezas y plano de cada uno: el tercero es el que se ve de lejos, con dientes hacia fuera.
[['a', 21, 8, mul(Z(-14 * rad), X(62 * rad))], ['b', 29, 10, mul(Z(52 * rad), X(48 * rad))], ['c', 38, 12, mul(Y(-20 * rad), X(18 * rad))]].forEach(([id, r, many, plane], n) => {
    for (let i = 0; i < many; i++) {
        const turn = i * 360 / many, a = turn * rad, at = mul(plane, [[Math.sin(a) * r], [Math.cos(a) * r], [0]]).map(v => +v[0].toFixed(3)), long = Math.floor(2 * Math.PI * r / many * 0.88), tooth = i % 2 === 0, deep = 3 + n;
        // Dos losas con una línea de luz entre medias, que da la vuelta entera.
        star(`ring_${id}_${i + 1}`, at, euler(mul(plane, Z(-a))), [[0, 0, 0], [long, 2, deep], null, { mat: 'core', glow: 1 }], [[0, 1.75, 0], [long, 2, deep + 1], null, { shade: 0.12 }], [[0, -1.75, 0], [long - 2, 2, deep + 1], null, { shade: -0.06 }],
            ...(tooth ? [[[0, 4 + n * 0.5, 0], [3, 3 + n, 2], null, { shade: 0.26 }], [[0, 3, 0], [long - 6, 1, deep - 1], null, { shade: 0.2 }]] : []));
    }
});
m.pack([/./]);
m.save(process.argv[2]);
