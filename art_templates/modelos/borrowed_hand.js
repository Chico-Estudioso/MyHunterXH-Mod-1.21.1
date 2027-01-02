// La Mano ajena (Mau del Especialista): un guante de velo que llega a medio antebrazo, con el puño abierto en cuatro picos, y el aro de la palma, por donde sale lo del otro. Al doble de detalle que el brazo: va encima de él, que baja hacia -y.
'use strict';
const { Model } = require('./taller');
const m = new Model('borrowed_hand', [128, 64]), slab = require('./losas')(m, [0, 16, 0], 'gauze');
m.bone('root', null, [0, 0, 0]);
const on = { glow: 1 };
// La mano, entera, y el vuelo de la muñeca
slab('glove', [0, 0, 0], [0, 0, 0], [[0, -1, 0], [10, 10, 10], null, { ...on, shade: -0.04 }], [[0, 4.5, 0], [11, 2, 11], null, { ...on, shade: 0.10 }], [[0, -6.5, 0], [8, 1, 8], null, { ...on, shade: 0.04 }]);
// Un pico del puño: el código pone cuatro, uno por lado
slab('petal', [0, 5.5, -5], [0, 0, 0], [[0, 2.5, 0], [10, 5, 1], null, on], [[0, 6, 0], [6, 2, 1], null, { ...on, shade: 0.06 }], [[0, 7.5, 0], [2, 1, 1], null, { ...on, shade: 0.14 }]);
// El aro de la palma: ocho lados, que es uno repetido, y su cuenta
slab('rim_ring', [0, 0, 0], [0, 0, 0], [[0, 0, -7], [6, 2, 2], null, { ...on, fall: 0, shade: 0.10 }]);
slab('bead', [0, 0, 0], [0, 0, 0], [[0, 0, -8.5], [2, 2, 2], null, { ...on, shade: 0.18 }]);
// Lo del Transmutador, en pequeño: una gota cuadrada que el código tiñe de su elemento
slab('gem', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 2], null, { mat: 'gem', glow: 1 }], [[0, 0, 0], [7, 3, 1], null, { mat: 'gem', glow: 1, shade: 0.06 }], [[0, 0, 0], [3, 7, 1], null, { mat: 'gem', glow: 1, shade: 0.06 }]);
m.pack([/./]);
m.save(process.argv[2]);
