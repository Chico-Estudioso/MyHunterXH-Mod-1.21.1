// Melody: bajita y redonda, con sus dos mechones grises, el cuello verde de hojas y la flauta siempre entre las manos. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('melody_body', { tex: [128, 128], build: { leg: 8, torso: [9, 10, 5], arm: [4, 10, 4] }, over: ['hat'], speed: 0.23, scale: 0.9, lean: 3, swing: 0, stride: 32, toe: 3.3, heel: 2.6, hold: ['right_arm', 'left_arm'],
    stance: { body: [-3, 0, 0], head: [-2, 0, 6], right_arm: [54, 24, 0], left_arm: [54, -24, 0], right_leg: [-1, 0, 3], left_leg: [1, 0, -3] },
    // Para lanzar, se lleva la flauta a la boca y toca
    moves: ({ pose }) => ({ cast: pose(1, [[0, {}], [0.28, { body: [4, 0, 0], head: [-8, 0, -4], right_arm: [32, 8, 0], left_arm: [32, -8, 0] }, 'easeOutQuad'], [0.42, { body: [6, 0, 0], head: [-10, 0, -4], right_arm: [34, 8, 0], left_arm: [34, -8, 0] }],
        [0.5, { body: [-8, 4, 0], head: [-4, 4, -8], right_arm: [38, 8, 0], left_arm: [38, -8, 0], up: [0, 0.4, 0] }, 'easeInQuad'], [0.62, { body: [-6, -4, 0], head: [-5, -4, 6], right_arm: [35, 8, 0], left_arm: [35, -8, 0] }, 'easeInOutSine'],
        [0.74, { body: [-6, 3, 0], head: [-4, 3, -6], right_arm: [37, 8, 0], left_arm: [37, -8, 0], up: [0, 0.3, 0] }, 'easeInOutSine'], [1, {}, 'easeInOutSine']]) }) }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
D.rizos('right_mechon', [[4.9, 21.8, 1.4, [2, 5, 5], 0], [5.1, 19, 0.6, [2, 3, 4], 0], [3, 20.6, 4.6, [4, 5, 2], 0]]);
m.box('head', 'nariz', [-1, 20.6, -4.7], [2, 2, 1], 'piel', { i: -0.1 });
m.box('head', 'dientes', [-1, 18.6, -4.5], [2, 2, 1], 'piel', { i: -0.15 });
// El cuello de hojas: el aro y lo que cae sobre los hombros
m.box('body', 'cuello', [-4, 17.1, -3.2], [8, 2, 6], 'piel', { i: 0.1 });
m.box('body', 'hojas', [-4.5, 14, -2.5], [9, 4, 5], 'piel', { i: 0.5 });
pair('right_arm', 'right_hojas', [4.6, 14.4, -2], [4, 4, 4], 'piel', { i: 0.45 });
D.aro('right_arm', 'puno', 9.6, 2, { i: 0.35 });
D.falda({ y: 9.4, largo: [3, 2], abre: 14, abre_lado: 12, soft: 0.45, pega: 0.75, cadera: false });
pair('right_leg', 'right_zapato', [-0.1, 0, -3.1], [4, 2, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
// La flauta, atravesada
D.empuna('right_arm', [['flauta', [-10, -0.5, -0.5], [12, 1, 1], { i: 0.1 }], ['flauta_boca', [0.6, -0.5, -0.5], [1, 1, 1], { i: 0.35 }], ['flauta_aro', [-7.4, -0.5, -0.5], [1, 1, 1], { i: 0.3 }]], { derecho: true, x: 6.5, y: 8.6, z: -0.8 });
save();
