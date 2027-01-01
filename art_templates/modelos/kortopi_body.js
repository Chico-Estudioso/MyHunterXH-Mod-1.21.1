// Kortopi: bajito y tapado por su propio pelo, que solo deja ver un ojo. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('kortopi_body', { build: KID, over: ['hat', 'jacket', 'sleeves', 'pants'], speed: 0.25, scale: 0.88, lean: 6, swing: 14, stride: 30,
    stance: { body: [-5, 0, 0], head: [-3, 0, 0], right_arm: [14, 0, 6], left_arm: [14, 0, -6], right_leg: [-1, 0, 1], left_leg: [1, 0, -1] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
m.box('head', 'coronilla', [-4, 26.4, -4], [8, 1, 8], 'piel', { i: 0.55 });
spike('pelo_1', [0.6, 27, 0.6], 4, 3, [20, 0, -24]);
cloth('flequillo', 'head', [1.8, 26.9, -4.7], [5, 5, 4], [6, 5, 4], { soft: 0.55 });
cloth('mechon', 'head', [-3.9, 26.9, -4.7], [2, 2, 1], [6, 5, 4], { soft: 0.55 });
cloth('melena', 'head', [0, 26, 4.8], [9, 10, 9, 6], [5, 5, 5, 3], { deep: 2, soft: 0.6 });
cloth('right_lado', 'head', [4.9, 26, 0], [8, 8, 6], [6, 5, 5], { turn: true, soft: 0.55 });
cloth('left_lado', 'head', [-4.9, 26, 0], [8, 8, 6], [6, 5, 5], { turn: true, soft: 0.55 });
pair('right_arm', 'right_manga', [3.5, 10.6, -2.5], [4, 4, 5], 'piel', { i: 0.15 });
D.faldon({ y: 9, alto: 7, vuelo: 5, ancho: 4, i: 0.35 });
save();
