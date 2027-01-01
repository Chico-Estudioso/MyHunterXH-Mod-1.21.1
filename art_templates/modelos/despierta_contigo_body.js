// Yango Sergon, el que despierta contigo: medio pelo negro y medio morado, descalzo, con fajín y una estrella de cuatro puntas a la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('despierta_contigo_body', { detail: 2, tex: [128, 128], speed: 0.27, scale: 0.97, lean: 5, swing: 26, stride: 36, toe: 3.6, heel: 2.2,
    stance: { body: [0, 0, 0], head: [2, 0, 0], right_arm: [0, 0, 7], left_arm: [3, 0, -7], right_leg: [-2, 0, 2], left_leg: [3, 0, -2] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.casco({ alto: 2, frente: 2, lados: 4, atras: 7 });
// Revuelto: la mitad de cada color, así que cada mechón cae entero a un lado
D.rizos('right_rizo', [[2.5, 33.4, -3, [4, 2, 3], 12], [2.8, 33.6, 0.6, [4, 2, 4], -10], [2.4, 33, 3.8, [4, 3, 2], 8], [4.9, 31.6, -2.6, [2, 3, 3], 0], [5, 31.2, 1, [2, 4, 4], 0], [4.7, 28.4, 2.6, [2, 4, 3], 0], [2.6, 27.6, 4.7, [4, 4, 2], 0], [4.5, 29.2, -4.5, [1, 4, 2], 0]]);
D.rizos('mecha', [[-2.4, 30.4, -5.1, [3, 3, 1], 0], [-0.4, 30, -5.2, [2, 4, 1], 0], [1.3, 30.5, -5.1, [2, 3, 1], 0], [3.4, 30.2, -5.1, [2, 4, 1], 0]]);
D.aro('right_arm', 'manga', 17, 7, { i: 0.45 });
D.aro('right_arm', 'muneca', 13.6, 2, { i: 0.25 });
D.cinturon({ y: 12, alto: 2, hebilla: false, i: 0.5 });
m.box('body', 'fajin_nudo', [-2.8, 11.6, -3.5], [2, 2, 1], 'piel', { i: 0.15 });
cloth('fajin', 'body', [-2, 12, -3.4], [2, 3, 3], [3, 3, 2], { tilt: [7, 0, 0], soft: 0.5, wind: 7 });
D.aro('right_leg', 'pernera', 4.4, 7, { i: 0.45 });
D.aro('right_leg', 'tobillo', 3, 2, { i: 0.25 });
pair('right_leg', 'right_pie', [0, 0, -3.4], [4, 2, 3], 'piel', { o: [2, 0, 0], i: 0.02 });
// La estrella: el aro del medio y cuatro hojas que se afilan
m.bone('estrella', 'body', [0, 18.6, 3]);
const star = (n, from, size, r, i = 0) => m.box('estrella', n, from, size, 'piel', { r: [0, 0, r], o: [0, 18.6, 3], i });
for (const [k, n] of ['arriba', 'derecha', 'abajo', 'izquierda'].entries()) { star(`hoja_${n}_1`, [-1.5, 19.9, 2.5], [3, 3, 1], 90 * k); star(`hoja_${n}_2`, [-1, 22.4, 2.5], [2, 2, 1], 90 * k, -0.06); star(`hoja_${n}_3`, [-0.5, 24, 2.5], [1, 2, 1], 90 * k, -0.12); }
star('hoja_aro', [-1.5, 17.1, 2.5], [3, 3, 1], 0, 0.2);
save();
