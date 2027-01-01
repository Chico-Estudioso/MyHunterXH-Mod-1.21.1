// Ging: el gorro de tela con su cola, el pelo negro que se le escapa, la bufanda y el poncho. Ver docs/blockbench/GENTE.md.
'use strict';
const S = require('./sencillo'), K = S('ging_body', { build: S.SLIM, over: ['hat', 'jacket', 'sleeves'], speed: 0.25, lean: 6, toe: 3.2, heel: 2.3,
    stance: { body: [-2, 0, 0], head: [-2, 0, 3], right_arm: [8, 0, 5], left_arm: [-4, 0, -6], right_leg: [-5, 0, 2], left_leg: [5, 0, -3] } }), { m, pair, cloth, spike, save } = K;
m.box('head', 'gorro', [-4.5, 28.8, -4.5], [9, 4, 9], 'piel', { i: 0.3 });
m.box('head', 'gorro_alto', [-3.5, 32.6, -3], [7, 2, 8], 'piel', { r: [-6, 0, 0], o: [0, 32.6, 0] });
m.box('head', 'gorro_vuelta', [-5, 28.4, -5], [10, 2, 10], 'piel', { i: 0.05 });
cloth('cola', 'head', [1.4, 28.6, 5.4], [4, 3], [5, 4], { wind: 10 });
spike('right_pelo_1', [3, 27, 1.6], 5, 4, [40, 0, -112]);
spike('pelo_1', [0, 26.6, 3.6], 5, 5, [124, 0, 0]);
spike('right_pelo_2', [3.9, 27.6, -3], 3, 2, [-20, 0, -150]);
m.box('body', 'bufanda', [-4.5, 21.8, -3.2], [9, 3, 6], 'piel', { i: 0.15 });
cloth('bufanda_cabo', 'body', [-2.6, 22.6, -3.4], [3, 3], [4, 4]);
cloth('capa', 'body', [0, 22.4, 3.1], [9, 10, 10], [6, 6, 5]);
pair('right_leg', 'right_bota', [0, 0, -3], [4, 4, 5], 'piel', { i: 0.25, o: [2, 0, 0] });
save();
