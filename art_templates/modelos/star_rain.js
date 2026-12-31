// La estrella gorda: cinco brazos que se afinan, cada uno un hueso para que pueda partirse, un corazón que asoma por las dos caras y un canto que brilla. Está de pie, mirando a -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('star_rain', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [9, 9, 7], [0, 0, 45], { mat: 'core', glow: 1 }], [[0, 0, 0], [9, 9, 8], null, { mat: 'core', glow: 1 }]);
for (let i = 0; i < 5; i++) {
    const a = i * Math.PI * 2 / 5;
    slab('arm_' + i, [Math.sin(a) * 7, Math.cos(a) * 7, 0], [0, 0, -i * 72], [[0, -1, 0], [9, 6, 6], null, { shade: -0.04 }], [[0, 4.4, 0], [7, 5, 5], null, { shade: 0.04 }], [[0, 8.8, 0], [4, 5, 4], null, { shade: 0.12 }], [[0, 12.6, 0], [2, 4, 2], null, { shade: 0.26 }],
        [[0, 3, 0], [2, 12, 7], null, { mat: 'core', glow: 1 }], [[-5.2, -2.6, 0], [4, 4, 5], [0, 0, 36], { shade: 0.0 }]);
}
m.pack([/./]);
m.save(process.argv[2]);
