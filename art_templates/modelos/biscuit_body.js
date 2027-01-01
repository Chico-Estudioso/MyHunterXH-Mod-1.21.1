// Biscuit: el tamaño de una niña, dos coletas con su lazo y el vestido con vuelo. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('biscuit_body', { build: KID, over: ['hat', 'jacket', 'sleeves'], speed: 0.25, scale: 0.9, lean: 3, swing: 22, toe: 3, heel: 2.3, stride: 32,
    stance: { head: [0, 0, 5], right_arm: [4, 0, 16], left_arm: [4, 0, -16], right_leg: [-2, 0, 1], left_leg: [2, 0, -1] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
pair('head', 'right_lazo', [4.2, 23.6, -0.6], [1, 3, 4], 'piel', { r: [0, 0, -14], o: [4.4, 25, 1], i: 0.1 });
pair('head', 'right_nudo', [4.6, 24.4, 0.6], [2, 2, 2], 'piel', { i: -0.1 });
cloth('right_coleta', 'head', [6.4, 25.2, 1.4], [3, 4, 2], [5, 5, 4], { turn: true, deep: 3, soft: 0.6 });
cloth('left_coleta', 'head', [-6.4, 25.2, 1.4], [3, 4, 2], [5, 5, 4], { turn: true, deep: 3, soft: 0.6 });
spike('right_flequillo', [1.9, 26.6, -3.9], 4, 4, [-178, 0, -14], { deep: 2 });
pair('right_arm', 'right_farol', [3.3, 15.4, -2.5], [4, 4, 5], 'piel', { i: 0.15 });
m.box('body', 'lazo', [-2.5, 17, -3], [5, 2, 1], 'piel');
m.box('body', 'cintura', [-4.5, 8.6, -2.5], [9, 2, 5], 'piel', { i: 0.1 });
D.faldon({ y: 9.2, alto: 5, vuelo: 8, ancho: 6, i: 0.15 });
pair('right_leg', 'right_zapato', [0, 0, -3], [4, 2, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
save();
