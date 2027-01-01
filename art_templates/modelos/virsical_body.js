// Virsical: cava, con tierra hasta en el pelo. Chaleco de cuero a jirones, vaqueros con parches y la pala siempre en la mano. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('virsical_body', { detail: 2, tex: [128, 128], over: ['jacket'], speed: 0.25, lean: 6, swing: 18, stride: 34, toe: 4.3, heel: 2.9,
    stance: { body: [-3, 4, 0], head: [-3, -4, 0], right_arm: [30, 0, 14], left_arm: [4, 0, -12], right_leg: [5, 0, 4], left_leg: [-6, 0, -4] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.casco({ alto: 1, frente: 1, lados: 4, atras: 7, sien: 4 });
D.rizos('rizo', [[0, 32.8, -3.6, [4, 3, 3], 12], [0.6, 33.3, 0.4, [5, 2, 4], -14], [-0.4, 32.4, 3.6, [4, 3, 3], 8], [1.2, 30.9, -5, [3, 2, 2], 0], [-1.6, 30.6, -4.9, [2, 2, 2], 0], [0, 27.2, 4.8, [5, 4, 2], 0]]);
D.rizos('right_rizo', [[3.5, 32.2, -3.4, 3, 24], [3.8, 32, 0.2, [3, 3, 4], -12], [3.3, 31.6, 3.6, 3, 30], [4.8, 29.6, -1.8, [2, 4, 3], 0], [4.7, 28.2, 1.8, [2, 5, 4], 0], [3.4, 27.4, 4.3, 3, 15], [3.9, 30.6, -4.9, 2, 0]]);
pair('head', 'right_oreja', [3.9, 26.4, -1.9], [1, 2, 2], 'piel');
D.aro('right_arm', 'manga', 19.2, 5, { i: 0.35 });
D.aro('right_arm', 'venda', 13.6, 3, { i: 0.3 });
cloth('right_tira', 'right_arm', [7.2, 14.2, 2.1], 1, [2, 2], { soft: 0.4, wind: 14 });
cloth('left_tira', 'left_arm', [-7.2, 14.2, 2.1], 1, [2, 3], { soft: 0.4, wind: 14 });
D.faldon({ y: 12.6, alto: 3, vuelo: 5, ancho: 4, i: 0.5 });
D.cinturon({ y: 11.6 });
m.box('body', 'bolsa', [-5.2, 9, -3.5], [3, 3, 2], 'piel', { i: 0.1 });
m.box('body', 'bolsa_tapa', [-5.2, 10.9, -3.8], [3, 2, 2], 'piel', { i: 0.25 });
D.aro('right_leg', 'bajo', 4, 4, { i: 0.35 });
D.bota({ alto: 4, empeine: 2, vuelta: 1 });
// La pala: de pie en el suelo, a su lado
D.empuna('right_arm', [['pala_mango', [-0.5, -3, -0.5], [1, 9, 1]], ['pala_asa_1', [-1.5, 5.6, -0.5], [1, 3, 1]], ['pala_asa_2', [0.5, 5.6, -0.5], [1, 3, 1]], ['pala_asa_3', [-1.5, 8, -0.5], [3, 1, 1], { i: 0.1 }],
    ['pala_cuello', [-1, -5, -1], [2, 3, 2], { i: -0.15 }], ['pala_hoja', [-2.5, -9.2, -0.5], [5, 5, 1]], ['pala_punta', [-1.5, -11, -0.5], [3, 2, 1]]], { r: [-30, 0, -14], x: 6.4, z: -1 });
save();
