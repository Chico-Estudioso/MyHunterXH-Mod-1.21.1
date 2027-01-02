// El tambor del Pulso perfecto: un gajo del aro, que son doce, con su remache y su cuerda en zigzag, y una maza. El gajo mira hacia fuera, a -z, con el pie en y = 0. La maza sale hacia -z desde la mano, que es su pivote.
'use strict';
const { Model } = require('./taller');
const m = new Model('perfect_pulse', [64, 64]), slab = require('./losas')(m, [0, 0, 0], 'aura'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
slab('gajo', [0, 0, 0], [0, 0, 0], [[0, 2.8, 0.2], [11, 5, 2], null, { mat: 'bark', shade: 0.06 }], [[-2.7, 2.8, -1.3], [1, 6, 1], [0, 0, 42], G], [[2.7, 2.8, -1.3], [1, 6, 1], [0, 0, -42], G]);
// Los dos cercos de metal, que llevan otro color.
slab('cerco', [0, 0, 0], [0, 0, 0], [[0, 5.2, -0.2], [11, 1, 3], null, { mat: 'gold', shade: 0.06 }], [[0, 0.4, -0.2], [11, 1, 3], null, { mat: 'gold', shade: -0.10 }], [[0, 5.2, -2.0], [2, 2, 1], [0, 0, 45], { mat: 'gold', shade: 0.18 }], [[-5.4, 2.8, -0.8], [2, 6, 2], null, { mat: 'gold', shade: 0.0 }]);
slab('maza', [0, 0, 0], [0, 0, 0], [[0, 0, -5.5], [1, 1, 12], null, { mat: 'bark', shade: 0.10 }], [[0, 0, 0.8], [2, 2, 2], null, { mat: 'gold' }], [[0, 0, -12.6], [4, 4, 5], null, { shade: 0.06 }], [[0, 0, -12.6], [5, 3, 4], [0, 0, 45], { shade: 0.0 }], [[0, 0, -12.6], [3, 5, 3], null, { shade: 0.10 }], [[0, 0, -10.2], [3, 3, 1], null, G], [[0, 0, -15.0], [3, 3, 1], null, G]);
m.pack([/./]);
m.save(process.argv[2]);
