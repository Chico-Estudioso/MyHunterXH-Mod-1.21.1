// Ardion, quien enseña los Hatsus de Carmesí: frac granate, cuernos, bigote blanco, una mano de garras y el bastón. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('carmesi_maestro_body', { detail: 2, tex: [128, 128], speed: 0.24, scale: 1.02, lean: 2, swing: 18, stride: 30, toe: 4.3, heel: 2.9, hold: ['right_arm'],
    stance: { body: [0, 0, 0], head: [0, 0, 4], right_arm: [26, 0, 12], left_arm: [-4, 0, -8], right_leg: [-2, 0, 2], left_leg: [3, 0, -3] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.cuernos({ x: 2, y: 31, z: -3 });
// El pelo blanco, rizado por los lados y con un mechón arriba
m.box('head', 'pelo_atras', [-4.5, 24.6, 2], [9, 8, 3], 'piel');
m.box('head', 'pelo_alto', [-3, 31.6, -4], [6, 2, 7], 'piel');
D.rizos('pelo_rizo', [[-0.4, 33.4, -3, [3, 2, 3], 10], [0.6, 33.6, 0, [4, 2, 3], -8], [0, 27, 5.2, [6, 5, 1], 0]]);
D.rizos('right_pelo_rizo', [[4.7, 29.6, 0.6, [2, 3, 3], 0], [5, 27, 1.8, [3, 3, 3], 12], [4.9, 31, 2.6, [2, 3, 3], 0], [4.6, 24.8, 2.6, [3, 3, 3], -10], [3, 24.4, 4.6, [3, 3, 2], 0]]);
pair('head', 'right_oreja', [3.9, 26.4, -1.6], [1, 2, 2], 'piel');
pair('head', 'right_ceja', [0.9, 29.4, -4.9], [3, 1, 1], 'piel', { r: [0, 0, -8], o: [2.4, 29.9, -4.4], i: 0.05 });
pair('head', 'right_bigote', [0, 25.3, -5.2], [3, 1, 2], 'piel', { r: [0, 0, 6], o: [0, 25.8, -5], i: 0.15 });
pair('head', 'right_bigote_punta', [2.8, 25.8, -5], [2, 1, 1], 'piel', { r: [0, 0, 34], o: [2.8, 25.8, -4.6] });
m.box('head', 'perilla', [-1.5, 22.9, -4.9], [3, 2, 2], 'piel', { i: 0.05 });
// El frac: abierto sobre el chaleco, con sus dos faldones
m.box('body', 'cuello', [-3, 22.8, -2.6], [6, 2, 5], 'piel', { i: 0.15 });
pair('body', 'right_frac', [2.6, 13, -2.9], [2, 11, 1], 'piel', { r: [0, 0, 3], o: [3.6, 24, -2.4] });
D.solapas({ alto: 7, ancho: 2, gira: 16, x: 1.6 });
m.box('body', 'chaleco_pico', [-2.5, 10.6, -2.8], [5, 2, 1], 'piel', { i: -0.1 });
m.box('body', 'panuelo', [-1.5, 19, -3.6], [3, 4, 1], 'piel', { i: 0.1 });
m.box('body', 'broche', [-0.5, 21.4, -4.2], [1, 1, 1], 'piel', { i: 0.3 });
pair('body', 'right_cadera', [3.1, 9.6, -2], [1, 4, 4], 'piel', { r: [0, 0, 6], o: [4, 13, 0], i: 0.25 });
D.cola({ largo: [5, 4, 3], ancho: [5, 4, 3] });
D.aro('right_arm', 'puno', 13.4, 1, { i: 0.4 });
// La garra, sobre el pomo; en la otra, un guante blanco
D.mano('right_arm', { abierta: 12, largo: 2, palma: [4, 2, 4], y: 13.2 });
for (const [n, x] of [[1, 4.4], [2, 5.5], [3, 6.5], [4, 7.6]]) m.box('right_arm', 'garra_' + n, [x - 0.5, 8, -1], [1, 2, 1], 'piel', { i: -0.15 });
D.aro('left_arm', 'guante', 12, 2, { solo: true, i: 0.15 });
// El bastón, derecho y apoyado en el suelo
D.empuna('right_arm', [['baston', [-0.5, -11.4, -0.5], [1, 10, 1], { i: 0.1 }], ['baston_pomo', [-1, -1.6, -1], [2, 2, 2], { i: 0.1 }], ['baston_aro', [-1, -2.6, -1], [2, 1, 2], { i: -0.15 }], ['baston_pie', [-0.5, -12, -0.5], [1, 1, 1], { i: 0.25 }]], { derecho: true, y: 11, z: -0.6 });
D.aro('right_leg', 'bajo', 2.6, 2, { i: 0.3 });
D.bota({ alto: 2, empeine: 2, ancho: 4, x: 0 });
save();
