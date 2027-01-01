// Sargento Escarlata, el veterano de la mafia: boina roja, barba cana, la cicatriz del pecho y el fénix tatuado en la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('veterano_mafia_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] }, speed: 0.26, scale: 1.03, lean: 3, swing: 20, stride: 34, toe: 4.3, heel: 2.9,
    stance: { body: [2, 0, 0], head: [-3, 0, 0], right_arm: [-3, 0, 10], left_arm: [-3, 0, -10], right_leg: [0, 0, 4], left_leg: [0, 0, -4] } }), { m, pair, save } = K, D = require('./detalles')(K);
D.boina({ lado: 1 });
m.box('head', 'insignia', [-5, 30.9, -5.9], [6, 4, 1], 'piel', { r: [0, 0, 5], o: [0, 30.2, 0], i: -0.1 });
pair('head', 'right_patilla', [3.6, 26, -3.4], [1, 4, 4], 'piel', { i: 0.05 });
m.box('head', 'pelo_nuca', [-4.5, 26, 3.4], [9, 4, 1], 'piel', { i: 0.05 });
m.box('head', 'barba', [-3, 23.5, -4.9], [6, 2, 2], 'piel', { i: 0.05 });
pair('head', 'right_bigote', [0, 26, -5.1], [3, 1, 1], 'piel', { r: [0, 0, -9], o: [0, 27, -5], i: 0.12 });
pair('body', 'right_pectoral', [0.1, 18.4, -3.1], [4, 4, 1], 'piel', { i: 0.1 });
for (const [n, y, h, i] of [['guante', 12, 3, 0.35], ['guante_puno', 15, 1, 0.55]]) D.aro('right_arm', n, y, h, { i, grueso: 5 });
D.cinturon({ y: 11.6, hebilla: [3, 3] });
pair('right_leg', 'right_bolsillo', [3.4, 5.4, -1.8], [2, 4, 4], 'piel');
pair('right_leg', 'right_bolsillo_tapa', [3.5, 8.4, -1.8], [2, 1, 4], 'piel', { i: 0.2 });
D.aro('right_leg', 'bajo', 4.6, 3, { i: 0.5 });
D.bota({ alto: 4, empeine: 2 });
save();
