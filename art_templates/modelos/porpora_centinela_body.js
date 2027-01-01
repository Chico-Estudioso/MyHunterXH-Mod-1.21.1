// Centinela de Pórpora (Potenciador): la muralla. Yelmo con cresta, peto, hombreras y escudo.
'use strict';
const { m, T, pair, save, cloth } = require('./guardian')('porpora_centinela_body', { speed: 0.3, scale: 1.22, lean: 7, swing: 20, over: ['jacket'],
    stance: { body: [-3, 0, 0], right_arm: [6, 0, 12], left_arm: [34, 10, -10], right_leg: [-4, -6, 4], left_leg: [5, 6, -4] } });
m.box('head', 'yelmo', [-5, 28, -5], [10, 5, 10], 'piel', { i: 0.1 });
m.box('head', 'nuca', [-5, 24, 0], [10, 4, 5], 'piel');
m.box('head', 'cresta', [-1, 32.4, -6], [2, 4, 12], 'piel');
m.box('body', 'peto', [-5, 15, -3.5], [10, 8, 7], 'piel');
pair('right_arm', 'right_hombrera', [3.4, 19.6, -3.5], [7, 6, 7], 'piel', { r: [0, 0, 10], o: [4, 23, 0] });
pair('right_arm', 'right_punta', [5.4, 25, -1.5], [3, 2, 3], 'piel', { r: [0, 0, 10], o: [4, 23, 0] });
pair('right_arm', 'right_manaza', [3.4, 10.4, -2.7], [5, 4, 5], 'piel', { i: 0.2 });
pair('right_leg', 'right_rodillera', [0, 5.6, -3], [4, 4, 1], 'piel', { i: 0.1 });
for (const k of [1, -1]) T.solid(k > 0 ? 'right_leg' : 'left_leg', [2 * k, 9.6, -0.6], [2 * k, 5.6, -0.6], 2.7); // las rodilleras
// El escudo, en el antebrazo izquierdo
m.box('left_arm', 'escudo', [-9.6, 9, -5], [1, 12, 10], 'piel');
m.box('left_arm', 'umbo', [-10.5, 13, -2], [1, 4, 4], 'piel');
cloth('faldon', 'body', [0, 12.6, -3.2], 6, [4, 4]);
save();
