// Una aguja: el cuerpo con su ojo, y el hilo en tres tramos que cuelgan. La punta mira a -z. Para otra se cambian el largo, la cabeza y lo que lleva detrás.
'use strict';
const { Model } = require('../taller');
const m = new Model('aguja', [64, 32]), slab = require('../losas')(m, [0, 8, 0], 'aura');
m.bone('root', null, [0, 0, 0]);
slab('needle', [0, 0, 0], [0, 0, 0], [[0, 0, -4], [2, 2, 14]], [[0, 0, -14], [1, 1, 8]], [[-1.5, 0, 6], [1, 2, 6]], [[1.5, 0, 6], [1, 2, 6]], [[0, 0, 9.5], [4, 2, 1]]);
for (let k = 0; k < 3; k++) slab('thread_' + (k + 1), [0, 0, 13 + k * 6], [0, 0, 0], [[0, 0, 0], [1, 1, 6], null, { shade: -0.1 }]);
m.pack([/./]);
m.save(process.argv[2]);
