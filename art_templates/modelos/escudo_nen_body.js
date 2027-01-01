// Krust Goldon, el del escudo: yelmo con penacho, hombrera de láminas y un escudo casi tan alto como él, con una mano pintada de todos los colores. Ver docs/blockbench/GENTE.md.
'use strict';
const ARMS = { right_arm: [50, 0, 3], left_arm: [50, 0, -3] };
const K = require('./sencillo')('escudo_nen_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] }, speed: 0.23, scale: 1.06, lean: 2, swing: 0, stride: 30, toe: 3.6, heel: 3,
    stance: { body: [0, 0, 0], head: [0, 0, 0], ...ARMS, right_leg: [-6, 0, 5], left_leg: [6, 0, -5] },
    // El escudo va en el brazo izquierdo y siempre por delante: anda sin bajarlo, pega con él y, para lanzar, lo clava en el suelo
    hold: ['right_arm', 'left_arm'], moves: ({ pose }) => {
        return {
            attack: pose(0.6, [[0, {}], [0.09, { body: [7, -8, 0], right_arm: [-14, 0, 0], left_arm: [-14, 0, 0], right_leg: [-8, 0, 0], left_leg: [4, 0, 0] }, 'easeOutQuad'],
                [0.15, { body: [-16, 8, 0], head: [12, -6, 0], right_arm: [34, 0, 0], left_arm: [34, 0, 0], right_leg: [-16, 0, 0], left_leg: [14, 0, 0], up: [0, 0, -2.6] }, 'easeInQuad'],
                [0.25, { body: [-18, 9, 0], head: [13, -6, 0], right_arm: [30, 0, 0], left_arm: [30, 0, 0], right_leg: [-18, 0, 0], left_leg: [15, 0, 0], up: [0, 0, -3] }, 'easeOutQuad'], [0.6, {}, 'easeInOutSine']]),
            cast: pose(1, [[0, {}], [0.28, { body: [8, 0, 0], head: [-10, 0, 0], right_arm: [34, 0, 0], left_arm: [34, 0, 0], right_leg: [-4, 0, 0], left_leg: [4, 0, 0] }, 'easeOutQuad'], [0.42, { body: [9, 0, 0], head: [-11, 0, 0], right_arm: [37, 0, 0], left_arm: [37, 0, 0], right_leg: [-4, 0, 0], left_leg: [4, 0, 0] }],
                [0.5, { body: [-8, 0, 0], head: [6, 0, 0], right_arm: [0, 0, 0], left_arm: [0, 0, 0], right_leg: [-14, 0, 2], left_leg: [14, 0, -2] }, 'easeInQuad'], [0.58, { body: [-6, 0, 0], head: [4, 0, 0], right_arm: [3, 0, 0], left_arm: [3, 0, 0], right_leg: [-14, 0, 2], left_leg: [14, 0, -2] }, 'easeOutQuad'],
                [0.74, { body: [-7, 0, 0], head: [5, 0, 0], right_arm: [0, 0, 0], left_arm: [0, 0, 0], right_leg: [-14, 0, 2], left_leg: [14, 0, -2] }], [1, {}, 'easeInOutSine']]),
        };
    } }), { m, pair, save } = K, D = require('./detalles')(K);
// El yelmo y su penacho
m.box('head', 'yelmo_alto', [-4.5, 30.4, -4.6], [9, 2, 9], 'piel', { i: 0.1 });
m.box('head', 'yelmo_cima', [-3.5, 32.3, -3.6], [7, 1, 7], 'piel', { i: 0.1 });
m.box('head', 'yelmo_frente', [-5, 29, -5.4], [10, 2, 2], 'piel', { i: 0.05 });
m.box('head', 'yelmo_pico', [-1, 30, -5.9], [2, 4, 1], 'piel');
pair('head', 'right_yelmo_mejilla', [2.9, 24.2, -5], [2, 5, 3], 'piel');
pair('head', 'right_yelmo_lado', [3.9, 25, -2.2], [1, 6, 7], 'piel');
m.box('head', 'yelmo_atras', [-4.5, 25, 3.7], [9, 6, 1], 'piel', { i: 0.06 });
m.box('head', 'yelmo_nuca', [-4.5, 24, 3.9], [9, 1, 2], 'piel', { i: 0.12 });
m.box('head', 'cresta', [-0.5, 32.6, -5], [1, 2, 10], 'piel', { i: 0.1 });
for (const [n, [y, z], h, d] of [[1, [33.9, -6], 3, 3], [2, [34.4, -3.4], 4, 3], [3, [34.2, -0.8], 4, 3], [4, [32.4, 1.8], 5, 3], [5, [29, 4.2], 6, 3], [6, [25, 5.4], 5, 3]]) m.box('head', 'penacho_' + n, [-1, y, z], [2, h, d], 'piel', { i: n % 2 ? 0 : 0.12 });
// La armadura de un solo lado
m.box('right_arm', 'hombrera_1', [4.5, 21.8, -3.1], [7, 3, 6], 'piel', { r: [0, 0, -7], o: [5, 23, 0], i: 0.15 });
m.box('right_arm', 'hombrera_2', [4.9, 19.7, -3], [6, 2, 6], 'piel', { r: [0, 0, -4], o: [5, 23, 0], i: 0.2 });
m.box('right_arm', 'hombrera_3', [4.9, 17.6, -3], [6, 2, 6], 'piel', { r: [0, 0, -2], o: [5, 23, 0], i: 0.05 });
pair('body', 'right_tirante', [2, 20.4, -2.9], [2, 4, 1], 'piel');
D.aro('right_arm', 'brazal', 12.8, 3, { i: 0.35, grueso: 5 });
D.cinturon({ y: 12, hebilla: false });
D.faldon({ y: 12.8, alto: 6, vuelo: 7, ancho: 5, i: 0.1 });
D.falda({ y: 13, largo: [3, 2], abre: 17, abre_lado: 14, vuelo: 2, pega: 0.4, cadera: false, soft: 0.4 });
D.capa({ ancho: [9, 11, 12], largo: [6, 7, 5], abre: 11, hombros: 0, cuello: false, z: K.size.TD / 2 + 0.55 });
pair('right_leg', 'right_greba', [0, 3.4, -3], [4, 5, 2], 'piel', { i: 0.05 });
D.aro('right_leg', 'correa', 6.2, 1, { i: 0.22 });
D.sandalia();
// El escudo, derecho aunque el brazo vaya levantado
const S = { r: [-50, 0, 3] }, piece = (n, from, size, more) => [n, from, size, more];
D.empuna('left_arm', [piece('escudo', [0.5, -12, -2.4], [13, 19, 1]), ...[[1, [0.5, -10, -3], [1, 15, 2]], [2, [12.5, -10, -3], [1, 15, 2]], [3, [2.5, -12, -3], [9, 1, 2]], [4, [2.5, 6, -3], [9, 1, 2]], [5, [1, -11.5, -3], [2, 2, 2]], [6, [11, -11.5, -3], [2, 2, 2]], [7, [1, 4.5, -3], [2, 2, 2]], [8, [11, 4.5, -3], [2, 2, 2]]].map(([n, from, size]) => piece('marco_' + n, from, size, { i: n > 4 ? 0.02 : 0.08 }))], S);
save();
