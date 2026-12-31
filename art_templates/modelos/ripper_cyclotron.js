// El disco con dientes: un cubo con su luz, seis radios curvos, un aro de dieciséis losas y dieciséis dientes de gancho. Está tumbado: gira alrededor de +y.
'use strict';
const { Model } = require('./taller');
const m = new Model('ripper_cyclotron', [256, 256]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('hub', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [8, 5, 8], null, { shade: -0.06 }], [[0, 0, 0], [8, 5, 8], [0, 45, 0], { shade: 0.0 }], [[0, 0, 0], [4, 8, 4], [0, 22, 0], { mat: 'core', glow: 1 }], [[0, 0, 0], [6, 6, 6], null, { mat: 'core', glow: 1 }]);
for (let i = 0; i < 6; i++) { const a = i * Math.PI / 3; slab('spoke_' + i, [Math.sin(a) * 9, 0, -Math.cos(a) * 9], [0, -i * 60, 0], [[0, 0, 2], [3, 2, 8], [0, 18, 0], { shade: -0.04 }], [[1.6, 0, -4.4], [2, 1, 7], [0, -10, 0], { mat: 'core', glow: 1 }]); }
for (let i = 0; i < 16; i++) {
    const a = i * Math.PI / 8, r = 17.5;
    slab('tooth_' + i, [Math.sin(a) * r, 0, -Math.cos(a) * r], [0, -i * 22.5, 0], [[0, 0, 0], [8, 3, 4], null, { shade: i % 2 ? -0.08 : 0.02 }], [[0, 0, 2.2], [7, 1, 1], null, { mat: 'core', glow: 1 }],
        [[1.6, 0, -4], [4, 2, 5], [0, -30, 0], { shade: 0.08 }], [[4.4, 0, -7], [2, 1, 6], [0, -58, 0], { shade: 0.3 }]);
}
m.pack([/./]);
m.save(process.argv[2]);
