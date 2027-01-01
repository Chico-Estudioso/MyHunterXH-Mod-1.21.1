// Ínfernal: vive dentro de un horno. Medio cuerpo se le ha hecho piedra con lava en las juntas; los puños, carbón. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('infernal_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] }, speed: 0.25, scale: 1.05, lean: 5, swing: 24, stride: 34, toe: 4.4, heel: 2.9,
    stance: { body: [-2, 0, 0], head: [0, 0, 0], right_arm: [6, 0, 16], left_arm: [6, 0, -16], right_leg: [-3, 0, 5], left_leg: [3, 0, -5] } }), { m, pair, spike, save } = K, D = require('./detalles')(K);
// Media cabeza con pelo…
m.box('head', 'pelo_alto', [0.2, 31.3, -4.7], [5, 2, 9], 'piel');
m.box('head', 'pelo_lado', [3.8, 28, -3], [1, 5, 7], 'piel', { i: 0.1 });
m.box('head', 'pelo_atras', [0, 25.5, 3.7], [5, 7, 1], 'piel', { i: 0.1 });
D.rizos('pelo_rizo', [[4, 33, -3.4, [3, 2, 3], 20], [1.6, 33.6, -3.6, [3, 2, 3], -10], [2.6, 33.8, 0, [4, 2, 3], 14], [3.4, 33, 3, [3, 3, 3], -16], [4.9, 30.6, -3, [2, 3, 3], 0], [5, 30, 1.6, [2, 4, 4], 0], [2, 31.4, -5, [3, 2, 1], 0]]);
m.box('head', 'oreja', [3.9, 26.6, -1.6], [1, 2, 2], 'piel');
// …y la otra media ardiendo
m.box('head', 'roca_sien', [-4.6, 25.5, -3], [1, 6, 6], 'piel');
for (const [n, at, w, l] of [['fuego_a', [-2.6, 32, -2.6], [4, 3, 2], [2, 2, 3]], ['fuego_b', [-0.6, 32, 0.6], [4, 4, 2], [3, 3, 3]], ['fuego_c', [-3.4, 31.6, 1.6], [4, 3, 1], [3, 3, 2]], ['fuego_d', [-4.9, 29.6, -0.6], [2, 2, 1], [3, 3, 2]], ['fuego_e', [-1.4, 31, 3.8], [5, 3, 2], [2, 3, 2]]]) D.llama(n, 'head', at, w, l);
// Las placas de piedra, encima del cuerpo
pair('body', 'right_pecho', [0.3, 18.6, -3.3], [4, 4, 1], 'piel', { i: 0.15 });
pair('body', 'right_costado', [2.7, 13.2, -3], [2, 4, 1], 'piel', { i: 0.1 });
m.box('body', 'vientre', [-1.5, 13.4, -3.1], [3, 4, 1], 'piel');
pair('body', 'right_omoplato', [0.6, 18, 2.2], [4, 4, 1], 'piel', { i: 0.15 });
pair('right_arm', 'right_hombro', [4.7, 20, -3], [6, 5, 6], 'piel', { r: [0, 0, -7], o: [5, 24, 0] });
pair('right_arm', 'right_antebrazo', [4.8, 14.6, -2.9], [6, 3, 5], 'piel', { i: -0.1 });
pair('right_arm', 'right_puno', [4.6, 10.4, -3], [6, 5, 6], 'piel', { i: 0.1 });
pair('right_arm', 'right_nudillos', [5.1, 9.7, -3.6], [5, 3, 3], 'piel');
pair('right_arm', 'right_pulgar', [4.3, 11, -3.5], [1, 3, 4], 'piel');
pair('right_leg', 'right_muslo', [0.2, 7.4, -2.8], [4, 4, 5], 'piel', { i: 0.15 });
pair('right_leg', 'right_rodilla', [0.6, 4.6, -2.9], [3, 2, 1], 'piel', { i: 0.15 });
D.bota({ alto: 2, empeine: 2 });
save();
