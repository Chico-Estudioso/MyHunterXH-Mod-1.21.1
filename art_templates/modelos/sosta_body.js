// Sosta: cura a los heridos, y siempre sonríe. Rizos rubios con un lazo, vestido con soles bordados y guantes negros. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('sosta_body', { detail: 2, tex: [128, 128], build: S.SLIM, speed: 0.25, scale: 0.95, lean: 3, swing: 20, stride: 30, toe: 4.3, heel: 2.9,
    stance: { body: [0, 0, 0], head: [-3, 0, 5], right_arm: [6, 0, 20], left_arm: [4, 0, -20], right_leg: [0, 0, 1], left_leg: [0, 0, -1] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.casco({ alto: 2, frente: 0, lados: 0, atras: 9 });
// La raya al lado y los rizos: más anchos abajo que arriba
pair('head', 'right_pelo_raya', [0.4, 29.6, -5.1], [4, 3, 1], 'piel', { r: [0, 0, -16], o: [0.4, 32, -4.8], i: 0.05 });
D.rizos('right_rizo', [[4.9, 30, -2.6, [2, 5, 4], 0], [5.3, 26.6, -2.9, [3, 4, 4], 10], [5.5, 23.7, -1.8, [3, 3, 4], -8], [5, 29.4, 1.8, [2, 6, 5], 0], [5.4, 25, 2.4, [3, 5, 5], 0], [3, 23.4, 4.9, [4, 4, 3], 12], [3.3, 27.6, 4.7, [4, 5, 2], 0], [2.4, 33.7, 0, [4, 1, 7], 0]]);
D.lacito('lazo', 'head', [6.5, 30, -2], { ala: [3, 3], cabo: 3, gira: 90 });
m.box('body', 'colgante', [-1, 17.6, -2.95], [2, 2, 1], 'piel', { i: 0.05 });
D.aro('right_arm', 'manga', 20, 4, { i: 0.35, grueso: 3 });
D.aro('right_arm', 'guante', 15.6, 1, { i: 0.3, grueso: 3 });
D.cinturon({ y: 12.4, hebilla: [3, 3] });
D.falda({ y: 13.4, largo: [2, 5], abre: 30, abre_lado: 26, vuelo: 4, cadera: false, pega: 0.35, soft: 0.45 });
m.box('body', 'enagua', [-4.5, 9.6, -3], [9, 3, 6], 'piel');
D.bota({ alto: 3, empeine: 2, vuelta: 1 });
save();
