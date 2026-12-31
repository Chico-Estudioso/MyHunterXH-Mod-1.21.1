// El dragón: la cabeza, la mandíbula (con el pivote en su bisagra), un tramo del cuerpo que el código repite y la cola. Mira a -z. El cuerpo es una serpiente: sin patas ni alas.
'use strict';
const { Model } = require('./taller');
const m = new Model('rhythm_echo', [256, 128]), slab = require('./losas')(m, [0, 16, 0], 'scale');
m.bone('root', null, [0, 0, 0]);
const two = (x, f) => [f(x, 1), f(-x, -1)], horn = { mat: 'light', shade: 0.14 }, tooth = { mat: 'light', shade: 0.3 };
slab('head', [0, 0, 0], [0, 0, 0],
    [[0, 1, 0], [14, 9, 14]], [[0, 4.6, -3], [10, 4, 12], [8, 0, 0], { shade: 0.06 }], // el cráneo
    [[0, 0.4, -13], [10, 6, 14], null, { shade: 0.03 }], [[0, 3.4, -15], [6, 2, 10], [4, 0, 0], { shade: 0.1 }], // el hocico
    ...two(2.8, x => [[x, 3.6, -19], [3, 3, 3], null, { shade: 0.12 }]), // los ollares
    ...two(6, (x, s) => [[x, 5.4, -5], [3, 3, 11], [-10, s * 10, s * -14], { shade: 0.14 }]), // las cejas
    ...two(6.6, x => [[x, 2.4, -6.4], [2, 3, 4], null, { mat: 'core', glow: 1 }]), // los ojos
    ...two(5, (x, s) => [[x, 9, 7], [3, 3, 12], [-32, s * 14, 0], horn]), ...two(7.6, (x, s) => [[x, 13.4, 17], [2, 2, 11], [-14, s * 6, 0], { mat: 'light', shade: 0.24 }]), // los cuernos
    ...two(8.6, (x, s) => [[x, 3, 8], [2, 9, 9], [0, s * 34, 0], { shade: -0.04 }]), ...two(9.6, (x, s) => [[x, -2, 9], [1, 7, 11], [-14, s * 42, 0], { shade: 0.08 }]), // las orejeras
    [[0, 8.4, 8], [2, 6, 9], [-24, 0, 0], { shade: 0.08 }],
    ...two(4, x => [[x, -4, -18], [2, 5, 2], null, tooth]), ...two(4.4, x => [[x, -3.4, -13], [1, 3, 2], null, tooth]), ...two(4.4, x => [[x, -3.4, -9], [1, 3, 2], null, tooth]));
slab('jaw', [0, -3, 3], [0, 0, 0],
    [[0, -1.6, -6], [12, 4, 12], null, { shade: -0.05 }], [[0, -1.4, -15.6], [8, 3, 10], null, { shade: -0.02 }], [[0, 0.4, -12], [4, 1, 13], null, { mat: 'core', glow: 1 }],
    ...two(3, x => [[x, 1.4, -19.4], [2, 4, 2], null, tooth]), ...two(3.4, x => [[x, 1, -14.6], [1, 3, 2], null, tooth]), ...two(3.4, x => [[x, 1, -10.6], [1, 3, 2], null, tooth]),
    [[0, -4.6, -17], [3, 5, 3], [28, 0, 0], horn], [[0, -7.6, -13.6], [2, 5, 2], [44, 0, 0], { mat: 'light', shade: 0.24 }]); // la barbilla
slab('seg', [0, 0, 24], [0, 0, 0], [[0, 0, 0], [10, 10, 11]], [[0, -4.4, 0], [7, 2, 11], null, { shade: 0.16 }], [[0, 6.6, 1.6], [2, 6, 8], [-26, 0, 0], horn], ...two(5.4, (x, s) => [[x, 1, 1], [1, 5, 9], [0, s * 14, 0], { shade: 0.1 }]));
slab('tail', [0, 0, 48], [0, 0, 0], [[0, 0, -2], [6, 6, 9]], [[0, 0, 5], [4, 4, 8]], [[0, 3.4, 9], [1, 7, 10], [-26, 0, 0], horn], [[0, -3, 10], [1, 6, 9], [24, 0, 0], horn], [[0, 0, 13], [1, 3, 11], null, { mat: 'light', shade: 0.24 }]);
m.pack([/./]);
m.save(process.argv[2]);
