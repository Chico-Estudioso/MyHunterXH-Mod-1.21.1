// Vispen: media cara negra con el ojo encendido, el traje de avispa y los dos brazos rojos. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('vesna_body', { detail: 2, tex: [128, 128], build: { leg: 12, torso: [8, 12, 4], arm: [5, 12, 5] }, speed: 0.25, scale: 1.04, lean: 3, swing: 20, stride: 32, toe: 4.5, heel: 2.9,
    stance: { body: [0, 0, 0], head: [-3, 0, 0], right_arm: [4, 0, 16], left_arm: [4, 0, -16], right_leg: [-3, 0, 6], left_leg: [3, 0, -6] } }), { m, pair, save } = K, D = require('./detalles')(K);
pair('head', 'right_oreja', [3.9, 26, -1.6], [1, 3, 2], 'piel');
m.box('head', 'pelo_nuca', [-4, 26, 3.3], [8, 4, 1], 'piel', { i: 0.06 });
pair('head', 'right_pelo_lado', [3.2, 28.6, -1.6], [1, 2, 5], 'piel', { i: 0.06 });
pair('head', 'right_ceja', [1, 28.9, -4.7], [3, 1, 1], 'piel', { r: [0, 0, 10], o: [2.5, 29.4, -4.2], i: -0.1 });
m.box('head', 'dientes', [-3, 24.8, -4.5], [6, 1, 1], 'piel', { i: 0.1 });
// El cuerpo, de gimnasio: el pecho, los hombros y los antebrazos en volumen
m.box('body', 'cuello', [-3, 22.6, -2.6], [6, 2, 5], 'piel', { i: 0.12 });
m.box('body', 'pecho', [-4, 18.2, -2.8], [8, 5, 1], 'piel', { i: 0.12 });
m.box('body', 'espalda', [-4, 17.6, 1.7], [8, 5, 1], 'piel', { i: 0.12 });
pair('right_arm', 'right_hombro', [3.7, 19.4, -3], [6, 5, 6], 'piel', { r: [0, 0, -5], o: [4, 24, 0], i: 0.05 });
pair('right_arm', 'right_antebrazo', [4, 13.6, -2.5], [5, 4, 5], 'piel', { i: 0.45 });
pair('right_arm', 'right_nudillos', [4.1, 11.9, -3.3], [5, 2, 2], 'piel', { i: 0.05 });
pair('right_leg', 'right_muslo', [0, 8, -2], [4, 4, 4], 'piel', { i: 0.35 });
pair('right_leg', 'right_gemelo', [0, 3.6, -2], [4, 3, 4], 'piel', { i: 0.3 });
D.bota({ alto: 3, empeine: 2, vuelta: 1 });
save();
