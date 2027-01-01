// Netero: la camiseta de siempre, el moño blanco, las cejas y la perilla larga, y las manos a la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('netero_body', { over: ['hat', 'jacket', 'sleeves', 'pants'], speed: 0.3, lean: 2, swing: 12, toe: 3, heel: 2.3,
    stance: { body: [-2, 0, 0], head: [3, 0, 0], right_arm: [-26, 0, -12], left_arm: [-30, 0, 12], right_leg: [-3, 0, 3], left_leg: [3, 0, -3] } }), { m, pair, cloth, save } = K;
m.box('head', 'mono', [-1.5, 31.4, 0], [3, 3, 3], 'piel');
m.box('head', 'mono_cinta', [-1, 31.6, -0.6], [2, 1, 1], 'piel', { i: 0.1 });
cloth('coleta', 'head', [0, 33.8, 2.8], [3, 2], [4, 4], { deep: 2 });
cloth('perilla', 'head', [0, 25.6, -4.7], [3, 2, 1], [4, 4, 3], { wind: 6 });
pair('head', 'right_bigote', [0.2, 25.6, -5.2], [4, 1, 1], 'piel', { r: [0, 0, 16], o: [0.2, 26, -4.7] });
pair('head', 'right_ceja', [0.8, 28.8, -5], [4, 1, 1], 'piel', { r: [0, 0, 12], o: [0.8, 29.3, -4.5] });
pair('head', 'right_oreja', [3.9, 25, -1.2], [1, 4, 2], 'piel', { i: 0.05 });
pair('right_leg', 'right_zapato', [0, 0, -3], [4, 2, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
save();
