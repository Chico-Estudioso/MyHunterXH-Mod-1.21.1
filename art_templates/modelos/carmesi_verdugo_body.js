// Verdugo Púrpura: el raso que dispara desde lejos. El mismo uniforme, con capucha de pico, esclavina y faldones. Ver docs/blockbench/CARMESI.md.
'use strict';
const { m, T, pair, save } = require('./sencillo')('carmesi_verdugo_body', { detail: 2, over: ['hat', 'jacket'], speed: 0.28, scale: 1.1, lean: 4, heel: 2.3, toe: 3.3,
    stance: { body: [2, 0, 0], head: [-9, 0, 0], right_arm: [6, 0, 11], left_arm: [6, 0, -11], right_leg: [0, -5, 2], left_leg: [0, 5, -2] } });
m.box('head', 'risa', [-4.5, 24.2, -5.3], [9, 4, 5], 'piel');
// El pico de la capucha, que se le cae hacia atrás
m.bone('pico_1', 'head', [0, 31.4, 0]); m.bone('pico_2', 'pico_1', [0, 33.2, 4.4]); m.bone('pico_3', 'pico_2', [0, 31.6, 8]);
m.box('pico_1', 'base', [-4, 30.4, -1.6], [8, 2, 6], 'piel', { r: [-14, 0, 0], o: [0, 31.4, 0] });
m.box('pico_1', 'pico_1', [-3, 31, 0.4], [6, 3, 5], 'piel', { r: [-22, 0, 0], o: [0, 31.4, 1.5] });
m.box('pico_2', 'pico_2', [-2, 31.2, 3.8], [4, 3, 5], 'piel', { r: [24, 0, 0], o: [0, 33.2, 4.4] });
m.box('pico_3', 'pico_3', [-1, 30.2, 7.2], [2, 2, 5], 'piel', { r: [52, 0, 0], o: [0, 31.6, 8] });
T.hang(['pico_2', 'pico_3'], { tip: [0, 27.6, 11], soft: 0.4, weight: 70, back: 14, hit: false });
// La esclavina: un trozo con el cuerpo y otro con cada brazo, para que los deje moverse
m.box('body', 'esclavina', [-4, 17.4, -3], [8, 7, 6], 'piel', { i: 0.3 });
m.box('body', 'cuello', [-4.5, 23, -3], [9, 2, 6], 'piel', { i: 0.35 });
pair('right_arm', 'right_manto', [3.6, 18, -3], [5, 7, 6], 'piel', { r: [0, 0, 7], o: [4, 24, 0] });
pair('right_arm', 'right_puno', [3.5, 13.4, -2.5], [5, 2, 5], 'piel');
pair('right_leg', 'right_bota', [0, 0, -3], [4, 3, 5], 'piel', { i: 0.3, o: [2, 0, 0] });
m.box('body', 'hebilla', [-1.5, 12.4, -3.2], [3, 3, 1], 'piel');
for (const [n, z, k] of [['delante', -2.9, -1], ['detras', 1.9, 1]]) {
    m.bone(n + '_1', 'body', [0, 13, z + 0.5]); m.bone(n + '_2', n + '_1', [0, 7.4, z + 0.5]);
    m.box(n + '_1', n + '_1', [-3, 7, z], [6, 6, 1], 'piel'); m.box(n + '_2', n + '_2', [-3, 1.6, z], [6, 6, 1], 'piel', { i: -0.05 });
    T.hang([n + '_1', n + '_2'], { tip: [0, 1.6, z + 0.5], soft: 0.8, side: [3, 0, 0] });
}
save();
