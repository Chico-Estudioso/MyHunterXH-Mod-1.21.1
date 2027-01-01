// Quilate: oro de los pies a la cabeza, hasta los dientes. Traje a medida, el pelo hacia atrás y el pañuelo en el bolsillo. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('quilate_body', { detail: 2, tex: [128, 128], speed: 0.25, scale: 1.02, lean: 2, swing: 22, stride: 34, toe: 4.2, heel: 2.8,
    stance: { body: [0, -6, 0], head: [-3, 5, 0], right_arm: [-4, 0, 9], left_arm: [6, 0, -9], right_leg: [-5, 0, 3], left_leg: [5, 0, -3] } }), { m, pair, spike, save } = K, D = require('./detalles')(K);
// Peinado hacia atrás: seis crenchas que suben por la frente y caen en la nuca
D.casco({ alto: 2, frente: 0, lados: 4, atras: 8, sien: 4 });
for (const [n, x, len] of [['pelo_1', 0, 9], ['right_pelo_1', 2.6, 9]]) spike(n, [x, 31.6, -4.2], len, 3, [80, 0, n === 'pelo_1' ? 0 : -4], { deep: 3 });
spike('right_pelo_2', [4.2, 30.2, -3], 8, 3, [94, 0, -4], { deep: 2 });
spike('pelo_2', [0, 28.4, 4], 5, 5, [128, 0, 0], { deep: 3 });
pair('head', 'right_oreja', [3.9, 26.4, -1.6], [1, 2, 2], 'piel');
D.solapas({ alto: 8, gira: 16, x: 1.7 });
D.corbata({ largo: 5 });
m.box('body', 'chaleco', [-1.5, 15, -2.6], [3, 2, 1], 'piel', { i: -0.15 });
m.box('body', 'panuelo', [-3.4, 20.6, -2.7], [2, 2, 1], 'piel', { r: [0, 0, 12], o: [-2.4, 20.6, -2.2], i: -0.1 });
pair('body', 'right_bolsillo', [1.9, 13.8, -2.7], [3, 1, 1], 'piel', { i: -0.1 });
D.faldon({ y: 13.4, alto: 4, vuelo: 5, ancho: 4, i: 0.35 });
D.aro('right_arm', 'puno', 14.2, 1, { i: 0.25 });
pair('right_arm', 'right_gemelo', [5.4, 14.2, -2.9], [1, 1, 1], 'piel', { i: 0.05 });
D.bota({ alto: 2, empeine: 2 });
save();
