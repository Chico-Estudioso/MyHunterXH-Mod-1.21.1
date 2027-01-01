// Gon: el cuerpo de un niño, el pelo de punta y la caña a la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('gon_body', { build: KID, over: ['hat', 'sleeves', 'pants'], speed: 0.25, scale: 0.92, lean: 7, toe: 3.2, heel: 2.4,
    stance: { head: [2, 0, 0], right_arm: [6, 0, 7], left_arm: [-4, 0, -7], right_leg: [-4, 0, 3], left_leg: [5, 0, -3] } }), { m, pair, spike, save } = K;
spike('pelo_1', [0, 26.4, -2.2], 6, 4, [-12, 0, 0]);
spike('pelo_2', [0, 26.4, 1], 8, 4, [16, 0, 0]);
spike('pelo_3', [0, 25, 3], 6, 4, [56, 0, 0]);
spike('right_pelo_1', [2.4, 26.2, -1.4], 7, 3, [-4, 0, -20]);
spike('right_pelo_2', [2.6, 26, 1.8], 7, 3, [24, 0, -34]);
spike('right_pelo_3', [3.4, 24.4, 0.4], 5, 3, [6, 0, -64]);
spike('right_pelo_4', [2.4, 23, 3.4], 4, 3, [78, 0, -24]);
m.box('body', 'cuello', [-3, 18.3, -2.6], [6, 2, 5], 'piel', { i: 0.1 });
pair('right_arm', 'right_puno', [3.5, 10.6, -2.5], [4, 2, 5], 'piel', { i: 0.05 });
pair('right_leg', 'right_bota', [-0.1, 0, -3.1], [4, 3, 5], 'piel', { i: 0.3, o: [2, 0, 0] });
// La caña, cruzada a la espalda: la bola del mango abajo, el carrete y el flotador arriba
m.bone('cana', 'body', [0, 14, 2.9]);
const tilt = { r: [0, 0, 32], o: [0, 14, 3.2] }, cane = (n, from, size, i = 0) => m.box('cana', n, from, size, 'piel', { ...tilt, i });
cane('cana_bola', [-1, 2.4, 2.2], [2, 2, 2]);
cane('cana_mango', [-0.5, 4, 2.7], [1, 8, 1], 0.15);
cane('cana_correa', [-1.5, 14, 1.8], [3, 1, 2], 0.1);
cane('cana_carrete', [-1, 11, 2.8], [2, 2, 2], 0.1);
cane('cana_vara', [-0.5, 12, 2.7], [1, 12, 1], -0.1);
cane('cana_punta', [-0.5, 23.6, 2.7], [1, 7, 1], -0.25);
cane('cana_flotador', [-1, 28, 2.2], [2, 2, 2], -0.2);
save();
