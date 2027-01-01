// Luna Fall: sentada en una luna que flota, con un cuerno, medio halo y el vestido al viento. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('dalia_body', { detail: 2, tex: [256, 128], build: S.SLIM, speed: 0.24, scale: 1, lean: 3, flota: 3.4,
    stance: { body: [-2, 6, 2], head: [0, -8, 4], right_arm: [6, 0, 26], left_arm: [48, 24, 0], right_leg: [4, 0, -3], left_leg: [-3, 0, 4] },
    moves: ({ wave }) => { for (const a of Object.values(K.m.animations)) { const L = a.length, t = Math.max(1, Math.round(L / 4)); a.bones.luna = { rotation: wave(L, [0, 3, 1.6], { turns: t }) }; a.bones.halo = { position: wave(L, [0, 0.35, 0], { turns: t, phase: 0.3 }), rotation: wave(L, [3, 0, 4], { turns: t, phase: 0.1 }) }; } return {}; } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// Sentada: las espinillas cuelgan de las rodillas, y los muslos van con el cuerpo
for (const [s, k] of [['right', 1], ['left', -1]]) { m.bones.find(b => b.name === s + '_leg').pivot = [1.9 * k, 12, -6.5]; m.cubes.find(c => c.name === s + '_leg').from = [k > 0 ? 0 : -4, 0, -8.5]; }
// La luna: un arco de piezas, gorda por abajo y afilada en las dos puntas
m.bone('luna', 'root', [0, 22, 1]);
const N = 17, R = 17, C = [0, 22.4, 1];
for (let i = 0; i < N; i++) {
    const u = i / (N - 1), a = (76 + 246 * u) * Math.PI / 180, gordo = Math.max(1, Math.round(6.6 * Math.pow(Math.sin(Math.PI * (0.04 + 0.92 * u)), 0.8))), r = R - gordo / 2, c = [C[0] - Math.cos(a) * r, C[1] + Math.sin(a) * r, C[2]].map(v => Math.round(v * 100) / 100), largo = gordo > 2 ? 6 : 5, hondo = gordo > 4 ? 4 : gordo > 2 ? 3 : gordo;
    m.box('luna', `luna_${i + 1}`, [c[0] - gordo / 2, c[1] - largo / 2, c[2] - hondo / 2], [gordo, largo, hondo], 'piel', { r: [0, 0, Math.round(-a * 180 / Math.PI * 10) / 10], o: c, i: i % 2 ? 0.06 : 0 });
}
// El pelo, larguísimo, con las puntas claras
D.casco({ alto: 1, frente: 0, lados: 3, atras: 8, sien: 4 });
m.box('head', 'raya_a', [0.3, 29.6, -5], [4, 4, 1], 'piel', { r: [0, 0, 14], o: [0.3, 33, -4.5], i: 0.04 });
m.box('head', 'raya_b', [-4.3, 29.6, -5], [4, 4, 1], 'piel', { r: [0, 0, -14], o: [-0.3, 33, -4.5], i: 0.02 });
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_mechon', 'head', [4.5 * k, 30.6, -2.8], [2, 2, 2], [5, 5, 3], { turn: true, deep: 1, tilt: [0, 0, 5 * k], soft: 0.4, wind: 8, hit: false });
cloth('melena', 'head', [0, 27.6, 4.4], [9, 10, 9, 6], [5, 5, 4, 3], { deep: 2, tilt: [-9, 0, -6], soft: 0.5, wind: 12, hit: false });
cloth('mecha', 'head', [-4, 26.6, 3.4], [3, 3, 2], [5, 5, 4], { deep: 2, tilt: [-10, 0, -34], soft: 0.45, wind: 16, hit: false });
// Un cuerno, solo a un lado, y medio halo al otro
for (const [n, at, size, r] of [[1, [2, 31.4, -2.6], [3, 3, 3], -8], [2, [3, 33.8, -2.4], [2, 3, 2], -14], [3, [3.6, 36.2, -2.2], [2, 3, 2], 4], [4, [3.3, 38.8, -1.9], [1, 3, 1], 22]]) m.box('head', 'cuerno_' + n, at, size, 'piel', { r: [0, n * 12, r], o: at.map((v, j) => v + size[j] / 2), i: 0.1 - n * 0.03 });
m.bone('halo', 'head', [-3.6, 36, 0]);
for (let i = 0; i < 9; i++) { const a = (205 + i * 31) * Math.PI / 180, c = [-3.4 + Math.cos(a) * 4.4, 36 + Math.cos(a) * -1.1, Math.sin(a) * 4.4].map(v => Math.round(v * 100) / 100); m.box('halo', `halo_${i + 1}`, [c[0] - 0.5, c[1] - 0.5, c[2] - 1.5], [1, 1, 3], 'piel', { r: [0, Math.round(-a * 180 / Math.PI), -14], o: c, i: i % 8 ? -0.2 : 0.1 }); }
// El vestido: cae de los hombros, tapa el regazo y se va por detrás
m.box('body', 'vestido', [-4, 12, -2], [8, 9, 4], 'piel', { i: 0.3 });
m.box('body', 'escote', [-4.5, 18.8, -2.7], [9, 3, 5], 'piel', { r: [0, 0, 5], o: [0, 20, 0], i: 0.25 });
pair('right_arm', 'right_caida', [3.7, 17.4, -2.5], [4, 4, 5], 'piel', { i: 0.1 });
m.box('body', 'broche', [-1.5, 18.6, -3.8], [3, 3, 1], 'piel');
pair('body', 'right_muslo', [0, 10.4, -8.6], [4, 3, 8], 'piel', { i: 0.1 });
m.box('body', 'regazo', [-5, 10.6, -8.4], [10, 3, 10], 'piel', { i: 0.3 });
cloth('caida', 'body', [0, 12.6, -9], [10, 11], [3, 2], { tilt: [8, 0, 0], soft: 0.4, wind: 6, hit: false });
for (const [s, k, l] of [['right', 1, [5, 4, 4]], ['left', -1, [4, 3, 2]]]) cloth(s + '_vuelo', 'body', [5.2 * k, 13, -3.4], [10, 11, 11].slice(0, l.length), l, { turn: true, tilt: [0, 0, (k > 0 ? 22 : 12) * k], soft: 0.45, wind: 9, hit: false });
cloth('cola', 'body', [1, 13.4, 2.8], [10, 12, 14, 14], [4, 4, 4, 3], { tilt: [-16, 0, 6], soft: 0.5, wind: 12, hit: false });
pair('right_leg', 'right_pie', [0.4, -0.2, -9.6], [3, 2, 2], 'piel', { o: [2, 1, -8], r: [-24, 0, 0], i: 0.05 });
save();
