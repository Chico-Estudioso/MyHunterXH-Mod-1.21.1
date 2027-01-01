// Leorio: el más alto, pelo de punta corto, gafas redondas, la corbata suelta y el maletín de médico en la izquierda, que pega con la derecha. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('leorio_body', { build: S.SLIM, over: ['hat'], speed: 0.25, scale: 1.06, lean: 4, toe: 3.2, heel: 2.3,
    stance: { body: [1, 0, 0], head: [0, 0, 0], right_arm: [4, 0, 5], left_arm: [2, 0, -5], right_leg: [-3, 0, 2], left_leg: [3, 0, -2] } }), { m, T, pair, cloth, spike, save } = K, D = require('./detalles')(K);
spike('pelo_1', [0, 31.2, -2.8], 3, 3, [-20, 0, 0]);
spike('pelo_2', [0, 31.4, 0.4], 4, 3, [8, 0, 0]);
spike('pelo_3', [0, 31, 3], 3, 3, [40, 0, 0]);
spike('right_pelo_1', [2.4, 31.2, -1.8], 3, 3, [-10, 0, -18]);
spike('right_pelo_2', [2.6, 31, 1.6], 3, 3, [22, 0, -24]);
D.gafas({ y: 26.1, w: 3, h: 2, hueco: 1, cristal: true });
pair('body', 'right_solapa', [0.6, 18.6, -2.7], [3, 5, 1], 'piel', { r: [0, 0, 14], o: [2.6, 23.6, -2.2], i: -0.1 });
cloth('corbata', 'body', [0, 23.3, -2.6], 2, [4, 4], { wind: 5 });
pair('right_leg', 'right_zapato', [0, 0, -3], [4, 2, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
m.bone('maletin', 'left_arm', [-5.5, 12.6, 0]);
m.box('maletin', 'maletin', [-7, 4.6, -5], [3, 7, 10], 'piel', { i: -0.1 });
m.box('maletin', 'asa', [-6, 11.4, -2], [1, 1, 4], 'piel');
T.hang(['maletin'], { tip: [-5.5, 5, 0], soft: 0.4, weight: 260, air: 6, wind: 0, hit: false });
save();
