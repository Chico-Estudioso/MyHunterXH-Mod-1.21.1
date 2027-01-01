// Ruxiona: dos moños verdes, el flequillo y la trenza lima, y el traje rojo con las costuras moradas. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('ala_mayor_body', { detail: 2, tex: [128, 128], build: S.SLIM, speed: 0.26, scale: 1, lean: 4, swing: 22, stride: 35, toe: 4.3, heel: 2.8,
    stance: { body: [0, 6, 0], head: [-2, -8, -3], right_arm: [-10, 0, 17], left_arm: [3, 0, -8], right_leg: [-3, 0, 5], left_leg: [4, 0, -3] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.casco({ alto: 1, frente: 0, lados: 4, atras: 7, sien: 4 });
pair('head', 'right_mono', [1.9, 32.4, -1.8], [5, 5, 5], 'piel', { r: [0, 0, -10], o: [4, 32, 0], i: 0.1 });
pair('head', 'right_mono_b', [2.4, 31.9, -2.3], [4, 5, 6], 'piel', { r: [0, 0, -10], o: [4, 32, 0] });
// El flequillo, peinado a un lado, y la trenza por delante del hombro
for (const [n, x, y, w, h, r] of [[1, 2.9, 28.6, 2, 5, 6], [2, 1, 29.6, 3, 4, 12], [3, -1.6, 30.4, 3, 3, 14], [4, -4, 29.4, 2, 4, -6]]) m.box('head', 'flequillo_' + n, [x, y, -5.1], [w, h, 1], 'piel', { r: [0, 0, r], o: [x + w / 2, y + h, -4.6], i: n % 2 ? 0.05 : 0.12 });
m.box('head', 'flequillo_alto', [-4.5, 32.2, -5], [9, 1, 3], 'piel', { i: 0.1 });
cloth('trenza', 'head', [-4.5, 27.4, -2.6], [2, 2, 2, 2], [3, 3, 3, 3], { deep: 2, soft: 0.45, wind: 6, hit: false });
pair('head', 'right_oreja', [3.9, 26, -1.8], [1, 2, 2], 'piel');
pair('head', 'right_pendiente', [4.1, 23.4, -1.9], [1, 3, 2], 'piel', { i: -0.1 });
// El traje
m.box('body', 'top', [-4, 17.4, -2], [8, 6, 4], 'piel', { i: 0.25 });
m.box('body', 'cuello', [-2.5, 22.8, -2.4], [5, 2, 5], 'piel');
D.cinturon({ y: 11.2, alto: 2, hebilla: [3, 2] });
D.aro('right_arm', 'muneca', 13.8, 2, { i: 0.35, grueso: 3 });
D.aro('right_leg', 'muslo', 7, 5, { i: 0.15 });
D.aro('right_leg', 'pernera', 3.4, 4, { i: 0.3 });
D.aro('right_leg', 'vuelo', 1, 3, { i: 0.65 });
pair('right_leg', 'right_botonera', [3.8, 1.4, -1], [1, 5, 2], 'piel', { i: 0.1 });
D.bota({ alto: 2, empeine: 2 });
save();
