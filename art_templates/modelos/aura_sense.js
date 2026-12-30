// El Cristal: seis caras de cristal, la mitad de arriba y la de abajo sueltas, y dentro un ojo de luz con su pupila.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_sense', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('eye', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 5], null, { mat: 'core', glow: 1 }], [[0, 0, 0], [6, 3, 3], null, { mat: 'core', glow: 1 }], [[0, 0, 0], [3, 6, 3], null, { mat: 'core', glow: 1 }]);
slab('pupil', [0, 0, -3.4], [0, 0, 0], [[0, 0, 0], [1, 4.4, 1], [0, 0, 0], { mat: 'iron', shade: -0.4 }]);
for (let k = 0; k < 6; k++) {
    const a = k * Math.PI / 3, x = Math.sin(a), z = -Math.cos(a), deg = -k * 60;
    slab('up_' + k, [x * 4.6, 6.4, z * 4.6], [0, deg, 0], [[0, 0, 0], [6, 9, 1.6], [16, 0, 0]], [[0, 6.6, 2.4], [4, 6, 1.6], [24, 0, 0], { shade: 0.10 }]);
    slab('low_' + k, [x * 4.6, -5.4, z * 4.6], [0, deg, 0], [[0, 0, 0], [6, 7, 1.6], [-22, 0, 0], { shade: -0.10 }], [[0, -5, 2.8], [3.4, 5, 1.6], [-32, 0, 0], { shade: -0.04 }]);
}
m.pack([/./]);
m.save(process.argv[2]);
