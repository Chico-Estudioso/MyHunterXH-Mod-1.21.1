// Titiritero de Pórpora (Manipulador): gorro de dos cuernos con cascabeles, gola de payaso y, de una mano, un muñeco colgado de su cruz.
'use strict';
const { m, T, pair, save, cloth } = require('./guardian')('porpora_titiritero_body', { speed: 0.3, lean: 3, over: ['hat', 'jacket'],
    stance: { body: [0, 0, 3], head: [2, 0, -9], right_arm: [40, 0, 14], left_arm: [58, 0, -12], right_leg: [6, 0, 2], left_leg: [-6, 0, -2] } });
for (const s of ['right', 'left']) {
    const k = s === 'right' ? 1 : -1, X = (x, w) => k > 0 ? x : -x - w;
    m.bone(s + '_cuerno_1', 'head', [2.5 * k, 31.5, 0]); m.bone(s + '_cuerno_2', s + '_cuerno_1', [6.6 * k, 34, 0]);
    m.box(s + '_cuerno_1', s + '_cuerno_1', [X(1, 7), 30.6, -2.5], [7, 4, 5], 'piel', { r: [0, 0, 24 * k], o: [2.5 * k, 31.5, 0] });
    m.box(s + '_cuerno_2', s + '_cuerno_2', [X(5.8, 5), 32.6, -1.5], [5, 3, 3], 'piel', { r: [0, 0, -30 * k], o: [6.6 * k, 34, 0] });
    m.box(s + '_cuerno_2', s + '_cascabel', [X(9.4, 2), 29.2, -1], [2, 2, 2], 'piel');
    T.hang([s + '_cuerno_2'], { tip: [10.4 * k, 30.2, 0], soft: 0.5, weight: 50, back: 16, hit: false });
}
m.box('body', 'volante', [-6, 22.2, -4.6], [12, 2, 9], 'piel');
pair('right_arm', 'right_cruz', [3, 10.9, -0.5], [6, 1, 1], 'piel');
pair('right_arm', 'right_vara', [5.5, 10.9, -3.5], [1, 1, 7], 'piel', { i: 0.06 });
// El muñeco cuelga de la cruz izquierda
m.bone('hilo', 'left_arm', [-6, 11, -3]); m.bone('muneco', 'hilo', [-6, 5.4, -3]);
m.box('hilo', 'hilo', [-6.5, 5.3, -3.5], [1, 6, 1], 'piel', { i: -0.3 });
m.box('muneco', 'muneco', [-7.5, 0.4, -4], [3, 3, 2], 'piel'); m.box('muneco', 'muneco_cabeza', [-7.5, 3, -4.5], [3, 3, 3], 'piel');
m.box('muneco', 'muneco_right_pierna', [-5.9, -1.4, -3.5], [1, 2, 1], 'piel', { i: 0.05 }); m.box('muneco', 'muneco_left_pierna', [-7.1, -1.4, -3.5], [1, 2, 1], 'piel', { i: 0.05 });
T.hang(['hilo', 'muneco'], { tip: [-6, -1.4, -3], soft: 1, weight: 170, air: 5, wind: 16 });
cloth('faldon', 'body', [0, 12.6, -2.8], 6, [4, 3]);
cloth('cola', 'body', [0, 12.6, 2.5], 7, [4, 4]);
save();
