// Morel: un armario con gafas de sol, el pelo cano de punta y la pipa gigante a la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('morel_body', { tex: [128, 128], build: { leg: 12, torso: [10, 13, 6], arm: [5, 13, 5] }, over: [], speed: 0.25, scale: 1.14, lean: 4, swing: 18, toe: 3.2, heel: 2.4,
    stance: { head: [3, 0, 0], right_arm: [4, 0, 12], left_arm: [-2, 0, -12], right_leg: [-4, 0, 5], left_leg: [5, 0, -5] } }), { m, pair, cloth, spike, save } = K;
spike('pelo_1', [0, 32, -2.2], 6, 5, [-4, 0, 0]);
spike('pelo_2', [0, 32, 1.6], 7, 5, [20, 0, 0]);
spike('right_pelo_1', [2.6, 31.8, -1], 6, 4, [4, 0, -20]);
spike('right_pelo_2', [2.8, 31.4, 2.4], 6, 4, [36, 0, -28]);
m.box('head', 'pelo_nuca', [-4.5, 26.4, 1], [9, 6, 4], 'piel', { i: 0.05 });
pair('head', 'right_lente', [0.2, 27.9, -5], [4, 3, 1], 'piel', { i: 0.05 });
pair('head', 'right_patilla', [4, 29.4, -4.6], [1, 1, 6], 'piel', { i: -0.2 });
m.box('head', 'menton', [-2.5, 25.1, -4.7], [5, 2, 1], 'piel');
m.box('body', 'cuello', [-4, 24, -3.4], [8, 2, 7], 'piel');
cloth('corbata', 'body', [0, 24.4, -3.6], 2, [5, 4], { wind: 4 });
pair('body', 'right_faldilla', [0.4, 10.4, -3.4], [5, 3, 7], 'piel', { i: 0.15 });
pair('right_arm', 'right_remango', [4.6, 17.6, -3], [6, 2, 6], 'piel');
pair('right_leg', 'right_bota', [0, 0, -3], [4, 4, 5], 'piel', { i: 0.3, o: [2, 0, 0] });
// La pipa, más alta que él: la boquilla abajo y la cazoleta, con la brasa, asomando por encima del hombro
m.bone('pipa', 'body', [0, 18, 4]);
const tilt = { r: [0, 0, 24], o: [0, 18, 5] }, pipe = (n, from, size, i = 0) => m.box('pipa', n, from, size, 'piel', { ...tilt, i });
pipe('pipa_boquilla', [-0.5, 3, 4.5], [1, 4, 1], 0.3);
pipe('pipa_cana', [-1, 6.6, 4], [2, 18, 2], 0.1);
pipe('pipa_anillo', [-1.5, 10, 3.5], [3, 1, 3], 0.1);
pipe('pipa_anillo_2', [-1.5, 23, 3.5], [3, 2, 3], 0.1);
pipe('pipa_codo', [-3.4, 25, 3], [6, 4, 4]);
pipe('pipa_cazo', [-7, 26, 2], [6, 7, 6]);
pipe('pipa_borde', [-7.5, 32.4, 1.5], [7, 1, 7], 0.1);
save();
