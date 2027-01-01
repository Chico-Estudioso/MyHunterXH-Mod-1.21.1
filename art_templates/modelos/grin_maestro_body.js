// Lepre BrisaDurmiente, quien enseña los Hatsus de Grin: orejas de duende, el trébol tatuado en el pecho y zapatos de punta. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('grin_maestro_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] }, speed: 0.27, scale: 1, lean: 4, swing: 26, stride: 36, toe: 6, heel: 2.9,
    stance: { body: [2, 0, 0], head: [-2, 0, 3], right_arm: [0, 0, 11], left_arm: [0, 0, -11], right_leg: [-2, 0, 4], left_leg: [3, 0, -4] } }), { m, pair, save } = K, D = require('./detalles')(K);
// El pelo, revuelto y peinado hacia un lado; la barba, por el filo de la cara
D.casco({ alto: 2, frente: 1, lados: 3, atras: 8, sien: 4 });
D.rizos('onda', [[-2.6, 33.4, -3.4, [5, 3, 3], 14], [1.8, 34, -3, [5, 3, 4], -12], [-0.4, 34.4, 0.6, [6, 3, 4], 10], [0.6, 33.4, 3.8, [6, 3, 3], -6], [-3.4, 30.8, -4.9, [3, 3, 2], 0], [-0.8, 31.2, -5.1, [3, 2, 2], 0], [1.8, 30.4, -5, [2, 3, 1], 0], [0, 27, 4.8, [7, 5, 2], 0]]);
D.rizos('right_onda', [[4.9, 32, -2.4, [3, 4, 4], 8], [5, 32.2, 1.8, [3, 4, 4], -8], [4.8, 27.6, 3, [2, 5, 3], 0], [3.8, 24.8, 3.9, [3, 2, 2], 0]]);
pair('head', 'right_oreja', [3.9, 26.6, -1.6], [3, 2, 1], 'piel', { r: [0, 24, 10], o: [4, 27.6, -1] });
pair('head', 'right_oreja_punta', [6.6, 27.4, -1.6], [2, 1, 1], 'piel', { r: [0, 24, 10], o: [4, 27.6, -1] });
pair('head', 'right_barba', [3.3, 24, -4.6], [1, 4, 4], 'piel', { i: 0.05 });
m.box('head', 'perilla', [-2, 23.6, -4.8], [4, 2, 2], 'piel');
for (const [n, y, h, i] of [['guante', 12, 3, 0.3], ['guante_puno', 15, 1, 0.55]]) D.aro('right_arm', n, y, h, { i, grueso: 5 });
pair('right_arm', 'right_pulgar', [4, 12.2, -3.4], [1, 2, 2], 'piel');
D.cinturon({ y: 11.6, hebilla: [4, 3] });
D.aro('right_leg', 'bajo', 3.4, 1, { i: 0.4 });
D.bota({ alto: 2, empeine: 2, largo: 7 });
pair('right_leg', 'right_punta', [0.6, 0.6, -6.4], [4, 2, 2], 'piel', { o: [2, 0, 0], i: -0.05 });
pair('right_leg', 'right_punta_alta', [1.6, 1.8, -7.4], [2, 2, 2], 'piel', { o: [2, 0, 0], i: -0.05 });
pair('right_leg', 'right_punta_fin', [2.1, 3.4, -7.6], [1, 1, 1], 'piel', { o: [2, 0, 0], i: 0.1 });
pair('right_leg', 'right_hebilla', [1.1, 2.9, -2.9], [3, 1, 2], 'piel', { i: 0.05 });
save();
