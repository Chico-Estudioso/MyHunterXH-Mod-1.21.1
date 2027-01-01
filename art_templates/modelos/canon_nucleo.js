// El pecho abierto del Cañón del núcleo: dos puertas de chapa con su bisagra, una tapa arriba y otra abajo, el aro con seis hojas que cierran el hueco, el núcleo y cuatro radiadores.
// Mira a -z y el centro del aro está en (0, 16, 0). El pivote de cada puerta es su bisagra, y el de cada hoja, donde se engancha al aro: el dibujo solo las gira.
'use strict';
const { Model } = require('./taller');
const m = new Model('canon_nucleo', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'hull'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
// El aro: ocho tramos, con un perno en cada esquina y el canto de dentro encendido.
const around = (n, r, off = 0) => Array.from({ length: n }, (_, k) => { const a = (k + off) * 360 / n, q = a * Math.PI / 180; return [Math.cos(q) * r, Math.sin(q) * r, a + 90]; });
slab('aro', [0, 0, 0], [0, 0, 0], ...around(8, 5.4).map(([x, y, a], k) => [[x, y, 0], [5, 2, 4], [0, 0, a], { mat: 'metal', shade: k % 2 ? 0.04 : -0.06 }]), ...around(8, 6.2, 0.5).map(([x, y]) => [[x, y, -1.8], [1, 1, 1], null, { mat: 'metal', shade: 0.3 }]),
    ...around(8, 4.2).map(([x, y, a]) => [[x, y, -0.6], [3, 1, 2], [0, 0, a], G]), [[0, 0, 1.6], [9, 9, 1], null, { mat: 'hull', shade: -0.42 }]);
// Las hojas que tapan el hueco: cada una se levanta hacia fuera.
around(6, 4.4, 0.5).forEach(([x, y, a], k) => slab('hoja_' + (k + 1), [x, y, -1.4], [0, 0, a - 90], [[-2.3, 0, 0], [5, 4, 1], null, { mat: 'metal', shade: k % 2 ? 0.08 : -0.02 }], [[-4.0, 0, -0.1], [2, 2, 1], [0, 0, 45], { mat: 'metal', shade: 0.16 }]));
slab('core', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [5, 5, 5], null, G], [[0, 0, 0], [4, 4, 6], [0, 0, 45], G], [[0, 0, 0], [6, 4, 4], [45, 0, 0], G]);
// Las puertas: chapa con remaches por fuera, rejilla por dentro, el canto de aviso y dos pistones en la bisagra.
slab('right_puerta', [5, 0, -1], [0, 0, 0], [[-2.6, 0, -0.4], [6, 12, 2], null, { panel: 3 }], [[-5.9, 3.0, -0.4], [2, 5, 2], null, { shade: 0.06 }], [[-5.9, -3.0, -0.4], [2, 5, 2], null, { shade: -0.04 }], [[-2.6, 0, 0.9], [4, 9, 1], null, { mat: 'grille' }],
    [[-5.2, 0, 0.8], [1, 10, 1], null, { mat: 'hazard' }], [[0.4, 0, 0], [2, 13, 2], [0, 45, 0], { mat: 'rod' }], [[0.4, 4.6, 0], [3, 2, 3], null, { mat: 'metal' }], [[0.4, -4.6, 0], [3, 2, 3], null, { mat: 'metal' }]);
slab('tapa_up', [0, 7, -1], [0, 0, 0], [[0, 1.6, -0.2], [9, 4, 2], null, { panel: 3 }], [[0, 3.6, 0.2], [5, 2, 2], null, { shade: 0.10 }], [[0, 1.4, 1.0], [7, 2, 1], null, { mat: 'grille' }]);
slab('tapa_down', [0, -7, -1], [0, 0, 0], [[0, -1.4, -0.2], [7, 4, 2], null, { panel: 3, shade: -0.06 }], [[0, -3.2, 0.2], [4, 2, 2], null, {}], [[0, -1.2, 1.0], [5, 2, 1], null, { mat: 'grille' }]);
// Un radiador: un nervio con cuatro láminas, que se pone al rojo. Crece hacia +y.
slab('radiador', [0, 0, 0], [0, 0, 0], [[0, 4, 0], [2, 9, 2], null, { mat: 'rod' }], ...[1.4, 3.6, 5.8, 8.0].map((y, k) => [[0, y, 0], [6 - k, 1, 4], [0, 0, 0], { mat: 'metal', shade: 0.04 * k }]));
// Lo que corre por el rayo: un aro de seis tramos de luz.
slab('anillo', [0, 0, 0], [0, 0, 0], ...around(6, 7).map(([x, y, a]) => [[x, y, 0], [8, 1, 2], [0, 0, a], G]));
m.mirror();
m.pack([/./]);
m.save(process.argv[2]);
