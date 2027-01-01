// Pablo: la sudadera morada, la barba con canas y un cañón por brazo. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('ala_huesped_body', { detail: 2, tex: [128, 128], speed: 0.25, scale: 1, lean: 4, swing: 16, stride: 34, toe: 5.2, heel: 2.9,
    stance: { body: [0, 0, 0], head: [-3, 4, 5], right_arm: [-2, 0, 11], left_arm: [6, 0, -10], right_leg: [-3, 0, 4], left_leg: [3, 0, -4] },
    // Lanza con el cañón: apunta, carga y el retroceso se le lleva el hombro
    moves: ({ pose }) => ({ cast: pose(1, [[0, {}], [0.28, { body: [4, 22, 0], head: [-4, -22, 0], right_arm: [40, 30, 0], left_arm: [74, 0, 6], right_leg: [-8, 0, 2], left_leg: [8, 0, -2] }, 'easeOutQuad'], [0.42, { body: [3, 24, 0], head: [-3, -24, 0], right_arm: [44, 34, 0], left_arm: [84, 0, 6], right_leg: [-9, 0, 2], left_leg: [9, 0, -2] }, 'easeInOutSine'],
        [0.5, { body: [14, 16, 0], head: [-10, -16, 0], right_arm: [38, 30, 0], left_arm: [110, 0, 4], right_leg: [-12, 0, 2], left_leg: [12, 0, -2], up: [0, 0, 1.6] }, 'easeOutQuad'], [0.72, { body: [4, 20, 0], head: [-4, -20, 0], right_arm: [36, 28, 0], left_arm: [80, 0, 6], right_leg: [-10, 0, 2], left_leg: [10, 0, -2] }, 'easeInOutSine'], [1, {}, 'easeInOutSine']]) }) }), { m, pair, save } = K, D = require('./detalles')(K);
D.casco({ alto: 2, frente: 1, lados: 4, atras: 7, sien: 3 });
D.rizos('rizo', [[-2.6, 33.8, -3, [4, 3, 3], 12], [1.4, 34.2, -3.2, [4, 3, 3], -10], [-0.6, 34.4, 0.6, [6, 3, 4], 8], [1.6, 33.6, 3.6, [4, 3, 3], 0], [-2.4, 33.4, 3.4, [4, 3, 3], 14], [-2.9, 31.4, -5, [3, 2, 2], 0], [0.2, 31.8, -5.2, [3, 2, 2], 0], [3, 31.3, -5, [3, 2, 2], 0]]);
D.rizos('right_rizo', [[4.9, 32.4, -1.8, [2, 3, 4], 8], [5, 31.6, 2, [3, 4, 4], -8], [4.7, 28.2, -1, [2, 3, 3], 0], [2.8, 27, 4.6, [4, 4, 2], 0]]);
pair('head', 'right_oreja', [3.9, 26, -1.8], [1, 2, 2], 'piel');
pair('head', 'right_barba', [3.2, 24, -4.5], [1, 3, 4], 'piel', { i: 0.05 });
m.box('head', 'barba', [-3.4, 23.7, -4.6], [7, 1, 2], 'piel', { i: 0.1 });
// La sudadera: el cuerpo ancho, el elástico, el bolsillo, los cordones y la capucha caída
m.box('body', 'sudadera', [-4, 12, -2], [8, 12, 4], 'piel', { i: 0.45 });
m.box('body', 'elastico', [-4, 10.4, -2], [8, 2, 4], 'piel', { i: 0.55 });
m.box('body', 'bolsillo', [-3, 11.6, -3.1], [6, 3, 1], 'piel', { i: 0.05 });
m.box('body', 'capucha_cuello', [-4, 22.4, -2.9], [8, 2, 6], 'piel', { i: 0.3 });
m.box('body', 'capucha_caida', [-3.5, 19.6, 2.4], [7, 4, 2], 'piel', { r: [8, 0, 0], o: [0, 23, 2.6], i: 0.1 });
pair('body', 'right_cordon', [2.6, 18.6, -3.2], [1, 4, 1], 'piel', { i: -0.26 });
D.aro('right_arm', 'manga', 14.4, 9, { solo: true, i: 0.4 });
D.aro('right_arm', 'puno', 13, 2, { solo: true, i: 0.25 });
// El cañón
const pieza = (n, from, size, i = 0) => m.box('left_arm', 'canon_' + n, from, size, 'piel', { i });
pieza('hombro', [-9.4, 18.6, -3], [6, 6, 6], 0.05); pieza('hombro_b', [-10, 19.6, -2], [1, 4, 4], 0.05); pieza('disco', [-8, 20, -3.7], [3, 3, 1], 0.05);
pieza('codo', [-8, 15.8, -2], [4, 3, 4], 0.1);
pieza('tubo', [-9.5, 10.4, -3.5], [7, 6, 7]); pieza('tubo_x', [-10.3, 10.8, -2.5], [9, 5, 5]); pieza('tubo_z', [-8.5, 10.8, -4.3], [5, 5, 9]);
pieza('aro', [-9.5, 9.4, -3.5], [7, 1, 7], 0.06); pieza('boca', [-9.5, 6.4, -3.5], [7, 3, 7], 0.15); pieza('boca_x', [-10.3, 6.6, -2.5], [9, 2, 5], 0.1); pieza('boca_z', [-8.5, 6.6, -4.3], [5, 2, 9], 0.1);
D.aro('right_leg', 'vuelta', 2.8, 2, { i: 0.35 });
D.zapatilla({ ancho: 5, largo: 8 });
save();
