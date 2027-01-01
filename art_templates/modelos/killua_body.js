// Killua: el cuerpo de un niño, el pelo blanco revuelto y unas zapatillas bien gordas. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('killua_body', { tex: [128, 128], build: KID, over: ['hat', 'jacket', 'sleeves'], speed: 0.25, scale: 0.92, lean: 3, swing: 20, toe: 6, heel: 3.1,
    stance: { body: [-3, 0, 0], head: [2, 0, 4], right_arm: [10, 0, 6], left_arm: [8, 0, -6], right_leg: [2, 0, 4], left_leg: [-2, 0, -4] } }), { m, spike, save } = K, D = require('./detalles')(K);
// Poco pelo y pegado a la cabeza, que se le vean la cara y los ojos (lo pidió el autor)
spike('pelo_1', [0.2, 26.4, -1.6], 4, 4, [-8, 0, 10]);
spike('pelo_2', [-0.2, 26.2, 1.6], 5, 4, [30, 0, -10]);
spike('pelo_3', [0, 24, 3], 4, 4, [82, 0, 0]);
spike('right_pelo_1', [2.4, 26, -0.4], 5, 4, [6, 0, -36]);
spike('right_pelo_2', [2.8, 25, 2], 5, 4, [34, 0, -66]);
spike('right_pelo_3', [3.4, 22.6, 1.2], 3, 3, [14, 0, -112]);
m.box('body', 'cuello', [-3.5, 18, -3], [7, 2, 6], 'piel', { i: 0.05 });
D.zapatilla({ ancho: 5, largo: 9, alto: 3, atras: 3 });
save();
