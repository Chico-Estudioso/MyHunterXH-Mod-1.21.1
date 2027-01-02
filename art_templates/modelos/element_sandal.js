// Las sandalias del Paso elemental (Mau del Transmutador): la suela con su reborde y las dos correas. Lo que dice qué elemento es lo ponen las piezas de element_lord en el talón. Mira a -z, con el cero en la planta, y va al doble de detalle que el cuerpo.
'use strict';
const { Model } = require('./taller');
const m = new Model('element_sandal', [64, 64]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
slab('sole', [0, 0, 0], [0, 0, 0], [[0, 1, 0], [12, 2, 13], null, { shade: -0.16 }], [[0, 1, -7.5], [8, 2, 3], null, { shade: -0.12 }], [[0, 1, 7], [8, 2, 2], null, { shade: -0.20 }], [[-5.5, 3, 0], [1, 2, 11], null, { shade: 0.10 }], [[5.5, 3, 0], [1, 2, 11], null, { shade: 0.10 }], [[0, 3, 6], [10, 2, 1], null, { shade: 0.06 }]);
slab('rim_straps', [0, 0, 0], [0, 0, 0], [[0, 11, 0], [10, 2, 10], null, { shade: 0.16 }], [[0, 4, -3.5], [10, 2, 3], null, { shade: 0.20 }], [[0, 7.5, -5], [2, 6, 1], null, { shade: 0.24 }], [[0, 11, -5.5], [4, 4, 1], null, { mat: 'core', glow: 1 }]);
m.pack([/./]);
m.save(process.argv[2]);
