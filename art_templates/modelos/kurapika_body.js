// Kurapika: la casaca de su gente con los paños sueltos, la media melena y las cadenas en la mano derecha. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('kurapika_body', { build: S.SLIM, over: ['hat', 'jacket', 'sleeves', 'pants'], speed: 0.25, lean: 4, swing: 22,
    stance: { head: [2, 0, 0], right_arm: [16, 8, 7], left_arm: [-2, 0, -5], right_leg: [-3, 0, 2], left_leg: [3, 0, -2] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
m.box('head', 'melena', [-4.5, 22.6, 1], [9, 7, 4], 'piel', { i: 0.1 });
pair('head', 'right_mechon', [3.5, 23, -3.6], [2, 7, 5], 'piel', { r: [0, 0, -4], o: [4, 30, 0] });
spike('right_flequillo', [1.9, 31.4, -4], 4, 4, [-176, 0, -20], { deep: 2 });
m.box('head', 'coronilla', [-3.5, 31.3, -3], [7, 1, 7], 'piel', { i: 0.2 });
spike('pelo_1', [0.4, 31.6, 1.4], 3, 4, [38, 0, -12]);
m.box('head', 'pendiente', [-5.6, 23.4, -1], [1, 2, 1], 'piel', { i: -0.15 });
cloth('delante', 'body', [0, 13, -2.25], 8, [5, 5]);
cloth('detras', 'body', [0, 13.2, 2.4], 8, [5, 5]);
// Cada cadena cuelga de un dedo; la de en medio acaba en una bola y las otras, en una cruz y un gancho
D.cadena('cadena_a', 'right_arm', [4.7, 12.4, -1.6], 2, { punta: [1, 2, 1] });
D.cadena('cadena_b', 'right_arm', [5.6, 12.4, -2], 3, { punta: [2, 2, 2] });
D.cadena('cadena_c', 'right_arm', [6.6, 12.4, -1.6], 2, { punta: [3, 1, 1] });
m.box('right_arm', 'anillos', [3.5, 12, -2.5], [4, 1, 5], 'piel', { i: 0.05 });
save();
