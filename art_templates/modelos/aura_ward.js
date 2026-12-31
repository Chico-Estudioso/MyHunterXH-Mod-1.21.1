// Un puño vendado, como los de quien pega sacos: nudillos hacia -z, vueltas de venda cruzadas y dos cabos sueltos que ondean detrás.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_ward', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
const wrap = (shade, i) => ({ mat: 'cloth', shade: shade + 0.18, i });
slab('fist', [0, 0, 0], [0, 0, 0], [[0, 0, 1], [11, 9, 8], null, wrap(-0.04)], ...[-4.1, -1.4, 1.4, 4.1].flatMap((x, i) => [
    [[x, -0.2 + [0, 0.6, 0.5, -0.1][i], -4.2], [2, 8, 4], null, { shade: i % 2 ? 0.02 : 0.12 }],
    [[x, 4.0 + [0, 0.6, 0.5, -0.1][i], -4.0], [3, 2, 4], [-12, 0, 0], { shade: 0.26 }]]),
    [[0, 2.4, 0.4], [12, 2, 10], [0, 0, 9], wrap(0.18)], [[0, -1.0, 0.6], [12, 2, 10], [0, 0, -11], wrap(0.10)], [[0, 0.8, 3.4], [12, 10, 2], [0, 0, 5], wrap(0.20)],
    [[0, 0, 7.6], [8, 8, 5], null, wrap(-0.02)], [[0, 0, 6.6], [9, 9, 2], [0, 0, 8], wrap(0.16)], [[0, 0, 9.2], [9, 9, 2], [0, 0, -7], wrap(0.10)], [[0, 0, 11], [6, 6, 2], null, { mat: 'core', glow: 1 }]);
slab('thumb', [-5.0, -1.8, -3.0], [0, 0, 0], [[0, 0, 0], [3, 4, 6], [0, -20, 0], wrap(0.14)], [[2.4, -0.6, -3.0], [6, 3, 2], [0, 0, -8], { shade: 0.22 }]);
[1, -1].forEach((x, i) => { slab(`tail_${i + 1}`, [x * 3.4, x * 2.2, 9.6], [0, 0, 0], [[0, 0, 4], [3, 1, 9], null, wrap(0.12)]); slab(`tip_${i + 1}`, [x * 3.4, x * 2.2, 17.6], [0, 0, 0], [[0, 0, 4], [3, 1, 9], null, wrap(0.02)]); });
m.pack([/./]);
m.save(process.argv[2]);
