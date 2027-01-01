// Alquimista de Pórpora (Transmutador): capucha, lentes redondas, el alambique encendido a la espalda y un delantal largo.
'use strict';
const { m, T, pair, save, cloth } = require('./guardian')('porpora_alquimista_body', { speed: 0.32, lean: 8,
    stance: { body: [-7, 0, 0], head: [6, 0, 0], right_arm: [26, 8, 6], left_arm: [20, -8, -6], right_leg: [0, 0, 1], left_leg: [0, 0, -1] } });
pair('head', 'right_lente', [0.5, 27, -6], [3, 3, 1], 'piel');
m.box('head', 'boquilla', [-1.5, 24.2, -6.4], [3, 2, 2], 'piel');
m.box('body', 'alambique', [-3.5, 13.4, 2.2], [7, 8, 6], 'piel');
m.box('body', 'tapa', [-2.5, 21.4, 3.2], [5, 1, 4], 'piel');
m.box('body', 'chimenea', [-1, 22, 4.2], [2, 8, 2], 'piel');
m.box('body', 'pico', [-0.9, 29, 4.2], [7, 2, 2], 'piel', { i: -0.1 });
m.box('body', 'gota', [4.2, 26.3, 4.2], [2, 3, 2], 'piel', { i: -0.1 });
pair('right_arm', 'right_manga', [3.4, 15.6, -3], [5, 4, 6], 'piel');
pair('body', 'right_frasco', [2.6, 10.4, -3.4], [2, 3, 2], 'piel');
cloth('delantal', 'body', [0, 13, -2.9], 7, [4, 4, 3]);
cloth('cola', 'body', [0, 13, 2.5], 8, [5, 4]);
save();
