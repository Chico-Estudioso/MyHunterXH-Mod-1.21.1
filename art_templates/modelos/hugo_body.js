// Estrada: trenzas pegadas, gafas de sol, la capa roja anudada al hombro y los pantalones en llamas. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('hugo_body', { detail: 2, tex: [128, 128], speed: 0.27, scale: 0.98, lean: 5, swing: 26, stride: 37, toe: 4.3, heel: 2.8,
    stance: { body: [0, 4, 0], head: [-3, -6, 0], right_arm: [-4, 0, 11], left_arm: [-4, 0, -11], right_leg: [-3, 0, 5], left_leg: [3, 0, -5] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
// Las trenzas: cinco lomos de la frente a la nuca, y las puntas sueltas detrás
D.casco({ alto: 1, frente: 0, lados: 3, atras: 5, sien: 4 });
m.box('head', 'trenza_1', [-1, 31.4, -5], [2, 3, 10], 'piel', { i: -0.12 });
pair('head', 'right_trenza_2', [1, 31.2, -5], [2, 3, 10], 'piel', { i: -0.2 });
pair('head', 'right_trenza_3', [2.9, 30.2, -4.8], [2, 3, 10], 'piel', { i: -0.14 });
m.box('head', 'goma', [-2.5, 25.8, 4], [5, 3, 2], 'piel', { i: 0.1 });
for (const [s, k] of [['right', 1], ['left', -1]]) { cloth(s + '_rasta_a', 'head', [3 * k, 27.6, 4.6], 2, [3, 2], { deep: 2, tilt: [-16, 0, 42 * k], soft: 0.45, wind: 7, hit: false }); cloth(s + '_rasta_b', 'head', [1.4 * k, 26.6, 5], 2, [3, 2], { deep: 2, tilt: [-24, 0, 16 * k], soft: 0.45, wind: 7, hit: false }); }
pair('head', 'right_oreja', [3.9, 26, -1.6], [1, 2, 2], 'piel');
// Las gafas, de las que tapan media cara
pair('head', 'right_gafa_lente', [0.5, 26.6, -5.1], [4, 3, 1], 'piel', { i: -0.05 });
m.box('head', 'gafa_puente', [-1, 27.4, -5], [2, 1, 1], 'piel', { i: -0.1 });
pair('head', 'right_gafa_patilla', [4.1, 27.4, -4.6], [1, 1, 6], 'piel', { i: -0.2 });
// La capa: por encima de los hombros, cruzada por delante y con el nudo a un lado
D.capa({ ancho: [11, 15, 18], largo: [7, 7, 6], abre: 20, hombros: 0, cuello: false, z: 2.7 });
m.box('body', 'manto', [-4, 21.6, -2], [8, 3, 4], 'piel', { i: 0.5 });
m.box('body', 'manto_cruce', [-4.5, 20.4, -3.4], [9, 2, 1], 'piel', { r: [0, 0, 12], o: [0, 21.4, -3], i: 0.05 });
pair('right_arm', 'right_manto', [3.8, 20.8, -2.5], [5, 4, 5], 'piel', { i: 0.15 });
D.lacito('nudo', 'body', [-3.4, 21.4, -4], { ala: [3, 2], cabo: 4 });
m.box('body', 'cinturilla', [-4, 11.6, -2], [8, 2, 4], 'piel', { i: 0.25 });
D.aro('right_leg', 'bajo', 2.6, 1, { i: 0.25 });
D.bota({ alto: 2, empeine: 2, largo: 7 });
save();
