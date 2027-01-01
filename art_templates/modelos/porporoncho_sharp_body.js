// Porporoncho Sharp: la túnica negra y verde de arriba abajo, y dentro de la capucha, un solo ojo encendido. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('porporoncho_sharp_body', { detail: 2, tex: [128, 128], speed: 0.25, scale: 1.04, lean: 3, swing: 20, stride: 28, toe: 4.4, heel: 2.9,
    stance: { body: [0, 0, 0], head: [-5, 0, 0], right_arm: [5, 0, 13], left_arm: [5, 0, -13], right_leg: [-3, 0, 2], left_leg: [3, 0, -2] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.capucha({ pico: 3, baja: 2 });
m.box('head', 'ascua', [-3.6, 28.4, -4.7], [2, 1, 1], 'piel', { i: -0.2 });
pair('right_arm', 'right_hombrera', [3.2, 21, -3], [6, 3, 6], 'piel', { r: [0, 0, -10], o: [4, 24, 0], i: 0.1 });
pair('right_arm', 'right_hombrera_2', [6.4, 18.8, -2.5], [3, 3, 5], 'piel', { r: [0, 0, -16], o: [4, 24, 0], i: 0.2 });
for (const [n, y] of [['aro_1', 16.6], ['aro_2', 14.6]]) D.aro('right_arm', n, y, 1, { i: 0.3 });
D.cruce({ alto: 9, gira: 24 });
D.faja({ y: 12.6, alto: 4, cuerda: 0, lazo: [4, 3, 1] });
m.box('body', 'broche', [-1.5, 13.1, -3.9], [3, 3, 1], 'piel', { r: [0, 0, 45], o: [0, 14.6, -3.4], i: -0.1 });
cloth('tira', 'body', [0, 13, -2.7], 3, [4, 3], { soft: 0.6, wind: 6 });
D.falda({ y: 13, largo: [5, 5], hueco: 1.4, abre: 10, abre_lado: 8 });
cloth('capa', 'body', [0, 20, 2.7], [8, 11, 13], [7, 6, 5], { tilt: [-14, 0, 0], soft: 0.6, wind: 14, air: 12 });
D.bota({ alto: 5, empeine: 2, vuelta: 1 });
save();
