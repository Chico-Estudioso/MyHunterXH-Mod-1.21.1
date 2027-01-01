// Ronoban: media máscara negra con dientes y media cara blanca con el ojo rojo, el pelo blanco caído y el abrigo azul de cremallera. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('ronoban_body', { detail: 2, tex: [128, 128], speed: 0.28, scale: 1.02, lean: 5, swing: 26, stride: 36, toe: 4.3, heel: 2.9,
    stance: { body: [-2, 0, 0], head: [-6, 0, 0], right_arm: [0, 0, 9], left_arm: [4, 0, -9], right_leg: [-4, 0, 3], left_leg: [5, 0, -3] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// Poco pelo y pegado a la cabeza, con el flequillo por encima de los ojos: la cara partida es lo que se le tiene que ver (lo pidió el autor). Las puntas se cortan en la pintura
D.casco({ alto: 2, frente: 0, lados: 0, atras: 7 });
m.box('head', 'pelo_corona', [-3.5, 32.9, -3.4], [7, 1, 7], 'piel');
m.box('head', 'pelo_flequillo', [-4.5, 29, -5.1], [9, 4, 1], 'piel', { r: [4, 0, 0], o: [0, 33, -4.7], i: 0.02 });
pair('head', 'right_pelo_lado', [3.7, 26, -4.7], [1, 7, 7], 'piel', { o: [4, 33, 0], i: 0.05 });
for (const [n, x, len, z] of [['pelo_1', -3, 4, 10], ['pelo_2', 0.4, 3, -8], ['pelo_3', 3.1, 4, -12]]) spike(n, [x, 33.2, -4.9], len, 3, [-176, 0, z], { deep: 1 });
m.box('body', 'cuello_alto', [-4, 22.9, -2.5], [8, 2, 5], 'piel', { i: 0.35 });
m.box('body', 'tirador', [0.9, 22, -3.5], [1, 3, 1], 'piel', { r: [0, 0, 6], o: [1.4, 24.6, -3], i: -0.2 });
pair('right_arm', 'right_hombrera', [3.9, 20.4, -2.5], [5, 4, 5], 'piel', { r: [0, 0, -5], o: [4, 24, 0], i: 0.1 });
D.aro('right_arm', 'venda', 14.6, 4, { i: 0.3 });
D.aro('right_arm', 'puno', 13.2, 1, { i: 0.25 });
D.cinturon({ y: 11.7, hebilla: [3, 3] });
D.falda({ y: 13, largo: [4, 4, 3], delante: false, cadera: false, abre: 14, abre_lado: 9, vuelo: 1 });
pair('body', 'right_vuelta_abrigo', [2.4, 8, -2.9], [2, 5, 1], 'piel', { r: [8, 0, -6], o: [3.4, 13, -2.4] });
D.aro('right_leg', 'correa', 8.6, 1, { i: 0.3, solo: true });
m.box('right_leg', 'bolsa', [3.5, 5.8, -2.4], [2, 4, 4], 'piel');
m.box('right_leg', 'bolsa_tapa', [3.6, 8.3, -2.4], [2, 2, 4], 'piel', { i: 0.2 });
D.bota({ alto: 5, empeine: 2, vuelta: 1 });
save();
