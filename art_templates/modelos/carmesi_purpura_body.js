// Miembro Púrpura: el raso del Corazón Carmesí que se te echa encima. Ver docs/blockbench/CARMESI.md.
'use strict';
const { m, T, pair, save } = require('./sencillo')('carmesi_purpura_body', { detail: 2, over: ['hat', 'jacket'], speed: 0.28, scale: 1.1, lean: 9, heel: 2.3, toe: 3.3,
    stance: { body: [-4, 0, 0], head: [2, 0, 0], right_arm: [30, 12, 8], left_arm: [44, -16, -8], right_leg: [-5, 0, 3], left_leg: [7, 0, -3] } });
m.box('head', 'risa', [-4.5, 24.2, -5.3], [9, 4, 5], 'piel');
m.box('head', 'nuca', [-3, 23.2, 3], [6, 5, 3], 'piel', { r: [14, 0, 0], o: [0, 26, 4] });
m.box('body', 'cuello', [-4.5, 22.6, -3], [9, 2, 6], 'piel');
m.box('body', 'hebilla', [-1.5, 12.4, -3], [3, 3, 1], 'piel');
m.box('body', 'bolsa', [-3.5, 12.2, 1.6], [4, 3, 2], 'piel');
pair('right_arm', 'right_hombro', [3.7, 20.8, -3], [5, 4, 6], 'piel', { r: [0, 0, 8], o: [4, 23, 0] });
pair('right_arm', 'right_guante', [3.5, 11.4, -2.5], [5, 5, 5], 'piel');
pair('right_arm', 'right_nudillos', [4, 11, -3.1], [4, 3, 1], 'piel');
pair('right_leg', 'right_rodilla', [0.1, 5.4, -2.9], [4, 3, 1], 'piel');
pair('right_leg', 'right_bota', [0, 0, -3], [4, 3, 5], 'piel', { i: 0.3, o: [2, 0, 0] });
// El cabo de la venda de cada puño, que va suelto
pair('right_arm', 'right_cabo', [7.9, 13, 1], [1, 3, 2], 'piel', { r: [0, 0, 18], o: [8, 16, 2] });
save();
