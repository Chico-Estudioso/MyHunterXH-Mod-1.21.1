// El Ojo suelto (Mau del Especialista) mientras vuela: el ojo cerrado, con las tres pestañas recogidas por encima como los pétalos de un capullo. Al posarse lo releva la criatura (loose_eye). Las medidas, en ojo.js.
'use strict';
const { Model } = require('./taller'), E = require('./ojo');
const m = new Model('eye_bud', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'gauze');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 };
slab('rim_ball', [0, 0, 0], [0, 0, 0], ...E.BALL.map(([at, size]) => [at, size, null, { mat: 'core', glow: 1 }]));
slab('iris', [0, 0, 0], [0, 0, 0], [[0, 0, -4.6], [5, 5, 1], null, { mat: 'gem', glow: 1, shade: -0.1 }], [[0, 0, -5.1], [2, 3, 1], null, { mat: 'jet' }]);
slab('lid_top', [0, 0, 0], [0, 0, 0], ...E.lid(1).map(([at, size, r], k) => [at, size, r, { ...on, fall: 0, shade: 0.04 * k }]));
slab('lid_low', [0, 0, 0], [0, 0, 0], ...E.lid(-1).map(([at, size, r], k) => [at, size, r, { ...on, fall: 0, shade: -0.03 * k }]));
// Una pestaña, recogida: sale de detrás y se dobla hacia delante por encima del ojo
slab('lash', [0, 0, 0], [0, 0, 0], ...[[[0, 3.5, 5], [0, 7, 1.5]], [[0, 7, 1.5], [0, 6.6, -4]], [[0, 6.6, -4], [0, 3.4, -8]]].map(([a, b], k) => { const h = E.hair(a, b); return [h.mid, [k ? 1 : 2, k ? 1 : 2, h.l], h.r, { ...on, fall: 2, shade: -0.10 + 0.05 * k }]; }));
m.pack([/./]);
m.save(process.argv[2]);
