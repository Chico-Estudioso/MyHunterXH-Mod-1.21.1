// Silva Zoldyck: ancho de hombros, la melena de plata hasta la cintura, la túnica sin mangas con su faja y las uñas como garras. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('silva_body', { tex: [128, 128], build: { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] }, over: ['hat'], speed: 0.25, scale: 1.1, lean: 3, swing: 20, toe: 3, heel: 2.3,
    stance: { head: [3, 0, 0], right_arm: [4, 0, 10], left_arm: [-2, 0, -10], right_leg: [-5, 0, 4], left_leg: [6, 0, -4] } }), { m, pair, cloth, spike, save } = K;
m.box('head', 'coronilla', [-4.5, 31.4, -4.4], [9, 1, 9], 'piel', { i: 0.1 });
m.box('head', 'coronilla_2', [-3.5, 32.2, -3], [7, 1, 7], 'piel', { i: 0.1 });
spike('right_frente', [2.9, 32.2, -4.3], 6, 3, [-184, 0, 6], { deep: 2 });
spike('right_pelo_1', [3.4, 30.4, 2.6], 4, 4, [58, 0, -66]);
cloth('melena', 'head', [0, 30, 4.8], [10, 11, 10, 7], [6, 6, 6, 5], { deep: 2, soft: 0.6 });
cloth('right_mechon', 'head', [4.7, 30, -1.6], [5, 4, 3], [6, 5, 4], { turn: true, deep: 2, soft: 0.55 });
cloth('left_mechon', 'head', [-4.7, 30, -1.6], [5, 4, 3], [6, 5, 4], { turn: true, deep: 2, soft: 0.55 });
pair('body', 'right_hombro', [3.6, 21.6, -3], [3, 3, 6], 'piel', { r: [0, 0, -12], o: [4, 23, 0] });
m.box('body', 'faja', [-5.5, 13, -3], [11, 3, 6], 'piel', { i: 0.05 });
cloth('faja_cabo', 'body', [2.6, 14, -3.2], [3, 3], [5, 4], { deep: 2 });
cloth('delante', 'body', [0, 13, -3], 9, [5, 3]);
cloth('detras', 'body', [0, 13, 2.7], 9, [5, 3]);
pair('right_arm', 'right_venda', [4.6, 14, -3], [6, 3, 6], 'piel', { i: 0.02 });
for (const k of [0, 1, 2]) pair('right_arm', `right_una_${k + 1}`, [5.2 + k * 1.5, 10.2, -2.8], [1, 3, 1], 'piel', { r: [16, 0, 0], o: [5.7 + k * 1.5, 12.6, -2.2], i: -0.12 });
pair('right_leg', 'right_bota', [0, 0, -3], [4, 4, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
save();
