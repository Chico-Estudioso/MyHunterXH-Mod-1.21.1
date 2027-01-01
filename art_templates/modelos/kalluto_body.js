// Kalluto: el cuerpo de un niño, la melena recta, el kimono negro que acaba en blanco con pétalos y el abanico abierto en la mano. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('kalluto_body', { tex: [128, 128], build: KID, over: ['hat', 'sleeves'], speed: 0.25, scale: 0.92, lean: 2, swing: 12, stride: 24, toe: 3.5, heel: 2.9, hold: ['right_arm'],
    stance: { body: [0, 0, 0], head: [2, 0, 4], right_arm: [46, 0, 8], left_arm: [4, 0, -9], right_leg: [-1, 0, 0], left_leg: [1, 0, 0] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
// La melena, cortada recta: por detrás llega a los hombros y por delante enmarca la cara
m.box('head', 'pelo_alto', [-4, 26.5, -4], [8, 1, 8], 'piel', { i: 0.4 });
cloth('melena', 'head', [0, 26.4, 4.5], [9, 9], [5, 5], { deep: 2, soft: 0.5, wind: 7 });
pair('head', 'right_pelo_lado', [3.8, 17.4, -2.6], [1, 10, 6], 'piel', { i: 0.1 });
pair('head', 'right_mechon', [3.2, 18, -4.9], [2, 8, 2], 'piel');
D.kimono({ largo: [4, 4], manga: { bolsa: [4, 3, 2], ancho: 6 }, faja: { alto: 4, lazo: [8, 6, 2] } });
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_cabo', 'body', [2 * k, 11.6, 4.2], 3, [4, 3], { soft: 0.5, wind: 7 });
D.abanico('right_arm', { n: 7, largo: 7, abre: 120, y: 9.6, x: 5.5, z: -0.6 });
D.sandalia();
save();
