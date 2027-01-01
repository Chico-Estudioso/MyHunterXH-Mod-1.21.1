// Pirs Sitto, el tirador: la cinta azul y amarilla, unas gafas de tiro enormes y una capa granate. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('tirador_nen_body', { tex: [128, 128], over: ['jacket', 'sleeves', 'pants'], speed: 0.25, scale: 1, lean: 5, swing: 22, stride: 36, toe: 4.3, heel: 2.9,
    stance: { body: [-4, 10, 0], head: [-2, -10, 0], right_arm: [10, 0, 10], left_arm: [-4, 0, -9], right_leg: [8, 0, 4], left_leg: [-8, 0, -4] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// La cinta de la cabeza, con el nudo y los cabos detrás; las lunas de los lados y la melena
m.box('head', 'cinta', [-4, 29, -4], [8, 3, 8], 'piel', { i: 0.45 });
m.box('head', 'cinta_nudo', [-1, 29.6, 4.4], [2, 2, 1], 'piel', { i: 0.1 });
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_cabo', 'head', [0.9 * k, 29.8, 5], 1, [3, 3], { deep: 1, soft: 0.5, wind: 14, side: [0.5, 0, 0] });
for (const [n, from, size, r] of [['a', [4.4, 25.6, -2], [1, 2, 4], 0], ['b', [4.4, 26.6, -4], [1, 3, 2], 0], ['c', [4.4, 26.6, 2], [1, 3, 2], 0], ['d', [4.4, 29, -4.8], [1, 2, 1], 0], ['e', [4.4, 29, 3.8], [1, 2, 1], 0]]) pair('head', 'right_luna_' + n, from, size, 'piel', { i: 0.06 });
cloth('melena', 'head', [0, 28.4, 4.3], [7, 6, 4], [4, 4, 3], { deep: 1, soft: 0.55, wind: 9 });
// Las gafas: una lente más grande que la otra, que con ese ojo apunta
m.box('head', 'left_gafa', [-4.2, 25.9, -5], [4, 3, 1], 'piel');
m.box('head', 'right_gafa', [0.2, 25.9, -5.6], [4, 3, 2], 'piel', { i: 0.15 });
m.box('head', 'right_gafa_tubo', [1, 26.4, -6.6], [2, 2, 1], 'piel', { i: 0.2 });
D.capa({ ancho: [10, 11, 13], largo: [6, 7, 6], hombros: 4, abre: 8 });
D.aro('right_arm', 'venda', 13, 5, { i: 0.28 });
cloth('tira', 'left_arm', [-7.8, 13.6, 2], 1, [3, 2], { i: -0.1, soft: 0.4, wind: 14 });
D.aro('right_leg', 'rodillera', 4.6, 2, { i: 0.4 });
D.bota({ alto: 3, empeine: 2 });
save();
