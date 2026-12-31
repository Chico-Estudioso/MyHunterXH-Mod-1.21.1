// La mano de un autómata que se dispara: palma de hierro con tres garras y pulgar, un tramo de cable trenzado, el empalme, y lo que se le abre en la muñeca: la boca y el carrete. Todo mira a -z.
'use strict';
const { Model } = require('./taller');
const m = new Model('brazo_cable', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'iron');
m.bone('root', null, [0, 0, 0]);
const core = { mat: 'core', glow: 1 };
slab('palm', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [8, 5, 8], null, { shade: 0.06 }], [[0, 0, 5], [5, 5, 3], [0, 0, 45], { shade: -0.12 }], [[0, 2.8, 0.5], [6, 1, 6], null, { shade: 0.18 }], [[0, -2.2, -1], [4, 2, 4], null, core], [[0, 3.2, 0], [2, 1, 2], null, core], [[0, 0, -4], [9, 3, 2], null, { shade: -0.18 }]);
[-3.2, 0, 3.2].forEach((x, i) => {
    slab('finger_' + (i + 1), [x, 1.2, -4.6], [0, 0, 0], [[0, 0, -0.3], [3, 3, 3], null, { shade: -0.2 }], [[0, 0.3, -3.6], [2, 3, 6], null, { shade: 0.10 }]);
    slab('claw_' + (i + 1), [x, 1.2, -11.4], [0, 0, 0], [[0, 0, 0], [3, 3, 2], null, { shade: -0.2 }], [[0, -0.6, -2.6], [2, 2, 5], [-10, 0, 0], { shade: 0.16 }], [[0, -1.8, -6], [1, 2, 4], [-24, 0, 0], { shade: 0.32 }]);
});
slab('finger_4', [0, -2.4, -2], [0, 0, 0], [[0, -0.6, -0.4], [4, 3, 3], null, { shade: -0.2 }], [[0, -1.4, -3.4], [3, 2, 5], [16, 0, 0], { shade: 0.06 }]);
slab('claw_4', [0, -4.8, -8], [0, 0, 0], [[0, 0, 0], [3, 2, 2], null, { shade: -0.2 }], [[0, 0.7, -3], [2, 2, 5], [14, 0, 0], { shade: 0.28 }]);
// Trenzado: tres cabos torcidos alrededor de un alma que brilla.
slab('cord', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 8], null, { shade: -0.24 }], ...[0, 120, 240].map(d => { const a = d * Math.PI / 180; return [[Math.sin(a) * 2, Math.cos(a) * 2, 0], [2, 2, 9], [Math.cos(a + 1.571) * 22, Math.sin(a + 1.571) * -22, d], { shade: 0.10 }]; }));
slab('ring', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 3], [0, 0, 45], { shade: -0.05 }], [[0, 0, 0], [7, 7, 2], null, { shade: 0.12 }], [[0, 0, 0], [8, 2, 1], null, core]);
// En la muñeca: la boca por la que sale y, encima, el carrete.
slab('muzzle', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [7, 7, 5], null, { shade: -0.05 }], [[0, 0, 0], [7, 7, 4], [0, 0, 45], { shade: 0.08 }], [[0, 0, -3], [5, 5, 2], null, { shade: -0.35 }], [[0, 0, -3.4], [3, 3, 2], null, core], [[0, 0, 4], [8, 8, 2], null, { shade: 0.14 }]);
slab('drum', [0, 6, 3], [0, 0, 0], [[0, 0, 0], [5, 6, 6], null, { shade: -0.10 }], [[0, 0, 0], [5, 6, 6], [45, 0, 0], { shade: -0.02 }], ...[-1, 1].flatMap(x => [[[x * 3, 0, 0], [1, 8, 8], null, { shade: 0.14 }], [[x * 3, 0, 0], [1, 8, 8], [45, 0, 0], { shade: 0.08 }], [[x * 3.8, 0, 0], [1, 3, 3], null, core]]));
m.pack([/./]);
m.save(process.argv[2]);
