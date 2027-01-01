// Espectro de Pórpora (Emisor): dentro de la capucha no hay nadie, solo media máscara rota y dos luces. El sudario le tapa las piernas.
'use strict';
const { m, T, pair, save, cloth } = require('./guardian')('porpora_espectro_body', { speed: 0.32, lean: 10, over: ['jacket'], stride: 30, swing: 16,
    stance: { body: [-5, 0, 0], head: [-4, 0, 3], right_arm: [14, 0, 5], left_arm: [8, 0, -7] } });
m.box('head', 'capucha', [-5, 24, -5.6], [10, 9, 10], 'piel');
m.box('head', 'punta', [-3, 30.6, 1], [6, 3, 6], 'piel', { r: [-24, 0, 0], o: [0, 32, 3] });
pair('right_arm', 'right_manga', [3.2, 11.6, -3], [5, 8, 6], 'piel');
m.box('body', 'hombros', [-7, 20.4, -3.2], [14, 4, 6], 'piel', { i: 0.1 });
cloth('delante', 'body', [0, 13.4, -3], 9, [6, 6], { soft: 0.85 });
cloth('detras', 'body', [0, 22.6, 3.4], 11, [7, 7, 7], { soft: 0.85 });
cloth('right_lado', 'body', [4.6, 13.4, 0], 6, [6, 5], { turn: true });
cloth('left_lado', 'body', [-4.6, 13.4, 0], 6, [6, 5], { turn: true });
save();
