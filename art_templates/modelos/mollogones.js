// Un brazo flaco que sale de la espalda, por piezas: un tramo que se estira de punto a punto, el codo, y una mano con la boca en la palma. La mano mira a -z y la palma, hacia abajo.
'use strict';
const { Model } = require('./taller');
const m = new Model('mollogones', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'fibre');
m.bone('root', null, [0, 0, 0]);
const core = { mat: 'core', glow: 1 }, both = f => [-1, 1].flatMap(f);
slab('cord', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [6, 5, 8], null, { shade: 0 }], [[0, 0, 0], [4, 7, 8], null, { shade: 0.08 }], [[0, 3.4, 0], [2, 2, 5], null, { mat: 'light', shade: 0.26 }]);
slab('knob', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 7], null, { shade: 0.04 }], [[0, 0, 0], [6, 6, 6], [45, 0, 0], { shade: 0.12 }], [[0, 4, 0], [3, 4, 3], [-14, 0, 0], { mat: 'light', shade: 0.34 }], [[0, 7, 1.4], [2, 3, 2], [-28, 0, 0], { mat: 'light', shade: 0.44 }]);
slab('palm', [0, 0, 0], [0, 0, 0], [[0, 1.2, 0], [10, 3, 10], null, { shade: 0.04 }], [[0, 0, 5.4], [6, 5, 4], null, { shade: -0.04 }], ...both(x => [[[x * 4.6, -0.6, -0.4], [2, 4, 9], null, { shade: 0.10 }]]), [[0, 3.2, 0.6], [6, 2, 7], null, { shade: 0.14 }], [[0, -0.8, 0], [7, 2, 7], null, core]);
// La boca de la palma: dos labios con dientes, que se abren hacia delante y hacia atrás, y la lengua.
[['lip_1', -1], ['lip_2', 1]].forEach(([name, z]) => slab(name, [0, -0.8, z * 4.2], [0, 0, 0], [[0, -0.8, 0], [8, 3, 2], null, { shade: 0.16 }], ...[-2.9, -1, 1, 2.9].map((x, i) => [[x, -2.6 - (i % 3 === 0 ? 0.6 : 0), z * -0.6], [1, i % 3 === 0 ? 4 : 3, 1], [z * -10, 0, 0], { mat: 'core', shade: 0.10 }])));
slab('tongue', [0, -1.4, 1.6], [0, 0, 0], [[0, -1.6, -0.4], [3, 4, 2], [12, 0, 0], { mat: 'gum', shade: 0.12 }], [[0, -4.6, -1.6], [2, 4, 2], [30, 0, 0], { mat: 'gum', shade: 0.24 }]);
[[-4, 14], [-1.4, 4], [1.4, -4], [4, -14]].forEach(([x, r], i) => {
    const long_ = i === 0 || i === 3 ? 6 : 8;
    slab('finger_' + (i + 1), [x, 1, -4.6], [0, r, 0], [[0, 0, 0], [3, 3, 3], null, { shade: 0.10 }], [[0, 0.2, -long_ / 2 - 0.6], [2, 2, long_], null, { shade: 0.02 }]);
    slab('claw_' + (i + 1), [x + Math.sin(-r * Math.PI / 180) * (long_ + 1), 1, -5.6 - long_], [0, r, 0], [[0, 0, 0], [3, 3, 2], null, { shade: 0.10 }], [[0, -0.2, -2.6], [2, 2, 5], null, { shade: 0 }], [[0, -1, -6.4], [1, 2, 5], [-16, 0, 0], { mat: 'core', shade: 0.10 }]);
});
slab('finger_5', [5, 0.4, 1.6], [0, -58, 0], [[0, 0, 0], [3, 3, 3], null, { shade: 0.10 }], [[0, 0, -3], [2, 2, 5], null, { shade: 0.02 }]);
slab('claw_5', [9.6, 0.4, -1.2], [0, -58, 0], [[0, 0, 0], [3, 2, 2], null, { shade: 0.10 }], [[0, -0.7, -3.4], [1, 2, 6], [-14, 0, 0], { mat: 'core', shade: 0.10 }]);
m.pack([/./]);
m.save(process.argv[2]);
