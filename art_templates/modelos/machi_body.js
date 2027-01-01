// Machi: la coleta alta con su lazo azul, el alfiletero en la muñeca y una aguja entre los dedos, con su hilo de aura. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('machi_body', { tex: [128, 128], build: S.SLIM, over: ['hat', 'jacket', 'sleeves', 'pants'], speed: 0.27, scale: 0.95, lean: 6, swing: 24, stride: 36, toe: 3.5, heel: 2.9,
    stance: { body: [0, 0, 0], head: [2, 0, 0], right_arm: [12, 0, 9], left_arm: [22, -14, -4], right_leg: [-3, 0, 2], left_leg: [3, 0, -2] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// El pelo: el flequillo abierto, un mechón a cada lado y la coleta, que nace arriba del todo
spike('right_flequillo', [2.5, 31.8, -4.2], 4, 3, [-174, 0, -14], { deep: 2 });
spike('right_mechon', [4, 30.4, -3.4], 7, 3, [-176, 0, 4], { deep: 2 });
m.box('head', 'pelo_alto', [-4, 31.6, -3.6], [8, 1, 8], 'piel', { i: 0.25 });
m.box('head', 'coleta_base', [-2, 30.4, 1.6], [4, 3, 3], 'piel', { r: [52, 0, 0], o: [0, 31, 3.4] });
m.box('head', 'coleta_lazo', [-1.5, 33, 2], [3, 1, 3], 'piel', { r: [52, 0, 0], o: [0, 31, 3.4], i: 0.35 });
spike('right_coleta_punta', [1, 32.8, 6], 4, 3, [70, 0, -34], { deep: 2 });
cloth('coleta', 'head', [0, 33.8, 7], [5, 6, 5, 3], [4, 5, 4, 3], { deep: 3, soft: 0.62, wind: 10, tilt: [-14, 0, 0] });
// La faja con sus dos cintas
D.faja({ y: 16.2, alto: 3, cuerda: 0, lazo: [6, 4, 2] });
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_cinta', 'body', [2.2 * k, 16.4, 3.6], 1, [4, 5], { soft: 0.5, wind: 9 });
D.aro('right_arm', 'manga', 17.4, 3, { grueso: 3, i: 0.5 });
D.faldon({ y: 12.6, alto: 3, vuelo: 5, ancho: 4, i: 0.4 });
D.aro('right_leg', 'calentador', 2.4, 4, { i: 0.45 });
D.sandalia();
// El alfiletero de la muñeca izquierda
D.aro('left_arm', 'correa', 14.6, 1, { solo: true, grueso: 3, i: 0.3 });
m.box('left_arm', 'alfiletero', [-8.3, 13.6, -1.5], [2, 3, 3], 'piel', { i: 0.1 });
for (const [n, y, z, r] of [[1, 15.9, -1.1, -18], [2, 15.2, 0.2, -4], [3, 14.2, -0.6, 14], [4, 14.4, 0.9, 10]]) m.box('left_arm', 'aguja_' + n, [-10.2, y - 0.5, z - 0.5], [3, 1, 1], 'piel', { r: [0, 0, r], o: [-8, y, z], i: -0.38 });
// La que lleva en la mano, con el hilo
D.empuna('right_arm', [['aguja_mano', [-0.5, -0.5, -4.4], [1, 1, 5], { i: -0.36 }]], { derecho: true, r: [12, 0, 0], x: 5.5, y: 12.4, z: -1 });
cloth('hilo', 'right_arm', [5.5, 12.3, -0.4], 1, [4, 4], { i: -0.26, muerde: 0.9, soft: 0.3, fold: 20, wind: 16 });
save();
