// Rebeka Blue, quien enseña los Hatsus de Blue: peluca gris altísima, vestido de gala azul y vendas por debajo. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('blue_maestro_body', { detail: 2, tex: [256, 128], build: S.SLIM, speed: 0.23, scale: 1, lean: 1, swing: 8, stride: 20,
    stance: { body: [0, 0, 0], head: [3, 0, -3], right_arm: [4, 0, 24], left_arm: [4, 0, -24], right_leg: [0, 0, 0], left_leg: [0, 0, 0] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
// La peluca: bucles apilados, más ancha en medio
D.casco({ alto: 2, frente: 1, lados: 3, atras: 7, sien: 5 });
m.box('head', 'peluca_1', [-4.5, 32.8, -3.6], [9, 3, 8], 'piel');
m.box('head', 'peluca_2', [-3.5, 35.6, -2.8], [7, 3, 7], 'piel');
m.box('head', 'peluca_3', [-2, 38.4, -1.6], [4, 1, 4], 'piel');
D.rizos('right_bucle', [[4.6, 33.6, -2.2, [3, 3, 4], 8], [4.9, 33.2, 2, [3, 4, 4], -10], [3.9, 36.4, -1, [3, 3, 4], 0], [3.2, 36.4, 2.8, [3, 3, 3], 14], [5, 29.8, 2.2, [3, 4, 4], 0], [2.6, 34, -4, [3, 3, 2], 0], [4.5, 26.6, 3, [3, 3, 3], 10], [2.2, 30, 5, [4, 4, 2], 0], [2.2, 34.2, 4.6, [4, 4, 2], 0]]);
D.rizos('bucle', [[0, 37.2, -3, [4, 3, 2], 0], [0, 34.4, -4.1, [3, 4, 2], 0], [0, 26.6, 4.6, [4, 3, 2], 0]]);
for (const [s, k] of [['right', 1], ['left', -1]]) { cloth(s + '_tirabuzon', 'head', [4.3 * k, 29.6, -4.3], [2, 2, 1], [3, 3, 2], { deep: 2, i: -0.1, soft: 0.5, wind: 6, hit: false }); D.cadena(s + '_pendiente', 'head', [4.2 * k, 26.2, -1], 1, { largo: 1, punta: [1, 2, 1], hit: false }); }
D.lacito('lazo', 'head', [6, 36.4, -2.8], { ala: [5, 4], cabo: 5 });
m.box('head', 'flor_a', [0.6, 35.8, -5.4], [3, 3, 1], 'piel', { r: [0, 0, 12], o: [2.1, 37.3, -5], i: -0.1 });
m.box('head', 'flor_b', [3.6, 32.4, -5.6], [3, 3, 1], 'piel', { r: [0, 0, -14], o: [5.1, 33.9, -5], i: -0.1 });
m.box('head', 'perlas', [-4, 34, -5.5], [7, 4, 1], 'piel', { i: -0.15 });
// El cuerpo: vendas al cuello y a la cintura, escote de encaje y tres lacitos
m.box('body', 'venda_cuello', [-2.5, 22.9, -2.5], [5, 2, 5], 'piel', { i: 0.1 });
m.box('body', 'encaje', [-4, 21.2, -2.6], [8, 2, 5], 'piel', { i: 0.3 });
m.box('body', 'venda_cintura', [-4, 14, -2], [8, 4, 4], 'piel', { i: 0.4 });
D.lacito('lazo_pecho', 'body', [0, 20, -2.9], { ala: [2, 2], cabo: 0 });
pair('right_arm', 'right_hombro', [3.6, 21, -2.5], [4, 4, 5], 'piel', { i: 0.1 });
D.aro('right_arm', 'volante', 16.8, 2, { i: 0.7, grueso: 3 });
D.aro('right_arm', 'volante_bajo', 15.4, 2, { i: 1, grueso: 3 });
D.aro('right_arm', 'venda', 12.8, 3, { i: 0.2, grueso: 3 });
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_tira', s + '_arm', [6.9 * k, 15, 1.4], 1, [3, 2], { turn: true, soft: 0.4, wind: 12 });
// El vestido, a escalones
D.campana([[11, 2, 8], [14, 3, 11], [17, 3, 13], [20, 3, 16], [22, 3, 18]], { y: 14.7 });
for (const [s, k] of [['right', 1], ['left', -1]]) D.lacito(s + '_lazo_falda', 'campana_2', [5.6 * k, 11, -6], { ala: [3, 2], cabo: 4 });
D.lacito('lazo_falda', 'campana_1', [0, 13, -4.9], { ala: [2, 2], cabo: 0 });
save();
