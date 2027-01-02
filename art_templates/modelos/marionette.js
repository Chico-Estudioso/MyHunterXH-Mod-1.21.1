// La cruz de la Marioneta (Mau del Manipulador): dos palos forrados de hilo, cruzados, atados por el medio, con la punta encendida. El largo va de lado a lado (x) y el corto, de atrás adelante (z).
'use strict';
const { Model } = require('./taller');
const m = new Model('marionette', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'twine');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 }, light = { mat: 'core', glow: 1 };
slab('stick_x', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [26, 3, 3], null, { ...on, along: 0 }], ...[-1, 1].flatMap(x => [[[x * 11, 0, 0], [3, 4, 4], null, { ...on, along: 0, shade: 0.10 }], [[x * 5.5, 0, 0], [2, 4, 4], null, { ...on, along: 0, shade: -0.06 }]]));
slab('stick_z', [0, 1.5, 0], [0, 0, 0], [[0, 0, 0], [3, 3, 22], null, { ...on, along: 2, shade: 0.03 }], ...[-1, 1].map(z => [[0, 0, z * 9], [4, 4, 3], null, { ...on, along: 2, shade: 0.10 }]));
slab('rim_x', [0, 0, 0], [0, 0, 0], ...[-1, 1].map(x => [[x * 13.5, 0, 0], [2, 2, 2], null, light]));
slab('rim_z', [0, 1.5, 0], [0, 0, 0], ...[-1, 1].map(z => [[0, 0, z * 11.5], [2, 2, 2], null, light]));
slab('lash', [0, 0.8, 0], [0, 0, 0], [[0, 0, 0], [8, 5, 3], [0, 45, 0], { ...on, along: 0, shade: 0.05 }], [[0, 0, 0], [8, 5, 3], [0, -45, 0], { ...on, along: 0, shade: 0.12 }], [[0, 3, 0], [2, 3, 2], null, { ...on, along: 1, shade: 0.12 }]);
m.pack([/./]);
m.save(process.argv[2]);
