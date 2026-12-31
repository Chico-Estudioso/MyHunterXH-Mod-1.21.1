// El ojo que lee y los tres aros de la mira. Todo mira a -z: los aros giran cada uno por su lado y los dos párpados se abren.
'use strict';
const { Model } = require('./taller');
const m = new Model('aura_reading', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
const ring = (n, z, r, many, wide, tall, deep, ...more) => slab(n, [0, 0, z], [0, 0, 0], ...Array.from({ length: many }, (_, k) => { const a = k * 2 * Math.PI / many; return [[Math.sin(a) * r, Math.cos(a) * r, 0], [wide, tall, deep], [0, 0, -k * 360 / many], { shade: k % 2 ? 0.05 : -0.04 }]; }), ...more);

const tick = (r, w, h, n, off = 0) => Array.from({ length: n }, (_, k) => { const a = (k / n + off) * 2 * Math.PI; return [[Math.sin(a) * r, Math.cos(a) * r, -0.6], [w, h, 2], [0, 0, -(k / n + off) * 360], { mat: 'core' }]; });
ring('ring_1', 0, 30, 20, 9, 3, 2, ...tick(26, 2, 6, 4), ...tick(33, 4, 3, 8, 1 / 16));
ring('ring_2', 0, 20, 14, 8, 2, 2, ...tick(17, 1, 5, 12), ...tick(22.5, 6, 2, 3));
ring('ring_3', 0, 11, 8, 8, 2, 2, ...tick(7.5, 2, 6, 4, 1 / 8));
slab('lid_up', [0, 0, 0], [0, 0, 0], ...[-3, -2, -1, 0, 1, 2, 3].map(k => [[k * 9, 13 - k * k * 1.5, 0], [11, 4, 4], [0, 0, -k * 10], { mat: 'light', shade: 0.05 }]), ...[-2.5, -1.5, -0.5, 0.5, 1.5, 2.5].map(k => [[k * 10.5, 19 - k * k * 1.6, 0], [2, 9 - Math.abs(k), 2], [0, 0, -k * 15], { mat: 'light', shade: 0.12 }]));
slab('lid_low', [0, 0, 0], [0, 0, 0], ...[-3, -2, -1, 0, 1, 2, 3].map(k => [[k * 9, -12 + k * k * 1.4, 0], [11, 3, 4], [0, 0, k * 9], { mat: 'light' }]));
slab('iris', [0, 0, 0], [0, 0, 0], ...Array.from({ length: 12 }, (_, k) => { const a = k * Math.PI / 6; return [[Math.sin(a) * 6.6, Math.cos(a) * 6.6, 0], [3, 6, 3], [0, 0, -k * 30], { mat: k % 2 ? 'core' : 'light' }]; }));
slab('pupil', [0, 0, -1], [0, 0, 0], [[0, 0, 0], [3, 9, 3], null, { shade: -0.4 }], [[0, 0, 0], [5, 5, 3], [0, 0, 45], { shade: -0.4 }]);
slab('mark', [0, 0, 0], [0, 0, 0], ...[0, 90, 180, 270].map(d => { const a = d * Math.PI / 180; return [[Math.cos(a) * 2.4, Math.sin(a) * 2.4, 0], [1, 4, 1], [0, 0, d + 45], { mat: 'core' }]; }));
m.pack([/./]);
m.save(process.argv[2]);
