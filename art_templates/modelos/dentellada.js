// La mandíbula de la Dentellada: el hueso de arriba y el de abajo, sin cabeza. Muerden hacia -z y los dos giran en la misma bisagra, (0, 16, 8). Hueso, encía y dientes van en huesos aparte porque
// cada uno lleva su color. Todo sigue el mismo arco, en herradura. Los dientes de arriba caen por fuera de los de abajo, como en una boca de verdad, y los cuatro colmillos se pasan de largo.
'use strict';
const { Model } = require('./taller');
const m = new Model('dentellada', [128, 128]), slab = require('./losas')(m, [0, 16, 8], 'bone');
m.bone('root', null, [0, 0, 0]);
// El arco de la boca: dónde va cada diente, de un lado a otro, y hacia dónde mira.
const arch = (wide, long) => [[wide, -2.5, 86], [wide, -6, 84], [wide - 0.2, -9.4, 78], [wide - 1.2, -12.6, 62], [wide - 3.6, -long + 0.9, 34], [1.5, -long, 6], [-1.5, -long, -6], [-wide + 3.6, -long + 0.9, -34], [-wide + 1.2, -12.6, -62], [-wide + 0.2, -9.4, -78], [-wide, -6, -84], [-wide, -2.5, -86]];
const fang = k => k === 3 || k === 8, back = k => k < 3 || k > 8, both = f => [-1, 1].map(f);
// El hueso en herradura: un trozo por diente, y encima el bulto de su raíz, más claro.
const rim = (wide, long, y, high, dir) => arch(wide, long).flatMap(([x, z, a], k) => [[[x * 0.93, y, z * 0.97], [4, high, 4], [0, -a, 0], { shade: 0.16 + 0.04 * (k % 2) }], [[x * 1.03, y + dir * (fang(k) ? 1.4 : 0.5), z * 1.03], [2, fang(k) ? 5 : 3, 2], [0, -a, 0], { shade: 0.30 }]]);
// Arriba: el paladar y los dos pómulos rotos por los que se cogía a la cara.
slab('arriba', [0, 0, 0], [0, 0, 0], [[0, 5.0, -6.5], [10, 1, 13], null, { shade: -0.10 }], ...rim(6.4, 14.8, 5.6, 4, 1), [[0, 8.6, -12.4], [3, 3, 4], [26, 0, 0], { shade: 0.24 }],
    ...both(x => [[x * 7.0, 8.4, -4.0], [2, 3, 7], [-16, x * 10, x * -12], { shade: 0.20 }]), ...both(x => [[x * 8.0, 10.4, 0.6], [2, 2, 5], [-34, x * 22, 0], { shade: 0.30 }]), ...both(x => [[x * 5.6, 2.4, 0.4], [2, 5, 3], null, { shade: 0.04 }]));
// Abajo: la quijada, con su barbilla y las dos ramas que suben hasta la bisagra.
slab('abajo', [0, 0, 0], [0, 0, 0], ...rim(5.8, 14.0, -7.6, 4, -1), [[0, -9.8, -14.4], [5, 2, 3], [-14, 0, 0], { shade: 0.28 }],
    ...both(x => [[x * 6.4, -4.4, 0.6], [2, 9, 5], [-14, 0, 0], { shade: 0.18 }]), ...both(x => [[x * 6.4, 1.0, 1.6], [3, 3, 3], [20, 0, 0], { shade: 0.32 }]), ...both(x => [[x * 6.5, -0.6, -2.4], [1, 5, 2], [26, 0, 0], { shade: 0.24 }]));
const gums = (name, y, wide, long) => slab(name, [0, 0, 0], [0, 0, 0], ...arch(wide, long).map(([x, z, a], k) => [[x * 0.985, y, z * 0.99], [4, k % 2 ? 3 : 2, 4], [0, -a, 0], { mat: 'gum', shade: 0.04 }]));
gums('encia_arriba', 2.8, 6.6, 15);
gums('encia_abajo', -4.9, 6.0, 14.2);
// Los dientes, en punta y a tres tramos, cada vez más claros: de lado tienen que hacer sierra. Los colmillos, el doble de largos; las muelas, romas.
const teeth = (name, y, dir, wide, long) => slab(name, [0, 0, 0], [0, 0, 0], ...arch(wide, long).flatMap(([x, z, a], k) => {
    const at = (up, size, shade) => [[x, y + dir * up, z], size, [0, -a, 0], { mat: 'beak', shade }];
    if (fang(k)) return [at(1.6, [3, 5, 3], 0.20), at(5.6, [2, 4, 2], 0.30), at(8.8, [1, 3, 1], 0.40)];
    return back(k) ? [at(1.2, [3, 3, 3], 0.18), at(3.4, [2, 2, 2], 0.32)] : [at(1.2, [3, 3, 2], 0.22), at(3.6, [2, 2, 2], 0.32), at(5.4, [1, 2, 1], 0.40)];
}));
teeth('dientes_arriba', 1.6, -1, 7.0, 15.6);
teeth('dientes_abajo', -3.8, 1, 5.9, 13.8);
// Un diente suelto: los que saltan al cerrarse.
slab('diente', [0, 0, 0], [0, 0, 0], [[0, 0, 0], [3, 4, 2], null, { mat: 'beak', shade: 0.20 }], [[0, -2.6, 0], [2, 2, 1], null, { mat: 'beak', shade: 0.34 }]);
m.pack([/./]);
m.save(process.argv[2]);
