// Shizuku: las gafas, la melena corta y la cruz al cuello. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('shizuku_body', { build: S.SLIM, over: ['hat', 'jacket'], speed: 0.25, lean: 3, swing: 20, stride: 34, toe: 2.8, heel: 2.3,
    stance: { head: [4, 0, -3], right_arm: [2, 0, 4], left_arm: [-2, 0, -4], right_leg: [-2, 0, 1], left_leg: [3, 0, -1] } }), { m, T, pair, save } = K, D = require('./detalles')(K);
m.box('head', 'melena', [-4.5, 22.4, 1.4], [9, 9, 4], 'piel', { i: 0.1 });
pair('head', 'right_mechon', [3.6, 22.8, -3.8], [2, 8, 6], 'piel', { r: [0, 0, -3], o: [4, 31, 0] });
m.box('head', 'coronilla', [-4, 31.4, -3.6], [8, 1, 8], 'piel', { i: 0.25 });
D.gafas({ y: 25, w: 3, h: 2, hueco: 1, z: -5.1 });
m.box('body', 'cuello', [-3, 23, -2.7], [6, 2, 5], 'piel', { i: 0.05 });
m.bone('cruz', 'body', [0, 23.4, -2.9]);
m.box('cruz', 'cordon', [-0.5, 21.8, -3.3], [1, 2, 1], 'piel', { i: -0.15 });
m.box('cruz', 'cruz', [-0.5, 18.2, -3.4], [1, 4, 1], 'piel', { i: 0.05 });
m.box('cruz', 'cruz_brazo', [-1.5, 20.2, -3.4], [3, 1, 1], 'piel', { i: 0.05 });
T.hang(['cruz'], { tip: [0, 18.4, -2.9], soft: 0.6, weight: 220, air: 9, wind: 2 });
pair('right_leg', 'right_zapato', [0, 0, -2.8], [4, 2, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
save();
