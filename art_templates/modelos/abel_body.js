// Mateo: los dados tatuados, un brazo gris cosido al hombro y el otro enorme, con las uñas verdes. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('abel_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [9, 12, 4], arm: [3, 12, 3] }, speed: 0.25, scale: 1.02, lean: 4, swing: 18, stride: 33, toe: 3.6, heel: 2.3, zurdo: true,
    stance: { body: [0, -4, 0], head: [-2, 6, 0], right_arm: [-2, 0, 8], left_arm: [8, 0, -12], right_leg: [-3, 0, 5], left_leg: [3, 0, -5] } }), { m, pair, save } = K, D = require('./detalles')(K);
D.casco({ alto: 2, frente: 1, lados: 3, atras: 6, sien: 3 });
D.rizos('onda', [[-2.4, 33.6, -2.8, [4, 3, 3], 12], [1.6, 34, -2.8, [4, 3, 3], -10], [-0.4, 34.2, 1, [6, 2, 4], 8], [-2.8, 31.4, -5, [3, 3, 2], 0], [0.2, 31.8, -5.2, [3, 2, 2], 0], [2.9, 31.2, -5, [2, 3, 2], 0], [-1.3, 30.4, -5.1, [1, 3, 1], 0]]);
D.rizos('right_onda', [[4.8, 32.2, -2, [2, 3, 4], 8], [4.9, 31.8, 2, [2, 4, 4], -8], [2.6, 29, 4.8, [4, 4, 2], 0]]);
pair('head', 'right_oreja', [3.9, 26, -1.6], [1, 2, 2], 'piel');
pair('head', 'right_ceja', [0.9, 28.8, -4.7], [3, 1, 1], 'piel', { r: [0, 0, 14], o: [2.4, 29.3, -4.2], i: -0.1 });
// El pecho y la ropa, que es bien poca
m.box('body', 'pecho', [-4.5, 18.4, -2.7], [9, 5, 1], 'piel', { i: 0.05 });
m.box('body', 'cinturilla', [-4.5, 11.8, -2], [9, 2, 4], 'piel', { i: 0.25 });
D.aro('right_leg', 'calzon', 7.6, 5, { i: 0.3 });
pair('right_leg', 'right_pie', [0, 0, -3.5], [4, 2, 3], 'piel', { o: [2, 0, 0], i: 0.05 });
// El brazo gris, con sus puntos en el hombro
m.box('right_arm', 'right_costura', [4.3, 20.4, -2], [4, 4, 4], 'piel', { i: 0.12 });
D.mano('right_arm', { abierta: 10, largo: 3, palma: [3, 2, 3], y: 13, lejos: 6 });
// El otro
m.box('left_arm', 'bruto_hombro', [-11.3, 18.6, -3.5], [7, 6, 7], 'piel', { r: [0, 0, 5], o: [-4.5, 24, 0], i: 0.1 });
m.box('left_arm', 'bruto_brazo', [-10.5, 14.4, -3], [5, 5, 6], 'piel', { i: 0.15 });
m.box('left_arm', 'bruto_ante', [-11.4, 9.6, -3.5], [6, 6, 7], 'piel', { i: 0.05 });
m.box('left_arm', 'bruto_muneca', [-10.7, 8.6, -2.5], [5, 2, 5], 'piel', { i: 0.05 });
D.mano('left_arm', { abierta: 16, largo: 4, palma: [6, 3, 4], y: 9, lejos: 8.2, paso: 1.6, gordo: 0.25, dobla: 26 });
save();
