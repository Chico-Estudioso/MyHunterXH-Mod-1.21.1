// Vidente de Pórpora (Especialista), la más dura: los ojos vendados, una mitra con el ojo que sí ve, y velos hasta la cintura.
'use strict';
const { m, T, pair, save, cloth } = require('./guardian')('porpora_vidente_body', { speed: 0.3, scale: 1.15, lean: 2, stride: 32, swing: 14,
    stance: { body: [3, 0, 0], head: [-2, 0, 0], right_arm: [18, 0, 16], left_arm: [18, 0, -16] } });
m.box('head', 'mitra', [-4.5, 30.6, -4.5], [9, 5, 9], 'piel', { i: 0.15 });
m.box('head', 'mitra_2', [-3.5, 35.2, -3.5], [7, 3, 7], 'piel');
m.box('head', 'mitra_3', [-1.5, 37.8, -1.5], [3, 2, 3], 'piel');
m.box('head', 'ojo', [-3.5, 31.4, -5.4], [7, 5, 1], 'piel');
m.box('head', 'venda', [-4.5, 27, -5.5], [9, 2, 6], 'piel');
pair('right_arm', 'right_manga', [3.2, 14, -3.2], [5, 7, 6], 'piel');
m.box('body', 'hombros', [-6, 21, -3], [12, 3, 6], 'piel', { i: 0.15 });
cloth('right_velo', 'head', [4.8, 31, -1], 6, [6, 6, 5], { turn: true, soft: 0.9 });
cloth('left_velo', 'head', [-4.8, 31, -1], 6, [6, 6, 5], { turn: true, soft: 0.9 });
cloth('velo', 'head', [0, 31, 4.7], 9, [6, 6, 6], { soft: 0.85 });
cloth('delante', 'body', [0, 13, -3], 8, [6, 6]);
cloth('detras', 'body', [0, 13, 2.5], 8, [6, 6]);
cloth('right_lado', 'body', [4.5, 13, 0], 5, [6, 6], { turn: true });
cloth('left_lado', 'body', [-4.5, 13, 0], 5, [6, 6], { turn: true });
save();
