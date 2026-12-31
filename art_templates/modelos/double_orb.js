// Un orbe: un corazón, dos aros cruzados que giran cada uno para su lado y cuatro garras que lo abrazan. El dibujo pone dos.
'use strict';
const { Model } = require('./taller');
const m = new Model('double_orb', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [9, 9, 9], null, { mat: 'core', glow: 1 }], [[0, 0, 0], [8, 8, 8], [45, 0, 45], { mat: 'core', glow: 1 }], [[0, 0, 0], [8, 8, 8], [0, 45, 45], { mat: 'core', glow: 1 }]);
const loop = (name, r, many, wide) => slab(name, [0, 0, 0], [0, 0, 0], ...Array.from({ length: many }, (_, i) => { const a = i * 2 * Math.PI / many; return [[Math.sin(a) * r, 0, -Math.cos(a) * r], [Math.ceil(2 * Math.PI * r / many * 0.8), wide, 1], [0, -i * 360 / many, 0], { shade: i % 2 ? -0.04 : 0.14 }]; }));
loop('ring_a', 10.5, 10, 3);
loop('ring_b', 13.5, 12, 2);
for (let i = 0; i < 4; i++) { const a = i * Math.PI / 2; slab('claw_' + i, [Math.sin(a) * 6, 0, -Math.cos(a) * 6], [0, -i * 90, 0], [[0, 0, -0.4], [3, 6, 2], null, { shade: 0.02 }], [[0, 4.4, 0.8], [2, 4, 2], [30, 0, 0], { shade: 0.16 }], [[0, -4.4, 0.8], [2, 4, 2], [-30, 0, 0], { shade: 0.10 }]); }
m.pack([/./]);
m.save(process.argv[2]);
