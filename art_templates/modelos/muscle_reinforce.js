// Músculo hecho de aura, para ponerlo encima del cuerpo: cada hueso tiene su cero en el pivote de la pieza a la que va (el hombro, el cuello), con lo de abajo hacia -y y el pecho hacia -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('muscle_reinforce', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'fibre');
m.bone('root', null, [0, 0, 0]);
const core = { mat: 'core', glow: 1 };
[['arm_r', 1], ['arm_l', -1]].forEach(([name, x]) => {
    // El hombro, redondo; un surco de luz; el bíceps por delante y el tríceps por detrás. El codo queda al aire.
    slab(name, [0, 0, 0], [0, 0, 0], [[x * 1.6, 1.6, 0], [7, 3, 7], null, { shade: 0.14 }], [[x * 3.2, 0.4, 0], [5, 5, 7], [0, 0, x * -16], { shade: 0.10 }], [[x * 1.4, 0.0, 0], [6, 3, 9], null, { shade: 0.04 }], [[x * 1.6, 3.2, 0], [4, 2, 5], null, { shade: 0.22 }],
        [[x * 1, -1.9, 0], [5, 1, 5], null, core], [[x * 1.2, -3.8, -1.8], [6, 4, 4], null, { shade: 0.10 }], [[x * 1.3, -3.6, -3.6], [4, 3, 2], null, { shade: 0.22 }], [[x * 1.6, -3.6, 1.9], [5, 4, 4], null, { shade: -0.04 }], [[x * 2.2, -3.4, 3.8], [3, 3, 2], null, { shade: 0.06 }]);
    // El antebrazo: ancho arriba y estrecho en la muñeca.
    slab(name + '_low', [x, -7, 0], [0, 0, 0], [[x * 0.3, 0, 0], [6, 3, 6], null, { shade: 0.06 }], [[x * 1.6, 0.2, 0], [3, 2, 5], null, { shade: 0.18 }], [[0, -1.9, 0], [5, 2, 5], null, { shade: 0.12 }], [[0, -3.2, 0], [5, 1, 5], null, core]);
});
slab('chest', [0, 0, 0], [0, 0, 0], ...[-1, 1].flatMap(x => [[[x * 2.5, -3.2, -2.9], [5, 5, 3], [0, x * 8, 0], { shade: 0.12 }], [[x * 3.4, 0.9, 0.4], [5, 3, 5], [0, 0, x * -18], { shade: 0.06 }], [[x * 1.7, -7.2, -2.4], [3, 2, 2], null, { shade: 0.10 }], [[x * 1.7, -9.6, -2.4], [3, 2, 2], null, { shade: 0.04 }], [[x * 3.2, -4, 2.8], [5, 8, 3], [0, 0, x * 6], { shade: -0.04 }]]),
    [[0, -3.2, -3.4], [1, 5, 2], null, core], [[0, -4.4, 3.4], [1, 8, 2], null, core]);
m.pack([/./]);
m.save(process.argv[2]);
