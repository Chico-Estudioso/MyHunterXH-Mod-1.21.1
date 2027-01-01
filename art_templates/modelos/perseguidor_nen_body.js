// Denkonito, el que te persigue: el pelo hecho de relámpagos, un ojo de cada color, descalzo y con falda de tiras de cuero. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('perseguidor_nen_body', { detail: 2, tex: [128, 128], speed: 0.32, scale: 0.98, lean: 9, swing: 40, stride: 42, toe: 3.6, heel: 2.2,
    stance: { body: [0, 0, 0], head: [0, 0, 0], right_arm: [0, 0, 22], left_arm: [0, 0, -22], right_leg: [-3, 0, 6], left_leg: [3, 0, -6] } }), { m, pair, save } = K, D = require('./detalles')(K);
D.casco({ alto: 2, frente: 1, lados: 4, atras: 7, sien: 4 });
D.rayo('rayo_a', [-1.4, 33, -1.8], [-4, 0, -12]);
D.rayo('rayo_b', [1.2, 33, 1.8], [22, 0, 14], { lado: -1 });
D.rayo('right_rayo_c', [3.6, 32.6, -1.2], [0, 0, -38], { chico: true });
D.rayo('right_rayo_d', [4.2, 29.4, 0.8], [0, 0, -66], { chico: true });
D.rayo('right_rayo_e', [2.2, 30.6, 4], [66, 0, -16], { chico: true });
D.rizos('oro', [[-2.7, 32.6, -3.4, [4, 3, 3], 10], [2.6, 32.7, -3.3, [4, 3, 3], -8], [0, 33.3, 0.4, [7, 2, 5], 0], [-4.7, 31, 0.6, [2, 3, 4], 0], [4.7, 31, 0.6, [2, 3, 4], 0]]);
m.box('head', 'frente_rayo', [-1.4, 28.9, -5.4], [3, 3, 1], 'piel', { i: -0.1 });
pair('head', 'right_mecha', [3.3, 28, -4.9], [2, 3, 2], 'piel');
D.cinturon({ y: 11.6, alto: 3, hebilla: false, i: 0.45 });
m.box('body', 'hebilla_rayo', [-2, 10.8, -3.7], [4, 5, 1], 'piel');
D.falda({ y: 12.4, largo: [2, 4], abre: 20, abre_lado: 18, vuelo: 3, pega: 0.6, cadera: false, soft: 0.4 });
m.box('body', 'pantalon', [-4.5, 9, -2.5], [9, 3, 5], 'piel');
D.aro('right_leg', 'pernera', 7, 4, { i: 0.35 });
pair('right_leg', 'right_pie', [-0.2, 0, -3.6], [4, 2, 3], 'piel', { o: [2, 0, 0], i: 0.05 });
save();
