// El puño del Big Bang: liso y pequeño, casi del tamaño de una mano. Los nudillos miran a -z. «shell» son las tapas de aura, que se aprietan contra él mientras se carga.
'use strict';
const { Model } = require('./taller');
const m = new Model('big_bang_impact', [64, 64]), slab = require('./losas')(m, [0, 8, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('fist', [0, 0, 0], [0, 0, 0], [[0, 0, 0.6], [7, 7, 6], null, { mat: 'core', glow: 1 }],
    ...[-3, -1, 1, 3].map((x, i) => [[x, 0.4, -3], [2, [6, 7, 7, 6][i], 3], null, { shade: i % 2 ? 0.05 : 0.14 }]), [[-4.4, -1.4, -2.2], [2, 3, 5], [0, -18, 0], { shade: 0.1 }], [[0, 0, 4.6], [8, 8, 2], null, { shade: 0.2 }], [[0, 0, 6.4], [6, 6, 2], null, { shade: -0.05 }]);
[[0, 6, 0, 0], [6, 0, 0, 90], [0, -6, 0, 180], [-6, 0, 0, 270]].forEach(([x, y, z, r], i) => slab('shell_' + (i + 1), [x, y, z], [0, 0, -r], [[0, 0, 0], [7, 1, 9], null, { shade: 0.1 }], [[0, 1, 1], [4, 1, 5], null, { shade: 0.2 }]));
m.pack([/./]);
m.save(process.argv[2]);
