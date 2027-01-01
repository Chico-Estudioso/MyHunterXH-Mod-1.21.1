// Pairo: un niño con la casaca de su gente y el libro de aventuras atado a la espalda. Ver docs/blockbench/GENTE.md.
'use strict';
const { KID } = require('./sencillo'), K = require('./sencillo')('pairo_body', { build: KID, over: ['hat', 'jacket', 'sleeves'], speed: 0.25, scale: 0.88, lean: 4, swing: 20, stride: 32,
    stance: { head: [0, 0, -4], right_arm: [4, 0, 5], left_arm: [2, 0, -5], right_leg: [-2, 0, 2], left_leg: [3, 0, -2] } }), { m, pair, cloth, spike, save } = K;
m.box('head', 'melena', [-4.5, 19.6, 1.4], [9, 6, 3], 'piel', { i: 0.1 });
pair('head', 'right_mechon', [3.6, 20.4, -3.4], [1, 6, 5], 'piel', { i: 0.2 });
spike('right_flequillo', [1.8, 26.6, -3.9], 4, 4, [-178, 0, -12], { deep: 2 });
spike('pelo_1', [0, 26.4, 0.6], 3, 4, [24, 0, 14]);
spike('pelo_2', [0.6, 26.2, 2], 4, 3, [44, 0, -18]);
cloth('delante', 'body', [0, 10.2, -1.9], 8, [3, 3], { deep: 2 });
cloth('detras', 'body', [0, 10.2, 2.3], 8, [3, 3]);
m.box('body', 'libro', [-3, 10.6, 2.5], [6, 7, 2], 'piel', { r: [0, 0, -10], o: [0, 14, 3] });
m.box('body', 'libro_cinta', [-3.5, 13.4, 2.3], [7, 1, 2], 'piel', { r: [0, 0, -10], o: [0, 14, 3], i: 0.2 });
pair('right_arm', 'right_manga', [3.5, 11.6, -2.5], [4, 3, 5], 'piel');
save();
